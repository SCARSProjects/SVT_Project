import fs from 'fs';
import path from 'path';
import { createClient } from '@libsql/client';

try { process.loadEnvFile(); } catch {}

const db = createClient({
  url: process.env.DATABASE_URL || 'file:./data/shop.db',
  authToken: process.env.DATABASE_AUTH_TOKEN,
});

const SEARCH_OVERRIDES = {
  // Categories
  'electronics': 'consumer electronics smartphone laptop',
  'fashion': 'fashion clothing store',
  'home-kitchen': 'kitchen cookware modern',
  'beauty-health': 'skincare cosmetic bottle',
  'groceries': 'grocery food grains',
  'sports-outdoor': 'sports equipment dumbbell',

  // Electronics
  'wireless-bluetooth-earbuds': 'wireless earbuds charging case',
  '43-inch-4k-smart-tv': 'lcd television screen',
  'fast-charging-power-bank-20000mah': 'portable power bank charger usb',
  'mechanical-gaming-keyboard': 'mechanical gaming keyboard rgb',
  'smartwatch-with-heart-rate-monitor': 'smartwatch fitness watch',
  'portable-bluetooth-speaker': 'portable bluetooth speaker',

  // Fashion
  'men-s-slim-fit-cotton-shirt': 'mens dress cotton shirt folded',
  'women-s-embroidered-kurti': 'salwar kameez',
  'unisex-canvas-sneakers': 'canvas sneakers shoes',
  'leather-wallet': 'brown leather bifold wallet',
  'kids-graphic-t-shirt-set': 'cotton t-shirt kids',
  'classic-denim-jacket': 'blue denim jean jacket',

  // Home & Kitchen
  'non-stick-cookware-set-5-piece-': 'cookware pots pans set',
  'electric-rice-cooker-1-8l': 'electric rice cooker',
  'memory-foam-pillow-set-of-2-': 'white bed pillow cushion',
  'led-table-lamp': 'modern desk table lamp',
  '4-seater-dining-table-set': 'wooden dining table chairs',
  'stainless-steel-vacuum-flask': 'stainless steel thermos vacuum flask',

  // Beauty & Health
  'vitamin-c-brightening-serum': 'dropper bottle',
  'herbal-hair-oil-200ml': 'coconut oil bottle',
  'electric-toothbrush': 'electric toothbrush',
  'digital-body-weight-scale': 'digital bathroom weight scale',
  'sunscreen-spf-50-': 'sunscreen bottle',
  'aromatherapy-diffuser': 'essential oil aroma diffuser',

  // Groceries
  'premium-basmati-rice-5kg': 'basmati rice grains bowl',
  'pure-mustard-oil-1l': 'mustard oil bottle',
  'organic-honey-500g': 'glass jar honey',
  'mixed-dry-fruits-pack-1kg': 'mixed nuts almonds cashews raisins',
  'green-tea-bags-100pcs-': 'green tea bag cup',
  'whole-wheat-flour-5kg': 'wheat flour bowl',

  // Sports & Outdoor
  'yoga-mat-with-carry-strap': 'rolled yoga mat',
  'adjustable-dumbbell-set': 'dumbbells gym weights',
  '2-person-camping-tent': 'camping tent outdoor',
  'cycling-helmet': 'bicycle cycling helmet',
  'football-size-5': 'soccer football ball',
  'trekking-backpack-40l': 'hiking trekking backpack',
};

async function searchWikimediaImage(query) {
  const url =
    'https://commons.wikimedia.org/w/api.php?' +
    new URLSearchParams({
      action: 'query',
      generator: 'search',
      gsrnamespace: '6',
      gsrsearch: `${query} filetype:bitmap`,
      gsrlimit: '5',
      prop: 'imageinfo',
      iiprop: 'url|mime',
      iiurlwidth: '600',
      format: 'json',
    });

  const res = await fetch(url, {
    headers: { 'User-Agent': 'ShopMartSVT/1.0 (https://github.com/SCARSProjects/SVT_Project)' },
  });
  if (!res.ok) throw new Error(`Wikimedia API HTTP ${res.status}`);
  const data = await res.json();
  const pages = data?.query?.pages ? Object.values(data.query.pages) : [];

  for (const page of pages) {
    const info = page?.imageinfo?.[0];
    if (!info) continue;
    const mime = info.mime || '';
    if (mime === 'image/jpeg' || mime === 'image/png' || mime === 'image/webp') {
      return info.thumburl || info.url;
    }
  }
  return null;
}

async function downloadImage(url, destPath) {
  const res = await fetch(url, {
    headers: { 'User-Agent': 'ShopMartSVT/1.0 (https://github.com/SCARSProjects/SVT_Project)' },
  });
  if (!res.ok) throw new Error(`Image download failed ${res.status} for ${url}`);
  const buf = Buffer.from(await res.arrayBuffer());
  fs.mkdirSync(path.dirname(destPath), { recursive: true });
  fs.writeFileSync(destPath, buf);
}

async function main() {
  const cats = (await db.execute('SELECT id, name, slug FROM categories')).rows;
  for (const cat of cats) {
    const slug = String(cat.slug);
    const localRel = `/images/categories/${slug}.jpg`;
    const localAbs = path.join(process.cwd(), 'public', localRel);
    if (fs.existsSync(localAbs)) continue;
    const query = SEARCH_OVERRIDES[slug] || String(cat.name);
    const imgUrl = await searchWikimediaImage(query);
    if (!imgUrl) {
      console.warn(`[WARN] No image found for category: ${cat.name}`);
      continue;
    }
    await downloadImage(imgUrl, localAbs);
    await db.execute({ sql: 'UPDATE categories SET image = ? WHERE id = ?', args: [localRel, cat.id] });
    console.log(`[Category] ${cat.name} -> ${localRel}`);
  }

  const prods = (await db.execute('SELECT id, name FROM products')).rows;
  for (const prod of prods) {
    const slug = String(prod.name).toLowerCase().replace(/[^a-z0-9]+/g, '-');
    const localRel = `/images/products/${slug}.jpg`;
    const localAbs = path.join(process.cwd(), 'public', localRel);
    if (fs.existsSync(localAbs)) continue;
    const query = SEARCH_OVERRIDES[slug] || String(prod.name);
    const imgUrl = await searchWikimediaImage(query);
    if (!imgUrl) {
      console.warn(`[WARN] No image found for product: ${prod.name} (${slug})`);
      continue;
    }
    await downloadImage(imgUrl, localAbs);
    await db.execute({ sql: 'UPDATE products SET images = ? WHERE id = ?', args: [localRel, prod.id] });
    console.log(`[Product] ${prod.name} -> ${localRel}`);
  }

  console.log('\nAll product and category images updated!');
}

main().catch((err) => {
  console.error(err);
  process.exit(1);
});
