# NICO-SERVER: Entity Architecture & Database Schema Design Document

This document presents a comprehensive low-level architectural study and technical design document for the domain entities and database schemas in **NICO-SERVER**. It analyzes the data modeling patterns, domain hierarchies, relational structures, and system design principles implemented across the `@entities` directory and database layer.

---

## 1. Executive Summary & Stack Overview

**NICO-SERVER** is a modular, multi-tenant EdTech backend designed to manage curriculum taxonomies, item banks, adaptive mastery tracking, class assignments, and assessment grading workflows.

### Technology Stack & Persistence Layer
* **Database Engine**: PostgreSQL
* **ORM & Migrations**: [Drizzle ORM](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/drizzle.config.ts) (`drizzle-orm` / `drizzle-kit` with PostgreSQL dialect)
* **Schema Aggregation**: All PostgreSQL table definitions are modularly located inside their domain folders in `src/entities/` (and `src/common/`) and centrally re-exported in [src/db/schema/index.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/db/schema/index.ts).
* **Relational Mapping**: Drizzle ORM relations (`relations()`) are centralized in [src/db/entity-relations.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/db/entity-relations.ts) to provide type-safe joins and graph queries.

---

## 2. Domain Layer Architecture (Clean Architecture)

Every entity domain in NICO-SERVER adheres to a strict **Layered Modular Architecture** (Clean Architecture pattern). Rather than grouping files by technical role across the entire server (e.g., placing all controllers in a global folder), files are organized by feature domain inside `src/entities/<domain>/`:

```mermaid
graph TD
    Router["Router Layer (*.router.ts)<br/>Express Route Definitions"] --> Controller["Controller Layer (*.controller.ts)<br/>HTTP Req/Res & Status Codes"]
    Controller --> Validation["Validation Layer (*.validation.ts)<br/>Zod Schemas & DTOs"]
    Controller --> Service["Service Layer (*.service.ts)<br/>Business Logic & Rules"]
    Service --> Repository["Repository Layer (*.repository.ts)<br/>Drizzle ORM Data Access"]
    Repository --> Schema["Schema Layer (*.schema.ts)<br/>PostgreSQL Table Definitions"]
    Service --> Types["Type Definitions (*.types.ts)<br/>Inferred & Domain Types"]
    Service --> Constants["Constants & Enums (*.constants.ts)<br/>Valid Roles, Sort Fields, Enums"]
```

### Key Architectural Benefits
1. **High Cohesion & Low Coupling**: Everything related to a specific business concept (e.g., `user`, `concept`, `assessment`) is isolated within its folder.
2. **Strict Data Access Boundaries**: Business logic in services interacts with the database exclusively via repositories, preventing raw SQL or ORM leakages into route handlers.
3. **Type Safety Across Layers**: TypeScript types are inferred directly from Drizzle schemas and Zod validation DTOs, ensuring end-to-end type safety from HTTP request body to database column.

---

## 3. Detailed Domain & Entity Analysis

The domain model is divided into six core domain clusters: **Identity & Multi-Tenancy**, **Curriculum Taxonomy**, **Polymorphic Question Bank**, **Class & Assignment Organization**, **Assessment Workflow**, and **Adaptive Mastery Tracking**.

### 3.1. Identity & Multi-Tenancy Domain
Handles user authentication, institutional multi-tenancy, and role-based profiles.

