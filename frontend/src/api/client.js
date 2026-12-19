const STORAGE_KEYS = {
  ACCESS_TOKEN: 'ecom_access_token',
  REFRESH_TOKEN: 'ecom_refresh_token',
  BASE_URL: 'ecom_api_base_url',
};

const DEFAULT_BASE_URL = 'http://localhost';

const logListeners = new Set();

export function subscribeApiLogs(listener) {
  logListeners.add(listener);
  return () => logListeners.delete(listener);
}

function emitLog(entry) {
  logListeners.forEach((fn) => fn(entry));
}

export function getBaseUrl() {
  return localStorage.getItem(STORAGE_KEYS.BASE_URL) || DEFAULT_BASE_URL;
}

export function setBaseUrl(url) {
  localStorage.setItem(STORAGE_KEYS.BASE_URL, url.replace(/\/+$/, ''));
}

export function getTokens() {
  return {
    accessToken: localStorage.getItem(STORAGE_KEYS.ACCESS_TOKEN) || '',
    refreshToken: localStorage.getItem(STORAGE_KEYS.REFRESH_TOKEN) || '',
  };
}

export function saveTokens({ accessToken, refreshToken }) {
  if (accessToken) localStorage.setItem(STORAGE_KEYS.ACCESS_TOKEN, accessToken);
  if (refreshToken) localStorage.setItem(STORAGE_KEYS.REFRESH_TOKEN, refreshToken);
}

export function clearTokens() {
  localStorage.removeItem(STORAGE_KEYS.ACCESS_TOKEN);
  localStorage.removeItem(STORAGE_KEYS.REFRESH_TOKEN);
}

export function decodeJwt(token) {
  if (!token) return null;
  try {
    const parts = token.split('.');
    if (parts.length !== 3) return null;
    const base64 = parts[1].replace(/-/g, '+').replace(/_/g, '/');
    const padded = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), '=');
    const json = decodeURIComponent(
      atob(padded)
        .split('')
        .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    );
    return JSON.parse(json);
  } catch {
    return null;
  }
}

export async function apiRequest(path, options = {}) {
  const { method = 'GET', body, isFormData = false, auth = true } = options;
  const baseUrl = getBaseUrl();
  const url = `${baseUrl}${path}`;
  const { accessToken } = getTokens();

  const headers = {};
  if (!isFormData && body !== undefined) {
    headers['Content-Type'] = 'application/json';
  }
  if (auth && accessToken) {
    headers['Authorization'] = `Bearer ${accessToken}`;
  }

  const startedAt = performance.now();
  try {
    const res = await fetch(url, {
      method,
      headers,
      body: body === undefined ? undefined : isFormData ? body : JSON.stringify(body),
    });

    const duration = Math.round(performance.now() - startedAt);
    const contentType = res.headers.get('content-type') || '';
    let data = null;

    if (res.status !== 204) {
      if (contentType.includes('application/json')) {
        data = await res.json().catch(() => null);
      } else {
        const text = await res.text().catch(() => '');
        data = text || null;
      }
    }

    emitLog({
      id: `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
      time: new Date().toLocaleTimeString(),
      method,
      path,
      baseUrl,
      status: res.status,
      ok: res.ok,
      duration,
      response: data,
    });

    if (!res.ok) {
      const message =
        (data && (data.message || data.error || data.detail)) ||
        (typeof data === 'string' && data) ||
        `HTTP ${res.status} xətası`;
      const err = new Error(message);
      err.status = res.status;
      err.data = data;
      throw err;
    }

    return data;
  } catch (err) {
    if (!err.status) {
      const duration = Math.round(performance.now() - startedAt);
      emitLog({
        id: `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
        time: new Date().toLocaleTimeString(),
        method,
        path,
        baseUrl,
        status: 'NET_ERR',
        ok: false,
        duration,
        response: { error: err.message || 'Serverə qoşulmaq olmadı (CORS və ya servis sönülüdür)' },
      });
    }
    throw err;
  }
}

export const api = {
  // Auth
  register: (payload) => apiRequest('/api/v1/auth/register', { method: 'POST', body: payload, auth: false }),
  login: (payload) => apiRequest('/api/v1/auth/login', { method: 'POST', body: payload, auth: false }),
  refresh: (refreshToken) =>
    apiRequest('/api/v1/auth/refresh', { method: 'POST', body: { refreshToken }, auth: false }),
  logout: (refreshToken) =>
    apiRequest('/api/v1/auth/logout', { method: 'POST', body: { refreshToken }, auth: false }),
  forgotPassword: (email) =>
    apiRequest('/api/v1/auth/forgot-password', { method: 'POST', body: { email }, auth: false }),
  resetPassword: (payload) =>
    apiRequest('/api/v1/auth/reset-password', { method: 'POST', body: payload, auth: false }),

  // Categories
  getCategories: () => apiRequest('/api/categories', { method: 'GET', auth: false }),
  createCategory: (name) => apiRequest('/api/categories', { method: 'POST', body: { name } }),
  updateCategory: (id, name) => apiRequest(`/api/categories/${id}`, { method: 'PUT', body: { name } }),
  deleteCategory: (id) => apiRequest(`/api/categories/${id}`, { method: 'DELETE' }),

  // Products
  getProducts: (params = {}) => {
    const query = new URLSearchParams();
    Object.entries(params).forEach(([k, v]) => {
      if (v !== undefined && v !== null && v !== '') query.append(k, v);
    });
    const qs = query.toString();
    return apiRequest(`/api/products${qs ? `?${qs}` : ''}`, { method: 'GET', auth: false });
  },
  createProduct: (payload) => apiRequest('/api/products', { method: 'POST', body: payload }),
  updateProduct: (id, payload) => apiRequest(`/api/products/${id}`, { method: 'PUT', body: payload }),
  deleteProduct: (id) => apiRequest(`/api/products/${id}`, { method: 'DELETE' }),
  uploadMedia: (file) => {
    const fd = new FormData();
    fd.append('file', file);
    return apiRequest('/api/products/media/upload', { method: 'POST', body: fd, isFormData: true });
  },

  // Orders
  createOrder: (payload) => apiRequest('/api/orders', { method: 'POST', body: payload }),
  getOrders: (params = {}) => {
    const query = new URLSearchParams();
    Object.entries(params).forEach(([k, v]) => {
      if (v !== undefined && v !== null && v !== '') query.append(k, v);
    });
    const qs = query.toString();
    return apiRequest(`/api/orders${qs ? `?${qs}` : ''}`, { method: 'GET' });
  },
  cancelOrder: (orderNumber) => apiRequest(`/api/orders/${orderNumber}/cancel`, { method: 'PUT' }),
};
