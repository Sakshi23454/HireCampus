import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { GraduationCap, Eye, EyeOff } from 'lucide-react'
import { Link, Navigate, useNavigate, useSearchParams } from 'react-router-dom'
import { toast } from 'sonner'
import { authService } from '../../services/auth.service'
import { useAuth } from '../../contexts/AuthContext'
import { Button, Input, Label, Card, CardContent } from '../../components/ui/ui'
import type { ApiError } from '../../types/common.types'

function AuthShell({title,subtitle,children}:{title:string;subtitle:string;children:React.ReactNode}){return <div className="relative grid min-h-screen place-items-center overflow-hidden bg-slate-50 p-4"><div className="absolute left-[10%] top-[10%] h-72 w-72 rounded-full bg-blue-100/70 blur-3xl"/><div className="absolute bottom-[8%] right-[8%] h-64 w-64 rounded-full bg-indigo-100/60 blur-3xl"/><div className="relative w-full max-w-md"><Link to="/" className="mb-6 flex items-center justify-center gap-2.5 text-lg font-bold text-slate-900"><span className="grid h-10 w-10 place-items-center rounded-xl bg-gradient-to-br from-blue-600 to-indigo-700 text-white shadow-lg shadow-blue-700/20"><GraduationCap size={21}/></span>HireCampus</Link><Card className="border-slate-200/80 shadow-[0_24px_70px_-35px_rgba(15,23,42,.45)]"><CardContent className="p-6 sm:p-8"><h1 className="text-2xl font-bold tracking-tight text-slate-950">{title}</h1><p className="mt-1.5 text-sm leading-6 text-slate-500">{subtitle}</p><div className="mt-6">{children}</div></CardContent></Card></div></div>}
function ErrorText({error}:{error?:string}){return error?<p className="mt-1 text-xs text-red-600">{error}</p>:null}

export function LoginPage(){
  const {user,login}=useAuth(); const navigate=useNavigate(); const [show,setShow]=useState(false)
  const schema=z.object({email:z.string().email('Enter a valid email'),password:z.string().min(1,'Password is required'),role:z.enum(['ADMIN','COLLEGE','COMPANY','STUDENT'])})
  const {register,handleSubmit,formState:{errors,isSubmitting}}=useForm<z.infer<typeof schema>>({resolver:zodResolver(schema),defaultValues:{role:'STUDENT'}})
  if(user) return <Navigate to={`/${user.role.toLowerCase()}/dashboard`} replace/>
  const submit=async(data:z.infer<typeof schema>)=>{try{const res=await authService.login(data);login(res);toast.success(res.message||'Login successful');navigate(`/${res.role.toLowerCase()}/dashboard`)}catch(e){const err=e as ApiError;toast.error(err.message||'Unable to login')}} 
  return <AuthShell title="Welcome back" subtitle="Sign in to your HireCampus account"><form className="space-y-4" onSubmit={handleSubmit(submit)}><div><Label>Email</Label><Input type="email" placeholder="you@example.com" {...register('email')}/><ErrorText error={errors.email?.message}/></div><div><Label>Password</Label><div className="relative"><Input type={show?'text':'password'} placeholder="Enter your password" {...register('password')}/><button type="button" className="absolute right-3 top-2.5 text-slate-400" onClick={()=>setShow(v=>!v)}>{show?<EyeOff size={18}/>:<Eye size={18}/>}</button></div><ErrorText error={errors.password?.message}/></div><div><Label>Account role</Label><select className="h-10 w-full rounded-lg border border-[hsl(var(--border))] bg-white px-3 text-sm" {...register('role')}><option value="STUDENT">Student</option><option value="COLLEGE">College</option><option value="COMPANY">Company</option><option value="ADMIN">Admin</option></select></div><div className="flex justify-end"><Link to="/forgot-password" className="text-sm font-semibold text-blue-700">Forgot password?</Link></div><Button className="w-full" disabled={isSubmitting}>{isSubmitting?'Signing in...':'Sign in'}</Button><p className="text-center text-sm text-slate-500">New here? <Link className="font-semibold text-blue-700" to="/register">Create account</Link></p></form></AuthShell>
}

const passwordSchema=z.object({password:z.string().min(8,'Password must be at least 8 characters'),confirm:z.string()}).refine(v=>v.password===v.confirm,{message:'Passwords do not match',path:['confirm']})

