import type { ButtonHTMLAttributes, HTMLAttributes, ReactNode } from 'react'
import { clsx } from 'clsx'

export function cn(...values: Array<string | false | null | undefined>) { return clsx(values) }
export function Button({ className, variant='primary', ...props }: ButtonHTMLAttributes<HTMLButtonElement> & { variant?: 'primary'|'secondary'|'outline'|'danger'|'ghost' }) {
  const variants = {
    primary:'bg-[hsl(var(--primary))] text-white shadow-sm shadow-blue-900/10 hover:-translate-y-0.5 hover:bg-blue-800 hover:shadow-md hover:shadow-blue-900/15',
    secondary:'bg-[hsl(var(--secondary))] text-white shadow-sm hover:-translate-y-0.5 hover:brightness-95',
    outline:'border border-[hsl(var(--border))] bg-white hover:-translate-y-0.5 hover:border-blue-200 hover:bg-blue-50/70 hover:text-blue-700',
    danger:'bg-red-600 text-white shadow-sm hover:-translate-y-0.5 hover:bg-red-700 hover:shadow-md',
    ghost:'hover:bg-slate-100 hover:text-slate-950'
  }
  return <button className={cn('inline-flex h-10 items-center justify-center gap-2 rounded-lg px-4 text-sm font-semibold active:translate-y-0 disabled:pointer-events-none disabled:opacity-50', variants[variant], className)} {...props} />
}
export function Card({ className, ...props }: HTMLAttributes<HTMLDivElement>) { return <div className={cn('rounded-xl border border-[hsl(var(--border))] bg-white shadow-[0_1px_2px_rgba(15,23,42,.04)] transition-shadow duration-200 hover:shadow-[0_12px_30px_-18px_rgba(15,23,42,.28)]', className)} {...props} /> }
export function CardContent({ className, ...props }: HTMLAttributes<HTMLDivElement>) { return <div className={cn('p-5', className)} {...props} /> }
export function Input(props: React.InputHTMLAttributes<HTMLInputElement>) { return <input {...props} className={cn('h-10 w-full rounded-lg border border-[hsl(var(--border))] bg-white px-3 text-sm shadow-sm outline-none transition hover:border-slate-300 focus:border-blue-500 focus:ring-4 focus:ring-blue-100', props.className)} /> }
export function Textarea(props: React.TextareaHTMLAttributes<HTMLTextAreaElement>) { return <textarea {...props} className={cn('min-h-24 w-full rounded-lg border border-[hsl(var(--border))] bg-white px-3 py-2 text-sm shadow-sm outline-none transition hover:border-slate-300 focus:border-blue-500 focus:ring-4 focus:ring-blue-100', props.className)} /> }
export function Label({ children, ...props }: HTMLAttributes<HTMLLabelElement> & { htmlFor?: string }) { return <label className="mb-1.5 block text-sm font-medium text-slate-700" {...props}>{children}</label> }
export function Badge({ children, tone='slate' }: { children: ReactNode; tone?: 'slate'|'green'|'amber'|'red'|'blue'|'teal' }) {
  const tones = { slate:'bg-slate-100 text-slate-700 ring-slate-200', green:'bg-emerald-50 text-emerald-700 ring-emerald-100', amber:'bg-amber-50 text-amber-700 ring-amber-100', red:'bg-red-50 text-red-700 ring-red-100', blue:'bg-blue-50 text-blue-700 ring-blue-100', teal:'bg-teal-50 text-teal-700 ring-teal-100' }
  return <span className={cn('inline-flex rounded-full px-2.5 py-1 text-xs font-semibold ring-1 ring-inset', tones[tone])}>{children}</span>
}
export function PageHeader({ title, description, action }: { title: string; description?: string; action?: ReactNode }) { return <div className="mb-7 flex flex-col gap-3 border-b border-slate-200/70 pb-5 sm:flex-row sm:items-end sm:justify-between"><div><h1 className="text-2xl font-bold tracking-tight text-slate-950">{title}</h1>{description && <p className="mt-1.5 text-sm text-slate-500">{description}</p>}</div>{action}</div> }
export function StatCard({ title, value, icon, tone='blue' }: { title: string; value: string|number; icon: ReactNode; tone?: 'blue'|'teal'|'amber'|'green'|'red' }) {
  const tones = { blue:'bg-blue-50 text-blue-700', teal:'bg-teal-50 text-teal-700', amber:'bg-amber-50 text-amber-700', green:'bg-emerald-50 text-emerald-700', red:'bg-red-50 text-red-700' }
  return <Card><CardContent className="flex items-center justify-between"><div><p className="text-sm font-medium text-slate-500">{title}</p><p className="mt-2 text-3xl font-bold text-slate-950">{value}</p></div><div className={cn('grid h-11 w-11 place-items-center rounded-xl', tones[tone])}>{icon}</div></CardContent></Card>
}
export function EmptyState({ title, description, action }: { title: string; description: string; action?: ReactNode }) { return <Card><CardContent className="py-12 text-center"><div className="mx-auto mb-3 h-10 w-10 rounded-full bg-slate-100" /><h3 className="font-semibold text-slate-900">{title}</h3><p className="mx-auto mt-1 max-w-sm text-sm text-slate-500">{description}</p>{action && <div className="mt-4">{action}</div>}</CardContent></Card> }
export function LoadingSkeleton({ rows=4 }: { rows?: number }) { return <div className="space-y-3">{Array.from({length:rows}).map((_,i)=><div key={i} className="h-16 animate-pulse rounded-xl bg-slate-100" />)}</div> }
