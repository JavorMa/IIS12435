import { apiFetch, clearAuthState, state, toggleSource } from './core.js';

function renderCards(containerId, products) {
  const container = document.getElementById(containerId);
  container.innerHTML = products?.length
    ? products.map(product => renderProductCard(product, state.role === 'ROLE_FULL_ACCESS')).join('')
    : '<div class="card"><p>No items found.</p></div>';
}

function renderProductCard(product, includeActions = false) {
  const encodedProduct = encodeURIComponent(JSON.stringify(product));
  const actions = includeActions
    ? `
        <div class="action-row card-actions">
          <button type="button" class="secondary card-edit-btn" data-product="${encodedProduct}">Edit</button>
          <button type="button" class="danger card-delete-btn" data-id="${product.id}" data-source="${product._source}">Delete</button>
        </div>
      `
    : '';

  return `
      <article class="card">
        <h3>${product.name || 'Unnamed product'}</h3>
        <p><strong>ID:</strong> ${product.id}</p>
        <p><strong>Source:</strong> ${product._source || 'custom'}</p>
        <p><strong>Price:</strong> ${product.price ?? '-'}</p>
        <p><strong>Category:</strong> ${product.category || '-'}</p>
        <p>${product.description || ''}</p>
        ${actions}
      </article>
    `;
}

function getProductPayload() {
  return {
    name: document.getElementById('productName').value,
    description: document.getElementById('productDescription').value,
    price: Number(document.getElementById('productPrice').value || 0),
    currency: 'EUR',
    category: document.getElementById('productCategory').value,
    stock: 0,
    imageUrl: null,
    active: true,
    attributes: JSON.parse(document.getElementById('productPayload').value || '{}')
  };
}

async function loadProducts() {
  const endpoint = state.productSource === 'PUBLIC' ? '/api/v1/products' : '/api/custom/products';
  try {
    const products = await apiFetch(endpoint);
    renderCards('products', products);
  } catch (error) {
    if (error.status === 401 || error.status === 403) {
      clearAuthState();
      renderCards('products', []);
      alert('Session expired or insufficient permissions. Please sign in again.');
      return;
    }
    alert('Failed to load products. Check server logs for details.');
  }
}

export function initProducts() {
  document.getElementById('products').addEventListener('click', async event => {
    const editButton = event.target.closest('.card-edit-btn');
    const deleteButton = event.target.closest('.card-delete-btn');

    if (editButton) {
      const product = JSON.parse(decodeURIComponent(editButton.dataset.product));
      document.getElementById('productId').value = product.id || '';
      document.getElementById('productName').value = product.name || '';
      document.getElementById('productPrice').value = product.price ?? '';
      document.getElementById('productCategory').value = product.category || '';
      document.getElementById('productDescription').value = product.description || '';
      document.getElementById('productPayload').value = JSON.stringify(product.attributes || {}, null, 2);
      return;
    }

    if (deleteButton) {
      const id = deleteButton.dataset.id;
      const endpoint = state.productSource === 'PUBLIC'
        ? `/api/v1/products/${id}`
        : `/api/custom/products/${id}`;
      await apiFetch(endpoint, { method: 'DELETE' });
      await loadProducts();
    }
  });

  document.getElementById('createProductBtn').addEventListener('click', async () => {
    const payload = getProductPayload();
    const endpoint = state.productSource === 'PUBLIC' ? '/api/v1/products' : '/api/custom/products';
    await apiFetch(endpoint, { method: 'POST', body: JSON.stringify(payload) });
    await loadProducts();
  });

  document.getElementById('updateProductBtn').addEventListener('click', async () => {
    const productId = document.getElementById('productId').value;
    if (!productId) return alert('Provide product id to update');
    const payload = getProductPayload();
    const endpoint = state.productSource === 'PUBLIC'
      ? `/api/v1/products/${productId}`
      : `/api/custom/products/${productId}`;
    await apiFetch(endpoint, { method: 'PUT', body: JSON.stringify(payload) });
    await loadProducts();
  });

  document.getElementById('deleteProductBtn').addEventListener('click', async () => {
    const productId = document.getElementById('productId').value;
    if (!productId) return alert('Provide product id to delete');
    const endpoint = state.productSource === 'PUBLIC'
      ? `/api/v1/products/${productId}`
      : `/api/custom/products/${productId}`;
    await apiFetch(endpoint, { method: 'DELETE' });
    await loadProducts();
  });

  document.getElementById('loadProductsBtn').addEventListener('click', async (event) => {
    try {
      await loadProducts();
    }
  });

  document.getElementById('reloadProductsBtn').addEventListener('click', async (event) => {
    try {
      await loadProducts();
    }
  });

  document.getElementById('sourceToggleBtn').addEventListener('click', async () => {
    await toggleSource();
    await loadProducts();
  });

  document.getElementById('clearProductsBtn').addEventListener('click', () => {
    renderCards('products', []);
  });

  // Do not load products automatically on init; load on explicit user action (reload/load button)
}