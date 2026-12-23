import { AlertTriangle, ArrowLeft } from 'lucide-react'
import { Link } from 'react-router-dom'
import { Button } from '../../components/ui/ui'
export function UnauthorizedPage(){return <SimpleError title="Access denied" text="Your account does not have permission to view this page." />}
export function NotFoundPage(){return <SimpleError title="Page not found" text="The page you requested does not exist." />}
function SimpleError({title,text}:{title:string;text:string}){return <div className="grid min-h-screen place-items-center bg-slate-50 p-5"><div className="w-full max-w-md text-center"><div className="mx-auto grid h-14 w-14 place-items-center rounded-full bg-red-50 text-red-600"><AlertTriangle/></div><h1 className="mt-5 text-2xl font-bold">{title}</h1><p className="mt-2 text-slate-500">{text}</p><Link to="/" className="mt-6 inline-block"><Button variant="outline"><ArrowLeft size={16}/>Back to portal</Button></Link></div></div>}
