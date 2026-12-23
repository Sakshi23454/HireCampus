import { useEffect, useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { BriefcaseBusiness, CheckCircle2, ClipboardList, Inbox, User } from 'lucide-react'
import { toast } from 'sonner'
import { DashboardLayout, type NavItem } from '../../components/layout/DashboardLayout'
import { Badge, Button, Card, CardContent, Input, Label, PageHeader, LoadingSkeleton } from '../../components/ui/ui'
import { studentService } from '../../services/student.service'
import type { ApiError } from '../../types/common.types'
function NavIcon(){return <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M3 3v18h18"/></svg>}
const nav:NavItem[]=[{label:'Overview',to:'/student/dashboard',icon:<NavIcon/>},{label:'My Profile',to:'/student/profile',icon:<User size={18}/>},{label:'Find Jobs',to:'/student/jobs',icon:<BriefcaseBusiness size={18}/>},{label:'My Applications',to:'/student/applications',icon:<ClipboardList size={18}/>},{label:'Skills',to:'/student/skills',icon:<CheckCircle2 size={18}/>},{label:'My Resume',to:'/student/resume',icon:<Inbox size={18}/>}]
export function StudentProfile(){
 const qc=useQueryClient();const {data,isLoading}=useQuery({queryKey:['student','profile'],queryFn:studentService.profile});const [form,setForm]=useState<Record<string,string|number|string[]>>({})
 useEffect(()=>{if(data)setForm({firstName:data.firstName,lastName:data.lastName,stream:data.stream,graduationYear:data.graduationYear,cgpa:data.cgpa,phone:data.phone,skills:data.skills||[]})},[data])
 const mutation=useMutation({mutationFn:()=>studentService.updateProfile(form),onSuccess:()=>{toast.success('Profile updated');qc.invalidateQueries({queryKey:['student','profile']})},onError:(e:ApiError)=>toast.error(e.message)})
 return <DashboardLayout nav={nav}><PageHeader title="My profile" description="Personal and academic information" action={data&&<Badge tone={data.isEmailVerified?'green':'amber'}>{data.isEmailVerified?'Email verified':'Email pending'}</Badge>}/>{isLoading?<LoadingSkeleton/>:data&&<Card><CardContent><div className="grid gap-4 sm:grid-cols-2">{[['firstName','First name'],['lastName','Last name'],['stream','Stream'],['graduationYear','Graduation year'],['cgpa','CGPA'],['phone','Phone']].map(([key,label])=><div key={key}><Label>{label}</Label><Input type={['graduationYear','cgpa'].includes(key)?'number':'text'} value={String(form[key]||'')} onChange={e=>setForm(v=>({...v,[key]:['graduationYear','cgpa'].includes(key)?Number(e.target.value):e.target.value}))}/></div>)}</div><div className="mt-4 grid gap-4 sm:grid-cols-3"><div><Label>Email</Label><Input value={data.email} readOnly/></div><div><Label>Roll number</Label><Input value={data.rollNumber} readOnly/></div><div><Label>College</Label><Input value={data.collegeName||''} readOnly/></div></div><Button className="mt-5" onClick={()=>mutation.mutate()} disabled={mutation.isPending}>Save profile</Button></CardContent></Card>}</DashboardLayout>
}
