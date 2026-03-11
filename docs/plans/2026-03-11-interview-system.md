# Interview Question Extraction System Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Build a system to manage interview questions, candidates, and conduct interviews with automatic question extraction and scoring.

**Architecture:** 
- **Backend:** Spring Boot application with MyBatis for data access. Exposes REST APIs.
- **Frontend:** Vue 3 application using Element Plus for UI. Consumes Backend APIs.
- **Database:** MySQL database to store questions, candidates, and interview results.

**Tech Stack:** Java (Spring Boot), MyBatis, MySQL, Vue 3, Element Plus, Axios.

---

## Phase 1: Database Setup

### Task 1.1: Create Database Schema

**Files:**
- Create: `sql/schema.sql`

**Step 1: Define Database and Tables**
- Create database `graded_interview_db`.
- Create tables: `technical_question`, `business_question`, `system_info`, `candidate`, `interview_result`, `interview_detail`.

**Step 2: Create SQL Script**
- Write the SQL commands to create the database and tables with appropriate constraints and data types.

**Step 3: Execute SQL Script**
- Run the script against the local MySQL instance.

---

## Phase 2: Backend Implementation (Spring Boot)

### Task 2.1: Project Initialization

**Files:**
- Create: `backend/pom.xml`
- Create: `backend/src/main/resources/application.properties`
- Create: `backend/src/main/java/com/interview/InterviewApplication.java`

**Step 1: Create Maven Project Structure**
- Set up standard directory structure.
- Add dependencies: `spring-boot-starter-web`, `mybatis-spring-boot-starter`, `mysql-connector-j`, `lombok`.

**Step 2: Configure Application**
- Set server port (e.g., 8080).
- Configure DataSource (URL, username, password).

### Task 2.2: Domain Entities & Mappers

**Files:**
- Create: `backend/src/main/java/com/interview/entity/*.java` (TechnicalQuestion, BusinessQuestion, SystemInfo, Candidate, InterviewResult, InterviewDetail)
- Create: `backend/src/main/java/com/interview/mapper/*.java` (Interfaces)
- Create: `backend/src/main/resources/mapper/*.xml` (MyBatis XMLs)

**Step 1: Create Entities**
- Define Java classes matching database tables.

**Step 2: Create Mappers**
- Define MyBatis mapper interfaces and XML files for CRUD operations.

### Task 2.3: Services & Business Logic

**Files:**
- Create: `backend/src/main/java/com/interview/service/*.java`
- Create: `backend/src/main/java/com/interview/service/impl/*.java`

**Step 1: Implement Basic CRUD Services**
- `CandidateService`, `SystemInfoService`.

**Step 2: Implement Interview Logic**
- `InterviewService`:
    - `startInterview(candidateId, updatedInfo)`: Updates candidate, extracts questions (5 technical matching level/pos, 2 business random), initializes interview result.
    - `submitScore(interviewId, questionId, score)`: Records score.
    - `finishInterview(interviewId)`: Calculates total, finalizes result.

### Task 2.4: REST Controllers

**Files:**
- Create: `backend/src/main/java/com/interview/controller/*.java`

**Step 1: Expose Endpoints**
- `CandidateController`: CRUD.
- `SystemInfoController`: CRUD.
- `InterviewController`: Start, Get Question, Submit Score, Finish, Get Result.

---

## Phase 3: Frontend Implementation (Vue 3)

### Task 3.1: Project Initialization

**Files:**
- Create: `frontend/package.json`
- Create: `frontend/vite.config.js`
- Create: `frontend/src/main.js`
- Create: `frontend/src/App.vue`

**Step 1: Initialize Vue Project**
- Use Vite to scaffold Vue 3 project.
- Install `element-plus`, `axios`, `vue-router`.

### Task 3.2: Router & Layout

**Files:**
- Create: `frontend/src/router/index.js`
- Create: `frontend/src/views/Home.vue`

**Step 1: Setup Routing**
- Routes: `/candidates` (List/Manage), `/interview/:id` (Conduct Interview), `/results` (View Results).

### Task 3.3: Candidate Management Module

**Files:**
- Create: `frontend/src/views/CandidateList.vue`
- Create: `frontend/src/components/CandidateForm.vue`

**Step 1: Candidate List**
- Table displaying candidates.
- Add/Edit buttons opening the Form.

**Step 2: Candidate Form**
- Form with auto-fill logic (input one field -> fetch others).
- Validation before "Start Interview".

### Task 3.4: Interview Module

**Files:**
- Create: `frontend/src/views/InterviewRoom.vue`

**Step 1: Interview Interface**
- Progress bar.
- Display current question & reference answer.
- Score input (0-10).
- "Next" button.
- "Finish" button (on last question).

### Task 3.5: Result Module

**Files:**
- Create: `frontend/src/views/ResultList.vue`
- Create: `frontend/src/views/ResultDetail.vue`

**Step 1: Result List**
- Table showing interview results.
- Editable "Grading Result".

**Step 2: Result Detail**
- Show all questions and scores for a specific interview.

---

## Phase 4: Integration & Verification

### Task 4.1: End-to-End Testing

**Step 1: Full Flow Test**
- Create candidate -> Start Interview -> Answer Questions -> Check Result.
