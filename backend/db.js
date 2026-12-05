const path = require('path');
const { DatabaseSync } = require('node:sqlite');

const DB_PATH = path.join(__dirname, 'quickshop.db');
const db = new DatabaseSync(DB_PATH);

// Enable WAL mode for high-concurrency fast reads/writes
db.exec(`
  PRAGMA journal_mode = WAL;
  PRAGMA synchronous = NORMAL;
  PRAGMA foreign_keys = ON;

  CREATE TABLE IF NOT EXISTS users (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    password_hash TEXT NOT NULL,
    phone TEXT DEFAULT '',
    address TEXT DEFAULT '',
    city TEXT DEFAULT '',
    role TEXT DEFAULT 'customer',
    created_at INTEGER NOT NULL
  );

  CREATE TABLE IF NOT EXISTS products (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    category TEXT NOT NULL,
    price REAL NOT NULL,
    old_price REAL NOT NULL,
    rating REAL DEFAULT 4.8,
    review_count INTEGER DEFAULT 1,
    description TEXT DEFAULT '',
    image_url TEXT DEFAULT '',
    in_stock INTEGER DEFAULT 1,
    sizes_json TEXT DEFAULT '["Standard"]',
    colors_json TEXT DEFAULT '["Default"]',
    created_at INTEGER NOT NULL
  );

  CREATE TABLE IF NOT EXISTS orders (
    order_id TEXT PRIMARY KEY,
    user_id TEXT DEFAULT '',
    order_date TEXT NOT NULL,
    created_at INTEGER NOT NULL,
    customer_name TEXT NOT NULL,
    phone_number TEXT NOT NULL,
    address TEXT NOT NULL,
    city TEXT NOT NULL,
    items_json TEXT NOT NULL,
    subtotal REAL NOT NULL,
    discount REAL NOT NULL,
    delivery_fee REAL NOT NULL,
    total_amount REAL NOT NULL,
    payment_method TEXT NOT NULL,
    status TEXT DEFAULT 'Processing'
  );

  CREATE TABLE IF NOT EXISTS notifications (
    id TEXT PRIMARY KEY,
    user_id TEXT DEFAULT '',
    title TEXT NOT NULL,
    message TEXT NOT NULL,
    timestamp TEXT NOT NULL,
    type TEXT DEFAULT 'system',
    reference_id TEXT DEFAULT '',
    is_read INTEGER DEFAULT 0,
    created_at INTEGER NOT NULL
  );

  CREATE TABLE IF NOT EXISTS reviews (
    id TEXT PRIMARY KEY,
    product_id TEXT NOT NULL,
    user_name TEXT NOT NULL,
    rating REAL NOT NULL,
    comment TEXT NOT NULL,
    date TEXT NOT NULL,
    created_at INTEGER NOT NULL
  );

  CREATE INDEX IF NOT EXISTS idx_products_category ON products(category);
  CREATE INDEX IF NOT EXISTS idx_orders_created ON orders(created_at DESC);
  CREATE INDEX IF NOT EXISTS idx_orders_user ON orders(user_id);
  CREATE INDEX IF NOT EXISTS idx_reviews_product ON reviews(product_id);
  CREATE INDEX IF NOT EXISTS idx_notifications_created ON notifications(created_at DESC);
`);

// Seed initial 16 products with real product photos (upsert so existing DB upgrades cleanly)
const insertSeed = db.prepare(`
  INSERT OR REPLACE INTO products (id, name, category, price, old_price, rating, review_count, description, image_url, in_stock, sizes_json, colors_json, created_at)
  VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
`);

