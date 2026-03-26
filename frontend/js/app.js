/* ═══════════════════════════════════════════════════════════
   api.js — Fetch wrapper + all service calls
═══════════════════════════════════════════════════════════ */

const API = '/api';

async function request(method, path, body, raw = false) {
  const token = localStorage.getItem('token');
  const headers = {};
  if (token) headers['Authorization'] = 'Bearer ' + token;
  if (body)  headers['Content-Type']  = 'application/json';

  const res = await fetch(API + path, {
    method,
    headers,
    body: body ? JSON.stringify(body) : undefined,
  });

  if (res.status === 401) {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    if (!window.location.pathname.includes('login')) window.location.href = '/pages/login.html';
    throw new Error('Unauthorized');
  }
  if (!res.ok) {
    let msg = `HTTP ${res.status}`;
    try { const d = await res.json(); msg = d.message || msg; } catch {}
    throw new Error(msg);
  }
  if (res.status === 204) return null;
  return res.json();
}

const get    = (p)    => request('GET',    p);
const post   = (p, b) => request('POST',   p, b);
const put    = (p, b) => request('PUT',    p, b);
const del    = (p)    => request('DELETE', p);

/* Auth */
const authApi = {
  register: d => post('/auth/register', d),
  login:    d => post('/auth/login', d),
};

/* Products */
const productApi = {
  getAll:     (params = {}) => {
    const qs = new URLSearchParams(params).toString();
    return get('/products' + (qs ? '?' + qs : ''));
  },
  getById:    id => get(`/products/${id}`),
  create:     d  => post('/products', d),
  update:     (id, d) => put(`/products/${id}`, d),
  delete:     id => del(`/products/${id}`),
  reduceStock:(id, qty) => put(`/products/${id}/reduce-stock?quantity=${qty}`),
};

/* Categories */
const categoryApi = {
  getAll:  ()    => get('/categories'),
  create:  d     => post('/categories', d),
  getProds: id   => get(`/categories/${id}/products`),
};

/* Cart */
const cartApi = {
  get:        uid => get(`/cart/${uid}`),
  addItem:    (uid, d) => post(`/cart/${uid}/items`, d),
  updateItem: (uid, iid, d) => put(`/cart/${uid}/items/${iid}`, d),
  removeItem: (uid, iid) => del(`/cart/${uid}/items/${iid}`),
  clear:      uid => del(`/cart/${uid}/clear`),
};

/* Orders */
const orderApi = {
  create:       d  => post('/orders', d),
  getById:      id => get(`/orders/${id}`),
  getByUser:    uid => get(`/orders/user/${uid}`),
  getAll:       ()  => get('/orders'),
  updateStatus: (id, d) => put(`/orders/${id}/status`, d),
  cancel:       id => put(`/orders/${id}/cancel`),
};

/* Payments */
const paymentApi = {
  process: d  => post('/payments/process', d),
  refund:  d  => post('/payments/refund', d),
  getByOrder: oid => get(`/payments/order/${oid}`),
  getByUser:  uid => get(`/payments/user/${uid}`),
};

/* ═══════════════════════════════════════════════════════════
   toast.js
═══════════════════════════════════════════════════════════ */
function getOrCreateToastContainer() {
  let c = document.getElementById('toast-container');
  if (!c) { c = document.createElement('div'); c.id = 'toast-container'; document.body.appendChild(c); }
  return c;
}
function showToast(msg, type = 'default', duration = 3000) {
  const c = getOrCreateToastContainer();
  const t = document.createElement('div');
  t.className = 'toast ' + type;
  t.textContent = msg;
  c.appendChild(t);
  setTimeout(() => { t.style.opacity = '0'; t.style.transition = 'opacity .3s'; setTimeout(() => t.remove(), 300); }, duration);
}
const toast = {
  success: m => showToast(m, 'success'),
  error:   m => showToast(m, 'error'),
  warn:    m => showToast(m, 'warning'),
  info:    m => showToast(m),
};

/* ═══════════════════════════════════════════════════════════
   auth.js
═══════════════════════════════════════════════════════════ */
const Auth = {
  getUser:  () => { try { return JSON.parse(localStorage.getItem('user')); } catch { return null; } },
  getToken: () => localStorage.getItem('token'),
  isLoggedIn: () => !!localStorage.getItem('token'),
  isAdmin:  () => { const u = Auth.getUser(); return u?.role === 'ADMIN'; },

  async login(credentials) {
    const data = await authApi.login(credentials);
    localStorage.setItem('token', data.token);
    localStorage.setItem('user', JSON.stringify(data.user));
    return data.user;
  },

  async register(form) {
    const data = await authApi.register(form);
    localStorage.setItem('token', data.token);
    localStorage.setItem('user', JSON.stringify(data.user));
    return data.user;
  },

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    localStorage.removeItem('cart_count');
    window.location.href = '/index.html';
  },
};