| Entity Table | File Link | Description & Primary Responsibilities | Key Fields & Constraints |
| :--- | :--- | :--- | :--- |
| **`institutions`** | [institution.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/institution/institution.schema.ts) | Root multi-tenancy table representing schools or educational organizations. | `id` (UUID, PK), `name` (unique), `code` (unique), `institutionBoard`, `institutionType`, location fields (`country`, `state`, `district`). |
| **`users`** | [user.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/user/user.schema.ts) | Core authentication and identity table for all users across all roles. | `id` (UUID, PK), `email` (unique), `password`, `role` (`teacher`, `student`, `institution_admin`, `super_admin`), `institutionId` (FK $\rightarrow$ institutions, cascade), `metadata` (jsonb). |
| **`students`** | [student.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/user/student/student.schema.ts) | Student-specific profile extending `users`. | `id` (UUID, PK), `userId` (unique FK $\rightarrow$ users, cascade), `isid` (unique text ID). |
| **`teachers`** | [teacher.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/user/teacher/teacher.schema.ts) | Teacher-specific profile extending `users`. | `id` (UUID, PK), `userId` (unique FK $\rightarrow$ users, cascade), `isid` (unique text ID), `department`. |
| **`institution_admins`** | [institution-admin.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/user/institution-admin/institution-admin.schema.ts) | Admin profile for institution-level managers. | `id` (UUID, PK), `userId` (unique FK $\rightarrow$ users, cascade). |
| **`super_admins`** | [super-admin.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/user/super-admin/super-admin.schema.ts) | System-wide super administrator profile. | `id` (UUID, PK), `userId` (unique FK $\rightarrow$ users, cascade). |
| **`refresh_tokens`** | [refresh-token.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/common/authentication/refresh-token.schema.ts) | Session and JWT refresh token tracking. | `id` (UUID, PK), `token` (unique), `userId` (FK $\rightarrow$ users, cascade), `expiresAt`, `isRevoked`, `deviceInfo`, `ipAddress`. |

> [!NOTE]
> **Polymorphic Role Pattern**: Rather than creating a wide, nullable table or separating authentication across multiple tables, NICO-SERVER uses a **Class-Table Inheritance** pattern. The `users` table holds shared authentication and demographic credentials, while 1-to-1 extension tables (`students`, `teachers`, etc.) hold role-specific attributes linked via a unique `user_id` foreign key.

---

### 3.2. Curriculum & Educational Taxonomy (The Knowledge Graph)
Represents a 5-level hierarchical educational knowledge graph: **Curriculum $\rightarrow$ Subject $\rightarrow$ Module $\rightarrow$ Domain $\rightarrow$ Concept**.

```mermaid
graph TD
    Curriculum["Curriculum<br/>(e.g., CBSE Grade 9-10)"] -->|1 : N| Subject["Subject<br/>(e.g., Mathematics)"]
    Subject -->|1 : N| Module["Module<br/>(e.g., Algebra)"]
    Module -->|1 : N| Domain["Domain<br/>(e.g., Linear Equations)"]
    Domain -->|1 : N| Concept["Concept<br/>(e.g., Solving Two-Variable Equations)"]
    Concept -.->|Prerequisite Graph<br/>JSONB Array| Concept
```

| Entity Table | File Link | Hierarchy Level & Description | Key Attributes & Structural Rules |
| :--- | :--- | :--- | :--- |
| **`curriculum`** | [curriculum.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/curriculum/curriculum.schema.ts) | Level 1: Educational board and grade band definition. | `id` (UUID, PK), `board` (default 'CBSE'), `level`, `startGrade`, `endGrade`. |
| **`subjects`** | [subject.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/subject/subject.schema.ts) | Level 2: Academic subject within a curriculum. | `id` (UUID, PK), `curriculumId` (FK $\rightarrow$ curriculum, cascade), `name` (unique), `code` (unique), `orderIndex` (unique). |
| **`modules`** | [module.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/module/module.schema.ts) | Level 3: Major thematic unit within a subject. | `id` (UUID, PK), `subjectId` (FK $\rightarrow$ subjects, cascade), `name`, `code`, `orderIndex`.<br/>*Constraint*: Unique `(subjectId, orderIndex)`. |
| **`domains`** | [domain.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/domain/domain.schema.ts) | Level 4: Specific topic domain within a module. | `id` (UUID, PK), `moduleId` (FK $\rightarrow$ modules, cascade), `name`, `code`, `orderIndex`.<br/>*Constraint*: Unique `(moduleId, orderIndex)`. |
| **`concepts`** | [concept.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/concept/concept.schema.ts) | Level 5: Atomic learning node tested by questions. | `id` (UUID, PK), `domainId` (FK $\rightarrow$ domains, cascade), `name`, `code`, `orderIndex`, `masteryThreshold` (default 90%), `prerequisiteConcepts` (JSONB array of concept codes/IDs).<br/>*Constraint*: Unique `(domainId, orderIndex)`. |

