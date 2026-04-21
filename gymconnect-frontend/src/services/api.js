import axios from 'axios';

const API_URL = '/api';

const api = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export const authAPI = {
  login: (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),
};

export const memberAPI = {
  getAll: () => api.get('/admin/members'),
  getById: (id) => api.get(`/admin/members/${id}`),
  create: (data) => api.post('/admin/members', data),
  update: (id, data) => api.put(`/admin/members/${id}`, data),
  delete: (id) => api.delete(`/admin/members/${id}`),
};

export const subscriptionAPI = {
  getAll: (status) => api.get('/admin/subscriptions', { params: { status } }),
  create: (data) => api.post('/admin/subscriptions', data),
  renew: (id) => api.put(`/admin/subscriptions/${id}/renew`),
};

export const paymentAPI = {
  getAll: () => api.get('/admin/payments'),
};

export const dashboardAPI = {
  get: () => api.get('/admin/dashboard'),
};

export const exerciseAPI = {
  getAll: () => api.get('/admin/exercises'),
  create: (data) => api.post('/admin/exercises', data),
  update: (id, data) => api.put(`/admin/exercises/${id}`, data),
  delete: (id) => api.delete(`/admin/exercises/${id}`),
};

export const programAPI = {
  getAll: () => api.get('/admin/programs'),
  create: (data) => api.post('/admin/programs', data),
  update: (id, data) => api.put(`/admin/programs/${id}`, data),
  delete: (id) => api.delete(`/admin/programs/${id}`),
  addExercises: (id, data) => api.post(`/admin/programs/${id}/exercises`, data),
};

export const memberProfileAPI = {
  get: () => api.get('/member/profile'),
  update: (data) => api.put('/member/profile', data),
};

export const memberProgramsAPI = {
  getAll: () => api.get('/member/programs'),
  getById: (id) => api.get(`/member/programs/${id}`),
};

export const memberSessionsAPI = {
  getAll: () => api.get('/member/sessions'),
  create: (data) => api.post('/member/sessions', data),
};

export default api;