import axios from 'axios'
import { useAuthStore } from '@/store/auth.store'

export const apiClient = axios.create({
  baseURL:         process.env.NEXT_PUBLIC_API_BASE_URL,
  timeout:         15_000,
  withCredentials: true,
  headers: { 'Content-Type': 'application/json' },
})

// Request: attach JWT
apiClient.interceptors.request.use((config) => {
  const token = useAuthStore.getState().token
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  config.headers['X-Correlation-Id'] = crypto.randomUUID()
  return config
})

// Response: handle 401 globally
apiClient.interceptors.response.use(
  (res) => res,
  (error) => {
    if (error.response?.status === 401) {
      useAuthStore.getState().logout()
      if (typeof window !== 'undefined') {
        window.location.href = '/login?reason=session_expired'
      }
    }
    return Promise.reject(error)
  }
)
