import { apiFetch } from './core.js';

export function initIntegrations() {
  document.getElementById('soapSearchBtn').addEventListener('click', async () => {
    const term = document.getElementById('soapQuery').value;
    const result = await apiFetch(`/api/soap/products/search?term=${encodeURIComponent(term)}`);
    document.getElementById('soapResults').textContent = JSON.stringify(result, null, 2);
  });

  document.getElementById('weatherSearchBtn').addEventListener('click', async () => {
    const city = document.getElementById('cityQuery').value;
    const result = await apiFetch(`/api/weather/search?city=${encodeURIComponent(city)}`);
    document.getElementById('weatherResults').textContent = JSON.stringify(result, null, 2);
  });

  document.getElementById('graphqlBtn').addEventListener('click', async () => {
    const query = document.getElementById('graphqlQuery').value;
    const result = await apiFetch('/graphql', {
      method: 'POST',
      body: JSON.stringify({ query })
    });
    document.getElementById('graphqlResults').textContent = JSON.stringify(result, null, 2);
  });
}