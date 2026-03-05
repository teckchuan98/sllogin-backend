# Task API (Spring Boot)

## Overview
Stateful session-based Task Management API with role-based authorization.
---
Roles:
- `NORMAL`: create, update, view tasks
- `ADMIN`: create, update, view, assign, delete tasks

---
## How to Test?
- Simply open the postman collection (SL Login)
- Login with either user (normal/admin), grab the token provided
- With the provided token, test on other API endpoints

---

## Tech Stack
- Java 17+
- Spring Boot 3
- Spring Security
- Spring Data JPA
- PostgreSQL
- Bucket4j (rate limiting)

---

## Prerequisites
- JDK 17+
- Maven 3.9+
- PostgreSQL running locally

---

## Configuration
Edit: `src/main/resources/application.yml`

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/devkerja?currentSchema=task_api
    username: <your_db_username>
    password: <your_db_password>
