import axios from 'axios'
import { showFailToast } from 'vant'

// 打包成 App 后没有 Vite 代理，生产构建直连云端后端
const BASE_URL = import.meta.env.PROD ? 'http://47.97.27.181:8081/api' : '/api'

const http = axios.create({ baseURL: BASE_URL, timeout: 10000 })

http.interceptors.response.use(
  (res) => {
    if (res.data.code !== 0) {
      showFailToast(res.data.message || '操作失败')
      return Promise.reject(new Error(res.data.message))
    }
    return res.data.data
  },
  (err) => {
    showFailToast('网络异常，请检查后端是否启动')
    return Promise.reject(err)
  }
)

export const api = {
  dashboard: () => http.get('/dashboard'),
  postpone: (id, newDate) => http.post(`/sessions/${id}/postpone`, { newDate }),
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
