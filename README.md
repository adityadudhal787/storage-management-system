Storage Management System — README.md
Instructions: Copy everything below the line and paste it directly into your GitHub README.md editor, then click "Commit changes...".
─────────────────────────────────────────────────────────────────
# Storage Management System

A full-stack **Storage Management System** built with **Java / Spring Boot** and a drag-and-drop web UI. It supports resumable large-file uploads using the **TUS protocol**, JWT-based authentication, AES encryption for secure storage, MySQL persistence, and interactive API documentation via Swagger UI.

## Project Structure

```text
storage-management-system/
├── storage-management-service/   # Spring Boot backend API & TUS upload service
└── storage-management-ui/        # Frontend web interface (drag-and-drop upload UI)
```

## Key Features

- **Resumable File Uploads:** Built on the **TUS protocol** (`TusFileUploadService`) for reliable pause-and-resume uploads.
- **Drag-and-Drop Frontend UI:** Clean upload interface for selecting, uploading, and managing files.
- **JWT Authentication & Security:** Stateless authentication with configurable token expiration (`24 hours` / `86400000` ms), token blacklisting, and CORS configuration.
- **AES Encryption:** Uses an environment-backed encryption key (`STORAGE_ENCRYPTION_KEY`) so secrets stay out of source control.
- **MySQL Persistence:** Managed via Spring Data JPA / Hibernate (`ddl-auto=update`).
- **API Documentation:** Built-in Swagger UI via `springdoc-openapi`.

## Tech Stack

- **Backend:** Java 17, Spring Boot, Spring Security (JWT), Spring Data JPA, Hibernate, Maven, TUS Protocol, Springdoc OpenAPI (Swagger)
- **Database:** MySQL
- **Frontend:** HTML / CSS / JavaScript (`storage-management-ui`)

## Configuration Details

The backend reads its configuration from `storage-management-service/src/main/resources/application.properties`:

| Property | Default / Example Value | Description |
|---|---|---|
| `server.port` | `9090` | Backend server port |
| `spring.datasource.url` | `jdbc:mysql://localhost:3312/storage_management` | MySQL connection URL |
| `spring.datasource.username` | `storage_user` | Database username |
| `spring.datasource.password` | *(set locally)* | Database password |
| `jwt.secret` | *(set locally)* | Secret key for signing JWTs |
| `jwt.expiration` | `86400000` | JWT validity (24 hours in ms) |
| `app.encryption.secret` | `${STORAGE_ENCRYPTION_KEY}` | AES encryption key from OS environment variable |
| `storage.root` | `D:/Storage` | Local root folder for stored files |
| `springdoc.swagger-ui.path` | `/swagger-ui.html` | Swagger UI endpoint |

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8+

### 1. Database Setup
Create the database in MySQL:
```sql
CREATE DATABASE storage_management;
```

### 2. Set Environment Variable (AES Encryption)
On Windows Command Prompt (restart your terminal/IDE afterward):
```cmd
setx STORAGE_ENCRYPTION_KEY "your_aes_secret_key_here"
```

### 3. Configure & Run the Backend (`storage-management-service`)
1. Open `storage-management-service/src/main/resources/application.properties`.
2. Fill in your local `spring.datasource.password` and `jwt.secret` (or pass them via environment variables).
3. Update `storage.root` if you are not on Windows or prefer a different folder.
4. Start the service:
   ```bash
   cd storage-management-service
   mvn spring-boot:run
   ```
5. Open Swagger UI to explore and test the APIs:
   ```text
   http://localhost:9090/swagger-ui.html
   ```

### 4. Run the Frontend (`storage-management-ui`)
1. Open the `storage-management-ui` folder.
2. Launch the main HTML file in your browser (or use VS Code Live Server) and ensure it points to `http://localhost:9090`.

## Repository Link

- **GitHub:** https://github.com/adityadudhal787/storage-management-system