---

### 3.3. Polymorphic Question Bank
The item bank implements **Class-Table Inheritance** to support diverse assessment item formats while maintaining a unified querying interface for exams and analytics.

```mermaid
classDiagram
    class BaseQuestion {
        +UUID id
        +UUID conceptId
        +String questionType
        +String difficultyLevel
        +String bloomsTaxonomyLevel
        +String cognitiveLoad
        +String skillTested
        +String testingObjective
        +String misconception
        +Boolean hasLatex
    }
    class MCQQuestion {
        +UUID baseQuestionId
        +String questionText
        +Integer numberOfOptions
        +JSON options
        +JSON explanations
        +JSON distractorRationale
    }
    class FITBQuestion {
        +UUID baseQuestionId
        +String questionText
        +JSON blanks
        +Integer numberOfBlanks
        +Boolean caseSensitive
        +Boolean allowPartialCredit
    }
    class FreeResponseQuestion {
        +UUID baseQuestionId
        +String questionText
        +String responseType
        +Integer minWords
        +Integer maxWords
        +JSON rubric
        +JSON sampleAnswers
        +JSON keyTerms
    }
    class OneWordQuestion {
        +UUID baseQuestionId
        +String questionText
        +String correctAnswer
        +JSON alternateAnswers
        +Boolean caseSensitive
    }

    BaseQuestion <|-- MCQQuestion : 1 to 1 (base_question_id)
    BaseQuestion <|-- FITBQuestion : 1 to 1 (base_question_id)
    BaseQuestion <|-- FreeResponseQuestion : 1 to 1 (base_question_id)
    BaseQuestion <|-- OneWordQuestion : 1 to 1 (base_question_id)
```

| Entity Table | File Link | Question Variant | Specialized Fields & Schema Architecture |
| :--- | :--- | :--- | :--- |
| **`base_questions`** | [base-question.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/question/question-variants/base-question/base-question.schema.ts) | Parent Table | `id` (UUID, PK), `conceptId` (FK $\rightarrow$ concepts), `questionType` (`MCQ`, `FITB`, `FREE_RESPONSE`, `ONE_WORD`), `difficultyLevel` (`EASY`, `MEDIUM`, `HARD`), `bloomsTaxonomyLevel`, `cognitiveLoad`, `skillTested`, `testingObjective`, `misconception`, `tags`. |
| **`mcq_questions`** | [mcq-question.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/question/question-variants/mcq-question/mcq-question.schema.ts) | Multiple Choice | `baseQuestionId` (PK/FK $\rightarrow$ base_questions, cascade), `questionText`, `numberOfOptions` (default 4), `options` (JSON array of choices), `explanations` (JSON), `distractorRationale` (JSON explaining tempting wrong choices), `correctAnswerExplanation`. |
| **`fitb_questions`** | [fitb-question.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/question/question-variants/fitb-question/fitb-question.schema.ts) | Fill-in-the-Blank | `baseQuestionId` (PK/FK $\rightarrow$ base_questions, cascade), `questionText` (with placeholders), `blanks` (JSON array of expected fill-ins), `numberOfBlanks`, `caseSensitive` (bool), `allowPartialCredit` (bool). |
| **`free_response_questions`** | [free-response-question.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/question/question-variants/free-response-question/free-response-question.schema.ts) | Long/Short Answer | `baseQuestionId` (PK/FK $\rightarrow$ base_questions, cascade), `questionText`, `responseType` (default 'SHORT_ANSWER'), `minWords`, `maxWords`, `rubric` (JSON scoring matrix), `sampleAnswers` (JSON), `keyTerms` (JSON array). |
| **`one_word_answer_questions`** | [one-word-question.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/question/question-variants/one-word-question/one-word-question.schema.ts) | Single Word / Exact Match | `baseQuestionId` (PK/FK $\rightarrow$ base_questions, cascade), `questionText`, `correctAnswer`, `alternateAnswers` (JSON array of synonyms/typos), `caseSensitive` (bool). |

