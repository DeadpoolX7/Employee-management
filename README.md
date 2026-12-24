# Employee Management API

REST API built with Java 17, Spring Boot 4.1, Spring Data JPA, MySQL and Maven.

## Prerequisites
- JDK 17
- Maven 3.6.3 or later
- MySQL 8

## Setup

1. Create the database and table:

       mysql -u root -p < database/schema.sql

2. Set the database credentials.

   Linux / macOS:

       export DB_USERNAME=root
       export DB_PASSWORD=your_password

   Windows PowerShell:

       $env:DB_USERNAME="root"
       $env:DB_PASSWORD="your_password"

   `DB_URL` and `SERVER_PORT` can be overridden the same way.

3. Run tests and start the application:

       mvn clean test
       mvn spring-boot:run

The API runs at `http://localhost:8080`. Tests do not need a database.

## Endpoints

| Method | Endpoint | Description | Success |
|---|---|---|---|
| POST | /api/employees | Create employee | 201 |
| GET | /api/employees | List all, optional `status` filter | 200 |
| GET | /api/employees/{id} | Get by ID | 200 |
| PUT | /api/employees/{id} | Full update | 200 |
| DELETE | /api/employees/{id} | Delete | 204 |
| GET | /api/employees/search?name= | Partial, case-insensitive name search | 200 |
| GET | /api/employees/department/{department} | Filter by department | 200 |
| GET | /actuator/health | Checks health | 200

List endpoints accept `page` (from 0), `size` (default 10, max 100) and `sort`, for example `sort=salary,desc`.
Sortable fields: id, name, email, department, designation, salary, joiningDate, status.

## Sample request

```json
{
  "name": "Asha Roy",
  "email": "asha.roy@example.com",
  "mobileNumber": "9876543210",
  "department": "Engineering",
  "designation": "Developer",
  "salary": 50000,
  "joiningDate": "2026-01-15",
  "status": "ACTIVE"
}
```

## Errors

400 validation or malformed request, 404 employee not found, 409 duplicate email, 500 unexpected error.

## Design notes
- Layers: controller, service, repository, with DTOs separating the API from the entity.
- Email is stored in lower case and is unique in both the service check and the database.
- Mobile numbers are Indian 10-digit numbers with an optional +91 prefix.
- The schema is managed by `database/schema.sql`; Hibernate only validates it.

