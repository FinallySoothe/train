import axios from 'axios'
import { showFailToast } from 'vant'

const BASE_URL = import.meta.env.PROD ? 'http://47.97.27.181:8081/api' : '/api'

const http = axios.create({ baseURL: BASE_URL, timeout: 10000 })

const token = localStorage.getItem('token')
if (token) {
  http.defaults.headers.common['Authorization'] = 'Bearer ' + token
}

export function setToken(token) {
  localStorage.setItem('token', token)
  http.defaults.headers.common['Authorization'] = 'Bearer ' + token
}

http.interceptors.response.use(
  (res) => {
    if (res.data.code !== 0) {
      showFailToast(res.data.message || '操作失败')
      return Promise.reject(new Error(res.data.message))
    }
    return res.data.data
  },
  (err) => {
    if (err.response?.status === 401) {
      localStorage.removeItem('token')
      delete http.defaults.headers.common['Authorization']
      window.location.href = '/#/login'
      showFailToast('登录已过期，请重新登录')
    } else {
      showFailToast('网络异常，请检查后端是否启动')
    }
    return Promise.reject(err)
  }
)

export const api = {
  register: (username, password) => http.post('/auth/register', { username, password }),
  login: (username, password) => http.post('/auth/login', { username, password }),
  dashboard: () => http.get('/dashboard'),
  postpone: (id, newDate) => http.post(`/sessions/${id}/postpone`, { newDate }),
  advance: (id, targetDate) => http.post(`/sessions/${id}/advance`, { targetDate }),
  complete: (id, setLogs) => http.post(`/sessions/${id}/complete`, { setLogs }),
  week: (weekStart) => http.get('/sessions/week', { params: { weekStart } }),
  checkMeal: (date, mealType, checked) => http.put('/meals/check', { date, mealType, checked }),
  weights: () => http.get('/weights'),
  addWeight: (date, weightKg) => http.post('/weights', { date, weightKg })
}

export function fmtDate(d) {
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}