---

### 3.4. Academic Offering & Class Organization
Connects institutions, students, teachers, and curricula into actionable class sections.

| Entity Table | File Link | Purpose & Description | Key Fields & Constraints |
| :--- | :--- | :--- | :--- |
| **`classes`** | [class.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/class/class.schema.ts) | Represents a physical or virtual classroom section within an institution. | `id` (UUID, PK), `institutionId` (FK $\rightarrow$ institutions), `curriculumId` (FK $\rightarrow$ curriculum), `gradeLevel`, `academicYear`, `section`.<br/>*Constraint*: Unique `(institutionId, gradeLevel, section, academicYear)`. |
| **`class_assignments`** | [class-assignment.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/class/class-assignment/class-assignment.schema.ts) | Many-to-many join table assigning teachers and students to classes. | `id` (UUID, PK), `classId` (FK $\rightarrow$ classes), `userId` (FK $\rightarrow$ users), `userRole` (`teacher`\|`student`), `subjectId` (optional FK for subject-specific teachers), `rollNumber`, `status` (`ACTIVE`\|`INACTIVE`).<br/>*Constraint 1*: Unique `(userId, classId)`.<br/>*Constraint 2*: Partial Unique Index ensuring a student can only have **one active class assignment** at a time (`status = 'ACTIVE' AND userRole = 'student'`). |

---

### 3.5. Assessment & Submission Workflow
Orchestrates exam creation, question bundling, student assignment, submission lifecycle, and granular item response recording.

```mermaid
sequenceDiagram
    participant Teacher as Teacher / Admin
    participant DB as Database (Assessments / Assignments)
    participant Student as Student
    participant Sub as Submission / Responses

    Teacher->>DB: Create Assessment (status: DRAFT -> PUBLISHED)
    Teacher->>DB: Attach Questions (assessment_questions join table)
    Teacher->>DB: Assign to Student/Class (assessment_assignments)
    Student->>DB: Fetch Assigned Assessments
    Student->>Sub: Start Attempt (create assessment_submissions, status: in_progress)
    loop For each question answered
        Student->>Sub: Save Answer (create/update assessment_responses)
    end
    Student->>Sub: Submit Exam (status: submitted / auto_submitted)
    Sub-->>DB: Graded / Update Total Scores & Mastery
```

