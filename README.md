# HireCampus – College Placement Portal

**College Placement & Recruitment Management System**

HireCampus is a full-stack web application that connects students, colleges, and companies through a centralized campus recruitment platform.

## Features

### Admin
- Admin authentication
- Dashboard and placement analytics
- Manage colleges, companies, and students
- Approve or reject company registrations

### College
- College dashboard
- Manage students
- View placement records

### Company
- Company registration and approval
- Manage job postings
- View applications
- Shortlist, reject, and hire candidates
- View student resumes

### Student
- Student registration and email verification
- Manage profile and skills
- Upload resume
- Search eligible jobs
- Apply for jobs
- Track application status

## Technology Stack

**Backend**
- Java
- Spring Boot
- Spring Security
- JWT Authentication
- Spring Data JPA / Hibernate
- MySQL
- Cloudinary

**Frontend**
- React
- TypeScript
- Vite
- Tailwind CSS
- shadcn/ui
- Axios
- TanStack Query
- Recharts

## Project Structure

```text
college-placement-portal/
├── college-placement-backend/
└── college-placement-frontend/
```

## Local Setup

### Backend
1. Configure MySQL database.
2. Configure application properties and environment variables.
3. Run the Spring Boot application.

### Frontend
```bash
cd college-placement-frontend
npm install
npm run dev
```

## Application Roles

- ADMIN
- COLLEGE
- COMPANY
- STUDENT