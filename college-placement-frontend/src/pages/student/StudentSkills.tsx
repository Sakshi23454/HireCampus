import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { BriefcaseBusiness, CheckCircle2, ClipboardList, Inbox, Plus, Trash2, User } from 'lucide-react'
import { toast } from 'sonner'
import { DashboardLayout, type NavItem } from '../../components/layout/DashboardLayout'
import { Badge, Button, Card, CardContent, EmptyState, Input, LoadingSkeleton, PageHeader } from '../../components/ui/ui'
import { studentService } from '../../services/student.service'
import type { ApiError } from '../../types/common.types'
function NavIcon(){return <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M3 3v18h18"/></svg>}
const nav:NavItem[]=[{label:'Overview',to:'/student/dashboard',icon:<NavIcon/>},{label:'My Profile',to:'/student/profile',icon:<User size={18}/>},{label:'Find Jobs',to:'/student/jobs',icon:<BriefcaseBusiness size={18}/>},{label:'My Applications',to:'/student/applications',icon:<ClipboardList size={18}/>},{label:'Skills',to:'/student/skills',icon:<CheckCircle2 size={18}/>},{label:'My Resume',to:'/student/resume',icon:<Inbox size={18}/>}]
export function StudentSkills(){
 const qc=useQueryClient();const [skill,setSkill]=useState('')
 const {data,isLoading}=useQuery({queryKey:['student','skills'],queryFn:studentService.skills})
 const add=useMutation({mutationFn:(v:string)=>studentService.addSkill(v),onSuccess:()=>{toast.success('Skill added');setSkill('');qc.invalidateQueries({queryKey:['student','skills']});qc.invalidateQueries({queryKey:['student','profile']})},onError:(e:ApiError)=>toast.error(e.message)})
 const remove=useMutation({mutationFn:(v:string)=>studentService.deleteSkill(v),onSuccess:()=>{toast.success('Skill removed');qc.invalidateQueries({queryKey:['student','skills']});qc.invalidateQueries({queryKey:['student','profile']})},onError:(e:ApiError)=>toast.error(e.message)})
 const submit=()=>{const value=skill.trim();if(!value)return;if(data?.some(s=>s.toLowerCase()==value.toLowerCase())){toast.error('Skill already exists');return}add.mutate(value)}
 return <DashboardLayout nav={nav}><PageHeader title="Skills" description="Maintain skills used for job eligibility"/><Card className="mb-5"><CardContent><div className="flex gap-2"><Input placeholder="Add a skill, for example Java" value={skill} maxLength={100} onChange={e=>setSkill(e.target.value)} onKeyDown={e=>{if(e.key==='Enter')submit()}}/><Button onClick={submit} disabled={add.isPending||!skill.trim()}><Plus size={16}/>Add skill</Button></div></CardContent></Card>{isLoading?<LoadingSkeleton/>:data?.length===0?<EmptyState title="No skills added" description="Add skills to build a complete student profile."/>:<div className="flex flex-wrap gap-3">{data?.map(s=><div key={s} className="flex items-center gap-2 rounded-lg border border-slate-200 bg-white px-3 py-2"><Badge tone="blue">{s}</Badge><button className="text-slate-400 hover:text-red-600" aria-label={`Remove ${s}`} onClick={()=>remove.mutate(s)}><Trash2 size={16}/></button></div>)}</div>}</DashboardLayout>
}
