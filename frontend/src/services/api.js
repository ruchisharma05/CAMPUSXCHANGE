import axios from 'axios';

const resolveApiBaseUrl = () => {
  if (process.env.REACT_APP_API_URL) return process.env.REACT_APP_API_URL;
  if (typeof window !== 'undefined') {
    const { protocol, hostname, port } = window.location;
    // In CRA dev, backend is on 8080 while frontend runs on 3000
    const targetPort = port === '3000' ? '8080' : port;
    return `${protocol}//${hostname}${targetPort ? `:${targetPort}` : ''}`;
  }
  return 'http://localhost:8080';
};

export const API_BASE_URL = resolveApiBaseUrl();

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const TOKEN_STORAGE_KEY = 'authToken';

export const getStoredToken = () => localStorage.getItem(TOKEN_STORAGE_KEY);
export const setStoredToken = (token) => {
  if (token) {
    localStorage.setItem(TOKEN_STORAGE_KEY, token);
  }
};
export const clearStoredToken = () => localStorage.removeItem(TOKEN_STORAGE_KEY);

api.interceptors.request.use(
  (config) => {
    const token = getStoredToken();
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor for error handling
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      clearStoredToken();
      localStorage.removeItem('currentUser');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export const authAPI = {
  login: (payload) => api.post('/api/auth/login', payload).then(res => res.data),
  register: (payload) => api.post('/api/auth/register', payload).then(res => res.data),
  me: () => api.get('/api/auth/me').then(res => res.data),
};

export const userAPI = {
  getAll: () => api.get('/api/users').then(res => res.data),
  getById: (id) => api.get(`/api/users/${id}`).then(res => res.data),
  create: (userData) => api.post('/api/users', userData).then(res => res.data),
  update: (id, userData) => api.put(`/api/users/${id}`, userData).then(res => res.data),
  updateLocation: (id, locationData) => api.put(`/api/users/${id}/location`, locationData).then(res => res.data),
  delete: (id) => api.delete(`/api/users/${id}`).then(res => res.data),
};

export const profileAPI = {
  getAll: () => api.get('/api/profiles').then(res => res.data),
  getById: (id) => api.get(`/api/profiles/${id}`).then(res => res.data),
  create: (profileData) => api.post('/api/profiles', profileData).then(res => res.data),
  update: (id, profileData) => api.put(`/api/profiles/${id}`, profileData).then(res => res.data),
  updateLocation: (id, locationData) => api.put(`/api/profiles/${id}/location`, locationData).then(res => res.data),
};

export const listingAPI = {
  list: (params = {}) => api.get('/api/listings', { params }).then(res => res.data),
  mine: (params = {}) => api.get('/api/listings/mine', { params }).then(res => res.data),
  getById: (id) => api.get(`/api/listings/${id}`).then(res => res.data),
  create: (formData) => api.post('/api/listings', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  }).then(res => res.data),
  update: (id, payload) => api.put(`/api/listings/${id}`, payload).then(res => res.data),
  remove: (id) => api.delete(`/api/listings/${id}`).then(res => res.data),
};

export const categoryAPI = {
  list: () => api.get('/api/categories').then(res => res.data),
};

export const conversationAPI = {
  list: () => api.get('/api/conversations').then(res => res.data),
  getMessages: (conversationId) => api.get(`/api/conversations/${conversationId}/messages`).then(res => res.data),
  sendMessage: (conversationId, text) => api.post(`/api/conversations/${conversationId}/messages`, { text }).then(res => res.data),
  markRead: (conversationId) => api.post(`/api/conversations/${conversationId}/read`).then(res => res.data),
};

export const reviewAPI = {
  create: (payload) => api.post('/api/reviews', payload).then(res => res.data),
  pending: () => api.get('/api/reviews/pending').then(res => res.data),
  byUser: (userId) => api.get(`/api/reviews/user/${userId}`).then(res => res.data),
};

export const notificationAPI = {
  list: () => api.get('/api/notifications').then(res => res.data),
  unreadCount: () => api.get('/api/notifications/unread-count').then(res => res.data),
  markRead: (id) => api.post(`/api/notifications/${id}/read`).then(res => res.data),
  markAllRead: () => api.post('/api/notifications/read-all').then(res => res.data),
};

export const userSkillAPI = {
  getAll: () => api.get('/api/user-skills').then(res => res.data),
  create: (skillData) => api.post('/api/user-skills', skillData).then(res => res.data),
  delete: (id) => api.delete(`/api/user-skills/${id}`).then(res => res.data),
};

export const userInterestAPI = {
  getAll: () => api.get('/api/interests').then(res => res.data),
  create: (interestData) => api.post('/api/interests', interestData).then(res => res.data),
  delete: (id) => api.delete(`/api/interests/${id}`).then(res => res.data),
};

export const userOrganizationAPI = {
  getAll: () => api.get('/api/organizations').then(res => res.data),
  create: (orgData) => api.post('/api/organizations', orgData).then(res => res.data),
  delete: (id) => api.delete(`/api/organizations/${id}`).then(res => res.data),
};

export const userLanguageAPI = {
  getAll: () => api.get('/api/languages').then(res => res.data),
  create: (languageData) => api.post('/api/languages', languageData).then(res => res.data),
  delete: (id) => api.delete(`/api/languages/${id}`).then(res => res.data),
};

export const photoAPI = {
  getByProfile: (profileId) => api.get(`/api/photos/${profileId}`).then(res => res.data),
  upload: (formData) => api.post('/api/photos/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  }).then(res => res.data),
};

export const cityAPI = {
  getSuggestions: (query) => api.get(`/api/profiles/cities/suggestions?q=${encodeURIComponent(query)}`).then(res => res.data),
};

export default api;
