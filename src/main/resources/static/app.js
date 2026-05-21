console.log('[app] app.js loaded, importing modules...');

import { initializeCore } from './js/core.js';
import { initAuth } from './js/auth.js';
import { initProducts } from './js/products.js';
import { initImports } from './js/imports.js';
import { initIntegrations } from './js/integrations.js';

console.log('[app] all modules imported');

document.addEventListener('DOMContentLoaded', async () => {
  console.log('[app] DOMContentLoaded event fired');
  try {
    console.log('[app] calling initializeCore()');
    await initializeCore();
    console.log('[app] calling initAuth()');
    initAuth();
    console.log('[app] calling initProducts()');
    initProducts();
    console.log('[app] calling initImports()');
    initImports();
    console.log('[app] calling initIntegrations()');
    initIntegrations();
    console.log('[app] all initialization complete');
  } catch (error) {
    console.error('[app] initialization error:', error);
    document.documentElement.dataset.appInitFailed = 'true';
    document.documentElement.dataset.appInitError = error instanceof Error ? error.message : 'Initialization failed';
  }
});
