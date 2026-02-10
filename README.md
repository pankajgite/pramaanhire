# 📘 PramaanHire

## Evidence-Based AI-Powered Hiring Platform

**(Functional + Technical Reference Document)**

---

# 1️⃣ SYSTEM PURPOSE & SCOPE

## Purpose

PramaanHire is an AI-assisted hiring platform that augments traditional ATS systems by introducing:

* Evidence-based candidate evaluation
* Explainable AI-assisted screening
* Ethical, delayed candidate feedback
* Human-in-the-loop decision making

The system **does not automate hiring decisions**.
It **supports HR** by organizing, scoring, and explaining candidate data.

---

## Scope Definition

### In Scope

* Job posting
* Screening questions
* Resume submission
* AI-based evaluation
* HR-driven accept/reject
* AI-powered rejection feedback

### Out of Scope

* Auto-selection / auto-rejection
* Interview scheduling
* Full UI dashboards
* Resume parsing pipelines
* Learning content delivery

---

# 2️⃣ USER ROLES & RESPONSIBILITIES

## 👩‍💼 HR (Recruiter)

| Responsibility      | Description                       |
| ------------------- | --------------------------------- |
| Create job          | Define job description & deadline |
| Add questions       | Mandatory / optional screening    |
| Review applications | Resume + answers + AI insights    |
| Decide outcome      | Accept / Reject                   |
| Close job           | Stop new applications             |

---

## 👨‍💻 Candidate

| Responsibility   | Description                        |
| ---------------- | ---------------------------------- |
| Register / login | Access platform                    |
| View jobs        | See open positions                 |
| Apply            | Upload resume + answer questions   |
| Track status     | UNDER_REVIEW / ACCEPTED / REJECTED |
| Receive advice   | Only after rejection               |

---

# 3️⃣ AUTHENTICATION & AUTHORIZATION FLOW

## Authentication

* Email + password
* Spring Security
* Password hashing (BCrypt)

## Authorization

Role-based access:

| Role           | Access              |
| -------------- | ------------------- |
| ROLE_HR        | HR APIs only        |
| ROLE_CANDIDATE | Candidate APIs only |

---

# 4️⃣ DETAILED END-TO-END FLOWS

---

## 4.1 Candidate Application Flow (Step-by-Step)

### Step 1: Registration

```
POST /auth/register
```

* Candidate account created
* Role = ROLE_CANDIDATE

---

### Step 2: Login

```
POST /auth/login
```

* JWT / session issued

---

### Step 3: View Open Jobs

```
GET /jobs
```

System returns:

* Jobs where:

  * status = OPEN
  * deadline >= current_date

---

### Step 4: Apply for Job

```
POST /jobs/{jobId}/apply
```

Candidate submits:

* Resume URL
* Answers to screening questions

System validations:

* Job must be OPEN
* Deadline not passed
* All mandatory questions answered

---

### Step 5: Application Stored

Application status:

```
UNDER_REVIEW
```

AI processing is triggered **internally**.

---

### Step 6: Await HR Decision

Candidate sees only:

* Job title
* Status

❌ No AI score
❌ No advice

---

### Step 7: Rejection Handling

If HR rejects:

* AI advice is fetched from DB
* Rejection email sent
* Candidate receives guidance

---

## 4.2 HR Hiring Flow (Step-by-Step)

### Step 1: HR Login

```
POST /auth/login
```

---

### Step 2: Create Job

```
POST /hr/jobs
```

HR defines:

* Title
* Description
* Deadline
* Screening questions

Job status = `OPEN`

---

### Step 3: Review Applications

```
GET /hr/jobs/{jobId}/applications
```

HR sees:

* Candidate info
* Resume URL
* Answers
* AI score
* AI advice
* Status

---

### Step 4: Decision

```
PUT /hr/applications/{applicationId}/status
```

* ACCEPTED → status updated
* REJECTED → status updated + email sent

---

### Step 5: Close Job

```
PUT /hr/jobs/{jobId}/close
```

Job status = `CLOSED`

---

# 5️⃣ SCREENING QUESTIONS FLOW

## Purpose

* Reduce resume-only bias
* Capture depth of understanding
* Provide AI with structured signals

---

## Question Types

| Type      | Meaning                   |
| --------- | ------------------------- |
| Mandatory | Must be answered to apply |
| Optional  | Additional signal         |

---

## Question Lifecycle

1. Created with job
2. Stored in DB
3. Rendered to candidate
4. Validated on submission
5. Used in AI analysis

