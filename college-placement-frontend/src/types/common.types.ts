export type Role = 'ADMIN' | 'COLLEGE' | 'COMPANY' | 'STUDENT'
export interface ApiError {
  timestamp?: string
  status: number
  error?: string
  message: string
  path?: string
  validationErrors?: Record<string, string>
}
export interface MessageResponse { message: string; success: boolean }
