import { createContext, useContext, useMemo, useState, type ReactNode } from 'react'
import type { LoginResponse, Role } from '../types/auth.types'

interface AuthUser { userId: number; name: string; email: string; role: Role; token: string }
interface AuthContextValue { user: AuthUser | null; login: (data: LoginResponse) => void; logout: () => void }
const AuthContext = createContext<AuthContextValue | null>(null)
const storageKey = 'campusconnect.auth'

function readUser(): AuthUser | null {
  try { return JSON.parse(localStorage.getItem(storageKey) || 'null') as AuthUser | null } catch { return null }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(readUser)
  const login = (data: LoginResponse) => {
    const next = { userId: data.userId, name: data.name, email: data.email, role: data.role.toUpperCase() as Role, token: data.token }
    localStorage.setItem(storageKey, JSON.stringify(next))
    localStorage.setItem('campusconnect.jwt', data.token)
    setUser(next)
  }
  const logout = () => {
    localStorage.removeItem(storageKey)
    localStorage.removeItem('campusconnect.jwt')
    setUser(null)
  }
  const value = useMemo(() => ({ user, login, logout }), [user])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth must be used within AuthProvider')
  return context
}
