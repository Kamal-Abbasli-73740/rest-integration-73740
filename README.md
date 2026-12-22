# Cross-Application REST API Integration – Notes System (Topic A06)

- **Student ID:** 73740 (Kamal Abbasli)
- **Partner Student ID:** 74025 (Abdulhakim)
- **Course Topic:** A06 – Document Databases and SQL vs NoSQL

## 1. Live Deployments & Repositories
- **My Deployed Application (73740):** https://notes-app-73740.onrender.com
- **Partner Deployed Application (74025):** https://notes-app-74025.onrender.com
- **My GitHub Repository:** https://github.com/Kamal-Abbasli-73740/rest-integration-73740
- **Partner GitHub Repository:** https://github.com/vistula-team-project-74025/rest-integration-74025

## 2. Application Description
This Spring Boot 4.2.0 (Java 21) web application manages personal notes across two independent storage engines—**PostgreSQL (Supabase SQL)** for structured relational data and **MongoDB Atlas (NoSQL)** for flexible JSON documents with tag arrays—while integrating bidirectionally with a partner application over HTTP REST APIs.

Each application:
- Exposes local CRUD endpoints (`/api/sql/notes` and `/api/nosql/notes`) backed by its own isolated databases.
- Consumes the partner application's REST API from the Java backend using Spring's `RestClient` (`/api/partner/notes`) without direct cross-database access.
- Displays **Our Items** (local SQL and NoSQL data) alongside **External Partner Items** in a single web interface.
- Handles partner downtime or cold-start sleep gracefully with 6-second timeouts and an `OFFLINE / WAKING UP` fallback status so local operations never break.

## 3. System Architecture

```mermaid
flowchart LR
    subgraph AppA["Application A – Student 73740 (Render)"]
        UIA["Web UI (index.html)"]
        CtrlA["Spring Boot REST Controller\n(RestClient)"]
        SqlA[("Supabase PostgreSQL\n(73740 DB)")]
        NoSqlA[("MongoDB Atlas\n(notes_nosql)")]
        UIA --> CtrlA
        CtrlA --> SqlA
        CtrlA --> NoSqlA
    end

    subgraph AppB["Application B – Student 74025 (Render)"]
        UIB["Web UI (index.html)"]
        CtrlB["Spring Boot REST Controller\n(RestClient)"]
        SqlB[("Supabase PostgreSQL\n(74025 DB)")]
        NoSqlB[("MongoDB Atlas\n(notes_nosql_partner_74025)")]
        UIB --> CtrlB
        CtrlB --> SqlB
        CtrlB --> NoSqlB
    end

    CtrlA -- "GET /api/sql/notes" --> CtrlB
    CtrlB -- "GET /api/sql/notes" --> CtrlA
```

## 4. REST API Documentation

### Get Local SQL Notes (`GET /api/sql/notes`)
Returns all notes stored in the application's local PostgreSQL database.

**Example Response (`200 OK`):**
```json
[
  {
    "id": 1,
    "title": "Database Indexing",
    "content": "Testing B-Tree primary key lookups in PostgreSQL"
  }
]
```

### Create Local SQL Note (`POST /api/sql/notes`)
**Request Body:**
```json
{
  "title": "REST Integration Check",
  "content": "Created via POST /api/sql/notes"
}
```
**Example Response (`201 Created`):**
```json
{
  "id": 6,
  "title": "REST Integration Check",
  "content": "Created via POST /api/sql/notes"
}
```

### Delete Local SQL Note (`DELETE /api/sql/notes/{id}`)
Deletes a local SQL note by ID and returns `204 No Content`.

### Local NoSQL Notes (`GET /api/nosql/notes`, `POST /api/nosql/notes`, `DELETE /api/nosql/notes/{id}`)
**Example `POST /api/nosql/notes` Request Body:**
```json
{
  "title": "Spring Boot Integration",
  "content": "Connecting Java REST endpoints to MongoDB Atlas",
  "tags": ["java", "spring-boot", "cloud"]
}
```

### Fetch External Partner Notes (`GET /api/partner/notes`)
Calls `${PARTNER_API_URL}/api/sql/notes` from the Java backend via `RestClient`.

**Example Online Response (`200 OK`):**
```json
{
  "status": "online",
  "source": "[https://notes-app-74025.onrender.com](https://notes-app-74025.onrender.com)",
  "notes": [
    {
      "id": 1,
      "title": "Partner Note from 74025",
      "content": "Cross-app REST API integration verified"
    }
  ]
}
```

**Example Offline / Cold-Start Fallback Response (`200 OK`):**
```json
{
  "status": "offline",
  "message": "Partner server is sleeping or unreachable right now.",
  "notes": []
}
```

## 5. Running the Application Locally

1. **Prerequisites:** Java 21 JDK and Maven (or the included `./mvnw` wrapper).
2. **Configure Environment Variables:** Set the following variables in your terminal or IntelliJ Run Configuration:
   - `SUPABASE_URL` — PostgreSQL JDBC connection URL
   - `SUPABASE_USER` — PostgreSQL database username
   - `SUPABASE_PASSWORD` — PostgreSQL database password
   - `MONGO_URI` — MongoDB Atlas connection string
   - `APP_OWNER` — Display label for the running instance (e.g., `Kamal Abbasli (73740)`)
   - `PARTNER_API_URL` — Base URL of the partner service (e.g., `https://notes-app-74025.onrender.com`)
3. **Start the Server:**
   ```bash
   ./mvnw spring-boot:run
   ```
4. **Open in Browser:** Visit `http://localhost:8080`.

## 6. Verification Screenshots

### Student 73740 Application (Showing Local Notes + External Partner 74025 Notes)
![Application 73740 Live View](doc/app-73740.png)

### Partner 74025 Application (Showing Local Notes + External Partner 73740 Notes)
![Partner Application 74025 Live View](doc/app-74025.png)
