👗 Vogue-Atelier
Premium Fashion Web Application | Spring Boot MVC Project

Vogue-Atelier is a full-stack fashion e-commerce web application built using Spring Boot.
It demonstrates modern backend architecture, MVC design pattern, dynamic routing, authentication, and database integration.

🚀 Live Overview

Vogue-Atelier allows users to:

Browse clothing by category

View dynamic product pages

Experience a modern UI powered by Thymeleaf

Secure login & authentication using Spring Security

Database-driven data persistence

This project reflects strong understanding of:

Spring Boot Architecture

MVC Pattern

Full-Stack Java Development

Security & Authentication

Clean UI + Backend Integration

🏗️ Architecture
Client (Browser)
        ↓
Controller Layer (Spring MVC)
        ↓
Service Layer
        ↓
Repository Layer (JPA)
        ↓
Database (MySQL / H2)

🛠 Tech Stack
🔹 Backend

Java 17

Spring Boot

Spring MVC

Spring Security

Spring Data JPA

Hibernate

🔹 Frontend

Thymeleaf

HTML5

CSS3

JavaScript

🔹 Database

MySQL

H2 (optional)

🔹 Build Tool

Maven

📂 Project Structure
Vogue-Atelier
│
├── src/main/java/
│   ├── controller/
│   ├── service/
│   ├── repository/
│   └── model/
│
├── src/main/resources/
│   ├── templates/
│   ├── static/
│   └── application.properties
│
└── pom.xml

⚙️ Installation & Setup
1️⃣ Install Required Software

Make sure you have:

Java JDK 17+

Maven

MySQL (if not using H2)

IntelliJ / Eclipse

Verify:

java -version
mvn -version

2️⃣ Clone the Repository
git clone https://github.com/Thejas79/Vogue-Atelier.git
cd Vogue-Atelier

3️⃣ Configure Database (If Using MySQL)

Create database:

CREATE DATABASE vogueatelier;


Update application.properties:

spring.datasource.url=jdbc:mysql://localhost:3306/vogueatelier
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update

4️⃣ Run the Application

Using Maven:

mvn spring-boot:run


Or run VogueAtelierApplication.java from your IDE.

5️⃣ Access the Application

Open:

http://localhost:8080

✨ Key Highlights

Dynamic category routing (/category/{type})

Thymeleaf dynamic rendering

Global navbar handling via @ModelAttribute

Secure authentication using Spring Security

Clean layered architecture

Scalable backend structure

📈 What This Project Demonstrates

✔ Backend architecture design
✔ MVC implementation
✔ Authentication & password encryption
✔ Template engine integration
✔ Database-driven application
✔ Clean, modular code structure

📌 Future Enhancements

Shopping cart system

Payment gateway integration

Order management

Admin dashboard

REST API support

Cloud deployment

👨‍💻 Author

Thejas S
Java Full-Stack Developer
Passionate about building complete end-to-end applications.
