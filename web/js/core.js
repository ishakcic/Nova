/* ==========================================================================
   NOVA LAUNCHER — Çekirdek
   İkon seti · Veri · Durum · Odak motoru (uzamsal navigasyon) · Render
   ========================================================================== */
(function () {
  'use strict';

  const L = (window.L = window.L || {});

  /* ---------- 1. İkon seti (24x24 stroke) ---------- */
  const I = {
    home: '<path d="M3 10.5 12 3l9 7.5"/><path d="M5.6 9.6V20h12.8V9.6"/><path d="M9.8 20v-5.6h4.4V20"/>',
    tv: '<rect x="2.5" y="4.5" width="19" height="12.5" rx="2.4"/><path d="M8 21h8"/><path d="M12 17v4"/>',
    search: '<circle cx="11" cy="11" r="7"/><path d="m20 20-3.7-3.7"/>',
    mic: '<rect x="9" y="2.5" width="6" height="11.5" rx="3"/><path d="M5.5 11a6.5 6.5 0 0 0 13 0"/><path d="M12 17.5V21"/><path d="M8.5 21h7"/>',
    sliders: '<path d="M4 6h9"/><path d="M17 6h3"/><circle cx="15" cy="6" r="2"/><path d="M4 12h3"/><path d="M11 12h9"/><circle cx="9" cy="12" r="2"/><path d="M4 18h9"/><path d="M17 18h3"/><circle cx="15" cy="18" r="2"/>',
    power: '<path d="M12 3v9"/><path d="M6.7 6.7a8 8 0 1 0 10.6 0"/>',
    bell: '<path d="M18 8.5a6 6 0 1 0-12 0c0 6-2.5 8-2.5 8h17S18 14.5 18 8.5"/><path d="M13.7 20a2 2 0 0 1-3.4 0"/>',
    user: '<circle cx="12" cy="8" r="4"/><path d="M4.5 20.5a7.5 7.5 0 0 1 15 0"/>',
    wifi: '<path d="M2.5 8.5a15 15 0 0 1 19 0"/><path d="M5.6 12a10.5 10.5 0 0 1 12.8 0"/><path d="M8.6 15.4a6 6 0 0 1 6.8 0"/><circle cx="12" cy="19" r="1.1"/>',
    wifiOff: '<path d="m3 3 18 18"/><path d="M8.6 15.4a6 6 0 0 1 6.8 0"/><path d="M5.6 12a10.5 10.5 0 0 1 4-2.4"/><path d="M21.5 8.5a15 15 0 0 0-5.3-3"/><path d="M2.5 8.5a15 15 0 0 1 3.3-2.2"/><path d="M12 19h.01"/>',
    cast: '<path d="M2.5 18.5a3.5 3.5 0 0 1 3.5 3.5"/><path d="M2.5 14a7.5 7.5 0 0 1 7.5 7.5"/><path d="M2.5 9.5a12 12 0 0 1 12 12"/><path d="M7.5 5h12a2 2 0 0 1 2 2v11"/>',
    bluetooth: '<path d="m7 7.5 10 9-5 4V3.5l5 4-10 9"/>',
    moon: '<path d="M20 14.5A8.5 8.5 0 0 1 9.5 4 7.5 7.5 0 1 0 20 14.5Z"/>',
    sun: '<circle cx="12" cy="12" r="4"/><path d="M12 2v2.2M12 19.8V22M4.9 4.9l1.6 1.6M17.5 17.5l1.6 1.6M2 12h2.2M19.8 12H22M4.9 19.1l1.6-1.6M17.5 6.5l1.6-1.6"/>',
    volume: '<path d="M11 5 6.5 9H3v6h3.5L11 19z"/><path d="M15.4 9.6a3.4 3.4 0 0 1 0 4.8"/><path d="M18 7a7 7 0 0 1 0 10"/>',
    mute: '<path d="M11 5 6.5 9H3v6h3.5L11 19z"/><path d="m15.5 10 4.5 4.5M20 10l-4.5 4.5"/>',
    battery: '<rect x="2" y="7" width="17" height="10" rx="2.4"/><path d="M21.6 10.5v3"/><path d="M5 10.5v3"/>',
    gamepad: '<rect x="2.5" y="7.5" width="19" height="10" rx="4"/><path d="M7 11v3M5.5 12.5h3"/><circle cx="16" cy="11.5" r="1"/><circle cx="18.6" cy="13.6" r="1"/>',
    globe: '<circle cx="12" cy="12" r="9"/><path d="M3 12h18"/><path d="M12 3a15 15 0 0 1 0 18 15 15 0 0 1 0-18Z"/>',
    mail: '<rect x="2.5" y="5" width="19" height="14" rx="2.4"/><path d="m3.6 7.2 8.4 6 8.4-6"/>',
    chat: '<path d="M21 11.5a8 8 0 0 1-11.6 7.1L3 20.5l1.9-6.4A8 8 0 1 1 21 11.5Z"/>',
    camera: '<path d="M3 8.5h3.2L7.7 6h8.6l1.5 2.5H21a1 1 0 0 1 1 1v9a1 1 0 0 1-1 1H3a1 1 0 0 1-1-1v-9a1 1 0 0 1 1-1Z"/><circle cx="12" cy="13.6" r="3.4"/>',
    music: '<path d="M9 18V5.5l11-2V16"/><circle cx="6.4" cy="18" r="2.6"/><circle cx="17.4" cy="16" r="2.6"/>',
    video: '<rect x="2.5" y="6" width="13" height="12" rx="2.4"/><path d="m15.5 11 6-3.5v9l-6-3.5z"/>',
    images: '<rect x="3" y="4.5" width="18" height="15" rx="2.4"/><circle cx="8.6" cy="9.6" r="1.6"/><path d="m4 17 5-5 4.5 4.5L16 13l4 4"/>',
    calendar: '<rect x="3" y="5" width="18" height="16" rx="2.4"/><path d="M3 10h18M8 3v4M16 3v4"/>',
    clock: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5.4l3.6 2"/>',
    folder: '<path d="M3 7.5A2 2 0 0 1 5 5.5h4l2 2.5h8a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/>',
    file: '<path d="M13.5 3H7a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V8.5z"/><path d="M13.5 3v5.5H19"/>',
    download: '<path d="M12 3.5v11"/><path d="m7.5 10.5 4.5 4.5 4.5-4.5"/><path d="M4 19.5h16"/>',
    upload: '<path d="M12 15.5v-11"/><path d="m7.5 8.5 4.5-4.5 4.5 4.5"/><path d="M4 19.5h16"/>',
    trash: '<path d="M4.5 6.5h15"/><path d="M9 6.5V4.8A1.3 1.3 0 0 1 10.3 3.5h3.4A1.3 1.3 0 0 1 15 4.8v1.7"/><path d="m6.8 6.5.9 13.5a1.5 1.5 0 0 0 1.5 1.4h5.6a1.5 1.5 0 0 0 1.5-1.4l.9-13.5"/>',
    share: '<circle cx="18" cy="5.5" r="2.6"/><circle cx="6" cy="12" r="2.6"/><circle cx="18" cy="18.5" r="2.6"/><path d="m8.3 10.8 7.4-4M8.3 13.2l7.4 4"/>',
    info: '<circle cx="12" cy="12" r="9"/><path d="M12 11v5.5"/><circle cx="12" cy="7.8" r="1"/>',
    star: '<path d="m12 3.6 2.7 5.5 6 .9-4.35 4.25 1.03 6L12 17.42 6.62 20.25l1.03-6L3.3 10l6-.9z"/>',
    heart: '<path d="M12 20s-7.5-4.6-7.5-9.6A4.4 4.4 0 0 1 12 7.6a4.4 4.4 0 0 1 7.5 2.8C19.5 15.4 12 20 12 20Z"/>',
    lock: '<rect x="4.5" y="10.5" width="15" height="10" rx="2.4"/><path d="M8 10.5V7.8a4 4 0 0 1 8 0v2.7"/>',
    cpu: '<rect x="6.5" y="6.5" width="11" height="11" rx="2"/><path d="M9.5 3v3.5M14.5 3v3.5M9.5 17.5V21M14.5 17.5V21M3 9.5h3.5M3 14.5h3.5M17.5 9.5H21M17.5 14.5H21"/>',
    monitor: '<rect x="2.5" y="4" width="19" height="12.5" rx="2"/><path d="M8.5 20.5h7M12 16.5v4"/>',
    palette: '<path d="M12 3a9 9 0 0 0 0 18c1.2 0 1.8-.9 1.8-1.8 0-1.6 1-2.2 2.2-2.2H18a3 3 0 0 0 3-3C21 7.6 17 3 12 3Z"/><circle cx="7.8" cy="11" r="1"/><circle cx="10.6" cy="7.6" r="1"/><circle cx="15.2" cy="8.2" r="1"/>',
    plus: '<path d="M12 5v14M5 12h14"/>',
    x: '<path d="m6 6 12 12M18 6 6 18"/>',
    chevronRight: '<path d="m9 5 7 7-7 7"/>',
    chevronLeft: '<path d="m15 5-7 7 7 7"/>',
    chevronDown: '<path d="m5 9 7 7 7-7"/>',
    arrowRight: '<path d="M4 12h15"/><path d="m13 6 6 6-6 6"/>',
    arrowLeft: '<path d="M20 12H5"/><path d="m11 6-6 6 6 6"/>',
    play: '<path d="M7 4.8 19 12 7 19.2z"/>',
    pause: '<rect x="7" y="5" width="3.6" height="14" rx="1.2"/><rect x="13.4" y="5" width="3.6" height="14" rx="1.2"/>',
    skip: '<path d="M6 5 15 12 6 19z"/><path d="M18 5v14"/>',
    radio: '<rect x="3" y="8" width="18" height="12" rx="2.4"/><circle cx="8" cy="14" r="2"/><path d="M14 11.5h4M14 15h4"/><path d="m8 8 9-4"/>',
    layers: '<path d="m12 3 9 5-9 5-9-5z"/><path d="m3 13 9 5 9-5"/>',
    timer: '<circle cx="12" cy="13.5" r="7.5"/><path d="M12 9.5v4"/><path d="M9.5 2.5h5"/>',
    zap: '<path d="M13 2 4.5 13.5H11l-1 8.5 9-11.5h-6.5z"/>',
    sparkles: '<path d="m12 3 1.8 4.7 4.7 1.8-4.7 1.8L12 16l-1.8-4.7L5.5 9.5l4.7-1.8z"/><path d="M18.5 15.5 19.5 18l2.5 1-2.5 1-1 2.5-1-2.5-2.5-1 2.5-1z"/>',
    shield: '<path d="M12 3 5 5.8v5.4c0 4.4 3 8.3 7 9.8 4-1.5 7-5.4 7-9.8V5.8z"/>',
    phone: '<path d="M6.5 3.5h3l1.5 4-2 1.5a12 12 0 0 0 6 6l1.5-2 4 1.5v3a2 2 0 0 1-2.2 2A16.8 16.8 0 0 1 4.5 5.7 2 2 0 0 1 6.5 3.5Z"/>',
    book: '<path d="M5 4h11a2 2 0 0 1 2 2v14H7a2 2 0 0 1-2-2z"/><path d="M18 18v2H7"/>',
    newspaper: '<rect x="3" y="5" width="18" height="15" rx="2"/><path d="M7 9h6M7 13h10M7 16h8"/>',
    film: '<rect x="3" y="4.5" width="18" height="15" rx="2.4"/><path d="M8 4.5v15M16 4.5v15M3 9.5h5M16 9.5h5M3 14.5h5M16 14.5h5"/>',
    headphones: '<path d="M4 14v-2a8 8 0 0 1 16 0v2"/><rect x="2.5" y="13.5" width="4.5" height="7" rx="2"/><rect x="17" y="13.5" width="4.5" height="7" rx="2"/>',
    cloud: '<path d="M7 18.5a4.5 4.5 0 0 1-.4-9A6 6 0 0 1 18 10.6a4 4 0 0 1-.6 7.9z"/>',
    grid: '<rect x="3.5" y="3.5" width="7" height="7" rx="1.8"/><rect x="13.5" y="3.5" width="7" height="7" rx="1.8"/><rect x="3.5" y="13.5" width="7" height="7" rx="1.8"/><rect x="13.5" y="13.5" width="7" height="7" rx="1.8"/>',
    list: '<path d="M8 6h13M8 12h13M8 18h13M3.6 6h.01M3.6 12h.01M3.6 18h.01"/>',
    eye: '<path d="M2 12s3.8-6.5 10-6.5S22 12 22 12s-3.8 6.5-10 6.5S2 12 2 12Z"/><circle cx="12" cy="12" r="2.8"/>',
    pencil: '<path d="m4 20 4.5-1 10-10a2.1 2.1 0 0 0-3-3l-10 10z"/><path d="m14.5 6.5 3 3"/>',
    refresh: '<path d="M20 11.5A8 8 0 1 0 18 17"/><path d="M20 5.5v6h-6"/>',
    subtitle: '<rect x="2.5" y="5" width="19" height="14" rx="2.4"/><path d="M6.5 14.5h4M13 14.5h4.5M6.5 10.5h2"/>',
    keyboard: '<rect x="2.5" y="6" width="19" height="12" rx="2.4"/><path d="M6 10h.01M9.5 10h.01M13 10h.01M16.5 10h.01M6 13.5h.01M18 13.5h.01M9 16.5h6"/>',
    remote: '<rect x="7" y="2.5" width="10" height="19" rx="3"/><circle cx="12" cy="7" r="2"/><path d="M10 12h4M10 15h4M12 12v6"/>',
    hdmi: '<rect x="2.5" y="6" width="19" height="12" rx="2"/><path d="M7 9.5v5M10 9.5v5M13 9.5v5M16 9.5h2.5"/>',
    pin: '<path d="M9 3h6l-1 6 4 3.5v1.5H6V12.5L10 9z"/><path d="M12 14v7"/>',
    package: '<path d="M12 2.5 21 7v10l-9 4.5L3 17V7z"/><path d="M3 7l9 4.5L21 7"/><path d="M12 11.5v10"/>',
    activity: '<path d="M3 12h4l3-8 4 16 3-8h4"/>',
    thermometer: '<path d="M14 13.8V5a2 2 0 0 0-4 0v8.8a4 4 0 1 0 4 0Z"/>',
    umbrella: '<path d="M12 3a9 9 0 0 1 9 9H3a9 9 0 0 1 9-9Z"/><path d="M12 12v6a2.5 2.5 0 0 0 5 0"/>',
    sunrise: '<path d="M12 3v5M4.9 9.9 8 11M19.1 9.9 16 11M2 18h20"/><path d="M8 18a4 4 0 0 1 8 0"/>',
    key: '<circle cx="8" cy="12" r="4"/><path d="M12 12h9"/><path d="M17 12v3.5M20 12v2.5"/>',
    accessibility: '<circle cx="12" cy="4.5" r="2"/><path d="M5 8.5h14"/><path d="M12 8.5v5"/><path d="m12 13.5-3 7M12 13.5l3 7"/>',
    language: '<path d="M3 6h9M7.5 4v2c0 4.5-2 8-4.5 9.5"/><path d="M5 11c1.2 2.6 3.5 4.5 6 5.5"/><path d="m13 20 4-10 4 10M14.8 17h4.4"/>',
    server: '<rect x="3" y="4" width="18" height="7" rx="2"/><rect x="3" y="13" width="18" height="7" rx="2"/><path d="M7 7.5h.01M7 16.5h.01"/>',
    link: '<path d="M10 13.5a4 4 0 0 0 5.7 0l3-3a4 4 0 0 0-5.7-5.7l-1.5 1.5"/><path d="M14 10.5a4 4 0 0 0-5.7 0l-3 3A4 4 0 0 0 11 19.2l1.5-1.5"/>',
    box: '<rect x="3.5" y="3.5" width="17" height="17" rx="2.4"/><path d="m3.5 8 8.5 5 8.5-5"/>',
    disc: '<circle cx="12" cy="12" r="9"/><circle cx="12" cy="12" r="2.6"/>',
    compass: '<circle cx="12" cy="12" r="9"/><path d="m15.5 8.5-2 5-5 2 2-5z"/>',
    airplay: '<path d="M6 17H4.5A2.5 2.5 0 0 1 2 14.5v-7A2.5 2.5 0 0 1 4.5 5h15A2.5 2.5 0 0 1 22 7.5v7a2.5 2.5 0 0 1-2.5 2.5H18"/><path d="m12 15 4 5H8z"/>',
    qr: '<rect x="3.5" y="3.5" width="6.5" height="6.5" rx="1.4"/><rect x="14" y="3.5" width="6.5" height="6.5" rx="1.4"/><rect x="3.5" y="14" width="6.5" height="6.5" rx="1.4"/><path d="M14 14h3v3h-3zM20 14h.01M14 20h3M20 20h.01"/>',
    database: '<ellipse cx="12" cy="6" rx="8" ry="3"/><path d="M4 6v12c0 1.7 3.6 3 8 3s8-1.3 8-3V6"/><path d="M4 12c0 1.7 3.6 3 8 3s8-1.3 8-3"/>',
    window: '<rect x="2.5" y="4" width="19" height="16" rx="2.4"/><path d="M2.5 9h19"/>',
    check: '<path d="m4.5 12.5 5 5 10-11"/>',
    cast2: '<path d="M3 17h18"/>'
  };
  L.icons = I;
  L.icon = function (name, size) {
    const body = I[name] || I.box;
    const s = size ? ` style="width:${size}px;height:${size}px"` : '';
    return `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"${s}>${body}</svg>`;
  };

  /* ---------- 2. Veri ---------- */
  const T = {
    red: 'linear-gradient(150deg,#ff6b6b,#d61f3c)',
    orange: 'linear-gradient(150deg,#ffb457,#f2760c)',
    amber: 'linear-gradient(150deg,#ffd166,#e8a013)',
    lime: 'linear-gradient(150deg,#b6e36a,#5fa832)',
    green: 'linear-gradient(150deg,#5ddb9c,#14916a)',
    teal: 'linear-gradient(150deg,#5ee7d5,#0f9b8e)',
    cyan: 'linear-gradient(150deg,#7ef0ff,#0a9fd6)',
    blue: 'linear-gradient(150deg,#7cb8ff,#2563eb)',
    indigo: 'linear-gradient(150deg,#9aa8ff,#4f46e5)',
    violet: 'linear-gradient(150deg,#c4a6ff,#7c3aed)',
    pink: 'linear-gradient(150deg,#ff9ec7,#d6336c)',
    slate: 'linear-gradient(150deg,#9fb0d0,#3c4a66)',
    dark: 'linear-gradient(150deg,#3a4664,#161c2b)'
  };
  L.tints = T;

  L.APPS = [
    { id: 'nova-tv', name: 'Nova TV', icon: 'play', tint: T.red, cat: 'Video', tag: 'YENİ' },
    { id: 'filmler', name: 'Sinema', icon: 'film', tint: T.violet, cat: 'Video' },
    { id: 'muzik', name: 'Müzik', icon: 'music', tint: T.pink, cat: 'Müzik' },
    { id: 'foto', name: 'Fotoğraflar', icon: 'images', tint: T.green, cat: 'Medya' },
    { id: 'videolar', name: 'Videolar', icon: 'video', tint: T.blue, cat: 'Medya' },
    { id: 'oyunlar', name: 'Oyunlar', icon: 'gamepad', tint: T.indigo, cat: 'Oyun' },
    { id: 'tarayici', name: 'Tarayıcı', icon: 'globe', tint: T.cyan, cat: 'İnternet' },
    { id: 'haberler', name: 'Haberler', icon: 'newspaper', tint: T.slate, cat: 'Bilgi' },
    { id: 'spor', name: 'Spor', icon: 'activity', tint: T.lime, cat: 'Bilgi' },
    { id: 'hava', name: 'Hava Durumu', icon: 'thermometer', tint: T.teal, cat: 'Bilgi' },
    { id: 'takvim', name: 'Takvim', icon: 'calendar', tint: T.orange, cat: 'Verimlilik' },
    { id: 'saat', name: 'Saat', icon: 'clock', tint: T.dark, cat: 'Verimlilik' },
    { id: 'mail', name: 'E-posta', icon: 'mail', tint: T.blue, cat: 'İletişim' },
    { id: 'mesaj', name: 'Mesajlar', icon: 'chat', tint: T.amber, cat: 'İletişim' },
    { id: 'telefon', name: 'Telefon', icon: 'phone', tint: T.green, cat: 'İletişim' },
    { id: 'kamera', name: 'Kamera', icon: 'camera', tint: T.dark, cat: 'Medya' },
    { id: 'podcast', name: 'Podcast', icon: 'radio', tint: T.violet, cat: 'Müzik' },
    { id: 'kitap', name: 'Kitaplık', icon: 'book', tint: T.orange, cat: 'Medya' },
    { id: 'notlar', name: 'Notlar', icon: 'file', tint: T.amber, cat: 'Verimlilik' },
    { id: 'dosya', name: 'Dosyalar', icon: 'folder', tint: T.slate, cat: 'Verimlilik' },
    { id: 'ayarlar', name: 'Ayarlar', icon: 'sliders', tint: T.dark, cat: 'Sistem' },
    { id: 'magaza', name: 'Uygulama Mağazası', icon: 'package', tint: T.indigo, cat: 'Sistem' },
    { id: 'kumanda', name: 'Kumanda', icon: 'remote', tint: T.pink, cat: 'Sistem' },
    { id: 'ses', name: 'Ses ve Kulaklık', icon: 'headphones', tint: T.cyan, cat: 'Sistem' },
    { id: 'tv-rehber', name: 'TV Rehberi', icon: 'tv', tint: T.red, cat: 'TV' },
    { id: 'akilli-ev', name: 'Akıllı Ev', icon: 'zap', tint: T.amber, cat: 'Yaşam' },
    { id: 'guvenlik', name: 'Güvenlik', icon: 'shield', tint: T.blue, cat: 'Sistem' },
    { id: 'egzersiz', name: 'Fitness', icon: 'activity', tint: T.teal, cat: 'Yaşam' },
    { id: 'yemek', name: 'Tarifler', icon: 'umbrella', tint: T.orange, cat: 'Yaşam' },
    { id: 'sunucu', name: 'Sunucu', icon: 'server', tint: T.dark, cat: 'Verimlilik' },
    { id: 'qr', name: 'QR Okuyucu', icon: 'qr', tint: T.pink, cat: 'Araçlar' },
    { id: 'hdmi', name: 'HDMI Kaynakları', icon: 'hdmi', tint: T.slate, cat: 'TV' },
    { id: 'temas', name: 'Temalar', icon: 'palette', tint: T.violet, cat: 'Sistem' },
    { id: 'disk', name: 'Diskler', icon: 'disc', tint: T.cyan, cat: 'Verimlilik' }
  ];
  L.appById = (id) => L.APPS.find((a) => a.id === id);

  /* ---------- Native (Android) kopru ---------- */
  L.native = {
    available: !!(window.NovaBridge && typeof window.NovaBridge.getInstalledApps === 'function'),
    apps: [],
    device: null
  };

  const TINT_KEYS = Object.keys(T);
  L.tintFor = function (seed) {
    let h = 0;
    const s = String(seed || '');
    for (let i = 0; i < s.length; i++) h = (h * 31 + s.charCodeAt(i)) >>> 0;
    return T[TINT_KEYS[h % TINT_KEYS.length]];
  };

  L.loadNativeApps = function () {
    if (!L.native.available) return [];
    try {
      const raw = window.NovaBridge.getInstalledApps();
      const list = JSON.parse(raw || '[]');
      L.native.apps = (list || [])
        .filter((a) => a && a.package && a.package !== 'com.nova.launcher')
        .sort((a, b) => String(a.label || '').localeCompare(String(b.label || ''), 'tr'));
    } catch (e) { L.native.apps = []; }
    try { L.native.device = JSON.parse(window.NovaBridge.getDeviceInfo() || '{}'); } catch (e) {}
    return L.native.apps;
  };

  L.launchNative = function (pkg) {
    if (!L.native.available || !pkg) return false;
    try { window.NovaBridge.launchApp(pkg); return true; } catch (e) { return false; }
  };

  L.CHANNELS = [
    { id: 'c1', num: '1', name: 'Nova Haber', logo: 'NH', color: 'linear-gradient(145deg,#ff5f6d,#c9184a)', group: 'Haber' },
    { id: 'c2', num: '2', name: 'Nova Spor', logo: 'NS', color: 'linear-gradient(145deg,#9ef01a,#38a169)', group: 'Spor' },
    { id: 'c3', num: '3', name: 'Nova Belgesel', logo: 'NB', color: 'linear-gradient(145deg,#4cc9f0,#1d4e89)', group: 'Belgesel' },
    { id: 'c4', num: '4', name: 'Nova Çocuk', logo: 'NÇ', color: 'linear-gradient(145deg,#ffd166,#ef8354)', group: 'Çocuk' },
    { id: 'c5', num: '5', name: 'Nova Müzik', logo: 'NM', color: 'linear-gradient(145deg,#f72585,#7209b7)', group: 'Müzik' },
    { id: 'c6', num: '6', name: 'Nova Kültür', logo: 'NK', color: 'linear-gradient(145deg,#b197fc,#5a189a)', group: 'Kültür' },
    { id: 'c7', num: '7', name: 'Nova Yemek', logo: 'NY', color: 'linear-gradient(145deg,#ffb703,#fb8500)', group: 'Yaşam' },
    { id: 'c8', num: '8', name: 'Nova Film', logo: 'NF', color: 'linear-gradient(145deg,#adb5bd,#495057)', group: 'Sinema' },
    { id: 'c9', num: '9', name: 'Nova Bilim', logo: 'NB', color: 'linear-gradient(145deg,#06d6a0,#118ab2)', group: 'Belgesel' },
    { id: 'c10', num: '10', name: 'Nova Ekonomi', logo: 'NE', color: 'linear-gradient(145deg,#80ed99,#38a3a5)', group: 'Ekonomi' }
  ];
  L.channelById = (id) => L.CHANNELS.find((c) => c.id === id);

  L.WALLPAPERS = [
    { id: 'aurora', name: 'Aurora', h: 190, s: 90, l: 60 },
    { id: 'ember', name: 'Ember', h: 22, s: 92, l: 60 },
    { id: 'violet', name: 'Violet', h: 272, s: 84, l: 66 },
    { id: 'jade', name: 'Jade', h: 158, s: 72, l: 54 },
    { id: 'rose', name: 'Rose', h: 338, s: 86, l: 64 },
    { id: 'sunset', name: 'Sunset', h: 42, s: 95, l: 62 },
    { id: 'ice', name: 'Ice', h: 205, s: 88, l: 64 },
    { id: 'graphite', name: 'Graphite', h: 218, s: 16, l: 62 }
  ];

  L.PROFILES = [
    { id: 'p1', name: 'Ev', accent: 190, initials: 'EV', color: 'linear-gradient(145deg,#7ef0ff,#0a9fd6)' },
    { id: 'p2', name: 'Misafir', accent: 42, initials: 'MG', color: 'linear-gradient(145deg,#ffd166,#f2760c)' },
    { id: 'p3', name: 'Çocuk', accent: 318, initials: 'ÇK', color: 'linear-gradient(145deg,#ff9ec7,#d6336c)' }
  ];

  /* ---------- 3. Durum ---------- */
  const KEY = 'nova.launcher.v1';

  function defaults() {
    return {
      profile: 'p1',
      accent: 190,
      accentSat: 92,
      accentLight: 62,
      wallpaper: 'aurora',
      theme: 'dark',
      textSize: 'normal',
      contrast: 'normal',
      motion: 'full',
      brightness: 80,
      volume: 40,
      muted: false,
      wifi: true,
      bt: false,
      hotspot: false,
      dnd: false,
      nightLight: false,
      performance: true,
      audioOnly: false,
      dataSaver: false,
      cast: false,
      hdmi: 'HDMI 1',
      pictureMode: 'standart',
      output: 'TVhoparlör',
      displaySize: 'standart',
      captions: false,
      rows: null, // aşağıda kurulur
      favorites: [],
      notifications: [],
      installed: []
    };
  }

  function defaultRows() {
    const row = (id, title, items) => ({ id, title, items });
    return [
      row('r-widgets', 'Öne Çıkanlar', [
        { type: 'widget', id: 'clock' },
        { type: 'widget', id: 'weather' },
        { type: 'widget', id: 'nowplaying' },
        { type: 'widget', id: 'photos' }
      ]),
      row('r-apps', 'Uygulamalar', [
        { type: 'app', id: 'nova-tv' }, { type: 'app', id: 'filmler' }, { type: 'app', id: 'muzik' },
        { type: 'app', id: 'foto' }, { type: 'app', id: 'videolar' }, { type: 'app', id: 'oyunlar' },
        { type: 'app', id: 'tarayici' }, { type: 'app', id: 'haberler' }, { type: 'app', id: 'spor' },
        { type: 'app', id: 'takvim' }, { type: 'app', id: 'mail' }, { type: 'app', id: 'mesaj' }
      ]),
      row('r-live', 'Canlı Yayın', [
        { type: 'channel', id: 'c1' }, { type: 'channel', id: 'c2' }, { type: 'channel', id: 'c3' },
        { type: 'channel', id: 'c5' }, { type: 'channel', id: 'c6' }, { type: 'channel', id: 'c8' }
      ]),
      row('r-more', 'Daha Fazla', [
        { type: 'app', id: 'kamera' }, { type: 'app', id: 'kitap' }, { type: 'app', id: 'notlar' },
        { type: 'app', id: 'dosya' }, { type: 'app', id: 'kumanda' }, { type: 'app', id: 'ayarlar' },
        { type: 'app', id: 'temalar' }, { type: 'app', id: 'magaza' }
      ])
    ];
  }

  L.state = load();

  function load() {
    const d = defaults();
    d.rows = defaultRows();
    try {
      const raw = localStorage.getItem(KEY);
      if (!raw) return d;
      const s = JSON.parse(raw);
      const merged = Object.assign(d, s);
      if (!Array.isArray(merged.rows) || !merged.rows.length) merged.rows = defaultRows();
      return merged;
    } catch (e) {
      return d;
    }
  }

  let saveTimer = null;
  L.save = function () {
    clearTimeout(saveTimer);
    saveTimer = setTimeout(() => {
      try { localStorage.setItem(KEY, JSON.stringify(L.state)); } catch (e) { /* kota dolu olabilir */ }
    }, 220);
  };
  L.resetState = function () {
    localStorage.removeItem(KEY);
    L.state = defaults();
    L.state.rows = defaultRows();
    L.save();
  };

  /* ---------- 4. Yardımcılar ---------- */
  const $ = (sel, root) => (root || document).querySelector(sel);
  const $$ = (sel, root) => Array.from((root || document).querySelectorAll(sel));
  L.$ = $; L.$$ = $$;

  L.esc = (s) => String(s).replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  L.clamp = (v, a, b) => Math.min(b, Math.max(a, v));

  const DAYS = ['Pazar', 'Pazartesi', 'Salı', 'Çarşamba', 'Perşembe', 'Cuma', 'Cumartesi'];
  const MONTHS = ['Ocak', 'Şubat', 'Mart', 'Nisan', 'Mayıs', 'Haziran', 'Temmuz', 'Ağustos', 'Eylül', 'Ekim', 'Kasım', 'Aralık'];
  L.DAYS = DAYS; L.MONTHS = MONTHS;

  L.pad2 = (n) => String(n).padStart(2, '0');

  /* ---------- 5. Odak motoru ---------- */
  const F = {
    current: null,
    scope: null,
    stack: [], // açılan katmanlar

    visible(el) {
      if (!el || !el.isConnected) return false;
      const r = el.getBoundingClientRect();
      if (r.width < 2 || r.height < 2) return false;
      const cs = getComputedStyle(el);
      if (cs.visibility === 'hidden' || cs.display === 'none' || cs.opacity === '0') return false;
      return true;
    },

    scopeRoot() {
      if (this.stack.length) return this.stack[this.stack.length - 1];
      return document;
    },

    items() {
      const root = this.scopeRoot();
      return $$('[data-focusable]', root).filter((el) => this.visible(el));
    },

    set(el, opts) {
      opts = opts || {};
      if (!el) return;
      if (this.current && this.current !== el) this.current.classList.remove('is-focused');
      this.current = el;
      el.classList.add('is-focused');
      if (opts.scroll !== false) {
        try {
          el.scrollIntoView({ block: 'nearest', inline: 'center', behavior: opts.instant ? 'auto' : 'smooth' });
        } catch (e) { /* yok say */ }
      }
      this.paint(el);
      L.updateInfo(el);
    },

    paint(el) {
      const halo = $('#halo');
      if (!halo || !el) return;
      const r = el.getBoundingClientRect();
      if (r.width < 2) { halo.classList.remove('on'); return; }
      const size = Math.max(r.width, r.height) * 1.85;
      halo.style.width = size + 'px';
      halo.style.height = size + 'px';
      halo.style.transform = `translate3d(${r.left + r.width / 2 - size / 2}px, ${r.top + r.height / 2 - size / 2}px, 0)`;
      halo.classList.add('on');
    },

    move(dir) {
      const list = this.items();
      if (!list.length) return;
      const cur = this.current && list.includes(this.current) ? this.current : null;
      if (!cur) { this.set(list[0]); return; }
      const cr = cur.getBoundingClientRect();
      const ccx = cr.left + cr.width / 2, ccy = cr.top + cr.height / 2;
      let best = null, bestScore = Infinity;
      for (const el of list) {
        if (el === cur) continue;
        const r = el.getBoundingClientRect();
        const cx = r.left + r.width / 2, cy = r.top + r.height / 2;
        let score = null;
        if (dir === 'right') { if (cx <= ccx + 4) continue; score = (cx - ccx) + Math.abs(cy - ccy) * 2.2; }
        else if (dir === 'left') { if (cx >= ccx - 4) continue; score = (ccx - cx) + Math.abs(cy - ccy) * 2.2; }
        else if (dir === 'down') { if (cy <= ccy + 4) continue; score = (cy - ccy) * 1.25 + Math.abs(cx - ccx) * 1.5; }
        else if (dir === 'up') { if (cy >= ccy - 4) continue; score = (ccy - cy) * 1.25 + Math.abs(cx - ccx) * 1.5; }
        if (score === null) continue;
        if (score < bestScore) { bestScore = score; best = el; }
      }
      if (best) this.set(best);
    },

    activate(el) {
      if (!el) return;
      if (el.tagName === 'INPUT' || el.tagName === 'TEXTAREA') { el.focus(); return; }
      el.dispatchEvent(new MouseEvent('click', { bubbles: true, cancelable: true, view: window }));
    }
  };
  L.Focus = F;

  /* ---------- 6. Katman yönetimi ---------- */
  const Layers = {
    stack: [],
    open(id, opts) {
      opts = opts || {};
      const el = document.getElementById(id);
      if (!el) return;
      if (!this.stack.includes(id)) {
        this.stack.push(id);
        F.stack.push(el);
      }
      el.classList.add('open', 'anim-in');
      el.classList.remove('anim-in');
      void el.offsetWidth;
      el.classList.add('anim-in');
      document.body.dataset.layer = id;
      if (opts.onOpen) opts.onOpen();
      const first = F.items()[0];
      if (first) setTimeout(() => F.set(first, { instant: true }), 30);
    },
    close(id) {
      const el = document.getElementById(id);
      if (!el) return;
      el.classList.remove('open', 'anim-in');
      const i = this.stack.indexOf(id);
      if (i > -1) this.stack.splice(i, 1);
      const fi = F.stack.findIndex((x) => x.id === id);
      if (fi > -1) F.stack.splice(fi, 1);
      document.body.dataset.layer = this.stack[this.stack.length - 1] || '';
      if (F.stack.length) {
        const first = F.items()[0];
        if (first) F.set(first, { instant: true });
      } else if (L.restoreFocus) {
        const t = L.restoreFocus; L.restoreFocus = null;
        if (t.isConnected) F.set(t);
        else F.set($$('#rows [data-focusable]')[0]);
      }
    },
    closeTop() {
      const id = this.stack[this.stack.length - 1];
      if (!id) return false;
      this.close(id);
      return true;
    },
    top() { return this.stack[this.stack.length - 1] || null; }
  };
  L.Layers = Layers;

  /* ---------- 7. Tema uygulama ---------- */
  L.applyTheme = function () {
    const s = L.state;
    const root = document.documentElement;
    const wall = L.WALLPAPERS.find((w) => w.id === s.wallpaper) || L.WALLPAPERS[0];
    const prof = L.PROFILES.find((p) => p.id === s.profile) || L.PROFILES[0];
    const h = s.accent !== undefined ? s.accent : wall.h;
    root.style.setProperty('--accent-h', h);
    root.style.setProperty('--accent-s', (s.accentSat || wall.s) + '%');
    root.style.setProperty('--accent-l', (s.accentLight || wall.l) + '%');
    root.dataset.theme = s.theme;
    root.dataset.contrast = s.contrast;
    root.dataset.motion = s.motion === 'reduced' ? 'reduced' : 'full';
    root.dataset.text = s.textSize;
    $('#nightFilter').classList.toggle('on', !!s.nightLight);
    const dim = (100 - s.brightness) / 100;
    $('#dimmer').style.opacity = dim * 0.72;
    root.style.setProperty('--accent', `hsl(${h} ${s.accentSat || wall.s}% ${s.accentLight || wall.l}%)`);
    L.updateClock();
  };

  /* ---------- 8. Saat ---------- */
  L.updateClock = function () {
    const d = new Date();
    const hh = L.pad2(d.getHours()), mm = L.pad2(d.getMinutes());
    const t = $('#clockTime'); if (t) t.textContent = `${hh}:${mm}`;
    const dt = $('#clockDate'); if (dt) dt.textContent = `${DAYS[d.getDay()]}, ${d.getDate()} ${MONTHS[d.getMonth()]}`;
    const ss = $('#ssClock'); if (ss) ss.textContent = `${hh}:${mm}`;
    const su = $('#ssSub'); if (su) su.textContent = `${DAYS[d.getDay()]}, ${d.getDate()} ${MONTHS[d.getMonth()]}`;
    const ln = $('#liveNowTime'); if (ln) ln.textContent = `${hh}:${mm}`;
  };

  /* ---------- 9. Render: satırlar ---------- */
  function appCard(app, extra) {
    const isFav = L.state.favorites.includes(app.id);
    return `<button class="card" data-focusable data-type="app" data-id="${app.id}"
      style="--tile-bg:${app.tint}"
      data-title="${L.esc(app.name)}" data-sub="${L.esc(app.cat)}${isFav ? ' · Favori' : ''}">
      <span class="tile">${L.icon(app.icon)}</span>
      ${app.tag ? `<span class="tag ${app.tag === 'CANLI' ? 'live' : 'new'}">${app.tag}</span>` : ''}
      <span class="label">${L.esc(app.name)}</span>
    </button>`;
  }

  function channelCard(ch) {
    return `<button class="card" data-focusable data-type="channel" data-id="${ch.id}"
      style="--tile-bg:${ch.color}"
      data-title="${L.esc(ch.name)}" data-sub="Kanal ${ch.num} · ${L.esc(ch.group)}">
      <span class="tile" style="font-weight:800;font-size:1.1rem;color:#08131c">${ch.logo}</span>
      <span class="tag live">CANLI</span>
      <span class="label">${L.esc(ch.name)}</span>
    </button>`;
  }

  function widgetCard(kind) {
    const inner = {
      clock: `<div class="w-clock"><div class="t" data-w-clock>--:--</div><div class="d" data-w-date>—</div></div>`,
      weather: `<div class="w-weather"><div class="deg">14°</div><div class="info"><b>İstanbul</b><span>Parçalı bulutlu · H:16° L:9°</span></div></div>`,
      nowplaying: `<div class="w-now"><div class="art">${L.icon('play')}</div><div><b>Yayın devam ediyor</b><span>Gece Haberleri · Bölüm 12</span></div></div>`,
      photos: `<div class="w-photos"><i></i><i></i><i></i><i></i><i></i><i></i></div>`,
      calendar: `<div class="w-cal"><div class="ev"><i></i>09:30 · Ekip toplantısı</div><div class="ev"><i style="background:#f72585"></i>13:00 · Akşam yemeği</div><div class="ev"><i style="background:#4cc9f0"></i>19:45 · Film gecesi</div></div>`
    }[kind] || '';
    const titles = {
      clock: ['Saat', 'Canlı saat ve tarih'], weather: ['Hava Durumu', 'İstanbul · parçalı bulutlu'],
      nowplaying: ['Şimdi Oynatılıyor', 'Gece Haberleri · Bölüm 12'], photos: ['Anılar', 'Son fotoğraflar'],
      calendar: ['Takvim', 'Bugünün programı']
    };
    const t = titles[kind] || ['Pano', ''];
    const wide = kind === 'clock' || kind === 'weather' || kind === 'nowplaying' || kind === 'calendar' || kind === 'photos';
    return `<button class="card ${wide ? 'wide' : ''}" data-focusable data-type="widget" data-id="${kind}"
      data-title="${L.esc(t[0])}" data-sub="${L.esc(t[1])}">
      <span class="tile" style="background:linear-gradient(150deg,rgba(255,255,255,.14),rgba(255,255,255,.05));border-color:rgba(255,255,255,.14)">${inner}</span>
      <span class="label">${L.esc(t[0])}</span>
    </button>`;
  }

  L.renderRows = function () {
    const host = $('#rows');
    if (!host) return;
    const rows = L.state.rows;
    host.innerHTML = rows.map((row) => {
      const cards = row.items.map((it) => {
        if (it.type === 'app') {
          const app = L.appById(it.id);
          if (!app) return '';
          return appCard(app);
        }
        if (it.type === 'channel') {
          const ch = L.channelById(it.id);
          return ch ? channelCard(ch) : '';
        }
        if (it.type === 'widget') return widgetCard(it.id);
        return '';
      }).join('');
      return `<div class="row" data-row="${row.id}">
        <div class="row-head"><span>${L.esc(row.title)}</span><span class="count">${row.items.length}</span><span class="rule"></span></div>
        <div class="row-scroller">${cards}</div>
      </div>`;
    }).join('');

    // widget içeriklerini tazele
    const cw = $('[data-w-clock]');
    if (cw) { const d = new Date(); cw.textContent = `${L.pad2(d.getHours())}:${L.pad2(d.getMinutes())}`; }
    const cd = $('[data-w-date]');
    if (cd) { const d = new Date(); cd.textContent = `${DAYS[d.getDay()]}, ${d.getDate()} ${MONTHS[d.getMonth()]}`; }
  };

  L.updateInfo = function (el) {
    const t = el ? el.dataset.title : '';
    const s = el ? el.dataset.sub : '';
    const info = $('#infoTitle');
    if (info) info.textContent = t || 'Ana ekran';
    const extra = $('#infoExtra');
    if (extra) extra.textContent = s ? '— ' + s : '';
  };

  /* ---------- 10. Bildirimler ---------- */
  L.notif = function (n) {
    const list = L.state.notifications;
    list.unshift(Object.assign({ id: 'n' + Date.now() + Math.random().toString(16).slice(2, 6), ts: Date.now() }, n));
    L.state.notifications = list.slice(0, 24);
    L.save();
    L.renderNotifs();
    L.updateNotifBadge();
    L.headsUp(n);
  };

  L.updateNotifBadge = function () {
    const b = $('#notifCount');
    if (!b) return;
    const n = L.state.notifications.length;
    b.textContent = n;
    b.classList.toggle('hidden', n === 0);
    const sub = $('#notifSub');
    if (sub) sub.textContent = `${n} bildirim`;
  };

  L.renderNotifs = function () {
    const list = L.state.notifications;
    const html = list.length
      ? list.map((n) => `<div class="notif" data-notif="${n.id}">
          <div class="ic">${L.icon(n.icon || 'bell')}</div>
          <div style="flex:1;min-width:0">
            <b>${L.esc(n.title)}</b>
            <p>${L.esc(n.body)}</p>
            <div class="act">
              <button class="chip" data-notif-act="open">Aç</button>
              <button class="chip" data-notif-act="snooze">Ertele</button>
              <button class="chip" data-notif-act="dismiss">Kapat</button>
            </div>
          </div>
        </div>`).join('')
      : `<div style="text-align:center;color:var(--text-3);font-size:12.5px;padding:26px 0">Bildirim yok 🎉</div>`;
    const l = $('#notifList'); if (l) l.innerHTML = html;
    const q = $('#qsNotifs'); if (q) q.innerHTML = list.slice(0, 3).map((n) => `<div class="list-item">${L.icon(n.icon || 'bell')}<span style="flex:1;min-width:0;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">${L.esc(n.title)}</span></div>`).join('') || '<div style="color:var(--text-3);font-size:12px">Bildirim yok</div>';
  };

  L.headsUp = function (n) {
    const host = $('#headsUpHost');
    if (!host) return;
    const el = document.createElement('div');
    el.className = 'heads-up';
    el.innerHTML = `<div style="display:flex;gap:11px;align-items:flex-start">
        <div class="ic" style="width:34px;height:34px;border-radius:11px;display:grid;place-items:center;background:var(--accent-soft);flex:none">${L.icon(n.icon || 'bell')}</div>
        <div style="min-width:0"><b style="font-size:13px">${L.esc(n.title)}</b><p style="margin:3px 0 0;font-size:11.5px;color:var(--text-3)">${L.esc(n.body)}</p></div>
      </div>`;
    host.appendChild(el);
    setTimeout(() => { el.style.transition = 'opacity .3s, transform .3s'; el.style.opacity = '0'; el.style.transform = 'translateY(-12px)'; }, 4200);
    setTimeout(() => el.remove(), 4600);
  };

  /* ---------- 11. Toast ---------- */
  L.toast = function (msg, icon) {
    const wrap = $('#toastWrap');
    if (!wrap) return;
    const el = document.createElement('div');
    el.className = 'toast';
    el.innerHTML = `${L.icon(icon || 'check') || ''}<span>${L.esc(msg)}</span>`;
    if (!icon) el.querySelector('svg')?.remove();
    wrap.appendChild(el);
    setTimeout(() => { el.classList.add('out'); setTimeout(() => el.remove(), 260); }, 2400);
  };

  /* ---------- 12. Uygulama başlatma ---------- */
  L.rerenderRows = function () {
    const cur = L.Focus.current;
    const key = cur && cur.closest && cur.closest('.card') ? (cur.closest('.card').dataset.type + ':' + cur.closest('.card').dataset.id) : null;
    L.renderRows();
    if (key) {
      const el = document.querySelector('#rows .card[data-type="' + key.split(':')[0] + '"][data-id="' + key.split(':')[1] + '"]');
      if (el) L.Focus.set(el, { instant: true });
    }
  };

  L.launch = function (app, opts) {
    opts = opts || {};
    if (app.id === 'ayarlar') { L.openSettings('display'); return; }
    if (app.id === 'kumanda') { L.openModal('remoteModal'); return; }
    if (app.id === 'qr') { L.openModal('qrModal'); return; }
    if (app.id === 'hdmi') { L.openModal('quickSettings'); return; }
    if (app.id === 'temalar') { L.openSettings('appearance'); return; }
    if (app.id === 'tv-rehber') { L.openModal('liveTv'); return; }
    L.launching = { id: app.id, name: app.name, icon: app.icon, tint: app.tint, t: Date.now() };
    L.toast(`${app.name} açılıyor…`, app.icon);
    L.rerenderRows();
    setTimeout(() => {
      L.notif({ title: app.name, body: 'Uygulama başlatıldı ve ön planda.', icon: app.icon || 'window' });
    }, 900);
  };

  /* ---------- 13. Global olaylar ---------- */
  function bindGlobal() {
    document.addEventListener('click', (e) => {
      const close = e.target.closest('[data-close]');
      if (close) {
        const layer = close.closest('.layer');
        if (layer) L.Layers.close(layer.id);
        return;
      }
      const card = e.target.closest('.card');
      if (card) {
        const type = card.dataset.type, id = card.dataset.id;
        if (type === 'app') { const a = L.appById(id); if (a) L.launch(a); }
        else if (type === 'channel') { L.openLiveTV(id); }
        else if (type === 'widget') { L.widgetAction(id); }
        else if (type === 'native-app') { L.Layers.close('appDrawer'); L.launchNative(id); }
        return;
      }
      const act = e.target.closest('[data-action]');
      if (act) { L.action(act.dataset.action, act); return; }
      const fav = e.target.closest('[data-fav]');
      if (fav) { L.toggleFav(fav.dataset.fav); return; }
    });

    document.addEventListener('keydown', (e) => {
      const inField = /^(INPUT|TEXTAREA)$/.test(document.activeElement?.tagName || '');
      const k = e.key;

      const ae = document.activeElement;
      const inLayerField = inField && ae && ae.closest && ae.closest('.layer');
      if (k === 'Escape') {
        if (inLayerField) { L.Layers.closeTop(); ae.blur(); e.preventDefault(); return; }
        if (inField) { ae.blur(); e.preventDefault(); return; }
        if (L.Layers.closeTop()) e.preventDefault();
        return;
      }
      if (k === 'Backspace' && !inField) {
        if (L.Layers.closeTop()) e.preventDefault();
        return;
      }
      if (inField) return;

      switch (k) {
        case 'ArrowRight': case 'ArrowDown': case 'ArrowLeft': case 'ArrowUp':
          F.move(k.replace('Arrow', '').toLowerCase()); e.preventDefault(); break;
        case 'Enter': case ' ': case 'NumpadEnter':
          F.activate(F.current); e.preventDefault(); break;
        case 'Home': case 'MediaHome':
          L.closeAllLayers(); F.set($$('#rows [data-focusable]')[0]); e.preventDefault(); break;
        case 'Menu': L.openModal('appDrawer'); e.preventDefault(); break;
        case 'MediaPlayPause': L.action('pip-toggle'); e.preventDefault(); break;
        case 'MediaTrackNext': L.action('channel-next'); e.preventDefault(); break;
        case 'MediaTrackPrevious': L.action('channel-prev'); e.preventDefault(); break;
        case 'F1': L.action('toggle-hud'); e.preventDefault(); break;
        case 'F2': L.action('edit-mode'); e.preventDefault(); break;
        case 'F3': L.action('screensaver'); e.preventDefault(); break;
        case '/': case 'k': L.openModal('searchModal'); e.preventDefault(); break;
        case 'm': L.action('mute'); e.preventDefault(); break;
        case 'n': L.action('night-light'); e.preventDefault(); break;
        case 'q': L.openModal('qrModal'); e.preventDefault(); break;
      }
    });

    window.addEventListener('resize', () => { if (F.current) F.paint(F.current); });
  }

  L.closeAllLayers = function () {
    L.Layers.stack.slice().forEach((id) => L.Layers.close(id));
  };

  /* ---------- 14. Başlat ---------- */
  L.boot = function () {
    L.applyTheme();
    L.renderRows();
    if (L.native.available) L.loadNativeApps();
    L.renderNotifs();
    L.updateNotifBadge();
    bindGlobal();
    setInterval(L.updateClock, 1000);
    // ilk odak
    setTimeout(() => {
      const first = $('#rows .card[data-focusable]');
      if (first) F.set(first, { instant: true });
    }, 120);
    document.addEventListener('DOMContentLoaded', () => {
      const f = $('#rows .card[data-focusable]');
      if (f && !F.current) F.set(f, { instant: true });
    });
  };

  /* ---------- Android kabuk entegrasyonu ---------- */
  window.__novaKey = function (name) {
    try {
      const ev = new KeyboardEvent('keydown', { key: name, code: name, bubbles: true, cancelable: true });
      document.dispatchEvent(ev);
    } catch (e) { /* yoksay */ }
  };

  window.__novaBack = function () {
    if (L.Layers.stack.length) { L.Layers.closeTop(); return 'closed'; }
    return 'exit';
  };

  window.__novaReady = function () {
    if (!L.native.available) return;
    L.loadNativeApps();
    const c = $('#appCount');
    if (c && L.native.apps.length) c.textContent = L.native.apps.length + ' cihaz uygulaması';
    if (document.getElementById('appDrawer').classList.contains('open')) L.renderApps();
  };

  window.addEventListener('DOMContentLoaded', L.boot);
})();