---

# 6️⃣ AI PROCESSING FLOW (VERY IMPORTANT)

## When AI Runs

* Immediately after application submission

## AI Inputs

* Resume text
* Job description
* Screening answers

## AI Outputs (Internal Only)

* Match score (numeric)
* Strengths
* Skill gaps
* Improvement advice

## AI Output Usage

| Consumer  | Access                     |
| --------- | -------------------------- |
| HR        | Full access                |
| Candidate | Advice only (on rejection) |

---

# 7️⃣ API SPECIFICATION (FULL)

## AUTH APIs

### Register

```
POST /auth/register
```

### Login

```
POST /auth/login
```

---

## HR APIs

### Create Job

```
POST /hr/jobs
```

### Close Job

```
PUT /hr/jobs/{jobId}/close
```

### View Applications

```
GET /hr/jobs/{jobId}/applications
```

### Update Application Status

```
PUT /hr/applications/{applicationId}/status
```

---

## Candidate APIs

### View Jobs

```
GET /jobs
```

### Apply for Job

```
POST /jobs/{jobId}/apply
```

### View My Applications

```
GET /candidate/applications
```

---

# 8️⃣ DATABASE DESIGN (MySQL – DETAILED)

---

## 8.1 users

| Column     | Type      | Description     |
| ---------- | --------- | --------------- |
| id         | BIGINT PK | User ID         |
| email      | VARCHAR   | Unique email    |
| password   | VARCHAR   | Hashed password |
| role       | ENUM      | HR / CANDIDATE  |
| created_at | TIMESTAMP | Creation time   |

---

## 8.2 jobs

| Column      | Type      | Description          |
| ----------- | --------- | -------------------- |
| id          | BIGINT PK | Job ID               |
| title       | VARCHAR   | Job title            |
| description | TEXT      | Job description      |
| deadline    | DATE      | Application deadline |
| status      | ENUM      | OPEN / CLOSED        |
| created_by  | BIGINT FK | HR user              |
| created_at  | TIMESTAMP | Creation time        |

---

## 8.3 job_questions

| Column        | Type      | Description     |
| ------------- | --------- | --------------- |
| id            | BIGINT PK | Question ID     |
| job_id        | BIGINT FK | Related job     |
| question_text | TEXT      | Question        |
| mandatory     | BOOLEAN   | Required or not |

---

## 8.4 applications

| Column       | Type      | Description                        |
| ------------ | --------- | ---------------------------------- |
| id           | BIGINT PK | Application ID                     |
| job_id       | BIGINT FK | Job                                |
| candidate_id | BIGINT FK | Candidate                          |
| resume_url   | VARCHAR   | Resume storage                     |
| status       | ENUM      | UNDER_REVIEW / ACCEPTED / REJECTED |
| ai_score     | INT       | Internal score                     |
| ai_advice    | TEXT      | Improvement guidance               |
| created_at   | TIMESTAMP | Applied time                       |

---

## 8.5 application_answers

| Column         | Type      | Description      |
| -------------- | --------- | ---------------- |
| id             | BIGINT PK | Answer ID        |
| application_id | BIGINT FK | Application      |
| question_id    | BIGINT FK | Question         |
| answer_text    | TEXT      | Candidate answer |

---

## 8.6 email_logs (Optional)

| Column         | Type      | Description     |
| -------------- | --------- | --------------- |
| id             | BIGINT PK | Log ID          |
| application_id | BIGINT FK | Application     |
| email_type     | VARCHAR   | REJECTION       |
| sent_at        | TIMESTAMP | Email sent time |

---

# 9️⃣ WHY THIS IS NOT A TRADITIONAL ATS

| Area       | Traditional ATS | PramaanHire  |
| ---------- | --------------- | ------------ |
| Screening  | Keywords        | Evidence     |
| Feedback   | None            | Constructive |
| AI         | Black-box       | Explainable  |
| Candidate  | Ignored         | Guided       |
| HR control | Partial         | Full         |

---

# 🔟 MVP IMPLEMENTATION PRIORITY (CODING ORDER)

1. Auth + roles
2. Job + questions
3. Application submission
4. AI analysis service
5. HR review APIs
6. Rejection email

---

# 1️⃣1️⃣ FINAL STATEMENT

**PramaanHire** is not about faster rejection.
It is about **better decisions, backed by evidence**.

> *Evidence-Based Hiring, Explained.*

---