const IMG_BASE = process.env.PUBLIC_URL || 'http://127.0.0.1:3000';
const now = Date.now();
const seedProducts = [
  ['p1', 'Sony WH-1000XM5 ANC Headphones', 'electronics', 89500, 105000, 4.9, 342,
    'Industry-leading active noise canceling with 8 microphones and up to 30 hours battery life.',
    `${IMG_BASE}/images/p1.jpg`, 1,
    JSON.stringify(['Standard']), JSON.stringify(['Midnight Black', 'Silver', 'Navy Blue']), now - 16000],
  ['p2', 'Apple Watch Series 9 GPS 45mm', 'electronics', 125000, 142000, 4.8, 512,
    'S9 SiP chip, Always-On Retina display, double tap gesture, ECG and blood oxygen tracking.',
    `${IMG_BASE}/images/p2.jpg`, 1,
    JSON.stringify(['41mm', '45mm']), JSON.stringify(['Space Gray', 'Starlight', 'Midnight']), now - 15000],
  ['p3', 'MacBook Air M3 13-inch Laptop', 'electronics', 365000, 399000, 4.9, 218,
    'Ultra-thin aluminum laptop powered by Apple M3 chip with 18-hour battery life and Liquid Retina display.',
    `${IMG_BASE}/images/p3.jpg`, 1,
    JSON.stringify(['256GB', '512GB']), JSON.stringify(['Midnight', 'Space Gray', 'Silver']), now - 14000],
  ['p4', 'Canon EOS R50 Mirrorless Camera', 'electronics', 245000, 275000, 4.8, 129,
    '24.2MP APS-C CMOS sensor with 4K video recording and Dual Pixel CMOS AF II for crisp photography.',
    `${IMG_BASE}/images/p4.jpg`, 1,
    JSON.stringify(['Body Only', 'With 18-45mm Kit']), JSON.stringify(['Black', 'White']), now - 13000],
  ['p5', 'Nike Air Zoom Pegasus 40', 'footwear', 38500, 46000, 4.7, 189,
    'Springy ride for every run with Nike React foam, dual Zoom Air units, and breathable mesh upper.',
    `${IMG_BASE}/images/p5.jpg`, 1,
    JSON.stringify(['US 8', 'US 9', 'US 10', 'US 11']), JSON.stringify(['Crimson Red', 'Pure White', 'Stealth Black']), now - 12000],
  ['p6', 'Adidas Ultraboost Light Running Shoes', 'footwear', 44900, 52000, 4.8, 264,
    'Lightweight BOOST cushioning with Primeknit+ upper and Continental rubber outsole for all-day grip.',
    `${IMG_BASE}/images/p6.jpg`, 1,
    JSON.stringify(['US 7', 'US 8', 'US 9', 'US 10']), JSON.stringify(['Volt Green', 'Core Black', 'Cloud White']), now - 11000],
  ['p7', 'Classic Leather Chelsea Boots', 'footwear', 21500, 26000, 4.6, 94,
    'Handcrafted genuine leather boots with elastic side panels and cushioned anti-slip sole.',
    `${IMG_BASE}/images/p7.jpg`, 1,
    JSON.stringify(['EU 40', 'EU 41', 'EU 42', 'EU 43']), JSON.stringify(['Espresso Brown', 'Jet Black']), now - 10000],
  ['p8', 'Organic Cotton Premium Crew T-Shirt', 'fashion', 4800, 6500, 4.6, 88,
    '100% GOTS certified combed organic cotton. Breathable, pre-shrunk fabric with reinforced seams.',
    `${IMG_BASE}/images/p8.jpg`, 1,
    JSON.stringify(['S', 'M', 'L', 'XL', 'XXL']), JSON.stringify(['Pure White', 'Sage Green', 'Charcoal']), now - 9000],
  ['p9', 'North Face Explorer Backpack 30L', 'fashion', 24500, 29900, 4.9, 210,
    'Water-repellent travel backpack with padded 16-inch laptop sleeve and ergonomic mesh back panel.',
    `${IMG_BASE}/images/p9.jpg`, 1,
    JSON.stringify(['30 Liters']), JSON.stringify(['Classic Black', 'Olive', 'Navy']), now - 8000],
  ['p10', 'Ray-Ban Classic Aviator Sunglasses', 'fashion', 32000, 38500, 4.8, 175,
    'Polarized UV400 green crystal lenses with lightweight gold metal frame and leather carrying case.',
    `${IMG_BASE}/images/p10.jpg`, 1,
    JSON.stringify(['55mm', '58mm']), JSON.stringify(['Gold / Green', 'Matte Black']), now - 7000],
  ['p11', 'Artisan Roasted Arabica Coffee Beans (1kg)', 'grocery', 6200, 7500, 4.9, 430,
    'Single-origin high-altitude Arabica beans from Sri Lanka central highlands with dark chocolate notes.',
    `${IMG_BASE}/images/p11.jpg`, 1,
    JSON.stringify(['500g', '1kg']), JSON.stringify(['Whole Bean', 'Ground Medium', 'Ground Fine']), now - 6000],
  ['p12', 'Pure Ceylon Organic Green Tea Tin (250g)', 'grocery', 3400, 4200, 4.8, 198,
    'Hand-picked young highland tea leaves rich in antioxidants, packed fresh in an airtight gold tin.',
    `${IMG_BASE}/images/p12.jpg`, 1,
    JSON.stringify(['100g', '250g']), JSON.stringify(['Loose Leaf', 'Pyramid Bags']), now - 5000],
  ['p13', 'Chanel Bleu De Chanel Eau De Parfum', 'beauty', 52000, 59000, 4.8, 145,
    'Aromatic woody fragrance blending fresh citrus with cedar and New Caledonian sandalwood.',
    `${IMG_BASE}/images/p13.jpg`, 1,
    JSON.stringify(['50ml', '100ml']), JSON.stringify(['Original EDP']), now - 4000],
  ['p14', 'Vitamin C Glow Hydrating Face Serum', 'beauty', 7800, 9500, 4.7, 260,
    'Dermatologist-tested 15% Vitamin C + Hyaluronic Acid serum for radiant, deeply hydrated skin.',
    `${IMG_BASE}/images/p14.jpg`, 1,
    JSON.stringify(['30ml', '50ml']), JSON.stringify(['Standard']), now - 3000],
  ['p15', 'Minimalist Ceramic Table Lamp Set', 'home', 14500, 18000, 4.8, 76,
    'Warm ambient LED ceramic bedside lamp paired with linen shade for modern living spaces.',
    `${IMG_BASE}/images/p15.jpg`, 1,
    JSON.stringify(['Standard']), JSON.stringify(['Warm Ivory', 'Matte Sand', 'Charcoal']), now - 2000],
  ['p16', 'Scandinavian Accent Armchair', 'home', 68500, 79000, 4.9, 63,
    'Solid teak wood frame with plush woven linen cushions crafted for comfort and timeless style.',
    `${IMG_BASE}/images/p16.jpg`, 1,
    JSON.stringify(['Single Seater']), JSON.stringify(['Cream Linen', 'Olive Green', 'Slate Gray']), now - 1000]
];

