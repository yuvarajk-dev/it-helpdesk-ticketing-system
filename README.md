# 🚀 IT Helpdesk Ticketing System

A modern **IT Helpdesk Ticket Management System** built with **Java, Spring Boot, H2 Database, HTML, CSS, and JavaScript**. This project simulates a real-world IT Service Desk where users can create, manage, update, and track support tickets.

<p align="center">

![Java](https://img.shields.io/badge/Java-25-orange?style=for-the-badge&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.x-success?style=for-the-badge&logo=springboot)
![H2 Database](https://img.shields.io/badge/H2-Database-blue?style=for-the-badge)
![HTML](https://img.shields.io/badge/HTML-5-orange?style=for-the-badge&logo=html5)
![CSS](https://img.shields.io/badge/CSS-3-blue?style=for-the-badge&logo=css3)
![JavaScript](https://img.shields.io/badge/JavaScript-ES6-yellow?style=for-the-badge&logo=javascript)

</p>

---

# 📸 Application Screenshots

## 🏠 Dashboard

Real-time dashboard displaying ticket statistics, search, filters, sorting, and ticket management.

> Replace the image path after uploading screenshots.

```text
screenshots/dashboard.png
```

<img src="screenshots/dashboard.png" width="100%">

---

## 👁 Ticket Details

View complete ticket information including category, priority, assigned engineer, and timestamps.

<img src="screenshots/ticket-details.png" width="90%">

---

## ➕ Create Ticket

Create new support tickets with validation.

<img src="screenshots/create-ticket.png" width="75%">

---

## ✏ Edit Ticket

Modify ticket details, category, priority, and assigned engineer.

<img src="screenshots/edit-ticket.png" width="75%">

---

## 🗑 Delete Ticket

Confirmation dialog before permanently deleting a ticket.

<img src="screenshots/delete-ticket.png" width="60%">

---

## 📄 Export Tickets

Export all tickets to CSV format.

<img src="screenshots/export-csv.png" width="100%">

---

# ✨ Features

- 🎫 Create support tickets
- 📋 View all tickets
- 🔍 Search tickets instantly
- 🎯 Filter by Status, Priority & Category
- 📊 Dashboard analytics
- ✏ Edit existing tickets
- 👁 View ticket details
- 🔄 Update ticket status
- 🗑 Delete tickets
- 📤 Export tickets to CSV
- 🌙 Modern Dark UI
- 📱 Responsive Design
- ⚡ Fast REST API
- ✅ Form Validation
- 🚨 Global Exception Handling

---

# 🛠 Tech Stack

### Backend
- Java 25
- Spring Boot
- Spring MVC
- Spring Data JPA

### Database
- H2 Database

### Frontend
- HTML5
- CSS3
- JavaScript

### Build Tool
- Maven

---

# 📂 Project Structure

```text
it-helpdesk-ticketing-system/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       ├── static/
│   │       ├── application.yml
│   │       └── data.sql
│
├── screenshots/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

---

# ▶️ Getting Started

## Clone Repository

```bash
git clone https://github.com/yuvarajk-dev/it-helpdesk-ticketing-system.git
cd it-helpdesk-ticketing-system
```

## Run Application

Windows

```bash
.\mvnw.cmd spring-boot:run
```

Linux / macOS

```bash
./mvnw spring-boot:run
```

Open

```
http://localhost:8080
```

---

# 💾 Database

H2 Console

```
http://localhost:8080/h2-console
```

**JDBC URL**

```
jdbc:h2:mem:helpdeskdb
```

**Username**

```
sa
```

**Password**

```
(Leave Blank)
```

---

# 🔌 REST API

| Method | Endpoint | Description |
|---------|----------|-------------|
| GET | `/api/tickets` | Get all tickets |
| GET | `/api/tickets/{id}` | Get ticket by ID |
| POST | `/api/tickets` | Create ticket |
| PUT | `/api/tickets/{id}` | Update ticket |
| PATCH | `/api/tickets/{id}/status` | Update status |
| DELETE | `/api/tickets/{id}` | Delete ticket |

---

# 🏗 Architecture

This project follows a clean layered architecture.

- Controller Layer
- Service Layer
- Repository Layer
- Model Layer
- DTO Layer
- Exception Handling

---

# 🎯 Why This Project?

This application was developed to combine **real-world IT Support workflows** with **Java Full Stack Development**, demonstrating practical skills in:

- Incident Management
- Ticket Tracking
- REST API Development
- Database Design
- MVC Architecture
- CRUD Operations
- Spring Boot Development
- Frontend Integration

---

# 👨‍💻 Developer

**Yuvaraj K**

📧 Email: **contact.yuvarajk@gmail.com**

🔗 GitHub: https://github.com/yuvarajk-dev

🔗 LinkedIn: https://linkedin.com/in/contact-yuvarajk

---

⭐ If you found this project useful, consider giving it a **Star** on GitHub!