export function RegisterPage(){
  const [role,setRole]=useState<'student'|'company'|'college'>('student')
  const navigate=useNavigate()
  return <AuthShell title="Create an account" subtitle="Choose the type of account you want to register">
    <div className="space-y-4">
      <div><Label htmlFor="registration-role">Account type</Label><select id="registration-role" className="h-10 w-full rounded-lg border border-[hsl(var(--border))] bg-white px-3 text-sm" value={role} onChange={event=>setRole(event.target.value as typeof role)}><option value="student">Student</option><option value="company">Company</option><option value="college">College</option></select></div>
      <Button className="w-full" onClick={()=>navigate(`/register/${role}`)}>Continue to registration</Button>
      <p className="text-center text-sm text-slate-500">Already have an account? <Link className="font-semibold text-blue-700" to="/login">Sign in</Link></p>
    </div>
  </AuthShell>
}

export function StudentRegisterPage(){
  const navigate=useNavigate()
  const schema=z.object({firstName:z.string().min(1,'First name is required'),lastName:z.string().min(1,'Last name is required'),email:z.string().email('Enter a valid email'),collegeId:z.number().positive('Enter a valid college ID'),rollNumber:z.string().min(1,'Roll number is required'),stream:z.string().min(1,'Stream is required'),graduationYear:z.number().min(2000),cgpa:z.number().min(0).max(10),phone:z.string().min(1,'Phone is required')}).extend(passwordSchema.shape)
  const {register,handleSubmit,formState:{errors,isSubmitting}}=useForm<z.infer<typeof schema>>({resolver:zodResolver(schema),defaultValues:{graduationYear:new Date().getFullYear()+1,cgpa:0}})
  const submit=async(data:z.infer<typeof schema>)=>{try{const res=await authService.studentSignup(data);toast.success(res.message);navigate('/login')}catch(e){toast.error((e as ApiError).message||'Registration failed')}} 
  return <AuthShell title="Create student account" subtitle="Your email will require verification before login"><form className="space-y-3" onSubmit={handleSubmit(submit)}>{[
    ['firstName','First name','text'],['lastName','Last name','text'],['email','Email','email'],['collegeId','College ID','number'],['rollNumber','Roll number','text'],['stream','Stream','text'],['graduationYear','Graduation year','number'],['cgpa','CGPA','number'],['phone','Phone','tel'],['password','Password','password'],['confirm','Confirm password','password']
  ].map(([name,label,type])=>{const key=name as keyof z.infer<typeof schema>;return <div key={name}><Label>{label}</Label><Input type={type} step={name==='cgpa'?'0.01':undefined} {...register(key as never, ['collegeId','graduationYear','cgpa'].includes(name)?{valueAsNumber:true}:undefined)}/><ErrorText error={(errors as Record<string,{message?:string}>)[key]?.message}/></div>})}<Button className="w-full" disabled={isSubmitting}>{isSubmitting?'Creating account...':'Create account'}</Button><p className="text-center text-xs text-slate-500">You need the ID assigned to your college. There is currently no public college directory endpoint.</p><p className="text-center text-xs text-slate-500">Registering another account type? <Link className="font-semibold text-blue-700" to="/register">Choose a role</Link></p></form></AuthShell>
}

export function CompanyRegisterPage(){
  const navigate=useNavigate()
  const schema=z.object({name:z.string().min(1,'Company name is required'),email:z.string().email(),industry:z.string().min(1),size:z.string().min(1),city:z.string().min(1),state:z.string().min(1),website:z.string().optional(),address:z.string().optional(),description:z.string().optional(),phone:z.string().optional(),password:z.string().min(8)})
  const {register,handleSubmit,formState:{errors,isSubmitting}}=useForm<z.infer<typeof schema>>({resolver:zodResolver(schema)})
  const submit=async(data:z.infer<typeof schema>)=>{try{const res=await authService.companySignup(data);toast.success(res.message);navigate('/login')}catch(e){toast.error((e as ApiError).message||'Registration failed')}}
  return <AuthShell title="Register your company" subtitle="Admin approval is required before login"><form className="space-y-3" onSubmit={handleSubmit(submit)}>{[['name','Company name','text'],['email','Email','email'],['password','Password','password'],['industry','Industry','text'],['size','Company size','text'],['website','Website','url'],['description','Description','text'],['address','Address','text'],['city','City','text'],['state','State','text'],['phone','Phone','tel']].map(([name,label,type])=>{const key=name as keyof z.infer<typeof schema>;return <div key={name}><Label>{label}</Label><Input type={type} {...register(key)}/><ErrorText error={(errors as Record<string,{message?:string}>)[key]?.message}/></div>})}<Button className="w-full" disabled={isSubmitting}>Submit for approval</Button></form></AuthShell>
}

