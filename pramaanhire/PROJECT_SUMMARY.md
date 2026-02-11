# 📘 PramaanHire - Complete Project Documentation

## 🚀 Project Overview
PramaanHire is an **Evidence-Based AI-Powered Hiring Platform** designed to streamline the recruitment process. It features role-based access for HR and Candidates, automated resume parsing, intelligent AI evaluation, and automated communication workflows.

---

## 🛠️ Tech Stack & Dependencies
- **Framework**: Spring Boot 3.3.2 (Java 17)
- **Database**: MySQL 8.0+ (Spring Data JPA)
- **Security**: Spring Security + JWT (Stateless)
- **AI Engine**: Spring AI + Groq API (`llama-3.3-70b-versatile`)
- **Resume Parsing**: Apache PDFBox (`2.0.29`)
- **Excel Export**: Apache POI (`poi-ooxml 5.2.5`)
- **Email**: Spring Boot Starter Mail (JavaMailSender)
- **File Storage**: Local File System (`D:/uploads`)
- **Documentation**: Swagger UI / OpenAPI (`springdoc-openapi-starter-webmvc-ui 2.5.0`)
- **Utilities**: Lombok, Jakarta Validation

---

## 🔑 1. Authentication & Security
- **JWT-Based Auth**: Stateless authentication using Bearer tokens (5-minute expiration).
- **Role-Based Access Control (RBAC)**:
  - `HR`: Can create jobs, view applications, shortlist/reject candidates.
  - `CANDIDATE`: Can search jobs, apply, view dashboard, withdraw applications.
- **Security Config**:
  - **Public**: Auth, Swagger, Job Discovery, File Downloads (`/api/files/**`).
  - **Protected**: All other endpoints require valid JWT.
- **Global Exception Handling**: Returns structured JSON errors (401, 403, 409, 400).

---

## 👔 2. HR Module (Job Management)
- **Create Job**: HR defines title, description, employment type, and deadline.
- **Screening Questions**: HR adds custom questions (Mandatory/Optional, Max Length).
- **Update Job**:
  - **Safe Fields**: Title, Description, Deadline (always editable).
  - **Restricted Fields**: Location, Questions (Locked if applications > 0 to ensure fairness).
- **Job Dashboard**: Paginated view of all jobs created by the logged-in HR.
- **Validation**: Ensures deadlines are in the future for OPEN jobs.

---

## 📋 3. HR Action Module (Candidate Management)
- **View Applications**: Paginated list of candidates for a job, sorted by **AI Score** (High to Low).
- **Full Application Details**: View Resume, Answers, AI Evaluation, and HR Notes.
- **Manual Status Update**:
  - Transitions: `SUBMITTED` -> `UNDER_REVIEW` -> `SHORTLISTED` -> `HIRED`.
  - Rejection allowed from any stage.
  - **Idempotency**: Prevents duplicate emails if status is updated to the same value.
- **Bulk Action (AI Shortlist)**:
  - **Input**: Top N (e.g., 5).
  - **Logic**:
    - **Top N**: Moved to `UNDER_REVIEW` (Under Consideration).
    - **Others**: Moved to `REJECTED` (Auto-rejected).
- **Excel Export**: Downloads all application data (including AI feedback) as `.xlsx`.
- **Allowed Actions API**: Dynamically returns valid next statuses for UI buttons.

---

## 🔍 4. Candidate Module
- **Public Job Board**:
  - View `OPEN` jobs (Screening questions hidden).
  - **Advanced Filters**: Search by Title/Skill, Location, Date Posted (24h, 7d, 30d).
- **Application Flow**:
  1. **Prepare**: Authenticated candidate fetches job details *with* questions.
  2. **Apply**: Uploads PDF Resume + JSON Answers.
  3. **Validation**: Checks mandatory answers, word limits, and file type.
- **Candidate Dashboard**:
  - **Stats**: Total Applied, Status Breakdown (e.g., 2 Shortlisted, 1 Rejected).
  - **Recent Activity**: List of last 5 applications.