/* ═══════════════════════════════════════════════════════════
   cart-state.js  (lightweight cart count cache)
═══════════════════════════════════════════════════════════ */
const CartState = {
  count: parseInt(localStorage.getItem('cart_count') || '0'),

  set(n) {
    this.count = n;
    localStorage.setItem('cart_count', n);
    document.querySelectorAll('.cart-badge').forEach(el => {
      el.textContent = n;
      el.style.display = n > 0 ? 'flex' : 'none';
    });
  },

  async refresh() {
    const user = Auth.getUser();
    if (!user) { this.set(0); return; }
    try {
      const cart = await cartApi.get(user.id);
      this.set(cart.totalItems || 0);
    } catch { this.set(0); }
  },
};

/* ═══════════════════════════════════════════════════════════
   navbar.js  (injected into every page)
═══════════════════════════════════════════════════════════ */
function renderNavbar() {
  const user  = Auth.getUser();
  const count = CartState.count;
  const isAdmin = Auth.isAdmin();

  const html = `
  <nav class="navbar">
    <div class="container navbar-inner">
      <a href="/index.html" class="navbar-brand">🛍️ EShop</a>

      <div class="navbar-links" id="nav-links">
        <a href="/pages/products.html">Products</a>
        ${user ? '<a href="/pages/orders.html">My Orders</a>' : ''}
        ${isAdmin ? '<a href="/pages/admin.html">Admin</a>' : ''}
      </div>

      <div class="navbar-actions">
        <a href="/pages/cart.html" class="cart-btn">
          🛒
          <span class="cart-badge" style="display:${count > 0 ? 'flex' : 'none'}">${count}</span>
        </a>

        ${user ? `
          <div style="position:relative">
            <button class="user-avatar" id="avatar-btn">${user.firstName[0]}${user.lastName[0]}</button>
            <div class="dropdown-menu" id="user-dropdown">
              <div class="dropdown-header">
                <strong>${user.firstName} ${user.lastName}</strong>
                <span>${user.email}</span>
              </div>
              <a href="/pages/profile.html" class="dropdown-item">👤 Profile</a>
              <a href="/pages/orders.html"  class="dropdown-item">📦 My Orders</a>
              ${isAdmin ? '<a href="/pages/admin.html" class="dropdown-item">⚙️ Admin</a>' : ''}
              <hr class="dropdown-divider"/>
              <button class="dropdown-item danger" id="logout-btn">🚪 Logout</button>
            </div>
          </div>
        ` : `
          <a href="/pages/login.html"    class="btn btn-secondary btn-sm hide-mobile">Login</a>
          <a href="/pages/register.html" class="btn btn-primary btn-sm">Sign Up</a>
        `}

        <button class="hamburger" id="hamburger">☰</button>
      </div>
    </div>
  </nav>`;

  const placeholder = document.getElementById('navbar-placeholder');
  if (placeholder) placeholder.outerHTML = html;

  // Events
  document.getElementById('hamburger')?.addEventListener('click', () => {
    document.getElementById('nav-links')?.classList.toggle('open');
  });
  document.getElementById('avatar-btn')?.addEventListener('click', (e) => {
    e.stopPropagation();
    document.getElementById('user-dropdown')?.classList.toggle('open');
  });
  document.addEventListener('click', () => {
    document.getElementById('user-dropdown')?.classList.remove('open');
  });
  document.getElementById('logout-btn')?.addEventListener('click', () => Auth.logout());

  // Mark active link
  document.querySelectorAll('.navbar-links a').forEach(a => {
    if (a.href === window.location.href) a.classList.add('active');
  });
}

/* ═══════════════════════════════════════════════════════════
   helpers
═══════════════════════════════════════════════════════════ */
function formatCurrency(val) {
  return '$' + parseFloat(val || 0).toFixed(2);
}

function formatDate(str) {
  if (!str) return '';
  return str.split('T')[0];
}

function imgOrPlaceholder(url, name) {
  return url || `https://placehold.co/400x300/6366f1/ffffff?text=${encodeURIComponent(name || 'P')}`;
}

function statusBadge(status) {
  const map = { PENDING:'badge-warning', CONFIRMED:'badge-primary', PROCESSING:'badge-primary',
    SHIPPED:'badge-secondary', DELIVERED:'badge-success', CANCELLED:'badge-danger',
    COMPLETED:'badge-success', FAILED:'badge-danger', REFUNDED:'badge-secondary' };
  return `<span class="badge ${map[status]||'badge-secondary'}">${status}</span>`;
}

function el(tag, attrs = {}, ...children) {
  const e = document.createElement(tag);
  for (const [k, v] of Object.entries(attrs)) {
    if (k === 'class') e.className = v;
    else if (k === 'html') e.innerHTML = v;
    else if (k.startsWith('on')) e.addEventListener(k.slice(2), v);
    else e.setAttribute(k, v);
  }
  children.flat().forEach(c => e.appendChild(typeof c === 'string' ? document.createTextNode(c) : c));
  return e;
}

function requireLogin() {
  if (!Auth.isLoggedIn()) { window.location.href = '/pages/login.html'; return false; }
  return true;
}
