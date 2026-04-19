# 🐛 Bug Tracker System

A **RESTful backend application** built with **Java 17, Spring Boot 3, and MySQL** that implements a complete software defect lifecycle management system — from bug reporting through assignment, resolution, and closure. Includes **14 JUnit 5 unit tests** covering all lifecycle transitions and edge cases.

---

## 📋 Features

- ✅ **Bug Reporting** — Log bugs with title, description, steps to reproduce, severity, priority, type, and module
- ✅ **Full Defect Lifecycle** — OPEN → IN_PROGRESS → RESOLVED → CLOSED (with REJECTED and REOPENED states)
- ✅ **Assignment Workflow** — Assign bugs to developers, track who is working on what
- ✅ **Smart Filtering** — Filter by status, severity, priority, module, or keyword search
- ✅ **Critical Bug Dashboard** — Instantly view all unresolved critical bugs
- ✅ **Status Summary** — Bug count breakdown by status for reporting
- ✅ **14 JUnit 5 Tests** — Full coverage of business rules, happy paths, and negative scenarios
- ✅ **Global Exception Handling** — Structured JSON error responses for all error types

---

## 🔄 Defect Lifecycle

```
OPEN ──► IN_PROGRESS ──► RESOLVED ──► CLOSED
  │                          │
  └──────► REJECTED          └──► REOPENED ──► IN_PROGRESS
```

| Transition | Endpoint | Rule |
|-----------|----------|------|
| Report Bug | `POST /report` | Sets status to OPEN |
| Assign | `PATCH /assign` | Sets IN_PROGRESS + developer name |
| Resolve | `PATCH /resolve` | Requires resolution comment |
| Close | `PATCH /close` | Only RESOLVED bugs can be closed |
| Reject | `PATCH /reject` | Requires rejection reason |
| Reopen | `PATCH /reopen` | Only RESOLVED or CLOSED bugs |

---

## 🧪 Test Cases

| Test ID | Scenario | Type |
|---------|----------|------|
| TC-001 | Report bug successfully with OPEN status | Positive |
| TC-002 | Reporter not found throws exception | Negative |
| TC-003 | Assign OPEN bug sets IN_PROGRESS | Positive |
| TC-004 | Cannot assign a CLOSED bug | Negative |
| TC-005 | Empty developer name rejected | Negative |
| TC-006 | Resolve IN_PROGRESS bug with comment | Positive |
| TC-007 | Resolve without comment throws exception | Negative |
| TC-008 | Cannot resolve OPEN bug directly | Negative |
| TC-009 | Close RESOLVED bug successfully | Positive |
| TC-010 | Cannot close non-RESOLVED bug | Negative |
| TC-011 | Reject OPEN bug with reason | Positive |
| TC-012 | Reopen RESOLVED bug clears resolved date | Positive |
| TC-013 | Cannot reopen IN_PROGRESS bug | Negative |
| TC-014 | Invalid bug ID throws ResourceNotFoundException | Negative |

---

## 🛠 Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Database | MySQL 8 |
| ORM | Spring Data JPA / Hibernate |
| Testing | JUnit 5, Mockito |
| Build Tool | Maven |
| API Style | REST |

---

## 🚀 Getting Started

### Prerequisites
- Java 17+
- MySQL 8+
- Maven 3.8+

### Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/YOUR_USERNAME/bug-tracker-system.git
   cd bug-tracker-system
   ```

2. **Configure database** in `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/bug_tracker_db
   spring.datasource.username=root
   spring.datasource.password=your_password
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Run tests**
   ```bash
   mvn test
   ```

---

## 📡 API Endpoints

### Reporters
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/reporters` | Register a new reporter |
| GET | `/api/reporters` | Get all reporters |
| GET | `/api/reporters/{id}` | Get reporter by ID |
| PUT | `/api/reporters/{id}` | Update reporter |

### Bugs
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/bugs/report/{reporterId}` | Report a new bug |
| GET | `/api/bugs` | Get all bugs |
| GET | `/api/bugs/{id}` | Get bug by ID |
| GET | `/api/bugs/status/{status}` | Filter by status |
| GET | `/api/bugs/severity/{severity}` | Filter by severity |
| GET | `/api/bugs/module/{module}` | Filter by module |
| GET | `/api/bugs/active` | Get all active bugs |
| GET | `/api/bugs/critical` | Get unresolved critical bugs |
| GET | `/api/bugs/search?keyword=` | Search by keyword |
| GET | `/api/bugs/summary` | Bug count by status |
| PUT | `/api/bugs/{id}` | Update bug details |
| PATCH | `/api/bugs/{id}/assign` | Assign to developer |
| PATCH | `/api/bugs/{id}/resolve` | Mark as resolved |
| PATCH | `/api/bugs/{id}/close` | Close the bug |
| PATCH | `/api/bugs/{id}/reject` | Reject the bug |
| PATCH | `/api/bugs/{id}/reopen` | Reopen the bug |

---

## 📦 Sample API Requests

### Report a Bug
```json
POST /api/bugs/report/1
{
  "title": "Login button not responding on mobile",
  "description": "The login button does not respond to tap events on Android 13 devices",
  "stepsToReproduce": "1. Open app on Android\n2. Enter valid credentials\n3. Tap the Login button",
  "severity": "HIGH",
  "priority": "HIGH",
  "bugType": "FUNCTIONAL",
  "module": "Authentication",
  "environment": "QA",
  "buildVersion": "2.1.0"
}
```

### Assign Bug to Developer
```json
PATCH /api/bugs/1/assign
{
  "developerName": "Ravi Kumar"
}
```

### Resolve a Bug
```json
PATCH /api/bugs/1/resolve
{
  "resolutionComment": "Fixed touch event handler for Android API 33 and above"
}
```

---

## 🗂 Project Structure

```
src/
├── main/java/com/bugtracker/
│   ├── controller/      # REST Controllers
│   ├── service/         # Business Logic & Lifecycle Rules
│   ├── repository/      # JPA Repositories with custom queries
│   ├── model/           # Bug, Reporter entities
│   └── exception/       # Global Exception Handling
└── test/java/com/bugtracker/
    └── service/         # 14 JUnit 5 Unit Tests
```

---

## 👨‍💻 Author

**Abdul Basith**
- 📧 basithkasim3@gmail.com
- 🔗 [LinkedIn](https://linkedin.com/in/abdulbasith)
- 🔗 [Leave Management System](https://github.com/abdul31082000/employe--leave-management-)

---

## 📄 License

MIT License
