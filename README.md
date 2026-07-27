# IT Helpdesk Ticketing System

A simple full-stack IT support ticket management system — built to combine hands-on IT support experience with Java Full Stack Development skills.

## Features
- Create support tickets with title, description, and priority (Low / Medium / High)
- View all tickets in a table, filterable by status (Open / In Progress / Resolved)
- Update ticket status with one click
- Delete resolved/invalid tickets
- Data persisted in a SQL database (H2)
- Type-safe enums for priority and status values
- Global error handling with structured JSON error responses

## Tech Stack
- **Backend:** Java 25, Spring Boot 4.1.0, Spring Data JPA
- **Database:** SQL (H2 in-memory database)
- **Frontend:** HTML, CSS, JavaScript (vanilla, no framework)

## Project Structure
```
it-helpdesk-ticketing-system/
├── .gitignore
├── .mvn/wrapper/maven-wrapper.properties
├── src/main/java/com/yuvarajk/helpdesk/
│   ├── HelpdeskApplication.java          # Spring Boot entry point
│   ├── controller/
│   │   └── TicketController.java         # REST API endpoints
│   ├── dto/
│   │   └── StatusUpdateRequest.java      # Typed request body
│   ├── exception/
│   │   └── GlobalExceptionHandler.java   # Clean JSON error responses
│   ├── model/
│   │   ├── Priority.java                 # Enum: LOW, MEDIUM, HIGH
│   │   ├── Ticket.java                   # Ticket entity (SQL table mapping)
│   │   └── TicketStatus.java             # Enum: OPEN, IN_PROGRESS, RESOLVED
│   ├── repository/
│   │   └── TicketRepository.java         # Spring Data JPA repository
│   └── service/
│       └── TicketService.java            # Business logic layer
├── src/main/resources/
│   ├── application.yml                   # H2 database & server config
│   └── static/                           # Frontend (HTML/CSS/JS)
│       ├── index.html
│       ├── style.css
│       └── script.js
├── mvnw / mvnw.cmd                       # Maven Wrapper (auto-downloads Maven)
├── pom.xml
└── README.md
```

## How to Run
1. Make sure you have **Java 25+** installed.
2. Clone the repo:
   ```
   git clone https://github.com/yuvarajk-dev/it-helpdesk-ticketing-system.git
   cd it-helpdesk-ticketing-system
   ```
3. Run the app (Maven is downloaded automatically via the wrapper):
   ```
   .\mvnw.cmd spring-boot:run
   ```
   On macOS/Linux:
   ```
   ./mvnw spring-boot:run
   ```
4. Open your browser at **http://localhost:8080**
5. (Optional) View the SQL database directly at **http://localhost:8080/h2-console**
   - JDBC URL: `jdbc:h2:mem:helpdeskdb`
   - Username: `sa` | Password: *(leave blank)*

## API Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/tickets` | Get all tickets (optional `?status=OPEN`) |
| GET | `/api/tickets/{id}` | Get a single ticket |
| POST | `/api/tickets` | Create a new ticket |
| PATCH | `/api/tickets/{id}/status` | Update ticket status |
| PUT | `/api/tickets/{id}` | Update full ticket |
| DELETE | `/api/tickets/{id}` | Delete a ticket |

## Architecture
This project follows a clean **layered architecture**:

| Layer | Responsibility |
|-------|----------------|
| **Controller** | HTTP request/response handling |
| **Service** | Business logic and orchestration |
| **Repository** | Database access (Spring Data JPA) |
| **Model** | Entity definitions and enums |
| **DTO** | Request/response data transfer objects |
| **Exception** | Global error handling |

## Why I Built This
Combining real-world IT support experience (ticket handling, incident documentation, bug reporting) with Java Full Stack Development training (Spring Boot, SQL, HTML/CSS/JS) into one practical project.

---
Built by **Yuvaraj K**