| Entity Table | File Link | Description & Workflow Role | Key Fields & Constraints |
| :--- | :--- | :--- | :--- |
| **`assessments`** | [assessment.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/assessment/assessment/assessment.schema.ts) | Root exam or practice test configuration. | `id` (UUID, PK), `title`, `gradeLevel`, `assessmentType` (`homework`, `practice_quiz`, `unit_exam`, etc.), `status` (`DRAFT`, `PUBLISHED`, `ARCHIVED`), `gradingType` (`manual`, `automatic`), `hasNegativeMarking`, `negativeMarkingPenalty`, `timeLimit`, `maxAttempts`, `totalScore`, `subjectId`, `curriculumId`, `institutionId`, `createdBy`. |
| **`assessment_questions`** | [assessment-question.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/assessment/assessment-question/assessment-question.schema.ts) | Ordered join table linking questions to an assessment. | `id` (UUID, PK), `assessmentId` (FK $\rightarrow$ assessments, cascade), `questionId` (FK $\rightarrow$ base_questions, restrict), `orderNumber`, `score` (point value).<br/>*Constraint*: Unique `(assessmentId, questionId)`. |
| **`assessment_assignments`** | [assessment-assignment.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/assessment/assessment-assignment/assessment-assignment.schema.ts) | Directs an assessment to a target student (or class). | `id` (UUID, PK), `assessmentId` (FK $\rightarrow$ assessments, cascade), `assignedBy` (FK $\rightarrow$ users), `assignedToStudentId` (FK $\rightarrow$ users), `assignedAt`. |
| **`assessment_submissions`** | [assessment-submission.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/assessment/assessment-submission/assessment-submission.schema.ts) | Tracks a student's attempt and overall grade on an assignment. | `id` (UUID, PK), `assessmentId` (FK $\rightarrow$ assessments), `assessmentAssignmentId` (FK $\rightarrow$ assessment_assignments), `studentId` (FK $\rightarrow$ users), `attemptNumber`, `status` (`in_progress`, `submitted`, `graded`, `late`, `auto_submitted`), `isGraded` (bool), `score`, `totalScore`, `timeSpent`, `gradedBy`, `gradedAt`, `submittedAt`. |
| **`assessment_responses`** | [assessment-response.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/assessment/assessment-submission/assessment-response/assessment-response.schema.ts) | Granular student answer and score for a single question in a submission. | `id` (UUID, PK), `submissionId` (FK $\rightarrow$ assessment_submissions, cascade), `questionId` (FK $\rightarrow$ base_questions), `assessmentQuestionId` (FK $\rightarrow$ assessment_questions), `responseData` (JSONB storing selected option / text), `score`, `timeSpent` (seconds), `metadata` (JSONB).<br/>*Constraint*: Unique `(submissionId, assessmentQuestionId)`. |

---

### 3.6. Mastery & Analytics Engine
NICO-SERVER implements an adaptive learning engine that aggregates student performance upwards through the knowledge graph.

| Entity Table | File Link | Target Hierarchy Level | Tracked Metrics & Adaptive Fields |
| :--- | :--- | :--- | :--- |
| **`concept_mastery`** | [concept-mastery.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/mastery/concept-mastery/concept-mastery.schema.ts) | Level 5: Concept | `id` (UUID, PK), `studentId` (FK $\rightarrow$ students), `conceptId` (FK $\rightarrow$ concepts), `masteryLevel` (decimal 5,2, percentage), `confidenceScore` (decimal 5,2), `masteryStatus` (`not_started`, `beginning`, `developing`, `proficient`, `mastered`), `totalAttempts`, `correctAttempts`, `lastAttemptScore`, `totalTimeSpent`, `averageTimePerAttempt`, `algorithmUsed` (default `'WPA'`: Weighted Performance Average; supports `'BKT'`: Bayesian Knowledge Tracing, `'SRM'`: Spaced Repetition Model). |
| **`domain_mastery`** | [domain-mastery.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/mastery/domain-mastery/domain-mastery.schema.ts) | Level 4: Domain | Extends mastery metrics to domain aggregation: tracks `totalConcepts` and `masteredConcepts` within the domain for the student. |
| **`module_mastery`** | [module-mastery.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/mastery/module-mastery/module-mastery.schema.ts) | Level 3: Module | Extends mastery metrics to module aggregation: tracks `totalDomains`, `masteredDomains`, `totalConcepts`, and `masteredConcepts`. |
| **`subject_mastery`** | [subject-mastery.schema.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/mastery/subject-mastery/subject-mastery.schema.ts) | Level 2: Subject | Top-level mastery aggregation per student per subject: tracks `totalModules`, `masteredModules`, `totalDomains`, `masteredDomains`, `totalConcepts`, and `masteredConcepts`. |

> [!TIP]
> **Analytics as a Service Layer**: Note that `src/entities/analytics/` ([class-analytics](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/analytics/class-analytics) and [student-analytics](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/analytics/student-analytics)) contains **no database schemas**. Instead, it functions as an advanced computational service layer that executes analytical queries against `assessment_submissions`, `assessment_responses`, and the four `*_mastery` tables to generate real-time class heatmaps and student progress reports.

---

## 4. Key Data Modeling & System Design Patterns

