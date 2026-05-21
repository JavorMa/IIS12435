import { apiFetch, applyRoleUi, clearAuthState, showAppForAuth, state } from './core.js';

export function initAuth() {
  console.log('[auth] initAuth() called');
  
  // Use the submit button's onclick instead of form submit
  const submitBtn = document.querySelector('#loginForm button[type="submit"]');
  const logoutBtn = document.getElementById('logoutBtn');
  const logoutMainBtn = document.getElementById('logoutMainBtn');
  
  console.log('[auth] submitBtn:', submitBtn);

  if (submitBtn) {
    submitBtn.onclick = async (event) => {
      console.log('[auth] submit button clicked');
      event.preventDefault();
      try {
        const username = document.getElementById('username')?.value;
        const password = document.getElementById('password')?.value;
        
        console.log('[auth] Login attempt:', { username, password });
        if (!username || !password) {
          alert('Please enter username and password');
          return;
        }

        const auth = await apiFetch('/api/auth/login', {
          method: 'POST',
          body: JSON.stringify({ username, password })
        });

        console.log('[auth] Login response:', auth);
        state.role = auth.role || '';
        localStorage.setItem('role', state.role);
        document.getElementById('accessToken').value = 'Stored in secure HttpOnly cookie';
        document.getElementById('refreshToken').value = 'Stored in secure HttpOnly cookie';
        document.getElementById('roleBadge').textContent = state.role || 'No role';
        applyRoleUi();
        showAppForAuth(true);
        const reloadBtn = document.getElementById('reloadProductsBtn');
        if (reloadBtn) reloadBtn.click();
      } catch (error) {
        console.error('[auth] Login failed:', error.message || error);
        alert('Login failed: ' + (error.message || 'Unknown error'));
      }
    };
    console.log('[auth] submit button onclick attached');
  }

  if (logoutBtn) {
    logoutBtn.onclick = async () => {
      console.log('[auth] logout clicked');
      try {
        await apiFetch('/api/auth/logout', { method: 'POST' });
      } catch (error) {
        console.error('[auth] Logout error:', error.message || error);
      }
      clearAuthState();
    };
  }

  if (logoutMainBtn) {
    logoutMainBtn.onclick = async () => {
      console.log('[auth] main logout clicked');
      try {
        await apiFetch('/api/auth/logout', { method: 'POST' });
      } catch (error) {
        console.error('[auth] Logout error:', error.message || error);
      }
      clearAuthState();
    };
  }
}