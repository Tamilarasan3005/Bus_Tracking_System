# Bus Tracking System

A lightweight bus tracking web application built with Java 17, Spring Boot, MySQL, and vanilla HTML, CSS, and JavaScript. Users can search buses by number, route, or stop and see the bus's current stop. The management page can add buses, advance them to the next stop, and remove them.

> Bus positions are updated manually. This project does not use GPS, and the management API has no authentication. Do not expose it to the public internet or use it for production without adding authentication and authorization.

## Requirements

- JDK 17 or newer
- Apache Maven 3.6.3 or newer
- MySQL 8 or compatible

## Run locally

1. Create a MySQL user with permission to create/use the `bus_tracking` database, or configure an existing database.
2. Set database connection environment variables. The defaults are `localhost:3306`, database `bus_tracking`, and user `root`.

   PowerShell:

   ```powershell
   $env:DB_USER = "root"
   $env:DB_PASSWORD = "your_mysql_password"
   ```

   macOS/Linux:

   ```sh
   export DB_USER=root
   export DB_PASSWORD=your_mysql_password
   ```

3. From the project root, start the application:

   ```sh
   mvn spring-boot:run
   ```

   Spring Boot initializes tables from `src/main/resources/schema.sql` and sample routes, stops, and buses from `src/main/resources/data.sql`.
4. Open [http://localhost:8080](http://localhost:8080) to track buses, or [http://localhost:8080/admin.html](http://localhost:8080/admin.html) to manage them.

To use a different MySQL host or database, edit `spring.datasource.url` in `src/main/resources/application.properties`. Keep credentials outside source control by using environment variables.

## API

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/api/routes` | List routes |
| `GET` | `/api/buses?q={text}` | Search buses by number, route, or stop |
| `POST` | `/api/buses` | Add a bus with JSON such as `{"number":"TN38 A 1001","routeId":1}` |
| `POST` | `/api/buses/{id}/next` | Advance a bus to the next stop on its route |
| `DELETE` | `/api/buses/{id}` | Remove a bus |

Duplicate bus numbers return `409 Conflict`; invalid bus details return `400 Bad Request`; attempts to update or delete a missing bus return `404 Not Found`.

## Project layout

- `src/main/java/com/bustracking/` — Spring Boot application and REST API
- `src/main/resources/schema.sql` — database schema
- `src/main/resources/data.sql` — sample route and bus data
- `src/main/resources/static/` — tracking and management pages
