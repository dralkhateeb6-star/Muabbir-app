// One-time helper: renders icon and splash sources from the app's crescent-moon logo
// (same CSS as the header .moon) and the name in Amiri. Then: npx @capacitor/assets generate --android
const { chromium } = require('playwright');
const fs = require('fs');
const path = require('path');
const A = path.join(__dirname, '..', 'assets');
const F = path.join(__dirname, '..', 'web-extra', 'fonts');
const fontCss = fs.readFileSync(path.join(F, 'fonts.css'), 'utf8').replace(/https:\/\/localhost\/fonts\//g, 'file://' + F + '/');
const BG = 'radial-gradient(1200px 600px at 80% -10%,#2a2f63 0%,transparent 60%),radial-gradient(800px 500px at -10% 10%,#1e3a4a 0%,transparent 55%),#0f1226';
const moon = (d) => `<div style="width:${d}px;height:${d}px;border-radius:50%;box-shadow:inset -${d * 0.263}px ${d * 0.105}px 0 0 #e5c07b;transform:translate(-${d * 0.04}px,${d * 0.02}px) rotate(-20deg)"></div>`;
const page = (size, body, bg) => `<!doctype html><html dir="rtl"><head><style>${fontCss}
 html,body{margin:0;width:${size}px;height:${size}px;overflow:hidden;background:${bg};background-size:${size}px ${size}px}
 .c{width:100%;height:100%;display:flex;flex-direction:column;align-items:center;justify-content:center}
 h1{margin:${size * 0.02}px 0 0;font:700 ${size * 0.09}px 'Amiri',serif;color:#e5c07b}</style></head>
 <body><div class="c">${body}</div></body></html>`;
(async () => {
  const b = await chromium.launch();
  const jobs = [
    ['icon-only.png', 1024, moon(560), BG],
    ['icon-foreground.png', 1024, moon(440), 'transparent'],
    ['icon-background.png', 1024, '', BG],
    ['splash.png', 2732, moon(560) + '<h1>معبّر</h1>', BG],
  ];
  for (const [name, size, body, bg] of jobs) {
    const p = await b.newPage({ viewport: { width: size, height: size } });
    await p.setContent(page(size, body, bg));
    await p.evaluate(() => document.fonts.ready);
    await p.waitForTimeout(300);
    await p.screenshot({ path: path.join(A, name), omitBackground: bg === 'transparent' });
    await p.close();
  }
  await b.close();
})();
