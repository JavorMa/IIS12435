import { apiFetch, downloadTextFile, state } from './core.js';

const xmlExample = `<?xml version="1.0" encoding="UTF-8"?>
<product>
  <name>Premium Wireless Headphones</name>
  <description>High-quality noise-cancelling Bluetooth headphones</description>
  <price>199.99</price>
  <currency>EUR</currency>
  <category>Audio</category>
  <stock>50</stock>
  <active>true</active>
  </product>`;

const jsonExample = `{
  "name": "4K Webcam Pro",
  "description": "Ultra HD webcam with auto-focus",
  "price": 149.99,
  "currency": "EUR",
  "category": "Electronics",
  "stock": 30,
  "active": true
}`;

function loadExample(targetId, resultId, value) {
  document.getElementById(targetId).value = value;
  document.getElementById(resultId).style.display = 'none';
}

function renderValidationErrors(error) {
  let payload = error?.body;

  if (!payload && typeof error?.message === 'string') {
    const raw = error.message.trim();
    if (raw.startsWith('{') && raw.endsWith('}')) {
      try {
        payload = JSON.parse(raw);
      } catch {
        payload = null;
      }
    }
  }

  const message = payload?.message || payload?.detail || error?.message || 'Validation failed.';
  const errors = payload?.errors;
  if (Array.isArray(errors) && errors.length > 0) {
    const lines = errors
      .map(item => `${item ?? ''}`.trim())
      .filter(item => item.length > 0)
      .map((item, index) => `${index + 1}. ${item}`);

    if (lines.length > 0) {
      return `${message}\n\n${lines.join('\n')}`;
    }
  }
  return message;
}

function renderValidationPayload(result) {
  const message = result?.message || (result?.valid ? 'Payload is valid.' : 'Payload is invalid.');
  const errors = Array.isArray(result?.errors) ? result.errors : [];
  const lines = errors
    .map(item => `${item ?? ''}`.trim())
    .filter(item => item.length > 0)
    .map((item, index) => `${index + 1}. ${item}`);

  if (lines.length > 0) {
    return `${message}\n\n${lines.join('\n')}`;
  }

  return message;
}

function showValidationResult(resultDivId, valid, details) {
  const resultDiv = document.getElementById(resultDivId);
  resultDiv.textContent = '';
  resultDiv.style.color = '#1f2937';

  const title = document.createElement('strong');
  title.style.color = valid ? 'green' : 'red';
  title.textContent = valid ? '✓ Valid' : '✗ Invalid';

  const pre = document.createElement('pre');
  pre.style.color = '#1f2937';
  pre.style.whiteSpace = 'pre-wrap';
  pre.style.marginTop = '8px';
  pre.textContent = `${details ?? ''}`.trim() || 'Validation failed with no additional details.';

  resultDiv.appendChild(title);
  resultDiv.appendChild(pre);
  resultDiv.style.display = 'block';
}

export function initImports() {
  document.getElementById('loadXmlExampleBtn').addEventListener('click', () => {
    loadExample('xmlInput', 'xmlValidationResult', xmlExample);
  });

  document.getElementById('loadJsonExampleBtn').addEventListener('click', () => {
    loadExample('jsonInput', 'jsonValidationResult', jsonExample);
  });

  document.getElementById('downloadXmlBtn').addEventListener('click', () => {
    const xmlContent = document.getElementById('xmlInput').value || xmlExample;
    downloadTextFile('product-example.xml', xmlContent, 'application/xml');
  });

  document.getElementById('downloadJsonBtn').addEventListener('click', () => {
    const jsonContent = document.getElementById('jsonInput').value || jsonExample;
    downloadTextFile('product-example.json', jsonContent, 'application/json');
  });

  document.getElementById('validateXmlBtn').addEventListener('click', async () => {
    const xmlContent = document.getElementById('xmlInput').value;
    if (!xmlContent.trim()) {
      alert('Please enter XML content');
      return;
    }
    try {
      const result = await apiFetch('/api/v1/products/validate/xml', {
        method: 'POST',
        body: xmlContent,
        headers: { 'Content-Type': 'application/xml' }
      });
      const valid = result?.valid !== false;
      showValidationResult('xmlValidationResult', valid, renderValidationPayload(result));
    } catch (error) {
      showValidationResult('xmlValidationResult', false, renderValidationErrors(error));
    }
  });

  document.getElementById('validateJsonBtn').addEventListener('click', async () => {
    const jsonContent = document.getElementById('jsonInput').value;
    if (!jsonContent.trim()) {
      alert('Please enter JSON content');
      return;
    }
    try {
      const result = await apiFetch('/api/v1/products/validate/json', {
        method: 'POST',
        body: jsonContent,
        headers: { 'Content-Type': 'application/json' }
      });
      const valid = result?.valid !== false;
      showValidationResult('jsonValidationResult', valid, renderValidationPayload(result));
    } catch (error) {
      showValidationResult('jsonValidationResult', false, renderValidationErrors(error));
    }
  });

  document.getElementById('saveXmlBtn').addEventListener('click', async () => {
    const xmlContent = document.getElementById('xmlInput').value;
    if (!xmlContent.trim()) {
      alert('Please enter XML content');
      return;
    }
    try {
      await apiFetch('/api/v1/products/import/xml', {
        method: 'POST',
        body: xmlContent,
        headers: { 'Content-Type': 'application/xml' }
      });
      document.getElementById('xmlValidationResult').style.display = 'none';
      alert('XML product saved successfully!');
    } catch (error) {
      alert('Failed to save XML product: ' + error.message);
    }
  });

  document.getElementById('saveJsonBtn').addEventListener('click', async () => {
    const jsonContent = document.getElementById('jsonInput').value;
    if (!jsonContent.trim()) {
      alert('Please enter JSON content');
      return;
    }
    try {
      await apiFetch('/api/v1/products/import/json', {
        method: 'POST',
        body: jsonContent,
        headers: { 'Content-Type': 'application/json' }
      });
      document.getElementById('jsonInput').value = '';
      document.getElementById('jsonValidationResult').style.display = 'none';
      alert('JSON product saved successfully!');
    } catch (error) {
      alert('Failed to save JSON product: ' + error.message);
    }
  });

  document.getElementById('importBtn').addEventListener('click', async () => {
    const xmlFileInput = document.getElementById('xmlFile');
    const jsonFileInput = document.getElementById('jsonFile');
    const xmlFile = xmlFileInput.files[0];
    const jsonFile = jsonFileInput.files[0];

    if (!xmlFile && !jsonFile) {
      alert('Select at least one file (XML or JSON).');
      return;
    }

    if (xmlFile && jsonFile) {
      const formData = new FormData();
      formData.append('xmlFile', xmlFile);
      formData.append('jsonFile', jsonFile);
      await apiFetch('/api/v1/products/import', { method: 'POST', body: formData });
    } else if (xmlFile) {
      await apiFetch('/api/v1/products/import/xml', {
        method: 'POST',
        body: await xmlFile.text(),
        headers: { 'Content-Type': 'application/xml' }
      });
    } else {
      await apiFetch('/api/v1/products/import/json', {
        method: 'POST',
        body: await jsonFile.text(),
        headers: { 'Content-Type': 'application/json' }
      });
    }

    xmlFileInput.value = '';
    jsonFileInput.value = '';
    if (state.role) {
      document.getElementById('reloadProductsBtn').click();
    }
  });
}