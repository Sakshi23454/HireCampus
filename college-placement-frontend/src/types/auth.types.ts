import type { Role } from './common.types'
export type { Role } from './common.types'
export interface LoginRequest { email: string; password: string; role: Role }
export interface LoginResponse { token: string; message: string; userId: number; name: string; email: string; role: Role }
export interface SignupResponse { id: number; name: string; email: string; role: Role; message: string }
