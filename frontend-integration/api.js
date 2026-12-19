// Drop this into the React app as src/api/client.js.
// It replaces the localStorage helpers: contexts call these functions instead of readList/writeList.

const BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';
const TOKEN_KEY = 'foundry:token';

export const getToken = () => localStorage.getItem(TOKEN_KEY);
export const setToken = (token) => localStorage.setItem(TOKEN_KEY, token);
export const clearToken = () => localStorage.removeItem(TOKEN_KEY);

async function request(path, { method = 'GET', body, auth = true } = {}) {
  const headers = { 'Content-Type': 'application/json' };
  const token = getToken();
  if (auth && token) headers.Authorization = `Bearer ${token}`;

  const res = await fetch(`${BASE_URL}${path}`, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body),
  });

  if (res.status === 204) return null;
  const data = await res.json().catch(() => null);
  if (!res.ok) {
    // Backend errors look like { status, error, message, fieldErrors? }
    const err = new Error(data?.message || `Request failed (${res.status})`);
    err.status = res.status;
    err.fieldErrors = data?.fieldErrors;
    throw err;
  }
  return data;
}

// ---- auth -------------------------------------------------------------
export const signup = (form) => request('/auth/signup', { method: 'POST', body: form, auth: false });
export const login = (form) => request('/auth/login', { method: 'POST', body: form, auth: false });
export const fetchMe = () => request('/auth/me');

// ---- notices ----------------------------------------------------------
export function searchItems({ q, type, category, includeResolved, sort, page = 0, size = 24 } = {}) {
  const params = new URLSearchParams();
  if (q) params.set('q', q);
  if (type && type !== 'all') params.set('type', type);
  if (category && category !== 'all') params.set('category', category);
  if (includeResolved) params.set('includeResolved', 'true');
  if (sort) params.set('sort', sort);
  params.set('page', page);
  params.set('size', size);
  return request(`/items?${params}`, { auth: false }); // -> { content, page, size, totalElements, totalPages }
}
export const getItem = (id) => request(`/items/${id}`, { auth: false });
export const myItems = () => request('/items/mine');
export const createItem = (data) => request('/items', { method: 'POST', body: data });
export const updateItem = (id, data) => request(`/items/${id}`, { method: 'PUT', body: data });
export const setItemStatus = (id, status) => request(`/items/${id}/status`, { method: 'PATCH', body: { status } });
export const deleteItem = (id) => request(`/items/${id}`, { method: 'DELETE' });

// ---- messages / claims ------------------------------------------------
export const sendMessage = (itemId, data) => request(`/items/${itemId}/messages`, { method: 'POST', body: data });
export const getMessages = (itemId) => request(`/items/${itemId}/messages`);

// ---- saved ------------------------------------------------------------
export const listSaved = () => request('/saved');
export const saveItem = (id) => request(`/saved/${id}`, { method: 'PUT' });
export const unsaveItem = (id) => request(`/saved/${id}`, { method: 'DELETE' });

// ---- home page counters -----------------------------------------------
export const getStats = () => request('/stats', { auth: false });
