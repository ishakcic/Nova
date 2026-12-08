/* ==========================================================================
   NOVA LAUNCHER — Özellikler
   Canlı TV/EPG · Arama · Ses · Ayarlar · Hızlı ayarlar · PiP · QR · Kumanda
   ========================================================================== */
(function () {
  'use strict';
  const L = window.L;
  const $ = L.$, $$ = L.$$;

  /* ---------- Statik ikon boyama ---------- */
  L.paintStaticIcons = function () {
    const map = [
      ['.mic-icon', 'mic'], ['.net-icon', 'wifi'], ['.bell-icon', 'bell'],
      ['.weather-icon', 'cloud'], ['.search-ico', 'search'], ['.vol-ico', 'volume'],
      ['.sun-ico', 'sun']
    ];
    map.forEach(([sel, ic]) => $$(sel).forEach((el) => { el.innerHTML = L.icon(ic); }));
    const prof = $('#btnProfile'); if (prof) prof.innerHTML = L.icon('user');
    const allApps = $('#btnAllApps'); if (allApps) allApps.innerHTML = L.icon('grid');
    const set = $('#btnSettings'); if (set) set.innerHTML = L.icon('sliders');
    const pw = $('#btnPower'); if (pw) pw.innerHTML = L.icon('power');
    const mic = $('#btnMic'); if (mic) mic.classList.toggle('on', false);
    $$('[data-close].btn.icon').forEach((el) => { if (!el.querySelector('svg')) el.innerHTML = L.icon('x'); });
  };

  /* ---------- Modal açma ---------- */
  L.openModal = function (id) {
    L.restoreFocus = L.Focus.current;
    if (id === 'liveTv') { L.renderEPG(); }
    if (id === 'appDrawer') { L.renderApps(); }
    if (id === 'searchModal') {
      const inp = $('#globalSearchInput');
      if (inp) { inp.value = ''; L.renderSearch(''); }
    }
    if (id === 'qrModal') { L.renderQR(); }
    if (id === 'profileModal') { L.renderProfiles(); }
    if (id === 'powerModal') { L.renderPowerMenu(); }
    if (id === 'remoteModal') { L.renderRemote(); }
    if (id === 'quickSettings') { L.renderQS(); }
    if (id === 'notifDrawer') { L.renderNotifs(); }
    if (id === 'installModal') { L.renderApkInstaller(); }
    L.Layers.open(id);
    if (id === 'liveTv') { L.startBroadcast(); }
  };

  /* ---------- Canlı TV & EPG ---------- */
  const PROGS = {
    Haber: ['Günaydın Nova', 'Sabah Masası', 'Öğle Haberleri', 'Gündem', 'Akşam Haberleri', 'Gece Haberleri', 'Spor Özeti'],
    Spor: ['Spor Sabahı', 'Maç Önü', 'Canlı Maç', 'Maç Sonucu', 'Transfer Günlüğü', 'Spor Gece', 'Stüdyo'],
    Belgesel: ['Doğa', 'Bilim', 'Tarih', 'Doğa', 'Uzay', 'Hayvanlar', 'Belgesel'],
    Çocuk: ['Animasyon', 'Masal', 'Çizgi', 'Hikaye', 'Şarkı', 'Bulmaca', 'Gece'],
    Müzik: ['Pop Hits', 'Rock Klasikleri', 'Türk Müziği', 'Elektro', 'Jazz', 'Hip-Hop', 'Top Hits'],
    Kültür: ['Edebiyat', 'Sinema', 'Tiyatro', 'Sanat', 'Mimari', 'Tarih', 'Söyleşi'],
    Yaşam: ['Mutfak', 'Tarif', 'Gezi', 'Bahçe', 'Sağlık', 'Hayat', 'Yemek'],
    Sinema: ['Klasik Film', 'Yeni Film', 'Komedi', 'Aksiyon', 'Dram', 'Animasyon', 'Gece Seansı'],
    Ekonomi: ['Borsa', 'Ekonomi', 'Girişim', 'Dünya', 'Piyasa', 'Röportaj', 'Özet']
  };

  function buildEpg(chIdx) {
    const ch = L.CHANNELS[chIdx];
    const pool = PROGS[ch.group] || PROGS.Haber;
    const now = new Date();
    const start = new Date(now.getTime() - 2 * 3600 * 1000);
    start.setMinutes(0, 0, 0);
    const slots = [];
    let cur = new Date(start);
    let i = (Math.floor(start.getTime() / 1800000)) % pool.length;
    const durations = [45, 60, 90, 30, 60, 45, 120];
    while (cur.getTime() < now.getTime() + 7 * 3600 * 1000) {
      const dur = durations[i % durations.length];
      const end = new Date(cur.getTime() + dur * 60000);
      slots.push({
        title: pool[i % pool.length],
        start: new Date(cur),
        end,
        desc: ch.group + ' yayını · ' + dur + ' dk'
      });
      i++;
      cur = end;
    }
    return slots;
  }

  L.currentProgram = function (chIdx) {
    const slots = buildEpg(chIdx);
    const now = Date.now();
    return slots.find((s) => s.start.getTime() <= now && s.end.getTime() > now) || slots[0];
  };

  let liveChannelIndex = 0;

  L.openLiveTV = function (channelId) {
    const idx = L.CHANNELS.findIndex((c) => c.id === channelId);
    if (idx > -1) liveChannelIndex = idx;
    L.openModal('liveTv');
  };

  L.renderEPG = function () {
    const list = $('#epgList');
    if (!list) return;
    const ch = L.CHANNELS[liveChannelIndex];
    $('#liveChannel').textContent = ch.name;
    $('#liveChCount').textContent = L.CHANNELS.length + ' kanal';
    const prog = L.currentProgram(liveChannelIndex);
    $('#liveProgram').textContent = `${prog.title} · ${prog.desc}`;
    const nowEl = $('#liveNow');
    if (nowEl) nowEl.textContent = `Şimdi: ${prog.title} · Bölüm ${(prog.start.getHours() + 1) % 24}`;

    const now = Date.now();
    list.innerHTML = buildEpg(liveChannelIndex).map((s) => {
      const isNow = s.start.getTime() <= now && s.end.getTime() > now;
      const total = s.end - s.start;
      const pct = isNow ? ((now - s.start.getTime()) / total) * 100 : 0;
      return `<div class="epg-item ${isNow ? 'now' : ''}" data-focusable data-title="${L.esc(s.title)}" data-sub="${L.esc(s.desc)}">
        <div class="time">${L.pad2(s.start.getHours())}:${L.pad2(s.start.getMinutes())}</div>
        <div>
          <div class="t">${L.esc(s.title)}</div>
          <div class="d">${L.esc(s.desc)}</div>
          ${isNow ? `<div class="bar" style="width:${Math.max(8, pct)}%"></div>` : ''}
        </div>
      </div>`;
    }).join('');

    // kanal listesi (alternatif sekme)
    L.renderChannelList();
  };

  L.renderChannelList = function () {
    const host = $('#epgList');
    if (!host) return;
    const toggle = $('#liveEpgToggle');
    if (toggle && toggle.dataset.mode === 'channels') {
      host.innerHTML = `<div class="channel-list">${L.CHANNELS.map((c, i) => {
        const p = L.currentProgram(i);
        return `<div class="ch-item" data-focusable data-ch="${c.id}" data-title="${L.esc(c.name)}" data-sub="${L.esc(p.title)}">
          <span class="ch-num">${c.num}</span>
          <span class="ch-logo" style="background:${c.color}">${c.logo}</span>
          <span class="meta"><b>${L.esc(c.name)}</b><span>${L.esc(p.title)}</span></span>
        </div>`;
      }).join('')}</div>`;
      return;
    }
    const items = $$('.ch-item', host);
    items.forEach((el) => el.addEventListener('click', () => {
      liveChannelIndex = L.CHANNELS.findIndex((c) => c.id === el.dataset.ch);
      L.renderEPG();
    }));
  };

  /* ---------- Yayın çizimi (canvas) ---------- */
  let rafId = null, rafTs = 0;

  function drawBroadcast(ctx, w, h, ch, ts) {
    const t = ts / 1000;
    ctx.clearRect(0, 0, w, h);
    // arka plan
    const g = ctx.createLinearGradient(0, 0, w, h);
    g.addColorStop(0, 'rgba(9,12,22,1)');
    g.addColorStop(1, 'rgba(4,6,12,1)');
    ctx.fillStyle = g;
    ctx.fillRect(0, 0, w, h);

    // renkli dalga bantları
    ctx.save();
    ctx.globalAlpha = 0.55;
    const bands = 4;
    for (let i = 0; i < bands; i++) {
      const off = ((t * 40 + i * (w / bands)) % (w * 1.7)) - w * 0.35;
      const y = h * (0.28 + 0.16 * Math.sin(t * 0.45 + i * 1.7));
      const grad = ctx.createRadialGradient(off, y, 0, off, y, h * 1.05);
      grad.addColorStop(0, i % 2 ? 'rgba(140,120,255,0.5)' : 'rgba(90,190,255,0.5)');
      grad.addColorStop(0.5, 'rgba(60,120,220,0.16)');
      grad.addColorStop(1, 'rgba(10,14,30,0)');
      ctx.fillStyle = grad;
      ctx.fillRect(0, 0, w, h);
    }
    ctx.restore();

    // üst ışık
    ctx.save();
    ctx.globalAlpha = 0.09;
    const top = ctx.createLinearGradient(0, 0, 0, h * 0.55);
    top.addColorStop(0, 'rgba(255,255,255,0.5)');
    top.addColorStop(1, 'rgba(255,255,255,0)');
    ctx.fillStyle = top;
    ctx.fillRect(0, 0, w, h * 0.55);
    ctx.restore();

    // logo filigranı
    ctx.save();
    ctx.globalAlpha = 0.16;
    ctx.fillStyle = '#fff';
    ctx.font = `700 ${Math.round(h * 0.3)}px Inter, system-ui, sans-serif`;
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillText(ch.logo, w / 2, h / 2);
    ctx.restore();

    // alt vurgu çizgisi
    ctx.save();
    ctx.globalAlpha = 0.85;
    const bar = ctx.createLinearGradient(0, 0, w, 0);
    bar.addColorStop(0, 'rgba(90,200,255,0.9)');
    bar.addColorStop(0.6, 'rgba(140,120,255,0.8)');
    bar.addColorStop(1, 'rgba(255,255,255,0.15)');
    ctx.fillStyle = bar;
    ctx.fillRect(0, h * 0.965, w * 0.42, Math.max(2, h * 0.008));
    ctx.restore();

    // tarama çizgileri
    ctx.save();
    ctx.globalAlpha = 0.055;
    ctx.fillStyle = '#000';
    for (let y = 0; y < h; y += 4) ctx.fillRect(0, y, w, 1);
    ctx.restore();

    // parlaklık çubuğu
    ctx.save();
    ctx.globalAlpha = 0.08;
    ctx.fillStyle = '#fff';
    const sweep = ((t * 120) % (w + 300)) - 150;
    ctx.fillRect(sweep, 0, 150, h);
    ctx.restore();
  }

  L.startBroadcast = function () {
    if (rafId) return;
    const loop = (ts) => {
      rafTs = ts;
      const ch = L.CHANNELS[liveChannelIndex];
      const lc = $('#liveCanvas');
      if (lc && lc.offsetParent !== null) {
        const ctx = lc.getContext('2d');
        drawBroadcast(ctx, lc.width, lc.height, ch, ts);
      }
      const pc = $('#pipCanvas');
      if (pc && $('#pip').classList.contains('open')) {
        const ctx2 = pc.getContext('2d');
        drawBroadcast(ctx2, pc.width, pc.height, ch, ts);
      }
      const liveVisible = lc && lc.offsetParent !== null;
      const pipVisible = pc && $('#pip').classList.contains('open');
      if (!liveVisible && !pipVisible) { rafId = null; return; }
      rafId = requestAnimationFrame(loop);
    };
    rafId = requestAnimationFrame(loop);
  };

  /* ---------- PiP ---------- */

  /* ---------- Uygulama çekmecesi ---------- */
  L.renderApps = function () {
    const grid = $('#appsGrid');
    const q = ($('#drawerSearch').value || '').toLowerCase();
    const list = L.APPS.filter((a) => !q || a.name.toLowerCase().includes(q));
    const nativeApps = L.native.apps || [];
    const nativeHTML = nativeApps.length ? `
      <div style="grid-column:1/-1;font-size:11px;font-weight:700;letter-spacing:.1em;text-transform:uppercase;color:var(--text-3);padding:2px 4px 4px">Cihaz Uygulamaları</div>
      ${nativeApps.map((a) => `
        <button class="card" data-focusable data-type="native-app" data-id="${L.esc(a.package)}"
          style="--tile-bg:${L.tintFor(a.package)}"
          data-title="${L.esc(a.label)}" data-sub="${L.esc(a.package)}">
          <span class="tile" style="font-weight:800;font-size:1rem;color:#08131c">${L.esc(String(a.label || '?').slice(0, 2).toUpperCase())}</span>
          <span class="label">${L.esc(a.label)}</span>
        </button>`).join('')}` : '';

    grid.innerHTML = nativeHTML + list.map((a) => `
      <button class="card" data-focusable data-type="drawer-app" data-id="${a.id}" style="--tile-bg:${a.tint}"
        data-title="${L.esc(a.name)}" data-sub="${L.esc(a.cat)}">
        <span class="tile">${L.icon(a.icon)}</span>
        <span class="label">${L.esc(a.name)}</span>
      </button>`).join('');
    const cnt = $('#appCount');
    if (cnt) cnt.textContent = (nativeApps.length ? nativeApps.length + ' cihaz + ' : '') + list.length + ' uygulama';

    const rail = $('#alphaRail');
    const letters = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('');
    const present = new Set(list.map((a) => a.name[0].toLocaleUpperCase('tr-TR')));
    rail.innerHTML = letters.filter((l) => present.has(l)).map((l) => `<button data-focusable data-letter="${l}">${l}</button>`).join('');

    grid.querySelectorAll('[data-type="drawer-app"]').forEach((el) => {
      el.addEventListener('click', () => {
        const a = L.appById(el.dataset.id);
        if (!a) return;
        if (L.pickMode) { L.addToLayout(a); return; }
        L.Layers.close('appDrawer');
        L.launch(a);
      });
    });
    grid.querySelectorAll('[data-type="native-app"]').forEach((el) => {
      el.addEventListener('click', () => {
        L.Layers.close('appDrawer');
        L.launchNative(el.dataset.id);
      });
    });

    rail.querySelectorAll('button').forEach((b) => {
      b.addEventListener('click', () => {
        const l = b.dataset.letter;
        const target = list.find((a) => a.name[0].toLocaleUpperCase('tr-TR') === l);
        if (target) {
          const el = grid.querySelector(`[data-id="${target.id}"]`);
          if (el) { el.scrollIntoView({ block: 'center', inline: 'center' }); L.Focus.set(el); }
        }
      });
    });
  };

  /* ---------- Arama ---------- */
  function fuzzy(q, text) {
    if (!q) return 0;
    const t = text.toLocaleLowerCase('tr-TR'), s = q.toLocaleLowerCase('tr-TR');
    const idx = t.indexOf(s);
    if (idx === 0) return 100 - t.length * 0.12;
    if (idx > 0) return 76 - idx - t.length * 0.1;
    let ti = 0, pen = 0;
    for (const ch of s) {
      const f = t.indexOf(ch, ti);
      if (f < 0) return -1;
      pen += (f - ti) * 2.2;
      ti = f + 1;
    }
    return 48 - pen - t.length * 0.08;
  }

  function mark(text, q) {
    if (!q) return L.esc(text);
    const t = text.toLocaleLowerCase('tr-TR'), s = q.toLocaleLowerCase('tr-TR');
    const i = t.indexOf(s);
    if (i < 0) return L.esc(text);
    return L.esc(text.slice(0, i)) + '<mark>' + L.esc(text.slice(i, i + s.length)) + '</mark>' + L.esc(text.slice(i + s.length));
  }

  const SETTING_ACTIONS = [
    { label: 'Görüntü ve ses ayarları', sub: 'Ekran modu, parlaklık, HDR', act: 'display', icon: 'monitor' },
    { label: 'Ses ayarları', sub: 'Çıkış, Dolby, ses seviyesi', act: 'sound', icon: 'volume' },
    { label: 'Ağ ve bağlantı', sub: 'Wi-Fi, hotspot, VPN', act: 'network', icon: 'wifi' },
    { label: 'Tema ve duvar kağıdı', sub: 'Vurgu rengi, arka plan', act: 'appearance', icon: 'palette' },
    { label: 'Erişilebilirlik', sub: 'Yazı boyutu, kontrast', act: 'accessibility', icon: 'accessibility' },
    { label: 'Uygulamalar ve izinler', sub: 'Yüklü uygulamalar', act: 'apps', icon: 'grid' },
    { label: 'Kumanda ve tuş eşleme', sub: 'Uzaktan kumanda', act: 'remote', icon: 'remote' },
    { label: 'Güç ve ekran', sub: 'Uyku zamanlayıcı', act: 'system', icon: 'power' }
  ];

  L.renderSearch = function (q) {
    const host = $('#searchResults');
    if (!host) return;
    q = (q || '').trim();
    if (!q) {
      host.innerHTML = `<div style="padding:10px 6px;color:var(--text-3);font-size:12.5px">
        <div style="margin-bottom:10px;font-weight:650;color:var(--text-2)">Hızlı işlemler</div>
        ${SETTING_ACTIONS.slice(0, 5).map((a, i) => `
          <div class="result-item" data-focusable data-search-act="${a.act}" data-title="${L.esc(a.label)}" data-sub="${L.esc(a.sub)}">
            <div class="ic">${L.icon(a.icon)}</div>
            <div style="min-width:0"><b>${L.esc(a.label)}</b><span>${L.esc(a.sub)}</span></div>
          </div>`).join('')}
      </div>`;
      bindSearchActions(host);
      return;
    }

    const apps = L.APPS.map((a) => ({ t: a.name, s: fuzzy(q, a.name), kind: 'app', obj: a, sub: a.cat, icon: a.icon }))
      .filter((x) => x.s > 0).sort((a, b) => b.s - a.s).slice(0, 6);
    const chans = L.CHANNELS.map((c) => ({ t: c.name, s: fuzzy(q, c.name), kind: 'channel', obj: c, sub: 'Kanal ' + c.num, icon: 'tv' }))
      .filter((x) => x.s > 0).sort((a, b) => b.s - a.s).slice(0, 4);
    const sets = SETTING_ACTIONS.map((a) => ({ t: a.label, s: fuzzy(q, a.label), kind: 'setting', obj: a, sub: a.sub, icon: a.icon }))
      .filter((x) => x.s > 0).sort((a, b) => b.s - a.s).slice(0, 4);

    const natives = (L.native.apps || []).map((a) => ({
      t: a.label, s: fuzzy(q, a.label), kind: 'native', obj: a, sub: a.package, icon: 'grid'
    })).filter((x) => x.s > 0).sort((a, b) => b.s - a.s).slice(0, 5);

    const groups = [
      { name: 'Uygulamalar', items: apps },
      { name: 'Cihaz Uygulamaları', items: natives },
      { name: 'Kanallar', items: chans },
      { name: 'Ayarlar', items: sets }
    ].filter((g) => g.items.length);

    if (!groups.length) {
      host.innerHTML = `<div style="padding:26px;text-align:center;color:var(--text-3)">"${L.esc(q)}" için sonuç yok</div>`;
      return;
    }

    host.innerHTML = groups.map((g) => `
      <div style="font-size:11px;font-weight:700;letter-spacing:.1em;text-transform:uppercase;color:var(--text-3);padding:10px 8px 6px">${g.name}</div>
      ${g.items.map((x) => `
        <div class="result-item" data-focusable data-kind="${x.kind}" data-id="${x.kind === 'app' ? x.obj.id : x.kind === 'channel' ? x.obj.id : x.obj.act}"
          data-title="${L.esc(x.t)}" data-sub="${L.esc(x.sub)}">
          <div class="ic">${L.icon(x.icon)}</div>
          <div style="min-width:0"><b>${mark(x.t, q)}</b><span>${L.esc(x.sub)}</span></div>
        </div>`).join('')}`).join('');

    host.querySelectorAll('.result-item').forEach((el) => {
      el.addEventListener('click', () => {
        const kind = el.dataset.kind;
        if (kind === 'app') { const a = L.appById(el.dataset.id); L.Layers.close('searchModal'); L.launch(a); }
        else if (kind === 'native') { L.Layers.close('searchModal'); L.launchNative(el.dataset.id); }
        else if (kind === 'channel') { L.Layers.close('searchModal'); L.openLiveTV(el.dataset.id); }
        else { L.Layers.close('searchModal'); L.openSettings(el.dataset.id); }
      });
    });
  };

  function bindSearchActions(host) {
    host.querySelectorAll('[data-search-act]').forEach((el) => {
      el.addEventListener('click', () => { L.Layers.close('searchModal'); L.openSettings(el.dataset.searchAct); });
    });
  }

  /* ---------- Sesli arama ---------- */
  const VOICE_QUERIES = [
    { q: 'spor haberleri aç', kind: 'channel', id: 'c2', text: 'Nova Spor kanalı bulundu' },
    { q: 'hava durumu', kind: 'app', id: 'hava', text: 'Hava Durumu uygulaması bulundu' },
    { q: 'film aç', kind: 'app', id: 'filmler', text: 'Sinema uygulaması bulundu' },
    { q: 'müzik çal', kind: 'app', id: 'muzik', text: 'Müzik uygulaması bulundu' },
    { q: 'ayarları aç', kind: 'app', id: 'ayarlar', text: 'Ayarlar açılıyor' }
  ];

  L.openVoice = function () {
    L.openModal('voiceModal');
    const txt = $('#voiceText');
    if (!txt) return;
    const sample = VOICE_QUERIES[Math.floor(Math.random() * VOICE_QUERIES.length)];
    txt.textContent = 'Dinliyorum…';
    setTimeout(() => {
      txt.textContent = '';
      let i = 0;
      const t = setInterval(() => {
        txt.textContent = sample.q.slice(0, ++i);
        if (i >= sample.q.length) {
          clearInterval(t);
          txt.textContent = sample.text;
          setTimeout(() => {
            L.Layers.close('voiceModal');
            if (sample.kind === 'channel') L.openLiveTV(sample.id);
            else L.launch(L.appById(sample.id));
          }, 1100);
        }
      }, 60);
    }, 1500);
  };

  /* ---------- Hızlı ayarlar ---------- */
  const QS_TILES = [
    { id: 'wifi', label: 'Wi-Fi', sub: () => L.state.wifi ? 'Bağlı · Nova-5G' : 'Kapalı', icon: 'wifi' },
    { id: 'hotspot', label: 'Hotspot', sub: () => L.state.hotspot ? 'Açık · 4 cihaz' : 'Kapalı', icon: 'cast' },
    { id: 'bt', label: 'Bluetooth', sub: () => L.state.bt ? 'Açık · Kulaklık' : 'Kapalı', icon: 'bluetooth' },
    { id: 'dnd', label: 'Rahatsız Etmeyin', sub: () => L.state.dnd ? 'Açık' : 'Kapalı', icon: 'moon' },
    { id: 'nightLight', label: 'Gece Işığı', sub: () => L.state.nightLight ? 'Açık' : 'Kapalı', icon: 'sunset' },
    { id: 'performance', label: 'Performans', sub: () => L.state.performance ? 'Yüksek' : 'Dengeli', icon: 'cpu' },
    { id: 'cast', label: 'Yayınla', sub: () => L.state.cast ? 'Salon TV' : 'Cihaz seç', icon: 'airplay' },
    { id: 'dataSaver', label: 'Veri Tasarrufu', sub: () => L.state.dataSaver ? 'Açık' : 'Kapalı', icon: 'database' },
    { id: 'audioOnly', label: 'Ses Modu', sub: () => L.state.audioOnly ? 'Açık' : 'Ekranı kapat', icon: 'headphones' },
    { id: 'screensaver', label: 'Ekran Koruyucu', sub: () => 'Saat · Sıcaklık', icon: 'clock' },
    { id: 'edit', label: 'Düzenle', sub: () => 'Satırları düzenle', icon: 'pencil' },
    { id: 'remote', label: 'Kumandayı Bul', sub: () => 'Ses çal', icon: 'remote' },
    { id: 'apk', label: 'APK Kur', sub: () => 'USB / dahili kurulum', icon: 'download' }
  ];

  L.renderQS = function () {
    const host = $('#qsGrid');
    if (!host) return;
    host.innerHTML = QS_TILES.map((t) => {
      const on = t.id === 'wifi' ? L.state.wifi
        : t.id === 'hotspot' ? L.state.hotspot
        : t.id === 'bt' ? L.state.bt
        : t.id === 'dnd' ? L.state.dnd
        : t.id === 'nightLight' ? L.state.nightLight
        : t.id === 'performance' ? L.state.performance
        : t.id === 'cast' ? L.state.cast
        : t.id === 'dataSaver' ? L.state.dataSaver
        : t.id === 'audioOnly' ? L.state.audioOnly : false;
      return `<button class="qs-tile ${on ? 'on' : ''}" data-focusable data-qs="${t.id}" data-title="${L.esc(t.label)}" data-sub="${L.esc(t.sub())}">
        <span class="ic">${L.icon(t.icon)}</span>
        <span class="txt"><b>${L.esc(t.label)}</b><span>${L.esc(t.sub())}</span></span>
      </button>`;
    }).join('');

    host.querySelectorAll('[data-qs]').forEach((el) => {
      el.addEventListener('click', () => L.toggleQS(el.dataset.qs));
    });

    const vol = $('#volSlider'), bri = $('#briSlider');
    if (vol) { vol.value = L.state.volume; $('#volVal').textContent = '%' + L.state.volume; }
    if (bri) { bri.value = L.state.brightness; $('#briVal').textContent = '%' + L.state.brightness; }
  };

  L.toggleQS = function (id) {
    const s = L.state;
    const map = { wifi: 'wifi', hotspot: 'hotspot', bt: 'bt', dnd: 'dnd', nightLight: 'nightLight', performance: 'performance', cast: 'cast', dataSaver: 'dataSaver', audioOnly: 'audioOnly' };
    if (id === 'screensaver') { L.action('screensaver'); return; }
    if (id === 'edit') { L.action('edit-mode'); return; }
    if (id === 'remote') { L.openModal('remoteModal'); return; }
    if (id === 'apk') { L.openModal('installModal'); return; }
    const key = map[id];
    if (!key) return;
    s[key] = !s[key];
    if (id === 'audioOnly') L.setAudioOnly(s.audioOnly);
    if (id === 'nightLight') L.applyTheme();
    L.save();
    L.renderQS();
    const tile = QS_TILES.find((t) => t.id === id);
    L.toast(`${tile.label}: ${s[key] ? 'Açık' : 'Kapalı'}`, tile.icon);
  };

  /* ---------- Ayarlar ---------- */
  const SETTINGS_NAV = [
    { id: 'display', label: 'Görüntü', icon: 'monitor' },
    { id: 'sound', label: 'Ses', icon: 'volume' },
    { id: 'network', label: 'Ağ', icon: 'wifi' },
    { id: 'appearance', label: 'Tema', icon: 'palette' },
    { id: 'accessibility', label: 'Erişilebilirlik', icon: 'accessibility' },
    { id: 'apps', label: 'Uygulamalar', icon: 'grid' },
    { id: 'remote', label: 'Kumanda', icon: 'remote' },
    { id: 'system', label: 'Sistem', icon: 'server' }
  ];

  let settingsSection = 'display';

  L.openSettings = function (section) {
    settingsSection = section || settingsSection;
    L.openModal('settingsPanel');
    L.renderSettings();
  };

  function row(title, desc, control) {
    return `<div class="setting-row" data-focusable data-title="${L.esc(title)}" data-sub="${L.esc(desc || '')}">
      <div class="grow"><div class="t">${L.esc(title)}</div>${desc ? `<div class="d">${L.esc(desc)}</div>` : ''}</div>
      ${control || ''}
    </div>`;
  }
  function sw(id, on) {
    return `<button class="switch ${on ? 'on' : ''}" data-focusable data-switch="${id}" aria-label="aç/kapat"></button>`;
  }
  function seg(name, values, current) {
    return `<div class="seg">${values.map((v) => `<button data-focusable data-seg="${name}" data-val="${L.esc(v)}" class="${v === current ? 'on' : ''}">${L.esc(v)}</button>`).join('')}</div>`;
  }
  function range(name, min, max, val) {
    return `<div style="width:150px"><input class="range" data-focusable data-range="${name}" type="range" min="${min}" max="${max}" value="${val}" /></div>`;
  }

  const PICTURE_MODES = { standart: 'saturate(1)', canlı: 'saturate(1.35) contrast(1.05)', sinema: 'saturate(0.85) contrast(1.12) brightness(0.96)', oyun: 'saturate(1.2) contrast(1.1)' };

  L.renderSettings = function () {
    const nav = $('#settingsNav');
    const content = $('#settingsContent');
    if (!nav || !content) return;
    const s = L.state;
    nav.innerHTML = SETTINGS_NAV.map((n) => `<button class="nav-item ${n.id === settingsSection ? 'on' : ''}" data-focusable data-sec="${n.id}" data-title="${L.esc(n.label)}">${L.icon(n.icon)}<span>${L.esc(n.label)}</span></button>`).join('');
    nav.querySelectorAll('[data-sec]').forEach((el) => el.addEventListener('click', () => {
      settingsSection = el.dataset.sec;
      L.renderSettings();
      const btn = nav.querySelector(`[data-sec="${settingsSection}"]`);
      if (btn) L.Focus.set(btn, { instant: true });
    }));

    const crumb = $('#settingsCrumb');
    const navDef = SETTINGS_NAV.find((n) => n.id === settingsSection);
    if (crumb) crumb.textContent = navDef ? navDef.label : '';

    const bodies = {
      display: () => `
        <h3>Görüntü ve ekran</h3>
        <p class="hint">Ekran modu, parlaklık ve gece kullanımı için ayarlar.</p>
        ${row('Resim modu', 'Renk ve kontrast ön ayarı', seg('pictureMode', ['standart', 'canlı', 'sinema', 'oyun'], s.pictureMode))}
        ${row('Ekran boyutu', 'Arayüz ölçeği', seg('displaySize', ['standart', 'küçük', 'büyük'], s.displaySize))}
        ${row('Parlaklık', 'Ekran parlaklığı', range('brightness', 10, 100, s.brightness))}
        ${row('Gece ışığı', 'Sıcak renk tonu ile mavi ışığı azaltır', sw('nightLight', s.nightLight))}
        ${row('Canlı Altyazı', 'Sesi canlı olarak yazıya dönüştür', sw('captions', s.captions))}
        ${row('Performans modu', 'Yüksek FPS, daha fazla GPU kullanımı', sw('performance', s.performance))}
        <div class="group-title">Enerji</div>
        ${row('Ekran koruyucu', 'Boşta kalınca gösterilecek ekran', seg('screensaver', ['saat', 'kapalı'], s.screensaver || 'saat'))}
        ${row('Uyku zamanlayıcı', 'TV kendini kapatır', seg('sleepTimer', ['15 dk', '30 dk', '60 dk', 'kapalı'], s.sleepTimer || 'kapalı'))}`,
      sound: () => `
        <h3>Ses</h3>
        <p class="hint">Çıkış cihazı ve ses seviyesi ayarları.</p>
        ${row('Ses çıkışı', 'Sesi nereden almak istiyorsunuz?', seg('output', ['TVhoparlör', 'HDMI ARC', 'Bluetooth', 'Optik'], s.output))}
        ${row('Ses seviyesi', 'Ana ses düzeyi', range('volume', 0, 100, s.volume))}
        ${row('Sessiz', 'Tüm sesleri kapat', sw('muted', s.muted))}
        ${row('Dolby Atmos', 'Sinematik ses deneyimi', sw('dolby', !!s.dolby))}
        ${row('Konuşma netleştirme', 'Diyalogları öne çıkarır', sw('dialogue', !!s.dialogue))}`,
      network: () => `
        <h3>Ağ ve bağlantı</h3>
        <p class="hint">Wi-Fi, hotspot ve cihaz bağlantıları.</p>
        ${row('Wi-Fi', s.wifi ? 'Bağlı · Nova-5G' : 'Kapalı', sw('wifi', s.wifi))}
        ${row('Hotspot', 'TV kablosuz ağ yayar', sw('hotspot', s.hotspot))}
        ${row('Bluetooth', 'Nova Kulaklık bağlı', sw('bt', s.bt))}
        ${row('Yayınla', 'Ekranı kablosuz yansıt', sw('cast', s.cast))}
        ${row('Veri tasarrufu', 'Veri kullanımını sınırlar', sw('dataSaver', s.dataSaver))}
        ${row('VPN', 'Nova Güvenli Tünel · bağlı', sw('vpn', !!s.vpn))}
        ${row('Hız testi', 'Bağlantı hızını ölç', `<button class="btn" data-act="speedtest">Başlat</button>`)}
        <div class="group-title">Ağ adresleri</div>
        ${row('IP adresi', '192.168.1.42', `<span class="val">Yerel</span>`)}
        ${row('MAC adresi', 'A4:2B:8C:10:DF:22', `<span class="val">Kopyala</span>`)}`,
      appearance: () => `
        <h3>Tema ve duvar kağıdı</h3>
        <p class="hint">Vurgu rengini ve arka planı değiştirin; tüm arayüz uyarlanır.</p>
        ${row('Koyu / açık tema', 'Sistem geneli görünüm', seg('theme', ['dark', 'light'], s.theme))}
        <div class="group-title">Vurgu rengi</div>
        <div class="accent-row" style="padding:4px 4px 14px">
          ${L.WALLPAPERS.map((w) => `<button class="accent-dot ${s.accent === w.h ? 'on' : ''}" data-focusable data-accent="${w.h}"
            style="background:linear-gradient(145deg,hsl(${w.h} ${w.s}% 62%),hsl(${w.h + 40} ${w.s}% 46%))" aria-label="${w.name}"></button>`).join('')}
        </div>
        <div class="group-title">Duvar kağıdı</div>
        <div class="wall-grid">
          ${L.WALLPAPERS.map((w) => `<button class="wall-item ${s.wallpaper === w.id ? 'on' : ''}" data-focusable data-wall="${w.id}"
            style="background:radial-gradient(120% 90% at 15% 10%,hsl(${w.h} ${w.s}% 40%),transparent 60%),radial-gradient(90% 80% at 85% 20%,hsl(${w.h + 50} ${w.s}% 36%),transparent 60%),linear-gradient(160deg,#0a0e18,#05070d)">
            <span>${w.name}</span></button>`).join('')}
        </div>
        <div class="group-title">Ana ekran düzeni</div>
        ${row('Satırları düzenle', 'Uygulama ekle, taşı veya kaldır', `<button class="btn" data-act="edit-mode">Düzenle</button>`)}`,
      accessibility: () => `
        <h3>Erişilebilirlik</h3>
        <p class="hint">Görünürlük, hareket ve okunabilirlik seçenekleri.</p>
        ${row('Yazı boyutu', 'Arayüz metin ölçeği', seg('textSize', ['normal', 'large', 'xlarge'], s.textSize))}
        ${row('Yüksek kontrast', 'Daha güçlü kenarlık ve metin', sw('contrast', s.contrast === 'high'))}
        ${row('Azaltılmış hareket', 'Animasyonları en aza indirir', sw('motionReduced', s.motion === 'reduced'))}
        ${row('Sesli betimleme', 'Görüntüyü sesle anlatır', sw('audioDesc', !!s.audioDesc))}
        ${row('Altyazı boyutu', 'Altyazı metni ölçeği', seg('captionSize', ['küçük', 'orta', 'büyük'], s.captionSize || 'orta'))}`,
      apps: () => `
        <h3>Uygulamalar</h3>
        <p class="hint">Yüklü uygulamalar, izinler ve varsayılanlar.</p>
        ${row('Yüklü uygulamalar', L.APPS.length + ' uygulama', `<button class="btn" data-act="open-apps">Listele</button>`)}
        ${row('İzinler', 'Konum, mikrofon, bildirim', `<span class="val">3 yeni</span>`)}
        ${row('Varsayılan uygulama', 'Video ve tarayıcı', `<span class="val">Nova TV</span>`)}
        ${row('Otomatik güncelleme', 'Uygulamaları arka planda güncelle', sw('autoUpdate', s.autoUpdate !== false))}
        ${row('QR Drop', "Telefondan TV'ye dosya gönder", `<button class="btn" data-act="qr">Aç</button>`)}`,
      remote: () => `
        <h3>Kumanda</h3>
        <p class="hint">Uzaktan kumanda pil durumu ve tuş eşleme.</p>
        ${row('Kumandayı bul', 'TV kumandası çalar', `<button class="btn" data-act="open-remote">Aç</button>`)}
        ${row('Pil seviyesi', 'Yüzde 78', `<span class="val">78%</span>`)}
        ${row('Tus eşleme', 'Menü tuşunu değiştir', `<button class="btn" data-act="open-remote">Düzenle</button>`)}
        ${row('Sesli geri bildirim', 'Uzaktan kumanda sesi', sw('remoteSound', !!s.remoteSound))}`,
      system: () => `
        <h3>Sistem</h3>
        <p class="hint">Cihaz bilgileri, geliştirici seçenekleri ve sıfırlama.</p>
        ${row('Cihaz adı', 'Salon TV', `<span class="val">Nova One</span>`)}
        ${row('Yazılım sürümü', 'Android TV 14 · Nova UI 3.2', `<span class="val">Güncel</span>`)}
        ${row('Depolama', '38 GB / 128 GB kullanılıyor', `<button class="btn" data-act="storage">Yönet</button>`)}
        ${row('Hızlı ayarları düzenle', 'Düzenlenebilir kutucuklar', `<button class="btn" data-act="open-qs">Aç</button>`)}
        ${row('Fabrika ayarları', 'Tüm verileri siler ve sıfırlar', `<button class="btn danger" data-act="factory-reset">Sıfırla</button>`)}`
    };

    content.innerHTML = (bodies[settingsSection] || bodies.display)();

    // olaylar
    content.querySelectorAll('[data-switch]').forEach((b) => b.addEventListener('click', () => {
      const key = b.dataset.switch;
      if (key === 'motionReduced') { L.state.motion = L.state.motion === 'reduced' ? 'full' : 'reduced'; }
      else if (key === 'contrast') { L.state.contrast = L.state.contrast === 'high' ? 'normal' : 'high'; }
      else { L.state[key] = !L.state[key]; }
      L.applyTheme();
      L.save();
      L.renderSettings();
    }));
    content.querySelectorAll('[data-seg]').forEach((b) => b.addEventListener('click', () => {
      const name = b.dataset.seg;
      let val = b.dataset.val;
      if (name === 'theme') val = val === 'dark' ? 'dark' : 'light';
      L.state[name] = val;
      if (name === 'pictureMode') document.getElementById('wallpaper').style.filter = PICTURE_MODES[val] || '';
      if (name === 'displaySize') {
        const scale = val === 'küçük' ? 0.92 : val === 'büyük' ? 1.1 : 1;
        document.getElementById('stage').style.zoom = scale;
      }
      if (name === 'output') L.toast('Ses çıkışı: ' + val, 'volume');
      L.applyTheme();
      L.save();
      L.renderSettings();
    }));
    content.querySelectorAll('[data-range]').forEach((r) => r.addEventListener('input', (e) => {
      const name = r.dataset.range;
      L.state[name] = +e.target.value;
      if (name === 'volume') { $('#volVal').textContent = '%' + L.state.volume; }
      if (name === 'brightness') { $('#briVal').textContent = '%' + L.state.brightness; }
      L.applyTheme();
      L.save();
    }));
    content.querySelectorAll('[data-accent]').forEach((b) => b.addEventListener('click', () => {
      L.state.accent = +b.dataset.accent;
      L.state.accentSat = 92; L.state.accentLight = 62;
      L.applyTheme(); L.save(); L.renderSettings();
    }));
    content.querySelectorAll('[data-wall]').forEach((b) => b.addEventListener('click', () => {
      const w = L.WALLPAPERS.find((x) => x.id === b.dataset.wall);
      L.state.wallpaper = w.id;
      L.state.accent = w.h; L.state.accentSat = w.s; L.state.accentLight = w.l;
      L.applyTheme(); L.save(); L.renderSettings();
    }));
    content.querySelectorAll('[data-act]').forEach((b) => b.addEventListener('click', () => {
      const a = b.dataset.act;
      if (a === 'edit-mode') { L.Layers.close('settingsPanel'); L.action('edit-mode'); }
      if (a === 'open-apps') { L.Layers.close('settingsPanel'); L.openModal('appDrawer'); }
      if (a === 'qr') { L.Layers.close('settingsPanel'); L.openModal('qrModal'); }
      if (a === 'open-remote') { L.Layers.close('settingsPanel'); L.openModal('remoteModal'); }
      if (a === 'open-qs') { L.Layers.close('settingsPanel'); L.openModal('quickSettings'); }
      if (a === 'speedtest') L.runSpeedTest(b);
      if (a === 'storage') L.toast('Depolama yöneticisi açıldı', 'database');
      if (a === 'factory-reset') {
        L.toast('Fabrika ayarları sıfırlandı', 'refresh');
        L.resetState();
        L.applyTheme(); L.renderRows();
      }
    }));
  };

  L.runSpeedTest = function (btn) {
    if (!btn) return;
    const old = btn.textContent;
    btn.textContent = 'Ölçülüyor…';
    btn.disabled = true;
    let p = 0;
    const t = setInterval(() => {
      p += 12 + Math.random() * 18;
      if (p >= 100) {
        clearInterval(t);
        btn.textContent = old;
        btn.disabled = false;
        L.toast('Bağlantı hızı: 248 Mbps', 'wifi');
        L.notif({ title: 'Ağ hız testi', body: 'İndirme 248 Mbps · Yükleme 42 Mbps · Gecikme 11 ms', icon: 'wifi' });
      }
    }, 220);
  };

  /* ---------- Güç menüsü ---------- */
  L.renderPowerMenu = function () {
    const host = $('#powerList');
    if (!host) return;
    const items = [
      { label: 'Uyku zamanlayıcısı', sub: '30 dakika sonra kapat', icon: 'timer', act: 'sleep' },
      { label: 'Ekranı kapat (ses açık)', sub: 'Güç tüketimini düşürür', icon: 'monitor', act: 'audio-only' },
      { label: 'Ekran koruyucu', sub: 'Saat ve sıcaklık gösterimi', icon: 'clock', act: 'screensaver' },
      { label: 'Yeniden başlat', sub: 'Uygulamalar yeniden açılır', icon: 'refresh', act: 'restart' },
      { label: 'Kapat', sub: 'TV tamamen kapanır', icon: 'power', act: 'poweroff' }
    ];
    host.innerHTML = items.map((i) => `<button class="list-item" data-focusable data-power="${i.act}" data-title="${L.esc(i.label)}" data-sub="${L.esc(i.sub)}">
      ${L.icon(i.icon)}<span style="flex:1"><b style="font-weight:650">${L.esc(i.label)}</b><br/><span style="font-size:11.5px;color:var(--text-3)">${L.esc(i.sub)}</span></span></button>`).join('');
    host.querySelectorAll('[data-power]').forEach((b) => b.addEventListener('click', () => {
      const a = b.dataset.power;
      if (a === 'sleep') { L.state.sleepTimer = '30 dk'; L.save(); L.toast('Uyku zamanlayıcı: 30 dakika', 'timer'); }
      else if (a === 'audio-only') { L.setAudioOnly(true); L.state.audioOnly = true; L.save(); }
      else if (a === 'screensaver') { L.action('screensaver'); }
      else if (a === 'restart') { L.toast('Yeniden başlatılıyor…', 'refresh'); setTimeout(() => L.toast('Sistem yeniden başlatıldı', 'check'), 1600); }
      else if (a === 'poweroff') { L.toast('Kapatılıyor… güneş görüntüsü', 'power'); }
      L.Layers.close('powerModal');
    }));
  };

  /* ---------- Profiller ---------- */
  L.renderProfiles = function () {
    const host = $('#profileList');
    if (!host) return;
    host.innerHTML = L.PROFILES.map((p) => {
      const active = p.id === L.state.profile;
      return `<button class="profile-card" data-focusable data-profile="${p.id}" style="${active ? 'border-color:var(--accent);background:var(--accent-soft)' : ''}">
        <span class="avatar" style="background:${p.color}">${p.initials}</span>
        <span style="flex:1;text-align:left"><b style="font-size:13.5px">${L.esc(p.name)}</b>
          <br/><span style="font-size:11.5px;color:var(--text-3)">${active ? 'Etkin profil' : 'Profili değiştir'}</span></span>
        ${active ? L.icon('check') : ''}
      </button>`;
    }).join('');
    host.querySelectorAll('[data-profile]').forEach((b) => b.addEventListener('click', () => {
      L.state.profile = b.dataset.profile;
      const p = L.PROFILES.find((x) => x.id === L.state.profile);
      if (p) { L.state.accent = p.accent; }
      L.applyTheme(); L.save();
      L.Layers.close('profileModal');
      L.toast('Profil değiştirildi: ' + p.name, 'user');
    }));
  };

  /* ---------- APK yükleyici ---------- */
  L.renderApkInstaller = function () {
    const body = $('#installBody');
    const sub = $('#installSub');
    if (!body) return;
    if (sub) sub.textContent = 'Dahili depolama · USB';
    const files = [
      { name: 'Nova Player 4.2.apk', size: '38,4 MB', tag: 'İmzalı' },
      { name: 'Hava Widget.apk', size: '6,1 MB', tag: 'İmzalı' },
      { name: 'Oyun Paketi 12.apk', size: '512 MB', tag: 'İmzalı' }
    ];
    body.innerHTML = `
      <div style="display:flex;flex-direction:column;gap:8px">
        ${files.map((f, i) => `<div class="list-item" data-focusable data-apk="${i}" data-title="${L.esc(f.name)}" data-sub="${f.size} · ${f.tag}">
          ${L.icon('package')}<span style="flex:1"><b style="font-weight:650">${L.esc(f.name)}</b><br/><span style="font-size:11.5px;color:var(--text-3)">${f.size} · ${f.tag}</span></span>
          <span class="chip">Kur</span></div>`).join('')}
      </div>
      <div class="qr-box" style="padding:18px 0 6px"><button class="btn" data-focusable data-apk-scan>USB / ağdan dosya seç</button></div>`;
    body.querySelectorAll('[data-apk]').forEach((el) => el.addEventListener('click', () => L.installApk(files[+el.dataset.apk])));
    const scan = body.querySelector('[data-apk-scan]');
    if (scan) scan.addEventListener('click', () => L.installApk({ name: 'nasmedya.apk', size: '12,8 MB' }));
  };

  L.installApk = function (file) {
    const body = $('#installBody');
    if (!body) return;
    body.innerHTML = `<div style="text-align:center;padding:18px 0">
      <div style="width:64px;height:64px;border-radius:18px;background:var(--accent-soft);display:grid;place-items:center;margin:0 auto 14px">${L.icon('package')}</div>
      <div style="font-size:13.5px;font-weight:650">${L.esc(file.name)}</div>
      <div style="font-size:11.5px;color:var(--text-3);margin-top:4px">${file.size} · kuruluyor</div>
      <div style="height:6px;border-radius:999px;background:rgba(255,255,255,.12);margin:16px 0 8px;overflow:hidden"><i id="apkBar" style="display:block;height:100%;width:4%;background:var(--accent);border-radius:999px;transition:width .25s linear"></i></div>
      <div id="apkPct" style="font-size:11px;color:var(--text-3)">%4</div>
    </div>`;
    let p = 4;
    const t = setInterval(() => {
      p += 9 + Math.random() * 14;
      const bar = $('#apkBar'), pct = $('#apkPct');
      if (bar) bar.style.width = Math.min(100, p) + '%';
      if (pct) pct.textContent = '%' + Math.min(100, Math.round(p));
      if (p >= 100) {
        clearInterval(t);
        L.toast(file.name + ' kuruldu', 'check');
        L.notif({ title: 'Uygulama kuruldu', body: file.name + ' cihazda hazır.', icon: 'package' });
        setTimeout(() => L.Layers.close('installModal'), 900);
      }
    }, 260);
  };

  /* ---------- Kumanda ---------- */
  L.renderRemote = function () {
    const b = $('#remoteBatt');
    if (b) {
      const lvl = L.state.remoteBattery || 78;
      b.className = 'batt' + (lvl < 20 ? ' crit' : lvl < 40 ? ' low' : '');
      b.innerHTML = `<i style="width:${lvl}%"></i>`;
      const lab = $('#remoteBattLabel');
      if (lab) lab.textContent = `Pil %${lvl} · Şarj: ${L.state.remoteCharging ? 'Şarj oluyor' : 'Beklemede'}`;
    }
  };

  /* ---------- QR ---------- */
  function drawQR(canvas, seed) {
    const ctx = canvas.getContext('2d');
    const size = canvas.width;
    const n = 21, cell = size / n;
    ctx.fillStyle = '#fff';
    ctx.fillRect(0, 0, size, size);
    ctx.fillStyle = '#04121a';
    let h = 0;
    for (let i = 0; i < seed.length; i++) h = (h * 31 + seed.charCodeAt(i)) >>> 0;
    const rnd = () => { h = (h * 1664525 + 1013904223) >>> 0; return h / 4294967296; };
    const finder = (x, y) => {
      ctx.fillRect(x * cell, y * cell, 7 * cell, 7 * cell);
      ctx.fillStyle = '#fff';
      ctx.fillRect((x + 1) * cell, (y + 1) * cell, 5 * cell, 5 * cell);
      ctx.fillStyle = '#04121a';
      ctx.fillRect((x + 2) * cell, (y + 2) * cell, 3 * cell, 3 * cell);
    };
    for (let y = 0; y < n; y++) for (let x = 0; x < n; x++) {
      const inFinder = (x < 7 && y < 7) || (x > 13 && y < 7) || (x < 7 && y > 13);
      if (inFinder) continue;
      if (rnd() > 0.53) ctx.fillRect(x * cell, y * cell, cell, cell);
    }
    finder(0, 0); finder(14, 0); finder(0, 14);
  }

  L.renderQR = function () {
    const code = 'NOVA-' + Math.random().toString(36).slice(2, 7).toUpperCase();
    L.qrCode = code;
    const c = $('#qrCanvas');
    if (c) drawQR(c, code);
    const el = $('#qrCode');
    if (el) el.textContent = code;
  };

  /* ---------- Düzenleme modu ---------- */
  L.pickMode = false;

  /* ---------- Genel eylem yöneticisi ---------- */
  L.action = function (name, el) {
    const s = L.state;
    switch (name) {
      case 'live-tv': L.openModal('liveTv'); break;
      case 'hdmi': {
        const list = ['HDMI 1', 'HDMI 2', 'HDMI 3'];
        s.hdmi = list[(list.indexOf(s.hdmi) + 1) % list.length];
        $('#btnHdmi').querySelector('.hdmi-name').textContent = s.hdmi;
        L.save();
        L.toast('Kaynak: ' + s.hdmi, 'hdmi');
        break;
      }
      case 'voice': L.openVoice(); break;
      case 'weather': L.launch(L.appById('hava')); break;
      case 'network': L.openModal('quickSettings'); break;
      case 'notifications': L.openModal('notifDrawer'); break;
      case 'profiles': L.openModal('profileModal'); break;
      case 'settings': L.openSettings('display'); break;
      case 'power': L.openModal('powerModal'); break;
      case 'mute': s.muted = !s.muted; L.save(); L.updateVolumeUI(); L.toast(s.muted ? 'Ses kapatıldı' : 'Ses açıldı', 'volume'); break;
      case 'night-light': s.nightLight = !s.nightLight; L.applyTheme(); L.save(); L.toast('Gece ışığı: ' + (s.nightLight ? 'Açık' : 'Kapalı'), 'sunset'); break;
      case 'clear-notif': s.notifications = []; L.renderNotifs(); L.updateNotifBadge(); L.toast('Bildirimler temizlendi', 'trash'); break;
      case 'ring-remote': L.ringRemote(); break;
      case 'test-low-batt': s.remoteBattery = 12; s.remoteCharging = true; L.renderRemote(); L.toast('Pil düşük uyarısı test edildi', 'battery'); break;
      case 'simulate-qr': {
        const app = { id: 'qr-file', name: 'Gönderilen video.mp4', icon: 'video', tint: L.tints.blue, cat: 'Medya' };
        L.state.installed.push(app);
        L.toast("Dosya TV'ye aktarıldı: video.mp4", 'download');
        L.notif({ title: 'QR Drop', body: 'video.mp4 cihazınıza aktarıldı.', icon: 'download' });
        break;
      }
      case 'refresh-qr': L.renderQR(); break;
      case 'pip-toggle': L.togglePipPlay(); break;
      case 'pip-close': $('#pip').classList.remove('open'); break;
      case 'channel-next': case 'channel-prev': {
        const d = name === 'channel-next' ? 1 : -1;
        liveChannelIndex = (liveChannelIndex + d + L.CHANNELS.length) % L.CHANNELS.length;
        L.renderEPG();
        L.toast(L.CHANNELS[liveChannelIndex].name, 'tv');
        break;
      }
      case 'toggle-hud': $('#hud').classList.toggle('open'); L.startHud(); break;
      case 'screensaver': $('#screensaver').classList.add('open'); L.updateClock(); break;
      case 'edit-mode': L.toggleEditMode(); break;
      case 'edit-done': L.toggleEditMode(false); break;
      case 'edit-add-row': L.addRow(); break;
      case 'edit-add-app': L.pickMode = true; L.toast('Uygulama listesinden seçin', 'plus'); L.openModal('appDrawer'); break;
      case 'open-settings': L.openSettings('display'); break;
      case 'open-apps': L.openModal('appDrawer'); break;
      case 'install-apk': L.openModal('installModal'); break;
      case 'volume-up': L.setVolume(s.volume + 5); break;
      case 'volume-down': L.setVolume(s.volume - 5); break;
    }
  };

  L.widgetAction = function (kind) {
    const map = { clock: 'saat', weather: 'hava', nowplaying: null, photos: 'foto', calendar: 'takvim' };
    if (kind === 'nowplaying') { L.openModal('liveTv'); return; }
    const app = L.appById(map[kind]);
    if (app) L.launch(app);
  };

  L.toggleFav = function (id) {
    const s = L.state;
    const i = s.favorites.indexOf(id);
    if (i > -1) s.favorites.splice(i, 1); else s.favorites.push(id);
    L.save();
    L.toast(i > -1 ? 'Favorilerden çıkarıldı' : 'Favorilere eklendi', 'star');
  };

  L.setVolume = function (v) {
    const s = L.state;
    s.volume = L.clamp(v, 0, 100);
    if (s.volume > 0) s.muted = false;
    L.updateVolumeUI();
    L.save();
  };
  L.updateVolumeUI = function () {
    const s = L.state;
    const v = $('#volSlider'); if (v) v.value = s.volume;
    const l = $('#volVal'); if (l) l.textContent = s.muted ? 'Kapalı' : '%' + s.volume;
    const btn = $('#btnLiveTv'); // ses durumu göstergesi olarak hızlı ayar
  };

  L.setAudioOnly = function (on) {
    L.state.audioOnly = on;
    $('#audioOnly').classList.toggle('open', on);
  };

  /* ---------- Uzun bas → radyal menü ---------- */
  let pressTimer = null, pressTarget = null;

  function bindLongPress() {
    document.addEventListener('pointerdown', (e) => {
      const card = e.target.closest('.card');
      if (!card) return;
      pressTarget = card;
      clearTimeout(pressTimer);
      pressTimer = setTimeout(() => { L.openRadial(card); }, 650);
    });
    const cancel = () => { clearTimeout(pressTimer); pressTarget = null; };
    document.addEventListener('pointerup', cancel);
    document.addEventListener('pointermove', cancel);
    document.addEventListener('pointercancel', cancel);
    document.addEventListener('contextmenu', (e) => {
      const card = e.target.closest('.card');
      if (card) { e.preventDefault(); L.openRadial(card); }
    });
  }

  L.openRadial = function (card) {
    const type = card.dataset.type, id = card.dataset.id;
    const host = $('#radial');
    if (!host) return;
    const app = type === 'app' ? L.appById(id) : null;
    const ch = type === 'channel' ? L.channelById(id) : null;
    const title = app ? app.name : ch ? ch.name : 'Öğe';
    const sub = app ? app.cat : ch ? 'Kanal ' + ch.num : '';

    const acts = [
      { id: 'open', label: 'Aç', icon: 'play', dir: 0 },
      { id: 'fav', label: 'Favori', icon: 'star', dir: 51 },
      { id: 'pin', label: 'Sabitle', icon: 'pin', dir: 103 },
      { id: 'info', label: 'Bilgi', icon: 'info', dir: 154 },
      { id: 'shortcut', label: 'Kısayol', icon: 'zap', dir: 206 },
      { id: 'rename', label: 'Adlandır', icon: 'pencil', dir: 257 },
      { id: 'remove', label: 'Kaldır', icon: 'trash', dir: 309, danger: true }
    ];
    const R = 152, C = 210;
    // radyal menüyü odaklanan kartın üstünde ortala
    const cr = card.getBoundingClientRect();
    const cx = cr.left + cr.width / 2, cy = cr.top + cr.height / 2;
    const half = 230;
    host.style.left = L.clamp(cx, half, window.innerWidth - half) + 'px';
    host.style.top = L.clamp(cy, half, window.innerHeight - half) + 'px';
    host.innerHTML = `<div class="radial-center">${L.esc(title)}<small>${L.esc(sub)}</small></div>` +
      acts.map((a) => {
        const rad = (a.dir - 90) * Math.PI / 180;
        const x = C + Math.cos(rad) * R, y = C + Math.sin(rad) * R;
        return `<button class="radial-btn ${a.danger ? 'danger' : ''}" data-focusable data-rad="${a.id}" data-title="${L.esc(a.label)}"
          style="left:${x - 46}px;top:${y - 46}px">${L.icon(a.icon)}<span>${L.esc(a.label)}</span></button>`;
      }).join('');

    host.querySelectorAll('[data-rad]').forEach((b) => b.addEventListener('click', () => {
      const a = b.dataset.rad;
      L.Layers.close('radialModal');
      if (a === 'open') { card.click(); return; }
      if (a === 'fav' && app) { L.toggleFav(app.id); return; }
      if (a === 'pin') { L.pinItem(type, id, title); return; }
      if (a === 'info') { L.showInfo(type, id, title, sub); return; }
      if (a === 'shortcut') { L.toast(title + ' için kısayol oluşturuldu', 'zap'); return; }
      if (a === 'rename') { L.toast('Yeni ad: ' + title + ' 2', 'pencil'); return; }
      if (a === 'remove') { L.removeItem(type, id); return; }
    }));

    L.restoreFocus = card;
    L.Layers.open('radialModal');
  };

  L.pinItem = function (type, id, title) {
    const row = L.state.rows.find((r) => r.id === 'r-apps') || L.state.rows[0];
    row.items.unshift({ type, id });
    L.save(); L.renderRows();
    L.toast(title + ' öne çıkanlara sabitlendi', 'pin');
  };

  L.removeItem = function (type, id) {
    L.state.rows.forEach((r) => {
      r.items = r.items.filter((it) => !(it.type === type && it.id === id));
    });
    L.save(); L.renderRows();
    L.toast('Kaldırıldı', 'trash');
  };

  L.showInfo = function (type, id, title, sub) {
    const app = type === 'app' ? L.appById(id) : null;
    L.notif({
      title,
      body: app ? `${app.cat} · Boyut 48 MB · Sürüm 3.2.1 · Son güncelleme bugün` : `${sub} · Sinyal %92 · 1080p`,
      icon: app ? app.icon : 'tv'
    });
  };

  L.addRow = function () {
    L.state.rows.push({ id: 'r-' + Date.now(), title: 'Yeni satır', items: [{ type: 'app', id: 'magaza' }] });
    L.save(); L.renderRows();
    L.toast('Satır eklendi', 'plus');
  };

  L.addToLayout = function (app) {
    const row = L.state.rows.find((r) => r.id === 'r-apps') || L.state.rows[0];
    row.items.push({ type: 'app', id: app.id });
    L.save(); L.renderRows();
    L.pickMode = false;
    L.Layers.close('appDrawer');
    L.toast(app.name + ' ana ekrana eklendi', 'check');
  };

  L.toggleEditMode = function (force) {
    const on = force !== undefined ? force : !document.body.classList.contains('edit-mode');
    document.body.classList.toggle('edit-mode', on);
    L.toast(on ? 'Düzenleme modu açık' : 'Düzenleme modu kapalı', on ? 'pencil' : 'check');
  };

  /* ---------- Performans HUD ---------- */
  let hudTimer = null, frames = 0, lastFps = 0, fpsTime = 0;

  L.startHud = function () {
    if (hudTimer) return;
    frames = 0; fpsTime = performance.now();
    hudTimer = setInterval(() => {
      if (!$('#hud').classList.contains('open')) { clearInterval(hudTimer); hudTimer = null; return; }
      const now = performance.now();
      const fps = Math.round((frames * 1000) / (now - fpsTime));
      frames = 0; fpsTime = now;
      const mem = performance.memory ? Math.round(performance.memory.usedJSHeapSize / 1048576) : null;
      $('#hud').innerHTML = `FPS  ${fps}<br>RAM  ${mem !== null ? mem + ' MB' : '—'}<br>DOM  ${document.getElementsByTagName('*').length}<br>Çöz  ${window.innerWidth}×${window.innerHeight}`;
    }, 600);
    const tick = () => { frames++; requestAnimationFrame(tick); };
    requestAnimationFrame(tick);
  };

  /* ---------- Kumanda sesi (WebAudio) ---------- */
  let audioCtx = null;
  function beep(freqs, dur) {
    try {
      audioCtx = audioCtx || new (window.AudioContext || window.webkitAudioContext)();
      freqs.forEach((f, i) => {
        const o = audioCtx.createOscillator();
        const g = audioCtx.createGain();
        o.type = 'sine';
        o.frequency.value = f;
        g.gain.setValueAtTime(0.0001, audioCtx.currentTime + i * 0.14);
        g.gain.exponentialRampToValueAtTime(0.22, audioCtx.currentTime + i * 0.14 + 0.03);
        g.gain.exponentialRampToValueAtTime(0.0001, audioCtx.currentTime + i * 0.14 + 0.28);
        o.connect(g); g.connect(audioCtx.destination);
        o.start(audioCtx.currentTime + i * 0.14);
        o.stop(audioCtx.currentTime + i * 0.14 + 0.3);
      });
    } catch (e) { /* ses yok */ }
  }
  L.ringRemote = function () {
    beep([880, 1175, 1568], 1);
    L.toast('Kumanda sinyali gönderiliyor…', 'remote');
  };

  /* ---------- Klavye ekleri (ses, hızlı tuşlar) ---------- */
  function bindExtras() {
    document.addEventListener('keydown', (e) => {
      if (/^(INPUT|TEXTAREA)$/.test(document.activeElement?.tagName || '')) return;
      if (e.key === 'VolumeUp') { L.setVolume(L.state.volume + 5); L.toast('Ses %' + L.state.volume, 'volume'); e.preventDefault(); }
      if (e.key === 'VolumeDown') { L.setVolume(L.state.volume - 5); L.toast('Ses %' + L.state.volume, 'volume'); e.preventDefault(); }
      if (e.key === 'f') { L.Focus.current && L.showInfo('app', L.Focus.current.dataset.id, L.Focus.current.dataset.title, L.Focus.current.dataset.sub); }
    });

    // arama alanları
    const gsi = $('#globalSearchInput');
    if (gsi) gsi.addEventListener('input', (e) => L.renderSearch(e.target.value));
    const ds = $('#drawerSearch');
    if (ds) ds.addEventListener('input', () => L.renderApps());

    // hızlı ayar kaydırıcıları
    const vol = $('#volSlider');
    if (vol) vol.addEventListener('input', (e) => { L.setVolume(+e.target.value); });
    const bri = $('#briSlider');
    if (bri) bri.addEventListener('input', (e) => {
      L.state.brightness = +e.target.value;
      $('#briVal').textContent = '%' + L.state.brightness;
      L.applyTheme(); L.save();
    });

    // bildirim aksiyonları
    document.addEventListener('click', (e) => {
      const act = e.target.closest('[data-notif-act]');
      if (!act) return;
      const box = act.closest('[data-notif]');
      const id = box.dataset.notif;
      const a = act.dataset.notifAct;
      if (a === 'dismiss') {
        L.state.notifications = L.state.notifications.filter((n) => n.id !== id);
        L.save(); L.renderNotifs(); L.updateNotifBadge();
      } else if (a === 'snooze') {
        const n = L.state.notifications.find((x) => x.id === id);
        if (n) n.body = 'Ertelendi · 15 dakika sonra hatırlatılacak';
        L.save(); L.renderNotifs();
        L.toast('Bildirim ertelendi', 'timer');
      } else {
        L.toast('Bildirim açıldı', 'arrowRight');
      }
    });

    // kanal listesi geçişi
    const tog = $('#liveEpgToggle');
    if (tog) tog.addEventListener('click', () => {
      tog.dataset.mode = tog.dataset.mode === 'channels' ? 'epg' : 'channels';
      tog.textContent = tog.dataset.mode === 'channels' ? 'EPG' : 'Kanallar';
      L.renderEPG();
    });
  }

  /* ---------- Boşta ekran koruyucu ---------- */
  let idleTimer = null;
  function resetIdle() {
    clearTimeout(idleTimer);
    idleTimer = setTimeout(() => {
      if (L.Layers.stack.length === 0 && !L.state.audioOnly && (L.state.screensaver || 'saat') === 'saat') {
        $('#screensaver').classList.add('open');
      }
    }, 180000);
  }

  /* ---------- Başlat ---------- */
  window.addEventListener('DOMContentLoaded', () => {
    L.paintStaticIcons();
    bindLongPress();
    bindExtras();
    resetIdle();
    ['pointerdown', 'keydown', 'wheel'].forEach((ev) => document.addEventListener(ev, resetIdle, { passive: true }));
    $('#screensaver').addEventListener('click', () => $('#screensaver').classList.remove('open'));
    $('#btnLiveTv').dataset.action = 'live-tv';
    L.updateVolumeUI();
    // bildirim örneği
    setTimeout(() => {
      L.notif({ title: 'Yeni güncelleme', body: 'Nova UI 3.2.1 yüklendi · 14 düzeltme', icon: 'sparkles' });
    }, 1400);
    setTimeout(() => {
      L.notif({ title: 'Nova Spor', body: 'Maç önü yayını 20 dakika sonra başlıyor', icon: 'activity' });
    }, 5200);
  });
})();