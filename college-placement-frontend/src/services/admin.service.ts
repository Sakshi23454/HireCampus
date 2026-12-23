import { api } from '../lib/axios'
import type { AdminAnalytics, College, Company, Student } from '../types/admin.types'
import type { MessageResponse } from '../types/common.types'
export const adminService = {
  analytics: () => api.get<AdminAnalytics>('/api/admin/analytics').then(r => r.data),
  colleges: () => api.get<College[]>('/api/admin/colleges').then(r => r.data),
  createCollege: (data: Record<string, unknown>) => api.post<College>('/api/admin/colleges', data).then(r => r.data),
  deleteCollege: (id: number) => api.delete<MessageResponse>(`/api/admin/colleges/${id}`).then(r => r.data),
  companies: (filter?: string) => api.get<Company[]>('/api/admin/companies', { params: filter ? { filter } : {} }).then(r => r.data),
  createCompany: (data: Record<string, unknown>) => api.post<Company>('/api/admin/companies', data).then(r => r.data),
  approval: (id: number, isApproved: boolean) => api.patch<Company>(`/api/admin/companies/${id}/approval`, { isApproved }).then(r => r.data),
  deleteCompany: (id: number) => api.delete<MessageResponse>(`/api/admin/companies/${id}`).then(r => r.data),
  students: () => api.get<Student[]>('/api/admin/students').then(r => r.data),
  student: (id: number) => api.get<Student>(`/api/admin/students/${id}`).then(r => r.data),
  createStudent: (data: Record<string, unknown>) => api.post<Student>('/api/admin/students', data).then(r => r.data),
  updateStudent: (id: number, data: Record<string, unknown>) => api.patch<Student>(`/api/admin/students/${id}`, data).then(r => r.data),
  deleteStudent: (id: number) => api.delete<MessageResponse>(`/api/admin/students/${id}`).then(r => r.data),
}
