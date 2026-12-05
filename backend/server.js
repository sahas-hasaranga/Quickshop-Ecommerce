const fs = require('fs');
const path = require('path');
const Fastify = require('fastify');
const cors = require('@fastify/cors');
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const { db } = require('./db');

const PORT = process.env.PORT || 3000;
const JWT_SECRET = process.env.JWT_SECRET || 'quickshop_super_secret_key_change_in_prod';

const app = Fastify({ logger: true });

app.register(cors, { origin: true });

// Serve real product photos locally from backend/public/images/
app.get('/images/:filename', async (request, reply) => {
  const safeName = path.basename(request.params.filename || '');
  const filePath = path.join(__dirname, 'public', 'images', safeName);
  if (!fs.existsSync(filePath)) {
    return reply.code(404).send({ error: 'Image not found' });
  }
  reply.header('Content-Type', 'image/jpeg');
  reply.header('Cache-Control', 'public, max-age=86400');
  return fs.readFileSync(filePath);
});

function formatUser(row) {
  if (!row) return null;
  return {
    id: row.id,
    name: row.name,
    email: row.email,
    phone: row.phone || '',
    address: row.address || '',
    city: row.city || '',
    role: row.role || 'customer'
  };
}

function formatProduct(row) {
  return {
    id: row.id,
    name: row.name,
    category: row.category,
    price: row.price,
    oldPrice: row.old_price,
    rating: row.rating,
    reviewCount: row.review_count,
    description: row.description,
    imageUrl: row.image_url || '',
    inStock: Boolean(row.in_stock),
    sizes: JSON.parse(row.sizes_json || '["Standard"]'),
    colors: JSON.parse(row.colors_json || '["Default"]')
  };
}

function formatOrder(row) {
  return {
    orderId: row.order_id,
    userId: row.user_id || '',
    orderDate: row.order_date,
    createdAt: row.created_at,
    customerName: row.customer_name,
    phoneNumber: row.phone_number,
    address: row.address,
    city: row.city,
    items: JSON.parse(row.items_json || '[]'),
    subtotal: row.subtotal,
    discount: row.discount,
    deliveryFee: row.delivery_fee,
    totalAmount: row.total_amount,
    paymentMethod: row.payment_method,
    status: row.status
  };
}

function getAuthUser(request) {
  const header = request.headers.authorization || '';
  if (!header.startsWith('Bearer ')) return null;
  try {
    return jwt.verify(header.slice(7), JWT_SECRET);
  } catch {
    return null;
  }
}

