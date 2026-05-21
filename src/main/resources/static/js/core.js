export const state = {
  role: localStorage.getItem('role') || '',
  productSource: localStorage.getItem('productSource') || 'CUSTOM'
};

async function fetchCurrentSource() {
  try {
    return await apiFetch('/api/data-source');
  } catch {
    return null;
  }
}

export function showAppForAuth(show) {
  const app = document.getElementById('appContent');
  const login = document.getElementById('loginPanel');
  if (app) app.hidden = !show;
  if (login) login.hidden = show;
}

export function applyRoleUi() {
  const fullAccess = state.role === 'ROLE_FULL_ACCESS';
  document.getElementById('createProductBtn').style.display = fullAccess ? 'inline-flex' : 'none';
  document.getElementById('updateProductBtn').style.display = fullAccess ? 'inline-flex' : 'none';
  document.getElementById('deleteProductBtn').style.display = fullAccess ? 'inline-flex' : 'none';
  document.getElementById('importBtn').style.display = fullAccess ? 'inline-flex' : 'none';
  const logoutMain = document.getElementById('logoutMainBtn');
  if (logoutMain) logoutMain.style.display = state.role ? 'inline-flex' : 'none';
}

export function applySourceUi() {
  const online = state.productSource === 'PUBLIC';
  const badge = document.getElementById('sourceBadge');
  if (badge) badge.textContent = online ? 'Online' : 'Offline';
  
  const toggleBtn = document.getElementById('sourceToggleBtn');
  if (toggleBtn) toggleBtn.textContent = online ? 'Switch to offline' : 'Switch to online';
}

export async function toggleSource() {
  const nextSource = state.productSource === 'PUBLIC' ? 'CUSTOM' : 'PUBLIC';
  const response = await apiFetch(`/api/data-source/${nextSource}`, { method: 'PUT' });
  state.productSource = response.source || nextSource;
  localStorage.setItem('productSource', state.productSource);
  applySourceUi();
  return state.productSource;
}

export function clearAuthState() {
  localStorage.removeItem('role');
  state.role = '';
  const roleBadge = document.getElementById('roleBadge');
  if (roleBadge) roleBadge.textContent = 'No role';
  applyRoleUi();
  showAppForAuth(false);
}

export async function apiFetch(url, options = {}) {
  const headers = new Headers(options.headers || {});
  if (!(options.body instanceof FormData) && !headers.has('Content-Type') && options.body) {
    headers.set('Content-Type', 'application/json');
  }
  const response = await fetch(url, { ...options, headers, credentials: 'include' });
  if (!response.ok) {
    const contentType = response.headers.get('content-type') || '';
    let message = response.statusText || `HTTP ${response.status}`;
    let body = null;

    if (contentType.includes('application/json')) {
      try {
        body = await response.json();
        message = body.detail || body.message || body.title || JSON.stringify(body);
      } catch {
        message = response.statusText || `HTTP ${response.status}`;
      }
    } else {
      const text = await response.text();
      message = text || response.statusText || `HTTP ${response.status}`;
    }

    const error = new Error(message);
    error.status = response.status;
    error.body = body;
    throw error;
  }
  const contentType = response.headers.get('content-type') || '';
  if (contentType.includes('application/json')) {
    return response.json();
  }
  return response.text();
}

export function downloadTextFile(filename, content, mimeType) {
  const blob = new Blob([content], { type: mimeType });
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = filename;
  document.body.appendChild(link);
  link.click();
  link.remove();
  URL.revokeObjectURL(url);
}

export async function initializeCore() {
  document.getElementById('roleBadge').textContent = state.role || 'No role';

  const serverSource = await fetchCurrentSource();
  if (serverSource?.source) {
    state.productSource = serverSource.source;
    localStorage.setItem('productSource', state.productSource);
  }

  applySourceUi();
  applyRoleUi();
  document.getElementById('accessToken').value = 'Stored in secure HttpOnly cookie';
  document.getElementById('refreshToken').value = 'Stored in secure HttpOnly cookie';
}