for (const p of seedProducts) {
  insertSeed.run(...p);
}

// Seed initial reviews into SQLite if empty
const revCount = db.prepare('SELECT COUNT(*) AS cnt FROM reviews').get().cnt;
if (revCount === 0) {
  const insRev = db.prepare(`
    INSERT INTO reviews (id, product_id, user_name, rating, comment, date, created_at)
    VALUES (?, ?, ?, ?, ?, ?, ?)
  `);
  insRev.run('r1', 'p1', 'Nimal Silva', 5.0, 'Best noise cancellation I have ever experienced! Extremely comfortable.', '18 Oct 2026', now - 3000);
  insRev.run('r2', 'p1', 'Dilshan R.', 4.8, 'Crisp audio and battery lasts easily 2 days. Highly recommended!', '12 Oct 2026', now - 2000);
  insRev.run('r3', 'p2', 'Sanjeewa K.', 5.0, 'The double tap gesture is super handy. Screen is vibrant outdoors.', '15 Oct 2026', now - 1000);
}

// Seed initial promo notification into SQLite if empty
const notifCount = db.prepare('SELECT COUNT(*) AS cnt FROM notifications').get().cnt;
if (notifCount === 0) {
  db.prepare(`
    INSERT INTO notifications (id, user_id, title, message, timestamp, type, reference_id, is_read, created_at)
    VALUES (?, '', ?, ?, ?, ?, ?, 0, ?)
  `).run(
    'notif_promo_save15',
    '15% OFF Flash Offer',
    'Use coupon code SAVE15 in your cart to enjoy 15% off your order!',
    new Date().toLocaleDateString('en-GB', { day: '2-digit', month: 'short' }),
    'promo',
    'SAVE15',
    now
  );
}

module.exports = { db };
