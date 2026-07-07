# Student Management System

A complete Java 21, Spring Boot 3, Spring MVC, Spring Data JPA, MySQL, Thymeleaf, Bootstrap 5, Spring Security, and Maven application.

## Features

- Admin login/logout with BCrypt password encryption
- Dashboard metrics for students, departments, courses, attendance, fees, and recent students
- Student CRUD with search, pagination, and sorting
- Department and course CRUD
- Attendance marking, editing, monthly report, and attendance percentage
- Marks entry, editing, grade calculation, and result view
- Fee entry, edit payment, balance calculation, and payment history
- Student, attendance, marks, and fee reports
- Bean Validation and Thymeleaf validation messages
- Global exception handling with custom 404 and 500 pages

## Run Locally

1. Create the database by running `database.sql` in MySQL 8.
2. Update `src/main/resources/application.properties` if your MySQL username or password differs.
3. Start the app:

```bash
mvn spring-boot:run
```

4. Open `http://localhost:8080`.

Default login:

- Username: `admin`
- Password: `admin123`

## Project Structure

```text
src/main/java/com/example/studentmanagement
  config
  controller
  dto
  entity
  exception
  repository
  service
  service/impl
src/main/resources/templates
src/main/resources/static
```

## Tests

```bash
mvn test
```
