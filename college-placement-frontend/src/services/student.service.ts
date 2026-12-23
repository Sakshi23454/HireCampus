import { api } from '../lib/axios'
import type { Student } from '../types/admin.types'
import type { Application, Job } from '../types/company.types'
export const studentService = {
  profile: () => api.get<Student>('/api/student/profile').then(r => r.data),
  updateProfile: (data: Record<string, unknown>) => api.patch<Student>('/api/student/profile', data).then(r => r.data),
  jobs: (params?: { search?: string; jobType?: string; location?: string }) => api.get<Job[]>('/api/student/jobs', { params }).then(r => r.data),
  apply: (jobId: number, coverLetter: string) => api.post<Application>('/api/student/applications', { jobId, coverLetter }).then(r => r.data),
  applications: () => api.get<Application[]>('/api/student/applications').then(r => r.data),
  skills: () => api.get<string[]>('/api/student/skills').then(r => r.data),
  addSkill: (skill: string) => api.post<string[]>('/api/student/skills', { skill }).then(r => r.data),
  deleteSkill: (skill: string) => api.delete<string[]>(`/api/student/skills/${encodeURIComponent(skill)}`).then(r => r.data),
  resume: () => api.get<{ message: string; resumeUrl?: string }>('/api/student/resume').then(r => r.data),
  uploadResume: (file: File, onUploadProgress?: (progress: number) => void) => {
    const form = new FormData()
    form.append('file', file)
    return api.post<{ message: string; resumeUrl: string }>('/api/student/resume', form, {
      onUploadProgress: (event) => onUploadProgress?.(event.total ? Math.round((event.loaded * 100) / event.total) : 0),
    }).then(r => r.data)
  },
}
