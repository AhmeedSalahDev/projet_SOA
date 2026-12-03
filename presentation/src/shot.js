const { chromium } = require('playwright');
const idx = require('./html/index.json');
(async () => {
  const b = await chromium.launch();
  const pg = await b.newPage({ deviceScaleFactor: 2, viewport: { width: 1700, height: 1000 } });
  const sizes = {};
  for (const [k, f] of Object.entries(idx)) {
    await pg.goto('file://' + f);
    const el = await pg.$('#w'); const bb = await el.boundingBox();
    await el.screenshot({ path: `img/${k}.png`, omitBackground: true });
    sizes[k] = [Math.round(bb.width), Math.round(bb.height)];
  }
  require('fs').writeFileSync('img/sizes.json', JSON.stringify(sizes, null, 1));
  await b.close();
})();
