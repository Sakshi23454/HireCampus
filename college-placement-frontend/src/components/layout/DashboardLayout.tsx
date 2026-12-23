import { useState, type ReactNode } from 'react'
import { NavLink, useNavigate } from 'react-router-dom'
import { Bell, GraduationCap, LogOut, Menu, Moon, X } from 'lucide-react'
import { toast } from 'sonner'
import { useAuth } from '../../contexts/AuthContext'

export interface NavItem { label: string; to: string; icon: ReactNode }
export function DashboardLayout({ nav, children }: { nav: NavItem[]; children: ReactNode }) {
  const [open, setOpen] = useState(false)
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const signOut = () => { logout(); toast.success('Logged out successfully'); navigate('/login') }
  const toggleTheme = () => document.documentElement.classList.toggle('dark')
  const Sidebar = () => <div className="flex h-full flex-col"><div className="flex h-16 items-center gap-3 border-b border-sky-200 px-5"><div className="grid h-9 w-9 place-items-center rounded-lg bg-blue-600 text-white"><GraduationCap size={20}/></div><div><p className="text-sm font-bold text-slate-900">HireCampus</p><p className="text-xs text-slate-600">{user?.role} portal</p></div></div><nav className="flex-1 space-y-1 p-3">{nav.map(item => <NavLink key={item.to} to={item.to} onClick={()=>setOpen(false)} className={({isActive})=>`flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition ${isActive?'bg-blue-600 text-white':'text-slate-700 hover:bg-sky-200 hover:text-slate-950'}`}><span className="w-5">{item.icon}</span>{item.label}</NavLink>)}</nav><button onClick={signOut} className="m-3 flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium text-slate-700 hover:bg-sky-200 hover:text-slate-950"><LogOut size={18}/>Logout</button></div>
  return <div className="min-h-screen bg-[hsl(var(--background))]"><aside className="fixed inset-y-0 left-0 z-30 hidden w-64 bg-sky-100 lg:block"><Sidebar/></aside>{open && <div className="fixed inset-0 z-50 lg:hidden"><button aria-label="Close navigation" className="absolute inset-0 bg-slate-950/50" onClick={()=>setOpen(false)} /><aside className="absolute inset-y-0 left-0 w-72 bg-sky-100"><button className="absolute right-3 top-3 text-slate-700" onClick={()=>setOpen(false)}><X size={20}/></button><Sidebar/></aside></div>}<div className="lg:pl-64"><header className="sticky top-0 z-20 flex h-16 items-center justify-between border-b border-[hsl(var(--border))] bg-white/95 px-4 backdrop-blur lg:px-8"><div className="flex items-center gap-3"><button className="rounded-lg p-2 hover:bg-slate-100 lg:hidden" onClick={()=>setOpen(true)}><Menu size={20}/></button><div><p className="text-sm font-semibold text-slate-900">{user?.name}</p><p className="text-xs text-slate-500">{user?.email}</p></div></div><div className="flex items-center gap-1"><button className="rounded-lg p-2 text-slate-500 hover:bg-slate-100" aria-label="Toggle theme" onClick={toggleTheme}><Moon size={18}/></button><button className="rounded-lg p-2 text-slate-500 hover:bg-slate-100" aria-label="Notifications"><Bell size={18}/></button></div></header><main className="p-4 lg:p-8">{children}</main></div></div>
}
