import { useQuery } from '@tanstack/react-query'
import { BarChart3, Building2, GraduationCap, Users } from 'lucide-react'
import { DashboardLayout, type NavItem } from '../../components/layout/DashboardLayout'
import { Card, CardContent, PageHeader, StatCard, LoadingSkeleton } from '../../components/ui/ui'
import { collegeService } from '../../services/college.service'
const nav:NavItem[]=[{label:'Overview',to:'/college/dashboard',icon:<BarChart3 size={18}/>},{label:'My Profile',to:'/college/profile',icon:<Building2 size={18}/>},{label:'Students',to:'/college/students',icon:<GraduationCap size={18}/>},{label:'Placements',to:'/college/placements',icon:<Users size={18}/>}]
export function CollegeDashboard(){
 const students=useQuery({queryKey:['college','students'],queryFn:collegeService.students})
 const placements=useQuery({queryKey:['college','placements'],queryFn:collegeService.placements})
 const isLoading=students.isLoading||placements.isLoading
 const total=students.data?.length||0; const hired=placements.data?.length||0; const percent=total?Math.round(hired/total*100):0
 return <DashboardLayout nav={nav}><PageHeader title="College overview" description="Student and placement summary"/>{isLoading?<LoadingSkeleton/>:<div className="grid gap-4 sm:grid-cols-3"><StatCard title="Total students" value={total} icon={<GraduationCap/>}/><StatCard title="Hired students" value={hired} icon={<Users/>} tone="green"/><StatCard title="Placement percentage" value={`${percent}%`} icon={<BarChart3/>} tone="teal"/></div>}<Card className="mt-6"><CardContent><p className="text-sm text-slate-500">Placement percentage is calculated from the available college student and hired placement lists.</p></CardContent></Card></DashboardLayout>
}
