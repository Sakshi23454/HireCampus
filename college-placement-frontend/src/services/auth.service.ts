import { api } from '../lib/axios'
import type { LoginRequest, LoginResponse, SignupResponse } from '../types/auth.types'

export const authService = {
  login: (data: LoginRequest) => api.post<LoginResponse>('/api/auth/login', data).then(r => r.data),
  studentSignup: (data: Record<string, unknown>) => api.post<SignupResponse>('/api/auth/student-signup', data).then(r => r.data),
  companySignup: (data: Record<string, unknown>) => api.post<SignupResponse>('/api/auth/company-signup', data).then(r => r.data),
  collegeSignup: (data: Record<string, unknown>) => api.post<SignupResponse>('/api/auth/college-signup', data).then(r => r.data),
  verifyEmail: (token: string) => api.get<string>('/api/auth/verify-email', { params: { token } }).then(r => r.data),
  forgotPassword: (email: string) => api.post<string>('/api/auth/forgot-password', { email }).then(r => r.data),
  resetPassword: (data: { token: string; newPassword: string; confirmPassword: string }) => api.post<string>('/api/auth/reset-password', data).then(r => r.data),
}
