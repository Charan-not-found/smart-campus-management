# Smart Campus Management User Guide

This guide explains how to set up and run the Spring Boot backend.

## Requirements

- Java 21 or later (JDK, not only JRE)
- Apache Maven 3.9 or later
- MySQL 8.0
- Visual Studio Code with the **Extension Pack for Java** (optional, for VS Code users)

Verify Java and Maven:

```powershell
java -version
mvn -version
```

## 1. Start MySQL

Start the MySQL service or MySQL server on `localhost`. If MySQL is not in
your `PATH`, run the commands below from its `bin` directory or add that
directory to `PATH`.

Create the database and tables with the project's schema:

```powershell
mysql -u root -p < "database\smart_campus.sql"
```

Enter the MySQL root password when prompted. The schema creates a database
named `smart_campus` and all required tables, views, and booking-conflict
triggers.

Do not use `database\init.sql` for the current backend. It contains an older,
separate student-management schema.

## 2. Configure the database connection

Open `backend\src\main\resources\application.properties` and set the username
and password for your local MySQL installation.

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/smart_campus
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

The current file contains a development password placeholder/value. Replace
it locally and do not commit real credentials.

For a temporary override without editing the file, pass environment variables
only if you also start the application with matching Spring properties:

```powershell
$env:SPRING_DATASOURCE_USERNAME="root"
$env:SPRING_DATASOURCE_PASSWORD="YOUR_MYSQL_PASSWORD"
```

## 3. Run the backend

Open a terminal in the repository root.

### PowerShell or Command Prompt

```powershell
cd backend
mvn spring-boot:run
```

The API normally starts at `http://localhost:8080`.

To build and run the packaged application instead:

```powershell
cd backend
mvn clean package
java -jar target\backend-0.0.1-SNAPSHOT.jar
```

### Visual Studio Code

1. Open the repository root folder.
2. Open `backend\src\main\java\com\campus\CampusApplication.java`.
3. Select **Run** above `main`.

Alternatively, open the Maven **Projects** view, expand `backend`, expand
**Plugins**, expand `spring-boot`, and run `spring-boot:run`.

## 4. Verify that it is running

Open `http://localhost:8080/api/students` in a browser or run:

```powershell
curl http://localhost:8080/api/students
```

An empty database returns `[]`. A populated database returns a JSON array.

Example: create a student:

```powershell
$body = @{
    usn = "1TEST001"
    fullName = "Test Student"
    email = "test.student@example.com"
    phoneNo = "9999999999"
    department = "CSE"
    yearOfStudy = 1
} | ConvertTo-Json

Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/students" `
  -ContentType "application/json" `
  -Body $body
```

The API reference in [agent_guide/api-reference.md](agent_guide/api-reference.md)
lists all available endpoints and JSON fields.

## Frontend status

The `frontend` directory is currently empty. This repository does not yet have
a frontend application to install or start. The backend API can be exercised
with a browser or a REST client such as Postman or VS Code REST Client.

## Common problems

### Database connection refused

- Confirm MySQL is running.
- Confirm port `3306` is enabled.
- Confirm the username and password in `application.properties`.
- Confirm `smart_campus` exists:

  ```sql
  SHOW DATABASES;
  USE smart_campus;
  SHOW TABLES;
  ```

### Access denied for database user

Create or grant a local user, for example:

```sql
CREATE USER 'campus_app'@'localhost' IDENTIFIED BY 'YOUR_PASSWORD';
GRANT ALL PRIVILEGES ON smart_campus.* TO 'campus_app'@'localhost';
FLUSH PRIVILEGES;
```

Then set `spring.datasource.username=campus_app` and the matching password.

### Port 8080 is already in use

Set another port:

```properties
server.port=8081
```

Use `http://localhost:8081` and `/api/...` for subsequent API URLs.

### Maven cannot find Java

Set `JAVA_HOME` to the JDK 21 or later installation directory, then reopen
the terminal. For example:

```powershell
$env:JAVA_HOME="C:\Program Files\Java\jdk-21"
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
java -version
mvn -version
```

### CORS origin blocked

The backend allows localhost and common private-network frontend origins by
default. Set `CORS_ALLOWED_ORIGIN_PATTERNS` if the frontend uses another
origin:

```powershell
$env:CORS_ALLOWED_ORIGIN_PATTERNS="http://localhost:*,http://192.168.1.25:5173"
cd backend
mvn spring-boot:run
```
