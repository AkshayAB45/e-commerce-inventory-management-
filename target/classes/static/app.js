/**
 * STOCKR — E-Commerce Inventory Dashboard
 * Vanilla JS frontend using Fetch API to communicate with Spring Boot backend.
 */

const API = '/api';
let allProducts = []; // local cache for search filtering

// ── Utility ─────────────────────────────────────────────
function toast(msg, isError = false) {
  const el = document.getElementById('toast');
  el.textContent = msg;
  el.className = isError ? 'error' : '';
  el.classList.add('show');
  setTimeout(() => el.classList.remove('show'), 3200);
}

function stockClass(qty) {
  if (qty === 0) return 'empty';
  if (qty <= 20)  return 'low';
  return 'ok';
}

function stockLabel(qty) {
  if (qty === 0) return 'EMPTY';
  if (qty <= 20)  return 'LOW';
  return 'OK';
}

function fmt(price) {
  return '$' + Number(price).toFixed(2);
}

function timeClock() {
  const el = document.getElementById('clock');
  setInterval(() => {
    el.textContent = new Date().toLocaleTimeString('en-US', { hour12: false });
  }, 1000);
}

// ── Data Fetching ────────────────────────────────────────

async function fetchProducts() {
  const res = await fetch(`${API}/products`);
  if (!res.ok) throw new Error('Failed to load products');
  return res.json();
}

async function fetchCategories() {
  const res = await fetch(`${API}/categories`);
  if (!res.ok) throw new Error('Failed to load categories');
  return res.json();
}

// ── Render ───────────────────────────────────────────────

function updateStats(products) {
  const total = products.length;
  const units = products.reduce((s, p) => s + (p.quantityInStock || 0), 0);
  const low   = products.filter(p => p.quantityInStock > 0 && p.quantityInStock <= 20).length;
  const empty = products.filter(p => p.quantityInStock === 0).length;

  document.getElementById('stat-total').textContent = total;
  document.getElementById('stat-units').textContent = units.toLocaleString();
  document.getElementById('stat-low').textContent = low;
  document.getElementById('stat-empty').textContent = empty;
}

function renderTable(products) {
  const tbody = document.getElementById('product-table-body');

  if (!products.length) {
    tbody.innerHTML = `<tr class="empty-row"><td colspan="8">No products found.</td></tr>`;
    return;
  }

  tbody.innerHTML = products.map(p => {
    const sc = stockClass(p.quantityInStock);
    return `
      <tr data-id="${p.id}">
        <td>${p.name}</td>
        <td><span class="sku">${p.sku}</span></td>
        <td>${p.categoryName ? `<span class="cat-chip">${p.categoryName}</span>` : '—'}</td>
        <td><span class="price">${fmt(p.price)}</span></td>
        <td style="font-size:12px;color:var(--muted)">${p.warehouseLocation || '—'}</td>
        <td>
          <span class="stock-badge ${sc}">
            ${p.quantityInStock} <span style="font-size:9px;margin-left:3px">${stockLabel(p.quantityInStock)}</span>
          </span>
        </td>
        <td>
          <div class="stock-controls">
            <button class="btn-stock" onclick="adjustStock(${p.id}, 1)" title="Add 1">+</button>
            <button class="btn-stock minus" onclick="adjustStock(${p.id}, -1)" title="Remove 1">−</button>
            <button class="btn-stock" onclick="adjustStock(${p.id}, 10)" title="Add 10" style="font-size:10px;width:auto;padding:0 6px">+10</button>
          </div>
        </td>
        <td>
          <button class="btn-del" onclick="deleteProduct(${p.id}, '${p.name.replace(/'/g, "\\'")}')">✕</button>
        </td>
      </tr>
    `;
  }).join('');
}

async function loadAll() {
  try {
    const [products, categories] = await Promise.all([fetchProducts(), fetchCategories()]);
    allProducts = products;
    updateStats(products);
    renderTable(products);
    populateCategorySelect(categories);
  } catch (err) {
    toast('Failed to connect to backend. Is Spring Boot running?', true);
    console.error(err);
  }
}

