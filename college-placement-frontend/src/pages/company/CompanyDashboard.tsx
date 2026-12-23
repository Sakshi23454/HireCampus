import { useQuery } from '@tanstack/react-query'
import { BarChart3, BriefcaseBusiness, Building2, CheckCircle2, Inbox } from 'lucide-react'
import { DashboardLayout, type NavItem } from '../../components/layout/DashboardLayout'
import { PageHeader, StatCard, LoadingSkeleton } from '../../components/ui/ui'
import { companyService } from '../../services/company.service'
const nav:NavItem[]=[{label:'Overview',to:'/company/dashboard',icon:<BarChart3 size={18}/>},{label:'Company Profile',to:'/company/profile',icon:<Building2 size={18}/>},{label:'My Jobs',to:'/company/jobs',icon:<BriefcaseBusiness size={18}/>},{label:'Applications',to:'/company/applications',icon:<CheckCircle2 size={18}/>}]
export function CompanyDashboard(){
 const jobs=useQuery({queryKey:['company','jobs'],queryFn:companyService.jobs});const apps=useQuery({queryKey:['company','applications'],queryFn:companyService.applications})
 const isLoading=jobs.isLoading||apps.isLoading;const shortlisted=apps.data?.filter(a=>a.status==='shortlisted').length||0;const hired=apps.data?.filter(a=>a.status==='hired').length||0
 return <DashboardLayout nav={nav}><PageHeader title="Company overview" description="Jobs and candidate activity"/>{isLoading?<LoadingSkeleton/>:<div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-5"><StatCard title="Total jobs" value={jobs.data?.length||0} icon={<BriefcaseBusiness/>}/><StatCard title="Active jobs" value={jobs.data?.filter(j=>j.isActive).length||0} icon={<CheckCircle2/>} tone="green"/><StatCard title="Applications" value={apps.data?.length||0} icon={<Inbox/>} tone="teal"/><StatCard title="Shortlisted" value={shortlisted} icon={<CheckCircle2/>} tone="amber"/><StatCard title="Hired" value={hired} icon={<CheckCircle2/>} tone="green"/></div>}</DashboardLayout>
}