### 4.1. Class-Table Inheritance for Polymorphism
Relational databases lack native polymorphism. NICO-SERVER elegantly solves this in the **User Identity** and **Question Bank** domains using Class-Table Inheritance:
* A central parent table (`users` or `base_questions`) stores common attributes, primary keys, and system-wide relationships (like creator timestamps, tags, or institution links).
* Specialized child tables (`mcq_questions`, `fitb_questions`, `students`, `teachers`) use a primary key that also serves as a foreign key (`base_question_id` or `user_id`) with `onDelete: cascade`.
* This allows analytics and assessments to query `base_questions` generically without performing massive UNIONs across disparate tables, while still preserving strict schema constraints on variant-specific data (e.g., MCQ options vs. FITB blanks).

### 4.2. Database-Level Business Rule Enforcement
Rather than relying solely on application-level Zod validation, critical business logic is codified directly into PostgreSQL table indexes and constraints:
1. **Single Active Class per Student**: In [class_assignments](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/class/class-assignment/class-assignment.schema.ts#L39-L41), a partial unique index guarantees that no student can ever be simultaneously enrolled as active in two different classes:
   ```ts
   uniqueIndex('unique_student_active_class')
     .on(table.userId)
     .where(sql`${table.status} = 'ACTIVE' AND ${table.userRole} = 'student'`)
   ```
2. **Preventing Duplicate Exam Responses**: In [assessment_responses](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/assessment/assessment-submission/assessment-response/assessment-response.schema.ts#L29), a composite unique constraint on `(submissionId, assessmentQuestionId)` ensures idempotency and prevents race conditions from recording double submissions for the same question attempt.
3. **Strict Taxonomy Ordering**: Composite unique indexes across `(parentId, orderIndex)` in `modules`, `domains`, and `concepts` prevent ordering collisions in the curriculum tree.

### 4.3. Cascading Deletes & Referential Integrity
* **Parent-Child Ownership (`cascade`)**: Deleting a curriculum automatically removes its subjects, modules, domains, and concepts. Deleting a `base_question` removes its variant data in `mcq_questions`. Deleting a user purges their role profiles, refresh tokens, and submissions.
* **Historical Preservation (`restrict` / nullable FKs)**: In [assessment_questions](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/entities/assessment/assessment-question/assessment-question.schema.ts#L11), the foreign key to `base_questions` uses `onDelete: restrict`. This prevents teachers from accidentally deleting a question from the question bank if it is currently actively included in an assessment, preserving historical exam integrity.

---

## 5. Architectural Observations & Recommendations

> [!WARNING]
> **Observation on `entity-relations.ts` Aggregation**
> In [src/db/entity-relations.ts](file:///c:/Users/avi/Desktop/NICO-FINAL/calibre/NICO-SERVER/src/db/entity-relations.ts), all domain entities and their Drizzle relation definitions are exported in a unified `schema` object. However, the four mastery schemas (`conceptMastery`, `domainMastery`, `moduleMastery`, `subjectMastery`) and `refreshTokens` are defined with valid Drizzle `relations()` in their individual schema files but are **currently omitted from the aggregated export in `entity-relations.ts`**.
> * **Recommendation**: To ensure Drizzle ORM's relational query builder (`db.query.conceptMastery.findMany({ with: { student: true } })`) works seamlessly across all tables without TypeScript errors, add the mastery tables and refresh tokens to the root export in `entity-relations.ts`.

> [!TIP]
> **JSONB Query Optimization**
> Fields like `prerequisiteConcepts` in `concepts`, `options` in `mcq_questions`, and `responseData` in `assessment_responses` utilize PostgreSQL `jsonb` / `json` columns.
> * **Recommendation**: As the item bank scales, if queries frequently filter by specific JSON attributes (e.g., searching for questions by image presence or querying specific student selection patterns), consider adding PostgreSQL GIN (Generalized Inverted Index) indexes on those JSONB columns in Drizzle schema definitions.
