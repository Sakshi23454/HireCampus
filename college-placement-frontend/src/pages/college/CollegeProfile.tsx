import { useQuery } from '@tanstack/react-query'
import { BarChart3, Building2, GraduationCap, Users } from 'lucide-react'
import { DashboardLayout, type NavItem } from '../../components/layout/DashboardLayout'
import { Card, CardContent, PageHeader, LoadingSkeleton } from '../../components/ui/ui'
import { collegeService } from '../../services/college.service'
const nav:NavItem[]=[{label:'Overview',to:'/college/dashboard',icon:<BarChart3 size={18}/>},{label:'My Profile',to:'/college/profile',icon:<Building2 size={18}/>},{label:'Students',to:'/college/students',icon:<GraduationCap size={18}/>},{label:'Placements',to:'/college/placements',icon:<Users size={18}/>}]
export function CollegeProfile(){const {data,isLoading}=useQuery({queryKey:['college','profile'],queryFn:collegeService.profile});return <DashboardLayout nav={nav}><PageHeader title="My profile" description="College account information"/>{isLoading?<LoadingSkeleton/>:data&&<Card><CardContent><div className="grid gap-6 sm:grid-cols-2">{[['College name',data.name],['Email',data.email],['Address',data.address],['City',data.city],['State',data.state],['Phone',data.phone],['Established year',String(data.establishedYear)]].map(([l,v])=> <div key={l}><p className="text-xs font-semibold uppercase text-slate-400">{l}</p><p className="mt-1 font-medium">{v}</p></div>)}</div></CardContent></Card>}</DashboardLayout>}
