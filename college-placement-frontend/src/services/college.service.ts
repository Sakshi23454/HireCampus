import { api } from '../lib/axios'
import type { CollegeProfile, CollegePlacement } from '../types/college.types'
import type { Student } from '../types/admin.types'
export const collegeService = {
  profile: () => api.get<CollegeProfile>('/api/college/profile').then(r => r.data),
  students: () => api.get<Student[]>('/api/college/students').then(r => r.data),
  createStudent: (data: Record<string, unknown>) => api.post<Student>('/api/college/students', data).then(r => r.data),
  placements: () => api.get<CollegePlacement[]>('/api/college/placements').then(r => r.data),
}
