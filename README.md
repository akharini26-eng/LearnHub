# LearnHub – Learning Management System

LearnHub is a web-based Learning Management System (LMS) developed using Java Spring Boot, Thymeleaf, and MySQL. It provides a platform for students, instructors, and administrators to manage and access online learning activities.

## 🚀 Features

### Student
- Browse available courses.
- Enroll in courses.
- Access lessons and quizzes.
- Track learning progress.
- View and download course certificates.
- Submit course reviews.

### Instructor
- Create and manage courses.
- Add and manage lessons.
- Create quizzes.
- Monitor course enrollments.
- View instructor dashboard statistics.

### Administrator
- Manage users.
- Manage courses.
- Monitor platform activities.

## 🛠️ Technologies Used

**Backend**
- Java 17
- Spring Boot
- Spring Data JPA
- Spring Security

**Frontend**
- Thymeleaf
- HTML
- CSS
- JavaScript

**Database**
- MySQL

**Build Tool**
- Maven

## 📂 Project Structure

```text
LearnHub/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/learnhub/
│       │       ├── controller/
│       │       ├── entity/
│       │       ├── repository/
│       │       ├── service/
│       │       └── config/
│       └── resources/
│           ├── templates/
│           ├── static/
│           └── application.properties
├── pom.xml
└── README.md
```

## ⚙️ Installation and Setup

### 1. Clone the repository

```bash
git clone https://github.com/akharini26-eng/LearnHub.git
```

### 2. Open the project

Import the project into IntelliJ IDEA or Eclipse as a Maven project.

### 3. Create the MySQL database

```sql
CREATE DATABASE learnhub_db;
```

### 4. Configure database connection

Configure your MySQL username and password in `application.properties`.

Do not upload private credentials to GitHub.

### 5. Run the application

Run the Spring Boot main application class, or execute:

```bash
mvn spring-boot:run
```

### 6. Open in browser

```text
http://localhost:8080
```

## 🎯 Project Objective

The objective of LearnHub is to simplify online education by bringing course management, student learning, assessments, progress tracking, and certification together in one platform.

## 👩‍💻 Developer

**Harini Karthikeyan**

- GitHub: [akharini26-eng](https://github.com/akharini26-eng)
- LinkedIn: [Harini Karthikeyan](https://www.linkedin.com/in/harini-ak-b28b6a41a/)

---

⭐ If you find this project useful, consider giving it a star!
