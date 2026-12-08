#!/usr/bin/env python3
"""Web arayuzunu app/src/main/assets/index.html olarak derler (tek dosya)."""
import pathlib, re, sys

ROOT = pathlib.Path(__file__).resolve().parent
WEB = ROOT / "web"
OUT = ROOT / "app" / "src" / "main" / "assets" / "index.html"

html = (WEB / "index.html").read_text(encoding="utf-8")
css = (WEB / "styles.css").read_text(encoding="utf-8")
core = (WEB / "js" / "core.js").read_text(encoding="utf-8")
feat = (WEB / "js" / "features.js").read_text(encoding="utf-8")

html = html.replace('<link rel="stylesheet" href="styles.css" />', "<style>\n" + css + "\n</style>")
html = html.replace(
    '<script src="js/core.js"></script>\n<script src="js/features.js"></script>',
    "<script>\n" + core + "\n</script>\n<script>\n" + feat + "\n</script>",
)

ext = re.findall(r'(?:src|href)="https?://[^"]+"', html)
if ext:
    sys.exit(f"HATA: harici bagimlilik: {ext}")

OUT.parent.mkdir(parents=True, exist_ok=True)
OUT.write_text(html, encoding="utf-8")
print(f"derlendi: {OUT.relative_to(ROOT)} ({len(html.encode('utf-8'))/1024:.1f} KB)")
