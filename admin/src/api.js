import axios from 'axios'
const api = axios.create({ baseURL: '/api', timeout: 10000 })
api.interceptors.request.use(config => { const token = localStorage.getItem('stylelab_admin_token'); if (token) config.headers['X-Admin-Token'] = token; return config })
api.interceptors.response.use(response => { const body = response.data; if (body.code !== 0) return Promise.reject(new Error(body.message)); return body.data }, error => { if (error.response?.status === 401) { localStorage.removeItem('stylelab_admin_token'); if (location.pathname !== '/login') location.href = '/login' } return Promise.reject(error) })
export default api
