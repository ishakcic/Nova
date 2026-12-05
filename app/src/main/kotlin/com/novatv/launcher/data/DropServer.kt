package com.novatv.launcher.data

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.Inet4Address
import java.net.ServerSocket
import java.net.Socket

object ApkInstaller {
    /** Sistem paket yükleyicisini açar (kullanıcı onayı gerekir). */
    fun install(context: Context, file: File): Boolean = try {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(intent)
        true
    } catch (e: Exception) {
        false
    }

    fun apkDir(context: Context): File = File(context.cacheDir, "apk").apply { mkdirs() }
}

/**
 * Telefondan TV'ye gönderim: yerel ağda küçük bir HTTP sunucusu.
 * Rastgele 6 haneli anahtar olmadan hiçbir isteğe cevap vermez; yalnızca QR penceresi açıkken çalışır.
 */
object DropServer {
    private var server: ServerSocket? = null
    @Volatile private var token: String = ""
    val log = MutableStateFlow<List<String>>(emptyList())

    fun start(context: Context): String? {
        stop()
        log.value = emptyList()
        val socket = try {
            ServerSocket(8765)
        } catch (e: Exception) {
            try { ServerSocket(0) } catch (e2: Exception) { return null }
        }
        server = socket
        token = (100000..999999).random().toString()
        val app = context.applicationContext
        Thread {
            while (!socket.isClosed) {
                try {
                    val client = socket.accept()
                    Thread { handle(app, client) }.start()
                } catch (e: Exception) {
                    break
                }
            }
        }.apply { isDaemon = true }.start()
        val ip = localIp(app) ?: return null
        return "http://$ip:${socket.localPort}/?t=$token"
    }

    fun stop() {
        try { server?.close() } catch (e: Exception) { /* kapanırken hata önemsiz */ }
        server = null
    }

    private fun localIp(context: Context): String? {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return null
        val network = cm.activeNetwork ?: return null
        val props = cm.getLinkProperties(network) ?: return null
        return props.linkAddresses.map { it.address }
            .firstOrNull { it is Inet4Address && !it.isLoopbackAddress }?.hostAddress
    }

    private fun addLog(line: String) {
        log.value = (listOf(line) + log.value).take(6)
    }

    private fun handle(context: Context, client: Socket) {
        client.use { sock ->
            try {
                sock.soTimeout = 60_000
                val input = BufferedInputStream(sock.getInputStream())
                val out = sock.getOutputStream()
                val head = readHead(input) ?: return
                val lines = head.split("\r\n")
                val first = lines[0].split(" ")
                if (first.size < 2) return
                val method = first[0]
                val target = first[1]
                val path = target.substringBefore("?")
                val query = target.substringAfter("?", "")
                val given = query.split("&").firstOrNull { it.startsWith("t=") }?.substring(2)
                val headers = HashMap<String, String>()
                for (l in lines.drop(1)) {
                    val i = l.indexOf(':')
                    if (i > 0) headers[l.substring(0, i).trim().lowercase()] = l.substring(i + 1).trim()
                }
                if (given != token) {
                    respond(out, 403, "text/plain; charset=utf-8", "Yetkisiz")
                    return
                }
                val length = headers["content-length"]?.toLongOrNull() ?: 0L
                when {
                    method == "GET" && path == "/" -> respond(out, 200, "text/html; charset=utf-8", PAGE)
                    method == "POST" && path == "/link" && length in 0..8192 -> {
                        val body = String(readExact(input, length.toInt()), Charsets.UTF_8).trim()
                        respond(out, 200, "text/plain; charset=utf-8", "OK")
                        openLink(context, body)
                    }
                    method == "POST" && path == "/apk" && length in 1..400_000_000L -> {
                        val file = File(ApkInstaller.apkDir(context), "gelen.apk")
                        FileOutputStream(file).use { fos -> copyExact(input, fos, length) }
                        respond(out, 200, "text/plain; charset=utf-8", "OK")
                        addLog("APK alındı (${length / 1_000_000} MB) — TV'de kurulumu onaylayın")
                        ApkInstaller.install(context, file)
                    }
                    else -> respond(out, 404, "text/plain; charset=utf-8", "Bulunamadı")
                }
            } catch (e: Exception) {
                // bağlantı koptu: yoksay
            }
        }
    }

