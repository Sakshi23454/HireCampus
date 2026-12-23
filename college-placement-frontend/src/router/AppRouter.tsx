import { Route, Routes } from 'react-router-dom'
import { LandingPage } from '../pages/public/LandingPage'
import { LoginPage, RegisterPage, StudentRegisterPage, CompanyRegisterPage, CollegeRegisterPage, ForgotPasswordPage, ResetPasswordPage, VerifyEmailPage } from '../pages/auth/AuthPages'
import { UnauthorizedPage, NotFoundPage } from '../pages/errors/ErrorPages'
import { AdminDashboard } from '../pages/admin/AdminDashboard'
import { AdminColleges } from '../pages/admin/AdminColleges'
import { AdminCompanies } from '../pages/admin/AdminCompanies'
import { AdminStudents } from '../pages/admin/AdminStudents'
import { CollegeDashboard } from '../pages/college/CollegeDashboard'
import { CollegeProfile } from '../pages/college/CollegeProfile'
import { CollegeStudents } from '../pages/college/CollegeStudents'
import { CollegePlacements } from '../pages/college/CollegePlacements'
import { CompanyDashboard } from '../pages/company/CompanyDashboard'
import { CompanyProfile } from '../pages/company/CompanyProfile'
import { CompanyJobs } from '../pages/company/CompanyJobs'
import { CompanyApplications } from '../pages/company/CompanyApplications'
import { StudentDashboard } from '../pages/student/StudentDashboard'
import { StudentProfile } from '../pages/student/StudentProfile'
import { StudentJobs } from '../pages/student/StudentJobs'
import { StudentApplications } from '../pages/student/StudentApplications'
import { StudentSkills } from '../pages/student/StudentSkills'
import { StudentResume } from '../pages/student/StudentResume'
import { ProtectedRoute } from './ProtectedRoute'

export function AppRouter() {
  return <Routes>
    <Route path="/" element={<LandingPage/>}/>
    <Route path="/login" element={<LoginPage/>}/>
    <Route path="/register" element={<RegisterPage/>}/>
    <Route path="/register/student" element={<StudentRegisterPage/>}/>
    <Route path="/register/company" element={<CompanyRegisterPage/>}/>
    <Route path="/register/college" element={<CollegeRegisterPage/>}/>
    <Route path="/forgot-password" element={<ForgotPasswordPage/>}/>
    <Route path="/reset-password" element={<ResetPasswordPage/>}/>
    <Route path="/verify-email" element={<VerifyEmailPage/>}/>
    <Route path="/unauthorized" element={<UnauthorizedPage/>}/>
    <Route element={<ProtectedRoute roles={['ADMIN']}/>}>
      <Route path="/admin/dashboard" element={<AdminDashboard/>}/>
      <Route path="/admin/colleges" element={<AdminColleges/>}/>
      <Route path="/admin/companies" element={<AdminCompanies/>}/>
      <Route path="/admin/students" element={<AdminStudents/>}/>
    </Route>
    <Route element={<ProtectedRoute roles={['COLLEGE']}/>}>
      <Route path="/college/dashboard" element={<CollegeDashboard/>}/>
      <Route path="/college/profile" element={<CollegeProfile/>}/>
      <Route path="/college/students" element={<CollegeStudents/>}/>
      <Route path="/college/placements" element={<CollegePlacements/>}/>
    </Route>
    <Route element={<ProtectedRoute roles={['COMPANY']}/>}>
      <Route path="/company/dashboard" element={<CompanyDashboard/>}/>
      <Route path="/company/profile" element={<CompanyProfile/>}/>
      <Route path="/company/jobs" element={<CompanyJobs/>}/>
      <Route path="/company/jobs/create" element={<CompanyJobs initialCreate/>}/>
      <Route path="/company/jobs/:id" element={<CompanyJobs/>}/>
      <Route path="/company/jobs/:id/edit" element={<CompanyJobs initialCreate/>}/>
      <Route path="/company/applications" element={<CompanyApplications/>}/>
    </Route>
    <Route element={<ProtectedRoute roles={['STUDENT']}/>}>
      <Route path="/student/dashboard" element={<StudentDashboard/>}/>
      <Route path="/student/profile" element={<StudentProfile/>}/>
      <Route path="/student/jobs" element={<StudentJobs/>}/>
      <Route path="/student/applications" element={<StudentApplications/>}/>
      <Route path="/student/skills" element={<StudentSkills/>}/>
      <Route path="/student/resume" element={<StudentResume/>}/>
    </Route>
    <Route path="/access-denied" element={<UnauthorizedPage/>}/>
    <Route path="*" element={<NotFoundPage/>}/>
  </Routes>
}
