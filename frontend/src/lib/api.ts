import axios from 'axios'

const API_BASE = import.meta.env.VITE_API_BASE || 'http://localhost:8080'

export const api = axios.create({ baseURL: API_BASE })

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers = config.headers || {}
    config.headers['Authorization'] = `Bearer ${token}`
  }
  return config
})

export const auth = {
  async login(email: string, password: string) {
    const { data } = await api.post('/api/auth/login', { email, password })
    localStorage.setItem('token', data.token)
    return data
  },
  async register(email: string, password: string, displayName?: string) {
    const { data } = await api.post('/api/auth/register', { email, password, displayName })
    localStorage.setItem('token', data.token)
    return data
  },
}

export const words = {
  async search(params: { language?: string; q?: string; page?: number; size?: number }) {
    const { data } = await api.get('/api/words', { params })
    return data
  },
  async addToQueue(wordId: number) {
    const { data } = await api.post(`/api/words/queue/${wordId}`)
    return data
  },
  async suggest(language = 'en', limit = 20) {
    const { data } = await api.get('/api/words/suggest', { params: { language, limit } })
    return data as Array<any>
  },
}

export const review = {
  async queue(page = 0, size = 20) {
    const { data } = await api.get('/api/review/queue', { params: { page, size } })
    return data
  },
  async grade(wordId: number, quality: number) {
    const { data } = await api.post(`/api/review/grade/${wordId}`, { quality })
    return data
  },
}