    private fun openLink(context: Context, text: String) {
        if (text.isEmpty()) return
        addLog("Gelen: $text")
        if (text.startsWith("http://") || text.startsWith("https://")) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(text)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (e: Exception) {
                addLog("Bu TV'de bağlantıyı açacak uygulama yok")
            }
        }
    }

    private fun readHead(input: InputStream): String? {
        val buffer = ByteArrayOutputStream()
        var matched = 0
        while (buffer.size() < 16_384) {
            val b = input.read()
            if (b < 0) return null
            buffer.write(b)
            matched = when {
                matched == 0 && b == 13 -> 1
                matched == 1 && b == 10 -> 2
                matched == 2 && b == 13 -> 3
                matched == 3 && b == 10 -> 4
                b == 13 -> 1
                else -> 0
            }
            if (matched == 4) return buffer.toString("UTF-8")
        }
        return null
    }

    private fun readExact(input: InputStream, count: Int): ByteArray {
        val data = ByteArray(count)
        var read = 0
        while (read < count) {
            val n = input.read(data, read, count - read)
            if (n < 0) break
            read += n
        }
        return data.copyOf(read)
    }

    private fun copyExact(input: InputStream, output: OutputStream, count: Long) {
        val buf = ByteArray(64 * 1024)
        var left = count
        while (left > 0) {
            val n = input.read(buf, 0, minOf(buf.size.toLong(), left).toInt())
            if (n < 0) break
            output.write(buf, 0, n)
            left -= n
        }
    }

    private fun respond(out: OutputStream, code: Int, type: String, body: String) {
        val bytes = body.toByteArray(Charsets.UTF_8)
        val status = if (code == 200) "OK" else "Error"
        val head = "HTTP/1.1 $code $status\r\nContent-Type: $type\r\nContent-Length: ${bytes.size}\r\nConnection: close\r\n\r\n"
        out.write(head.toByteArray(Charsets.UTF_8))
        out.write(bytes)
        out.flush()
    }

    private const val PAGE = """<!doctype html><html lang="tr"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1"><title>NovaTV</title>
<style>body{font-family:system-ui,sans-serif;background:#05070d;color:#f8fafc;padding:22px;max-width:520px;margin:auto}
h2{margin:0 0 4px}p{color:#94a3b8}input,button{font-size:17px;padding:14px;border-radius:14px;border:1px solid #334155;width:100%;box-sizing:border-box;margin:8px 0;background:#0f172a;color:#fff}
button{background:#0ea5e9;border:0;font-weight:700}hr{border:0;border-top:1px solid #1e293b;margin:22px 0}</style></head><body>
<h2>NovaTV'ye gönder</h2><p>Link, metin veya APK dosyası gönderin.</p>
<input id="u" placeholder="Link veya metin"><button onclick="sendLink()">Gönder</button><hr>
<input type="file" id="f" accept=".apk"><button onclick="sendApk()">APK yükle ve kur</button><p id="m"></p>
<script>
var t=new URLSearchParams(location.search).get('t');
function say(x){document.getElementById('m').textContent=x}
async function sendLink(){var r=await fetch('/link?t='+t,{method:'POST',body:document.getElementById('u').value});say(r.ok?'Gönderildi ✓':'Hata')}
async function sendApk(){var f=document.getElementById('f').files[0];if(!f){return}say('Yükleniyor…');var r=await fetch('/apk?t='+t,{method:'POST',body:f});say(r.ok?'TV’ye yüklendi — TV ekranında kurulumu onaylayın ✓':'Hata')}
</script></body></html>"""
}
