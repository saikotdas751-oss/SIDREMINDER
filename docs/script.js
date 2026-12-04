(function () {
  'use strict';

  var REPO = 'saikotdas751-oss/SIDREMINDER';
  var reduceMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  /* ---------- Translations ---------- */
  var T = {
    en: {
      'nav.features': 'Features', 'nav.routine': 'Routine', 'nav.install': 'Install', 'nav.faq': 'FAQ', 'nav.download': 'Download',
      'hero.badge': 'Free • Works offline • Android 11+',
      'hero.t1': 'Never miss', 'hero.t2': 'a single study session.',
      'hero.sub': 'SIDS REMINDER turns your daily routine into loud, reliable reminders – with notifications, snooze, and a voice that speaks in Bengali or English.',
      'hero.cta': 'Download APK', 'hero.how': 'How to install',
      'hero.meta': 'Latest build • free • no account needed',
      'hero.desktop': 'You are on a computer. Open this page on your Android phone to install the app.',
      'ph.next': 'NEXT REMINDER', 'ph.today': "TODAY'S PROGRESS", 'ph.on': 'Reminders ON',
      'st.1': 'daily routine tasks', 'st.2': 'motivation messages', 'st.3': 'voice languages', 'st.4': 'internet needed',
      'f.eyebrow': 'FEATURES', 'f.title': 'Built to keep you on schedule', 'f.sub': 'Everything runs on your phone. No login, no ads, no internet.',
      'f1.t': 'Reliable alarms', 'f1.d': 'Uses Android exact alarms when allowed, and comes back after reboot, update or time-zone change.',
      'f2.t': 'Bengali & English voice', 'f2.d': 'The reminder is spoken aloud. If a language is missing, the app explains it and falls back safely.',
      'f3.t': 'Snooze & complete', 'f3.d': 'Tap Complete, Snooze 5 or Snooze 10 right from the notification. Snooze schedules a real new reminder.',
      'f4.t': 'Fully editable routine', 'f4.d': 'Add, edit or delete tasks, change times, pick weekdays, write your own messages, restore defaults anytime.',
      'f5.t': 'Honest progress', 'f5.d': 'Daily percentage and a 7-day overview. Tasks are never completed automatically and old days are not faked.',
      'f6.t': '8-week motivation', 'f6.d': 'A new message, challenge and action every day for 8 weeks, all stored inside the app.',
      'f7.t': 'Midnight-safe sessions', 'f7.d': 'The 10:00 PM – 12:30 AM session is handled correctly across midnight.',
      'f8.t': 'Private by design', 'f8.d': 'Your routine and progress stay on your phone. No account, no tracking, no cloud.',
      'r.eyebrow': 'DEFAULT ROUTINE', 'r.title': 'A full study day, ready to go', 'r.sub': 'These are the built-in times. You can change every one of them in the app.',
      'd.title': 'Get SIDS REMINDER', 'd.sub': 'Free APK for Android 11 and newer.',
      'd.version': 'Version', 'd.size': 'Size', 'd.date': 'Released', 'd.dl': 'Downloads', 'd.all': 'All versions on GitHub →',
      'i.eyebrow': 'INSTALL', 'i.title': 'Install in 4 steps', 'i.sub': 'The app is not on Google Play, so Android asks for one extra permission.',
      'i1.t': 'Download', 'i1.d': 'Tap Download APK. If your browser warns that this type of file can be harmful, choose Download anyway.',
      'i2.t': 'Open the file', 'i2.d': 'Open SidsReminder.apk from your notifications or the Downloads folder.',
      'i3.t': 'Allow install', 'i3.d': 'If Android asks, allow your browser to "Install unknown apps", then go back and tap Install.',
      'i4.t': 'Set it up', 'i4.d': 'Open the app, allow notifications and exact alarms, then press Test notification and Test voice.',
      'tip.t': 'For the most reliable reminders',
      'tip.1': 'Allow notifications and exact alarms (Settings tab in the app).',
      'tip.2': 'Set the app\'s battery use to "Unrestricted" or "No restrictions".',
      'tip.3': 'If your phone has "Autostart", turn it on for SIDS REMINDER.',
      'tip.4': 'Install Bengali text-to-speech voice data if you want Bengali voice.',
      'tip.n': 'Some phone makers stop background apps, so no app can promise perfect timing on every phone.',
      'q.title': 'Questions, answered',
      'q1.q': 'Is it free? Does it need internet?', 'q1.a': 'It is completely free and works fully offline. There is no login, subscription or ads.',
      'q2.q': 'Is the APK safe to install?', 'q2.a': 'The app is built automatically from the public source code on GitHub, so you can read exactly what it does. It only asks for notification, alarm and restart permissions.',
      'q3.q': 'Why does Android show a warning?', 'q3.a': 'Android warns about every app installed outside Google Play. It is a normal message for APK files.',
      'q4.q': 'Bengali voice does not speak. Why?', 'q4.a': 'Your phone needs Bengali text-to-speech voice data. Open Settings in the app, see the voice status, and tap Install voice data. Until then the app speaks English.',
      'q5.q': 'Will reminders always arrive exactly on time?', 'q5.a': 'Very often yes, when exact alarms are allowed and battery limits are off. But some phones restrict background apps, so exact timing cannot be guaranteed everywhere.',
      'q6.q': 'Which Android versions work?', 'q6.a': 'Android 11 and newer, including Android 12, 13 and 14.',
      'ft.t': 'Made for focused students.'
    },
    bn: {
      'nav.features': 'ফিচার', 'nav.routine': 'রুটিন', 'nav.install': 'ইনস্টল', 'nav.faq': 'প্রশ্নোত্তর', 'nav.download': 'ডাউনলোড',
      'hero.badge': 'ফ্রি • অফলাইনে চলে • Android 11+',
      'hero.t1': 'একটাও পড়ার সেশন', 'hero.t2': 'আর মিস করবেন না।',
      'hero.sub': 'SIDS REMINDER আপনার দৈনিক রুটিনকে নির্ভরযোগ্য রিমাইন্ডারে বদলে দেয় – নোটিফিকেশন, স্নুজ এবং বাংলা বা ইংরেজিতে কথা বলা ভয়েস সহ।',
      'hero.cta': 'APK ডাউনলোড', 'hero.how': 'কীভাবে ইনস্টল করবেন',
      'hero.meta': 'সর্বশেষ বিল্ড • ফ্রি • অ্যাকাউন্ট লাগে না',
      'hero.desktop': 'আপনি কম্পিউটারে আছেন। অ্যাপ ইনস্টল করতে এই পেজটি আপনার Android ফোনে খুলুন।',
      'ph.next': 'পরবর্তী রিমাইন্ডার', 'ph.today': 'আজকের অগ্রগতি', 'ph.on': 'রিমাইন্ডার চালু',
      'st.1': 'দৈনিক রুটিন টাস্ক', 'st.2': 'অনুপ্রেরণার বার্তা', 'st.3': 'ভয়েস ভাষা', 'st.4': 'ইন্টারনেট লাগে',
      'f.eyebrow': 'ফিচার', 'f.title': 'আপনাকে সময়মতো রাখতে তৈরি', 'f.sub': 'সবকিছু আপনার ফোনেই চলে। লগইন নেই, বিজ্ঞাপন নেই, ইন্টারনেট লাগে না।',
      'f1.t': 'নির্ভরযোগ্য অ্যালার্ম', 'f1.d': 'অনুমতি থাকলে Android এক্স্যাক্ট অ্যালার্ম ব্যবহার করে, এবং রিবুট, আপডেট বা টাইম-জোন বদলের পরেও ফিরে আসে।',
      'f2.t': 'বাংলা ও ইংরেজি ভয়েস', 'f2.d': 'রিমাইন্ডার জোরে বলে শোনায়। কোনো ভাষা না থাকলে অ্যাপ কারণ জানায় এবং নিরাপদে বিকল্প ব্যবহার করে।',
      'f3.t': 'স্নুজ ও কমপ্লিট', 'f3.d': 'নোটিফিকেশন থেকেই Complete, ৫ বা ১০ মিনিট স্নুজ চাপুন। স্নুজ সত্যিকারের নতুন রিমাইন্ডার সেট করে।',
      'f4.t': 'সম্পূর্ণ এডিট করা যায়', 'f4.d': 'টাস্ক যোগ, এডিট বা মুছুন, সময় বদলান, বার বেছে নিন, নিজের বার্তা লিখুন, যেকোনো সময় ডিফল্ট ফিরিয়ে আনুন।',
      'f5.t': 'সৎ অগ্রগতি', 'f5.d': 'দৈনিক শতাংশ ও ৭ দিনের চিত্র। টাস্ক নিজে থেকে সম্পন্ন হয় না, আর পুরোনো দিনের ভুয়া হিসাব দেখানো হয় না।',
      'f6.t': '৮ সপ্তাহের অনুপ্রেরণা', 'f6.d': '৮ সপ্তাহ ধরে প্রতিদিন নতুন বার্তা, চ্যালেঞ্জ ও কাজ – সবই অ্যাপের ভেতরে।',
      'f7.t': 'মধ্যরাত-নিরাপদ সেশন', 'f7.d': 'রাত ১০:০০ থেকে ১২:৩০ পর্যন্ত সেশন মধ্যরাত পেরিয়েও সঠিকভাবে চলে।',
      'f8.t': 'গোপনীয়তা সুরক্ষিত', 'f8.d': 'আপনার রুটিন ও অগ্রগতি আপনার ফোনেই থাকে। অ্যাকাউন্ট নেই, ট্র্যাকিং নেই, ক্লাউড নেই।',
      'r.eyebrow': 'ডিফল্ট রুটিন', 'r.title': 'একটি পূর্ণ পড়ার দিন, প্রস্তুত', 'r.sub': 'এগুলো অ্যাপের ডিফল্ট সময়। অ্যাপে প্রতিটি সময় বদলাতে পারবেন।',
      'd.title': 'SIDS REMINDER নিন', 'd.sub': 'Android 11 ও নতুন সংস্করণের জন্য ফ্রি APK।',
      'd.version': 'সংস্করণ', 'd.size': 'সাইজ', 'd.date': 'প্রকাশ', 'd.dl': 'ডাউনলোড', 'd.all': 'GitHub-এ সব সংস্করণ →',
      'i.eyebrow': 'ইনস্টল', 'i.title': '৪ ধাপে ইনস্টল', 'i.sub': 'অ্যাপটি Google Play-তে নেই, তাই Android একটি অতিরিক্ত অনুমতি চাইবে।',
      'i1.t': 'ডাউনলোড', 'i1.d': 'APK ডাউনলোড চাপুন। ব্রাউজার ফাইলটি ক্ষতিকর হতে পারে বলে সতর্ক করলে "তবুও ডাউনলোড" বেছে নিন।',
      'i2.t': 'ফাইল খুলুন', 'i2.d': 'নোটিফিকেশন বা ডাউনলোড ফোল্ডার থেকে SidsReminder.apk খুলুন।',
      'i3.t': 'ইনস্টলের অনুমতি দিন', 'i3.d': 'Android চাইলে আপনার ব্রাউজারকে "অজানা অ্যাপ ইনস্টল" করার অনুমতি দিন, তারপর ফিরে এসে Install চাপুন।',
      'i4.t': 'সেট আপ করুন', 'i4.d': 'অ্যাপ খুলে নোটিফিকেশন ও এক্স্যাক্ট অ্যালার্মের অনুমতি দিন, তারপর Test notification ও Test voice চাপুন।',
      'tip.t': 'সবচেয়ে নির্ভরযোগ্য রিমাইন্ডারের জন্য',
      'tip.1': 'নোটিফিকেশন ও এক্স্যাক্ট অ্যালার্মের অনুমতি দিন (অ্যাপের Settings ট্যাব)।',
      'tip.2': 'অ্যাপের ব্যাটারি ব্যবহার "Unrestricted" বা "No restrictions" করুন।',
      'tip.3': 'ফোনে "Autostart" থাকলে SIDS REMINDER-এর জন্য চালু করুন।',
      'tip.4': 'বাংলা ভয়েস চাইলে বাংলা টেক্সট-টু-স্পিচ ভয়েস ডেটা ইনস্টল করুন।',
      'tip.n': 'কিছু ফোন কোম্পানি ব্যাকগ্রাউন্ড অ্যাপ বন্ধ করে দেয়, তাই কোনো অ্যাপই সব ফোনে নিখুঁত সময়ের নিশ্চয়তা দিতে পারে না।',
      'q.title': 'প্রশ্ন ও উত্তর',
      'q1.q': 'এটা কি ফ্রি? ইন্টারনেট লাগে?', 'q1.a': 'সম্পূর্ণ ফ্রি এবং পুরোপুরি অফলাইনে চলে। লগইন, সাবস্ক্রিপশন বা বিজ্ঞাপন নেই।',
      'q2.q': 'APK ইনস্টল করা কি নিরাপদ?', 'q2.a': 'অ্যাপটি GitHub-এর পাবলিক সোর্স কোড থেকে স্বয়ংক্রিয়ভাবে তৈরি হয়, তাই এটি ঠিক কী করে আপনি পড়ে দেখতে পারেন। এটি শুধু নোটিফিকেশন, অ্যালার্ম ও রিস্টার্টের অনুমতি চায়।',
      'q3.q': 'Android কেন সতর্কবার্তা দেখায়?', 'q3.a': 'Google Play-র বাইরে থেকে ইনস্টল করা প্রতিটি অ্যাপ নিয়েই Android সতর্ক করে। APK ফাইলের জন্য এটি স্বাভাবিক বার্তা।',
      'q4.q': 'বাংলা ভয়েস কথা বলছে না কেন?', 'q4.a': 'আপনার ফোনে বাংলা টেক্সট-টু-স্পিচ ভয়েস ডেটা লাগবে। অ্যাপের Settings-এ ভয়েস স্ট্যাটাস দেখে Install voice data চাপুন। ততদিন অ্যাপ ইংরেজিতে বলবে।',
      'q5.q': 'রিমাইন্ডার কি সবসময় ঠিক সময়ে আসবে?', 'q5.a': 'এক্স্যাক্ট অ্যালার্মের অনুমতি থাকলে এবং ব্যাটারি সীমা বন্ধ থাকলে বেশিরভাগ সময়ই আসে। তবে কিছু ফোন ব্যাকগ্রাউন্ড অ্যাপ সীমিত করে, তাই সব জায়গায় নিখুঁত সময়ের নিশ্চয়তা দেওয়া যায় না।',
      'q6.q': 'কোন Android সংস্করণে চলে?', 'q6.a': 'Android 11 ও তার পরের সব সংস্করণে, Android 12, 13 ও 14 সহ।',
      'ft.t': 'মনোযোগী শিক্ষার্থীদের জন্য তৈরি।'
    }
  };

  var lang = 'en';
  try { lang = localStorage.getItem('sids-lang') || ((navigator.language || '').toLowerCase().indexOf('bn') === 0 ? 'bn' : 'en'); } catch (e) {}

  function applyLang() {
    var dict = T[lang] || T.en;
    document.documentElement.lang = lang;
    document.querySelectorAll('[data-i18n]').forEach(function (el) {
      var k = el.getAttribute('data-i18n');
      if (dict[k] !== undefined) el.textContent = dict[k];
    });
    var btn = document.getElementById('langBtn');
    if (btn) btn.textContent = lang === 'en' ? 'বাংলা' : 'English';
    renderMeta();
  }

  document.getElementById('langBtn').addEventListener('click', function () {
    lang = lang === 'en' ? 'bn' : 'en';
    try { localStorage.setItem('sids-lang', lang); } catch (e) {}
    applyLang();
  });

  /* ---------- Mobile menu ---------- */
  var burger = document.getElementById('burger');
  var links = document.getElementById('links');
  burger.addEventListener('click', function () {
    var open = links.classList.toggle('open');
    burger.setAttribute('aria-expanded', open ? 'true' : 'false');
  });
  links.addEventListener('click', function (e) {
    if (e.target.tagName === 'A') { links.classList.remove('open'); burger.setAttribute('aria-expanded', 'false'); }
  });

  /* ---------- Routine data + timeline + live demo ---------- */
  var ROUTINE = [
    { s: 330, e: -1, t: 'Wake Up' },
    { s: 360, e: -1, t: 'Get Ready' },
    { s: 360, e: 570, t: 'Morning Reading' },
    { s: 570, e: 630, t: 'Break' },
    { s: 630, e: 780, t: 'Study Session 01' },
    { s: 780, e: 900, t: 'Break' },
    { s: 930, e: 1080, t: 'Study Session 02' },
    { s: 1080, e: 1170, t: 'Tuition' },
    { s: 1170, e: 1290, t: 'Study Session 03' },
    { s: 1290, e: 1320, t: 'Break' },
    { s: 1320, e: 30, t: 'Study Session 04' }
  ];

  function fmt(min) {
    min = ((min % 1440) + 1440) % 1440;
    var h = Math.floor(min / 60), m = min % 60;
    var ap = h < 12 ? 'AM' : 'PM';
    var h12 = h % 12 === 0 ? 12 : h % 12;
    return (h12 < 10 ? '0' : '') + h12 + ':' + (m < 10 ? '0' : '') + m + ' ' + ap;
  }
  function range(r) {
    if (r.e < 0) return fmt(r.s);
    return fmt(r.s) + ' – ' + fmt(r.e) + (r.e <= r.s ? ' (+1)' : '');
  }

  var timeline = document.getElementById('timeline');
  ROUTINE.forEach(function (r) {
    var li = document.createElement('li');
    var b = document.createElement('b'); b.textContent = r.t;
    var sp = document.createElement('span'); sp.textContent = range(r);
    li.appendChild(b); li.appendChild(sp);
    timeline.appendChild(li);
  });

  function minutesNow(d) { return d.getHours() * 60 + d.getMinutes() + d.getSeconds() / 60; }

  function markTimeline(d) {
    var nowMin = minutesNow(d);
    var items = timeline.children;
    ROUTINE.forEach(function (r, i) {
      var end = r.e < 0 ? r.s + 30 : (r.e <= r.s ? r.e + 1440 : r.e);
      var active = (nowMin >= r.s && nowMin < end) || (r.e >= 0 && r.e <= r.s && nowMin < r.e);
      var past = !active && nowMin >= end && !(r.e >= 0 && r.e <= r.s);
      items[i].className = active ? 'now' : (past ? 'past' : '');
    });
  }

  var elClock = document.getElementById('demoClock');
  var elDate = document.getElementById('demoDate');
  var elNext = document.getElementById('demoNext');
  var elCount = document.getElementById('demoCount');
  var elDone = document.getElementById('demoDone');
  var elRing = document.getElementById('demoRing');
  var DAYS = ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'];
  var MONTHS = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'];
  function pad(n) { return (n < 10 ? '0' : '') + n; }

  function tick() {
    var d = new Date();
    var h = d.getHours(), h12 = h % 12 === 0 ? 12 : h % 12;
    elClock.textContent = pad(h12) + ':' + pad(d.getMinutes()) + ':' + pad(d.getSeconds()) + ' ' + (h < 12 ? 'AM' : 'PM');
    elDate.textContent = DAYS[d.getDay()] + ', ' + d.getDate() + ' ' + MONTHS[d.getMonth()] + ' ' + d.getFullYear();

    // next reminder (today or tomorrow's first)
    var nowSec = d.getHours() * 3600 + d.getMinutes() * 60 + d.getSeconds();
    var best = null, bestIn = Infinity;
    ROUTINE.forEach(function (r) {
      var diff = r.s * 60 - nowSec;
      if (diff <= 0) diff += 86400;
      if (diff < bestIn) { bestIn = diff; best = r; }
    });
    elNext.textContent = best.t + ' • ' + fmt(best.s);
    var hh = Math.floor(bestIn / 3600), mm = Math.floor((bestIn % 3600) / 60), ss = bestIn % 60;
    elCount.textContent = (hh > 0 ? hh + 'h ' : '') + (hh > 0 || mm > 0 ? mm + 'm ' : '') + ss + 's';

    // demo progress: tasks already started today
    var started = ROUTINE.filter(function (r) { return r.s * 60 <= nowSec; }).length;
    elDone.textContent = started + ' / ' + ROUTINE.length;
    elRing.style.strokeDashoffset = String(113 - 113 * (started / ROUTINE.length));
    markTimeline(d);
  }
  tick();
  setInterval(tick, 1000);

  /* ---------- Latest release info from GitHub (graceful fallback) ---------- */
  var releaseInfo = null;
  function renderMeta() {
    var meta = document.getElementById('heroMeta');
    if (!meta) return;
    var dict = T[lang] || T.en;
    if (releaseInfo) {
      meta.textContent = releaseInfo.tag + ' • ' + releaseInfo.size + ' • ' + dict['hero.meta'].split(' • ').slice(1).join(' • ');
    } else {
      meta.textContent = dict['hero.meta'];
    }
  }

  function setText(id, text) { var el = document.getElementById(id); if (el) el.textContent = text; }

  fetch('https://api.github.com/repos/' + REPO + '/releases/latest', { headers: { 'Accept': 'application/vnd.github+json' } })
    .then(function (r) { if (!r.ok) throw new Error('HTTP ' + r.status); return r.json(); })
    .then(function (rel) {
      var asset = (rel.assets || []).filter(function (a) { return /\.apk$/i.test(a.name); })[0];
      if (!asset) return;
      var mb = (asset.size / 1048576).toFixed(1) + ' MB';
      var date = new Date(rel.published_at).toLocaleDateString(lang === 'bn' ? 'bn-BD' : 'en-GB', { day: 'numeric', month: 'short', year: 'numeric' });
      releaseInfo = { tag: rel.tag_name, size: mb };
      setText('fVersion', rel.tag_name);
      setText('fSize', mb);
      setText('fDate', date);
      setText('fCount', String(asset.download_count));
      ['dlHero', 'dlMain'].forEach(function (id) {
        var a = document.getElementById(id);
        if (a && asset.browser_download_url) a.href = asset.browser_download_url;
      });
      renderMeta();
    })
    .catch(function () { /* offline or rate-limited: the permanent "latest" link still works */ });

  /* ---------- Desktop notice ---------- */
  if (!/android/i.test(navigator.userAgent)) {
    var note = document.getElementById('platformNote');
    if (note) note.hidden = false;
  }

  /* ---------- Scroll reveal + counters ---------- */
  function countUp(el) {
    var target = parseInt(el.getAttribute('data-count'), 10) || 0;
    if (reduceMotion || target === 0) { el.textContent = String(target); return; }
    var start = null;
    function step(ts) {
      if (start === null) start = ts;
      var p = Math.min((ts - start) / 1100, 1);
      el.textContent = String(Math.round(target * (1 - Math.pow(1 - p, 3))));
      if (p < 1) requestAnimationFrame(step);
    }
    requestAnimationFrame(step);
  }

  if ('IntersectionObserver' in window) {
    var io = new IntersectionObserver(function (entries) {
      entries.forEach(function (en) {
        if (!en.isIntersecting) return;
        en.target.classList.add('in');
        en.target.querySelectorAll('[data-count]').forEach(countUp);
        io.unobserve(en.target);
      });
    }, { threshold: 0.15 });
    document.querySelectorAll('.reveal').forEach(function (el, i) {
      el.style.transitionDelay = (i % 4) * 80 + 'ms';
      io.observe(el);
    });
  } else {
    document.querySelectorAll('.reveal').forEach(function (el) { el.classList.add('in'); });
    document.querySelectorAll('[data-count]').forEach(countUp);
  }

  /* ---------- Feature card spotlight ---------- */
  document.querySelectorAll('.feat').forEach(function (card) {
    card.addEventListener('pointermove', function (e) {
      var r = card.getBoundingClientRect();
      card.style.setProperty('--mx', (e.clientX - r.left) + 'px');
      card.style.setProperty('--my', (e.clientY - r.top) + 'px');
    });
  });

  /* ---------- Phone tilt ---------- */
  var wrap = document.getElementById('phoneWrap');
  var phone = document.getElementById('phone');
  if (wrap && phone && !reduceMotion && window.matchMedia('(hover: hover)').matches) {
    wrap.addEventListener('pointermove', function (e) {
      var r = wrap.getBoundingClientRect();
      var x = (e.clientX - r.left) / r.width - 0.5;
      var y = (e.clientY - r.top) / r.height - 0.5;
      phone.style.transform = 'rotateY(' + (x * 16) + 'deg) rotateX(' + (-y * 12) + 'deg)';
    });
    wrap.addEventListener('pointerleave', function () { phone.style.transform = ''; });
  }

  /* ---------- Red ember particles ---------- */
  var canvas = document.getElementById('embers');
  if (canvas && !reduceMotion) {
    var ctx = canvas.getContext('2d');
    var W = 0, H = 0, dots = [];
    function resize() {
      var dpr = Math.min(window.devicePixelRatio || 1, 2);
      W = canvas.width = Math.floor(window.innerWidth * dpr);
      H = canvas.height = Math.floor(window.innerHeight * dpr);
      var count = Math.min(60, Math.floor(window.innerWidth / 22));
      dots = [];
      for (var i = 0; i < count; i++) {
        dots.push({
          x: Math.random() * W, y: Math.random() * H,
          r: (Math.random() * 1.8 + 0.6) * dpr,
          vy: -(Math.random() * 0.35 + 0.1) * dpr,
          vx: (Math.random() - 0.5) * 0.2 * dpr,
          a: Math.random() * 0.6 + 0.2
        });
      }
    }
    resize();
    window.addEventListener('resize', resize);
    var running = true;
    document.addEventListener('visibilitychange', function () {
      running = !document.hidden;
      if (running) requestAnimationFrame(draw);
    });
    function draw() {
      if (!running) return;
      ctx.clearRect(0, 0, W, H);
      for (var i = 0; i < dots.length; i++) {
        var p = dots[i];
        p.x += p.vx; p.y += p.vy;
        if (p.y < -10) { p.y = H + 10; p.x = Math.random() * W; }
        ctx.beginPath();
        ctx.fillStyle = 'rgba(255,40,70,' + p.a + ')';
        ctx.shadowColor = 'rgba(255,30,60,.9)';
        ctx.shadowBlur = 10;
        ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2);
        ctx.fill();
      }
      requestAnimationFrame(draw);
    }
    requestAnimationFrame(draw);
  }

  applyLang();
})();