- **My Applications**: View full details of submitted applications.
- **Withdraw Application**: Allowed only if status is `SUBMITTED`.

---

## 🧠 5. AI Engine & Resume Parsing
This is the core intelligence layer.

### **A. Resume Parsing**
- **Tool**: Apache PDFBox.
- **Process**: Extracts raw text from the uploaded PDF immediately upon submission.

### **B. AI Evaluation (Async)**
- **Provider**: **Groq** (Model: `llama-3.3-70b-versatile`).
- **Trigger**: Runs asynchronously (`@Async`) after the application transaction commits.
- **Input Prompt**: Job Description + Candidate Resume Text + Answers.
- **Output**:
  - **Score**: 0-100
  - **Summary**: Brief overview.
  - **Strengths & Weaknesses**: Key points.
  - **Improvement Tips**: Actionable advice.
- **Storage**: Results saved in DB.

### **C. Resilience (Background Scheduler)**
- **Component**: `AiRetryScheduler`
- **Frequency**: Runs every **5 minutes**.
- **Logic**: Retries evaluation for any application where `isAiProcessed = false`.

---

## 📧 6. Automated Email Notifications
Powered by `JavaMailSender` (SMTP).

| Trigger Event | Email Sent? | Content |
|:--- |:--- |:--- |
| **Application Submitted** | ✅ Yes | Confirmation of receipt. |
| **Status -> UNDER_REVIEW** | ❌ No | Silent update. |
| **Status -> SHORTLISTED** | ✅ Yes | "Good News! You've been shortlisted." |
| **Status -> HIRED** | ✅ Yes | "Congratulations! Offer inside." |
| **Status -> REJECTED** | ✅ Yes | **AI Feedback Included** (Strengths, Weaknesses, Tips). |
| **Bulk AI Rejection** | ✅ Yes | Same as manual rejection. |

---

## 📂 7. File Storage System
- **Storage Location**: `D:/uploads`
- **Naming**: UUID-based filenames.
- **Access**: Public endpoint (`/api/files/{filename}`) with correct MIME types.

---

## 📡 API Endpoints Reference

### **Authentication**
- `POST /api/auth/signup` - Register
- `POST /api/auth/login` - Login

### **Public**
- `GET /api/jobs` - List Jobs (Filters: title, location, datePosted)
- `GET /api/jobs/{id}` - View Job (No questions)
- `GET /api/files/{name}` - Download File

### **HR Operations**
- `POST /api/hr/jobs` - Create Job
- `PUT /api/hr/jobs/{id}` - Update Job (Restricted)
- `GET /api/hr/jobs` - List My Jobs
- `GET /api/hr/jobs/{id}` - Job Details
- `GET /api/hr/jobs/{id}/applications` - List Applications
- `GET /api/hr/jobs/{id}/applications/export` - **Download Excel**
- `POST /api/hr/jobs/{id}/shortlist-top` - **Bulk AI Shortlist**
- `GET /api/hr/applications/{id}` - Full App Details
- `PATCH /api/hr/applications/{id}/status` - Update Status
- `GET /api/hr/applications/{id}/actions` - Get Allowed Transitions

### **Candidate Operations**
- `GET /api/candidate/jobs/dashboard` - **Candidate Dashboard**
- `GET /api/candidate/jobs/{id}/prepare-application` - View Questions
- `POST /api/candidate/jobs/{id}/apply` - Submit App
- `GET /api/candidate/jobs/my-applications` - List Apps
- `GET /api/candidate/jobs/my-applications/{id}` - View App
- `POST /api/candidate/jobs/my-applications/{id}/withdraw` - Withdraw

---

## ⚙️ Configuration (`application.properties`)
- **Groq API**: Configured for free, high-speed inference.
- **JWT**: 5-minute expiration.
- **File Storage**: `D:/uploads`.
- **Email**: SMTP (Gmail).
- **Async**: Enabled.
- **Scheduling**: Enabled.
