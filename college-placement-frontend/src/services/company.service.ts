import { api } from '../lib/axios'
import type { Company } from '../types/admin.types'
import type { Application, Job } from '../types/company.types'
import type { MessageResponse } from '../types/common.types'
export const companyService = {
  profile: () => api.get<Company>('/api/company/profile').then(r => r.data),
  updateProfile: (data: Record<string, unknown>) => api.patch<Company>('/api/company/profile', data).then(r => r.data),
  jobs: () => api.get<Job[]>('/api/company/jobs').then(r => r.data),
  job: (id: number) => api.get<Job>(`/api/company/jobs/${id}`).then(r => r.data),
  createJob: (data: Record<string, unknown>) => api.post<Job>('/api/company/jobs', data).then(r => r.data),
  updateJob: (id: number, data: Record<string, unknown>) => api.patch<Job>(`/api/company/jobs/${id}`, data).then(r => r.data),
  deleteJob: (id: number) => api.delete<MessageResponse>(`/api/company/jobs/${id}`).then(r => r.data),
  applications: () => api.get<Application[]>('/api/company/applications').then(r => r.data),
  updateApplicationStatus: (id: number, status: string) => api.patch<Application>(`/api/company/applications/${id}/status`, { status }).then(r => r.data),
  resume: (applicationId: number) => api.get<{ resumeUrl: string }>(`/api/company/applications/${applicationId}/resume`).then(r => r.data),
}