export function CollegeRegisterPage(){
  const navigate=useNavigate()
  const schema=z.object({name:z.string().min(1),email:z.string().email(),password:z.string().min(8),address:z.string().min(1),city:z.string().min(1),state:z.string().min(1),phone:z.string().min(1),establishedYear:z.number().min(1800)})
  const {register,handleSubmit,formState:{errors,isSubmitting}}=useForm<z.infer<typeof schema>>({resolver:zodResolver(schema),defaultValues:{establishedYear:new Date().getFullYear()}})
  const submit=async(data:z.infer<typeof schema>)=>{try{const res=await authService.collegeSignup(data);toast.success(res.message);navigate('/login')}catch(e){toast.error((e as ApiError).message||'Registration failed')}}
  return <AuthShell title="Register your college" subtitle="Create a college placement account"><form className="space-y-3" onSubmit={handleSubmit(submit)}>{[['name','College name','text'],['email','Email','email'],['password','Password','password'],['address','Address','text'],['city','City','text'],['state','State','text'],['phone','Phone','tel'],['establishedYear','Established year','number']].map(([name,label,type])=>{const key=name as keyof z.infer<typeof schema>;return <div key={name}><Label>{label}</Label><Input type={type} {...register(key as never,name==='establishedYear'?{valueAsNumber:true}:undefined)}/><ErrorText error={(errors as Record<string,{message?:string}>)[key]?.message}/></div>})}<Button className="w-full" disabled={isSubmitting}>Create college account</Button></form></AuthShell>
}

export function ForgotPasswordPage(){
  const [sent,setSent]=useState(false)
  const schema=z.object({email:z.string().email()}); const {register,handleSubmit,formState:{errors,isSubmitting}}=useForm<z.infer<typeof schema>>({resolver:zodResolver(schema)})
  const submit=async(data:z.infer<typeof schema>)=>{try{const res=await authService.forgotPassword(data.email);toast.success(typeof res==='string'?res:'If the account exists, reset instructions were sent');setSent(true)}catch(e){toast.error((e as ApiError).message||'Unable to process request')}}
  return <AuthShell title="Reset password" subtitle="Student, company and college accounts only">{sent?<div className="rounded-lg bg-emerald-50 p-4 text-sm text-emerald-700">If the account exists, password reset instructions have been sent.</div>:<form className="space-y-4" onSubmit={handleSubmit(submit)}><div><Label>Email</Label><Input type="email" {...register('email')}/><ErrorText error={errors.email?.message}/></div><Button className="w-full" disabled={isSubmitting}>Send reset link</Button></form>}<Link className="mt-5 block text-center text-sm font-semibold text-blue-700" to="/login">Back to login</Link></AuthShell>
}
export function ResetPasswordPage(){
  const [params]=useSearchParams(); const navigate=useNavigate(); const schema=z.object({newPassword:z.string().min(8),confirmPassword:z.string()}).refine(v=>v.newPassword===v.confirmPassword,{message:'Passwords do not match',path:['confirmPassword']})
  const {register,handleSubmit,formState:{errors,isSubmitting}}=useForm<z.infer<typeof schema>>({resolver:zodResolver(schema)})
  const submit=async(data:z.infer<typeof schema>)=>{try{await authService.resetPassword({token:params.get('token')||'',...data});toast.success('Password reset successful');navigate('/login')}catch(e){toast.error((e as ApiError).message||'Reset link is invalid or expired')}}
  return <AuthShell title="Choose a new password" subtitle="Enter and confirm your new password"><form className="space-y-4" onSubmit={handleSubmit(submit)}><div><Label>New password</Label><Input type="password" {...register('newPassword')}/><ErrorText error={errors.newPassword?.message}/></div><div><Label>Confirm password</Label><Input type="password" {...register('confirmPassword')}/><ErrorText error={errors.confirmPassword?.message}/></div><Button className="w-full" disabled={isSubmitting||!params.get('token')}>Reset password</Button>{!params.get('token')&&<p className="text-xs text-red-600">No reset token was found in the link.</p>}</form></AuthShell>
}
export function VerifyEmailPage(){
  const [params]=useSearchParams(); const [state,setState]=useState<'idle'|'success'|'error'>('idle')
  const verify=async()=>{try{const res=await authService.verifyEmail(params.get('token')||'');toast.success(typeof res==='string'?res:'Email verified');setState('success')}catch(e){toast.error((e as ApiError).message||'Verification link is invalid or expired');setState('error')}}
  return <AuthShell title="Email verification" subtitle="Verify your student account">{state==='success'?<p className="text-sm text-emerald-700">Your email has been verified. You can now sign in.</p>:<><p className="mb-4 text-sm text-slate-500">{state==='error'?'The verification link could not be used.':'Confirm this verification link before signing in.'}</p><Button className="w-full" onClick={verify} disabled={!params.get('token')}>Verify email</Button></>}<Link className="mt-5 block text-center text-sm font-semibold text-blue-700" to="/login">Go to login</Link></AuthShell>
}