function createNotification(userId, title, message, type, referenceId) {
  const id = 'notif_' + Date.now() + '_' + Math.floor(Math.random() * 1000);
  const ts = new Date().toLocaleString('en-GB', { day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit' });
  db.prepare(`
    INSERT INTO notifications (id, user_id, title, message, timestamp, type, reference_id, is_read, created_at)
    VALUES (?, ?, ?, ?, ?, ?, ?, 0, ?)
  `).run(id, userId || '', title, message, ts, type || 'system', referenceId || '', Date.now());
}

// Health check
app.get('/api/health', async () => {
  const productsCount = db.prepare('SELECT COUNT(*) AS cnt FROM products').get().cnt;
  const usersCount = db.prepare('SELECT COUNT(*) AS cnt FROM users').get().cnt;
  const ordersCount = db.prepare('SELECT COUNT(*) AS cnt FROM orders').get().cnt;
  const reviewsCount = db.prepare('SELECT COUNT(*) AS cnt FROM reviews').get().cnt;
  return { status: 'ok', database: 'sqlite-wal', productsCount, usersCount, ordersCount, reviewsCount };
});

// ================= AUTH & USERS =================
app.post('/api/auth/register', async (request, reply) => {
  const { name, email, phone = '', address = '', city = '', password } = request.body || {};
  if (!name || !email || !password || password.length < 6) {
    return reply.code(400).send({ error: 'Name, email, and password (min 6 chars) are required' });
  }

  const normalizedEmail = email.trim().toLowerCase();
  const existing = db.prepare('SELECT id FROM users WHERE email = ?').get(normalizedEmail);
  if (existing) {
    return reply.code(409).send({ error: 'An account with this email already exists' });
  }

  const id = 'usr_' + Date.now();
  const passwordHash = bcrypt.hashSync(password, 10);
  db.prepare(`
    INSERT INTO users (id, name, email, password_hash, phone, address, city, role, created_at)
    VALUES (?, ?, ?, ?, ?, ?, ?, 'customer', ?)
  `).run(id, name.trim(), normalizedEmail, passwordHash, phone.trim(), address.trim(), city.trim(), Date.now());

  const user = formatUser(db.prepare('SELECT * FROM users WHERE id = ?').get(id));
  createNotification(user.id, 'Welcome to QuickShop!', `Hi ${user.name}, your account is ready. Happy shopping!`, 'system', '');
  const token = jwt.sign({ id: user.id, email: user.email, role: user.role }, JWT_SECRET, { expiresIn: '30d' });
  return reply.code(201).send({ token, user });
});

app.post('/api/auth/login', async (request, reply) => {
  const { email, password } = request.body || {};
  if (!email || !password) {
    return reply.code(400).send({ error: 'Email and password are required' });
  }

  const normalizedEmail = email.trim().toLowerCase();
  const row = db.prepare('SELECT * FROM users WHERE email = ?').get(normalizedEmail);
  if (!row || !bcrypt.compareSync(password, row.password_hash)) {
    return reply.code(401).send({ error: 'Invalid email or password' });
  }

  const user = formatUser(row);
  const token = jwt.sign({ id: user.id, email: user.email, role: user.role }, JWT_SECRET, { expiresIn: '30d' });
  return { token, user };
});

app.get('/api/users/me', async (request, reply) => {
  const payload = getAuthUser(request);
  if (!payload) return reply.code(401).send({ error: 'Unauthorized' });
  const row = db.prepare('SELECT * FROM users WHERE id = ?').get(payload.id);
  if (!row) return reply.code(404).send({ error: 'User not found' });
  return { user: formatUser(row) };
});

app.put('/api/users/me', async (request, reply) => {
  const payload = getAuthUser(request);
  if (!payload) return reply.code(401).send({ error: 'Unauthorized' });

  const { name, phone = '', address = '', city = '' } = request.body || {};
  if (!name || !name.trim()) {
    return reply.code(400).send({ error: 'Name is required' });
  }

  db.prepare('UPDATE users SET name = ?, phone = ?, address = ?, city = ? WHERE id = ?')
    .run(name.trim(), phone.trim(), address.trim(), city.trim(), payload.id);

  const row = db.prepare('SELECT * FROM users WHERE id = ?').get(payload.id);
  return { user: formatUser(row) };
});

// ================= PRODUCTS =================
app.get('/api/products', async (request) => {
  const { category, search } = request.query || {};
  let rows;
  if (category && category !== 'all') {
    rows = db.prepare('SELECT * FROM products WHERE LOWER(category) = LOWER(?) ORDER BY created_at DESC').all(category);
  } else {
    rows = db.prepare('SELECT * FROM products ORDER BY created_at DESC').all();
  }

  let list = rows.map(formatProduct);
  if (search && search.trim()) {
    const q = search.trim().toLowerCase();
    list = list.filter(p =>
      p.name.toLowerCase().includes(q) ||
      p.category.toLowerCase().includes(q) ||
      p.description.toLowerCase().includes(q)
    );
  }
  return { products: list };
});

app.post('/api/products', async (request, reply) => {
  const p = request.body || {};
  if (!p.name || !p.category || typeof p.price !== 'number') {
    return reply.code(400).send({ error: 'name, category, and numeric price are required' });
  }

  const id = p.id || ('prod_' + Date.now());
  db.prepare(`
    INSERT OR REPLACE INTO products (id, name, category, price, old_price, rating, review_count, description, image_url, in_stock, sizes_json, colors_json, created_at)
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
  `).run(
    id,
    p.name,
    p.category,
    p.price,
    p.oldPrice || p.price,
    p.rating || 5.0,
    p.reviewCount || 1,
    p.description || '',
    p.imageUrl || '',
    p.inStock === false ? 0 : 1,
    JSON.stringify(p.sizes || ['Standard']),
    JSON.stringify(p.colors || ['Default']),
    Date.now()
  );

  const created = formatProduct(db.prepare('SELECT * FROM products WHERE id = ?').get(id));
  return reply.code(201).send({ product: created });
});

app.delete('/api/products/:id', async (request) => {
  db.prepare('DELETE FROM products WHERE id = ?').run(request.params.id);
  return { deleted: true };
});

// ================= ORDERS =================
app.get('/api/orders', async () => {
  const rows = db.prepare('SELECT * FROM orders ORDER BY created_at DESC').all();
  return { orders: rows.map(formatOrder) };
});

app.post('/api/orders', async (request, reply) => {
  const o = request.body || {};
  if (!o.orderId || !o.customerName || !o.phoneNumber || !o.address) {
    return reply.code(400).send({ error: 'Missing required order fields' });
  }

  db.prepare(`
    INSERT OR REPLACE INTO orders (order_id, user_id, order_date, created_at, customer_name, phone_number, address, city, items_json, subtotal, discount, delivery_fee, total_amount, payment_method, status)
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
  `).run(
    o.orderId,
    o.userId || '',
    o.orderDate || new Date().toLocaleString(),
    o.createdAt || Date.now(),
    o.customerName,
    o.phoneNumber,
    o.address,
    o.city || '',
    JSON.stringify(o.items || []),
    o.subtotal || 0,
    o.discount || 0,
    o.deliveryFee || 0,
    o.totalAmount || 0,
    o.paymentMethod || 'Cash on Delivery',
    o.status || 'Processing'
  );

  const created = formatOrder(db.prepare('SELECT * FROM orders WHERE order_id = ?').get(o.orderId));
  createNotification(
    created.userId,
    `Order Confirmed (#${created.orderId})`,
    `Your order of Rs. ${Math.round(created.totalAmount).toLocaleString()} (${created.paymentMethod}) is now Processing.`,
    'order',
    created.orderId
  );
  return reply.code(201).send({ order: created });
});

app.patch('/api/orders/:orderId/status', async (request, reply) => {
  const { status } = request.body || {};
  if (!status) return reply.code(400).send({ error: 'status is required' });

  db.prepare('UPDATE orders SET status = ? WHERE order_id = ?').run(status, request.params.orderId);
  const row = db.prepare('SELECT * FROM orders WHERE order_id = ?').get(request.params.orderId);
  if (!row) return reply.code(404).send({ error: 'Order not found' });

  const updated = formatOrder(row);
  createNotification(
    updated.userId,
    `Order #${updated.orderId} Updated`,
    `Your order status is now: ${status}`,
    'order',
    updated.orderId
  );
  return { order: updated };
});

// ================= REVIEWS =================
app.get('/api/products/:productId/reviews', async (request) => {
  const rows = db.prepare('SELECT * FROM reviews WHERE product_id = ? ORDER BY created_at DESC').all(request.params.productId);
  const reviews = rows.map(r => ({
    id: r.id,
    productId: r.product_id,
    userName: r.user_name,
    rating: r.rating,
    comment: r.comment,
    date: r.date
  }));
  return { reviews };
});

app.post('/api/products/:productId/reviews', async (request, reply) => {
  const { userName, rating, comment } = request.body || {};
  if (!userName || !comment) {
    return reply.code(400).send({ error: 'userName and comment are required' });
  }
  const id = 'rev_' + Date.now();
  const date = new Date().toLocaleDateString('en-GB', { day: '2-digit', month: 'short', year: 'numeric' });
  db.prepare(`
    INSERT INTO reviews (id, product_id, user_name, rating, comment, date, created_at)
    VALUES (?, ?, ?, ?, ?, ?, ?)
  `).run(id, request.params.productId, userName.trim(), Number(rating) || 5.0, comment.trim(), date, Date.now());

  // Recalculate product rating & review count in DB
  const stats = db.prepare('SELECT AVG(rating) AS avgRating, COUNT(*) AS cnt FROM reviews WHERE product_id = ?').get(request.params.productId);
  if (stats && stats.cnt > 0) {
    db.prepare('UPDATE products SET rating = ?, review_count = ? WHERE id = ?')
      .run(Math.round(stats.avgRating * 10) / 10, stats.cnt, request.params.productId);
  }

  return reply.code(201).send({
    review: { id, productId: request.params.productId, userName: userName.trim(), rating: Number(rating) || 5.0, comment: comment.trim(), date }
  });
});

// ================= NOTIFICATIONS =================
app.get('/api/notifications', async () => {
  const rows = db.prepare('SELECT * FROM notifications ORDER BY created_at DESC LIMIT 50').all();
  const notifications = rows.map(n => ({
    id: n.id,
    title: n.title,
    message: n.message,
    timestamp: n.timestamp,
    type: n.type,
    referenceId: n.reference_id,
    read: Boolean(n.is_read)
  }));
  return { notifications };
});

app.patch('/api/notifications/:id/read', async (request) => {
  db.prepare('UPDATE notifications SET is_read = 1 WHERE id = ?').run(request.params.id);
  return { read: true };
});

app.patch('/api/notifications/read-all', async () => {
  db.prepare('UPDATE notifications SET is_read = 1').run();
  return { readAll: true };
});

app.listen({ port: Number(PORT), host: '0.0.0.0' })
  .then(() => {
    console.log(`QuickShop Fastify + SQLite backend running on http://localhost:${PORT}`);
  })
  .catch((err) => {
    app.log.error(err);
    process.exit(1);
  });
