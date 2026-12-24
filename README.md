# Cross-Application REST API Integration (Topic A06)

- **Student ID:** 73740 (Kamal Abbasli)
- **Partner Student ID:** 74025 (Abdulhakim)
- **Topic:** A06 – Document Databases and SQL vs NoSQL

## Links
- **My Live App (73740):** https://notes-app-73740.onrender.com
- **Partner Live App (74025):** https://notes-app-74025.onrender.com
- **My GitHub Repo:** https://github.com/Kamal-Abbasli-73740/rest-integration-73740
- **Partner GitHub Repo:** https://github.com/vistula-team-project-74025/rest-integration-74025

## About This Project
This is a Java 21 + Spring Boot web app for managing notes with full CRUD (Create, Read, Update, Delete). Each student runs their own separate app and their own databases:
- **PostgreSQL (Supabase):** saves regular notes (`id`, `title`, `content`).
- **MongoDB Atlas:** saves notes with flexible `tags` lists.
- **Cross-App REST Connection:** our backend uses Spring Boot `RestClient` to call our partner's API and show their notes on our page under **External Partner Items**. Both apps talk to each other over HTTP REST APIs without touching each other's databases directly. If the partner server is sleeping or offline, our app does not crash—it just shows an offline status and keeps working normally.

## Architecture Diagram

```mermaid
flowchart LR
    subgraph App1["App 73740 (Kamal)"]
        UI1["Web Page"]
        API1["Spring Boot Backend"]
        DB1_SQL[("Supabase SQL 73740")]
        DB1_NoSQL[("MongoDB 73740")]
        UI1 --> API1
        API1 --> DB1_SQL
        API1 --> DB1_NoSQL
    end

    subgraph App2["App 74025 (Abdulhakim)"]
        UI2["Web Page"]
        API2["Spring Boot Backend"]
        DB2_SQL[("Supabase SQL 74025")]
        DB2_NoSQL[("MongoDB 74025")]
        UI2 --> API2
        API2 --> DB2_SQL
        API2 --> DB2_NoSQL
    end

    API1 -- "GET /api/sql/notes" --> API2
    API2 -- "GET /api/sql/notes" --> API1
```

## REST API Examples

### 1. Get Local SQL Notes
**Request:** `GET /api/sql/notes`

**Response (`200 OK`):**
```json
[
  {
    "id": 1,
    "title": "Database Indexing",
    "content": "Testing B-Tree primary key lookups in PostgreSQL"
  }
]
```

### 2. Create a SQL Note
**Request:** `POST /api/sql/notes`
```json
{
  "title": "Test Note",
  "content": "Saved into PostgreSQL"
}
```

**Response (`201 Created`):**
```json
{
  "id": 6,
  "title": "Test Note",
  "content": "Saved into PostgreSQL"
}
```

### 3. Update (Edit) a SQL Note
**Request:** `PUT /api/sql/notes/6`
```json
{
  "title": "Updated Test Note",
  "content": "Edited via PUT endpoint"
}
```

**Response (`200 OK`):**
```json
{
  "id": 6,
  "title": "Updated Test Note",
  "content": "Edited via PUT endpoint"
}
```

### 4. Delete a SQL Note
**Request:** `DELETE /api/sql/notes/6`  
**Response:** `204 No Content`

### 5. Local NoSQL Notes (MongoDB)
- `GET /api/nosql/notes` — returns all MongoDB notes.
- `POST /api/nosql/notes` — creates a note with tags:
```json
{
  "title": "Spring Boot Integration",
  "content": "Connecting Java REST endpoints to MongoDB Atlas",
  "tags": ["java", "spring-boot", "cloud"]
}
```
- `PUT /api/nosql/notes/{id}` — updates an existing MongoDB note's title, content, and tags (`200 OK`).
- `DELETE /api/nosql/notes/{id}` — deletes a MongoDB note (`204 No Content`).

### 6. Get Partner Notes (Cross-App Call)
**Request:** `GET /api/partner/notes`

**Response when partner is awake (`200 OK`):**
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

**Response when partner is sleeping/offline (`200 OK`):**
```json
{
  "status": "offline",
  "message": "Partner server is sleeping or unreachable right now.",
  "notes": []
}
```

## How to Run Locally

1. Install **Java 21**.
2. Set these environment variables in IntelliJ or your terminal:
   - `SUPABASE_URL` (your PostgreSQL JDBC link)
   - `SUPABASE_USER` (your PostgreSQL username)
   - `SUPABASE_PASSWORD` (your PostgreSQL password)
   - `MONGO_URI` (your MongoDB connection string)
   - `APP_OWNER` (example: `Kamal Abbasli (73740)`)
   - `PARTNER_API_URL` (example: `https://notes-app-74025.onrender.com`)
3. Run the app:
   ```bash
   ./mvnw spring-boot:run
   ```
4. Open http://localhost:8080 in your browser.

## Screenshots

### My App (73740) showing local notes + Abdulhakim's notes
![App 73740 Screenshot](doc/app-73740.png)

### Partner App (74025) showing local notes + my notes
![App 74025 Screenshot](doc/app-74025.png)