function populateCategorySelect(categories) {
  const sel = document.getElementById('f-category');
  // Keep the placeholder option
  sel.innerHTML = '<option value="">— Select —</option>';
  categories.forEach(c => {
    const opt = document.createElement('option');
    opt.value = c.id;
    opt.textContent = c.name;
    sel.appendChild(opt);
  });
}

// ── Stock Adjustment ─────────────────────────────────────

async function adjustStock(productId, delta) {
  try {
    const res = await fetch(`${API}/inventory/${productId}/adjust`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ quantity: delta })
    });

    if (!res.ok) {
      const err = await res.json();
      toast(err.message || 'Stock update failed', true);
      return;
    }

    const updated = await res.json();

    // Update local cache and re-render without a full network reload
    allProducts = allProducts.map(p => p.id === productId ? updated : p);
    updateStats(allProducts);

    // Update just the changed row for snappy UX
    const row = document.querySelector(`tr[data-id="${productId}"]`);
    if (row) {
      const sc = stockClass(updated.quantityInStock);
      row.querySelector('.stock-badge').className = `stock-badge ${sc}`;
      row.querySelector('.stock-badge').innerHTML =
        `${updated.quantityInStock} <span style="font-size:9px;margin-left:3px">${stockLabel(updated.quantityInStock)}</span>`;
    }

    toast(`Stock updated → ${updated.quantityInStock} units`);
  } catch (err) {
    toast('Network error adjusting stock', true);
    console.error(err);
  }
}

// ── Add Product ──────────────────────────────────────────

document.getElementById('btn-add').addEventListener('click', async () => {
  const name     = document.getElementById('f-name').value.trim();
  const sku      = document.getElementById('f-sku').value.trim();
  const price    = document.getElementById('f-price').value;
  const catId    = document.getElementById('f-category').value;
  const stock    = document.getElementById('f-stock').value;
  const location = document.getElementById('f-location').value.trim();

  if (!name || !sku || !price) {
    toast('Name, SKU and Price are required', true);
    return;
  }

  const btn = document.getElementById('btn-add');
  btn.disabled = true;
  btn.textContent = 'SAVING…';

  try {
    const payload = {
      name,
      sku,
      price: parseFloat(price),
      categoryId: catId ? parseInt(catId) : null,
      initialStock: stock ? parseInt(stock) : 0,
      warehouseLocation: location || null
    };

    const res = await fetch(`${API}/products`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });

    if (!res.ok) {
      const err = await res.json();
      toast(err.message || 'Failed to add product', true);
      return;
    }

    // Clear form
    ['f-name','f-sku','f-price','f-stock','f-location'].forEach(id => {
      document.getElementById(id).value = '';
    });
    document.getElementById('f-category').value = '';

    toast(`✓ Product "${name}" added`);
    await loadAll(); // full refresh to get accurate data

  } catch (err) {
    toast('Network error adding product', true);
    console.error(err);
  } finally {
    btn.disabled = false;
    btn.textContent = '+ ADD PRODUCT';
  }
});

// ── Delete Product ───────────────────────────────────────

async function deleteProduct(productId, name) {
  if (!confirm(`Delete "${name}"? This cannot be undone.`)) return;

  try {
    const res = await fetch(`${API}/products/${productId}`, { method: 'DELETE' });
    if (!res.ok) {
      const err = await res.json();
      toast(err.message || 'Delete failed', true);
      return;
    }
    toast(`"${name}" deleted`);
    allProducts = allProducts.filter(p => p.id !== productId);
    updateStats(allProducts);
    renderTable(currentFilter(allProducts));
  } catch (err) {
    toast('Network error deleting product', true);
    console.error(err);
  }
}

// ── Search Filter ─────────────────────────────────────────

function currentFilter(products) {
  const q = document.getElementById('search').value.toLowerCase().trim();
  if (!q) return products;
  return products.filter(p =>
    p.name.toLowerCase().includes(q) ||
    p.sku.toLowerCase().includes(q) ||
    (p.categoryName && p.categoryName.toLowerCase().includes(q))
  );
}

document.getElementById('search').addEventListener('input', () => {
  renderTable(currentFilter(allProducts));
});

// ── Init ─────────────────────────────────────────────────

timeClock();
loadAll();
