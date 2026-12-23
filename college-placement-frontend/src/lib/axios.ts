import axios from 'axios'
import { env } from '../config/env'
import type { ApiError } from '../types/common.types'

export const api = axios.create({
  baseURL: env.apiBaseUrl,
  headers: { 'Content-Type': 'application/json' },
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('campusconnect.jwt')
  if (token) config.headers.Authorization = `Bearer ${token}`
  if (config.data instanceof FormData) delete config.headers['Content-Type']
  return config
})

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const data = error.response?.data as ApiError | undefined
    const parsed: ApiError = data?.message
      ? data
      : { status: error.response?.status ?? 0, message: error.message || 'Unable to reach the server.' }
    if (parsed.status === 401) localStorage.removeItem('campusconnect.jwt')
    return Promise.reject(parsed)
  },
)
