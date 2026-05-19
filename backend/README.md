# ParvusLMS — Mini-LMS Project

**ParvusLMS** is a training project to create a simplified Learning Management System (LMS), inspired by Google Classroom. The project is designed to demonstrate skills in the Spring Boot and React stacks, as well as to build a portfolio.

> ⚠️ **Project Status:** In active development. Is used to practice architectural patterns and integrate various technologies.

---

## Tech Stack

### Backend (in this directory)
* **Language:** Java 21
* **Framework:** Spring Boot 3.5.7
* **Security:** Spring Security + JWT (Stateless Authentication)
* **Database:** MySQL
* **ORM:** Spring Data JPA (Hibernate)
* **Documentation:** Springdoc OpenAPI (Swagger UI)
* **Validation:** Jakarta Validation (Bean Validation)
* **Utilities:** Lombok

### Frontend
* **Language:** TypeScript
* **Library:** React (AI-driven development)

---

## Core Functionality

* **Authentication and Authorization:**
  * Registration and login via JWT.
  * Role-based access model: `STUDENT`, `TEACHER`, `ADMIN`.
* **Course Management:**
  * Course creation by instructors.
  * View a list of available courses.
* **Enrollment:**
  * Student registration system for courses.
* **Grading System:**
  * Ability to assign grades to students for completed courses/assignments.
* **User Profiles:**
  * Personal accounts for students and instructors.
* **Administration:**
  * Manage users and system entities via the Admin panel.

---

## Project Structure (Backend)

* `controller/` — REST controllers for handling HTTP requests.
* `service/` — application business logic.
* `entity/` — description of data models for the database.
* `repository/` — Spring Data JPA interfaces for working with MySQL.
* `dto/` — Data Transfer Objects for the API.
* `security/` — Security configuration, filters, and JWT logic.
* `mapper/` — Mapping entities to DTOs.

---

## Startup and Configuration

### Prerequisites
* JDK 21
* Maven
* MySQL Server

### Database Setup
1. Create the `education_db` database in MySQL.
2. Configure the connection parameters in `src/main/resources/application.properties` (URL, username, password).

### Application Launch
```bash
./mvnw spring-boot:run
```

After launch, the API documentation will be available at:
`http://localhost:8080/swagger-ui.html`

---

## Future Plans (Roadmap)
- Uploading educational materials and files.
- Notification system for students about new assignments.
- Chat or comment system within courses.
- Unit and Integration tests (already started in `src/test`).

---

## Author

**Ruslan Parfenyuk**
* GitHub: [@parthenon902](https://github.com/parthenon902)
* Telegram: [@parthenon902](https://t.me/parthenon902)
