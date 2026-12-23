import { useEffect, useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { BarChart3, BriefcaseBusiness, Building2, CheckCircle2 } from 'lucide-react'
import { toast } from 'sonner'
import { DashboardLayout, type NavItem } from '../../components/layout/DashboardLayout'
import { Badge, Button, Card, CardContent, Input, Label, PageHeader, LoadingSkeleton } from '../../components/ui/ui'
import { companyService } from '../../services/company.service'
import type { ApiError } from '../../types/common.types'
const nav:NavItem[]=[{label:'Overview',to:'/company/dashboard',icon:<BarChart3 size={18}/>},{label:'Company Profile',to:'/company/profile',icon:<Building2 size={18}/>},{label:'My Jobs',to:'/company/jobs',icon:<BriefcaseBusiness size={18}/>},{label:'Applications',to:'/company/applications',icon:<CheckCircle2 size={18}/>}]
export function CompanyProfile(){
 const qc=useQueryClient();const {data,isLoading}=useQuery({queryKey:['company','profile'],queryFn:companyService.profile});const [form,setForm]=useState<Record<string,string>>({})
 useEffect(()=>{if(data)setForm({name:data.name,website:data.website||'',industry:data.industry,size:data.size,description:data.description||'',address:data.address||'',city:data.city,state:data.state,phone:data.phone||''})},[data])
 const mutation=useMutation({mutationFn:()=>companyService.updateProfile(form),onSuccess:()=>{toast.success('Company profile updated');qc.invalidateQueries({queryKey:['company','profile']})},onError:(e:ApiError)=>toast.error(e.message)})
 return <DashboardLayout nav={nav}><PageHeader title="Company profile" description="Manage your organization details" action={data&&<Badge tone={data.isApproved?'green':'amber'}>{data.isApproved?'Approved':'Pending approval'}</Badge>}/>{isLoading?<LoadingSkeleton/>:data&&<Card><CardContent><div className="mb-5"><Label>Email</Label><Input value={data.email} readOnly/></div><div className="grid gap-4 sm:grid-cols-2">{[['name','Company name'],['website','Website'],['industry','Industry'],['size','Company size'],['description','Description'],['address','Address'],['city','City'],['state','State'],['phone','Phone']].map(([key,label])=><div key={key}>{key==='description'?<><Label>{label}</Label><textarea className="min-h-24 w-full rounded-lg border border-slate-200 p-3 text-sm" value={form[key]||''} onChange={e=>setForm(v=>({...v,[key]:e.target.value}))}/></>:<><Label>{label}</Label><Input value={form[key]||''} onChange={e=>setForm(v=>({...v,[key]:e.target.value}))}/></>}</div>)}</div><Button className="mt-5" onClick={()=>mutation.mutate()} disabled={mutation.isPending}>Save profile</Button></CardContent></Card>}</DashboardLayout>
}
