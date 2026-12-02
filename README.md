# LeadZam CRM — React + Spring Boot + MySQL

Multi-tenant CRM and configurable permissions assignment project.

## Technology
- Frontend: React + Vite
- Backend: Java 17, Spring Boot 3.3.5, Spring Security, JWT
- Database: MySQL 8
- ORM: Spring Data JPA + Hibernate
- IDE: IntelliJ IDEA

## Install first (no Docker required)
1. JDK 17
2. IntelliJ IDEA
3. MySQL Community Server 8 (MySQL Workbench optional)
4. Apache Maven 3.9+
5. Node.js 20+

## Configure MySQL
Start the MySQL Server service. In MySQL Workbench, connect to localhost:3306 and run:

```sql
CREATE DATABASE crm_rbac;
```

Then edit `backend/src/main/resources/application.properties` and replace `YOUR_MYSQL_PASSWORD` with the password for the MySQL `root` account. For a safer local setup, create a dedicated user instead:

```sql
CREATE USER 'crm_user'@'localhost' IDENTIFIED BY 'crm_pass';
GRANT ALL PRIVILEGES ON crm_rbac.* TO 'crm_user'@'localhost';
FLUSH PRIVILEGES;
```

If using the dedicated user, set these properties:

```properties
spring.datasource.username=crm_user
spring.datasource.password=crm_pass
```

The JDBC URL is configured for MySQL on localhost port 3306. Hibernate `ddl-auto=update` creates/updates tables during development. Seed demo data is inserted on first startup when the users table is empty.

## Run backend in IntelliJ
1. Open the extracted `leadzam-crm-rbac` root folder in IntelliJ.
2. Set Project SDK to Java 17.
3. Let IntelliJ import `backend/pom.xml` as a Maven project.
4. Open `backend/src/main/java/com/leadzam/crm/CrmApplication.java`.
5. Click the green Run icon beside `main()`.

Or from a terminal:

```bash
cd backend
mvn spring-boot:run
```

Backend listens on http://localhost:8080.

## Run frontend
Open a second terminal:

```bash
cd frontend
npm install
npm run dev
```

Frontend: http://localhost:5173

## Demo accounts
All passwords: `Password123!`
- Owner: owner@acme.test
- Junior: junior@acme.test
- Senior: senior@acme.test
- Manager: manager@acme.test
- Other organisation owner: owner@globex.test

## Main API endpoints
- POST `/api/auth/login`
- GET `/api/auth/me`
- GET `/api/admin/users`
- GET `/api/admin/templates`
- POST `/api/admin/templates`
- PUT `/api/admin/templates/{id}`
- DELETE `/api/admin/templates/{id}`
- PUT `/api/admin/users/{id}/template`
- GET `/api/leads?search=`
- POST `/api/leads`
- PUT `/api/leads/{id}`
- DELETE `/api/leads/{id}`
- GET `/api/leads/export`
- GET `/api/leads/assignees`

## Notes
This is a learning/assignment starter, not production-hardened software. Change the JWT secret and demo credentials before deployment. Add database migrations (e.g. Flyway), audit logging, rate limiting, refresh-token rotation, and production secret management before real-world use.
