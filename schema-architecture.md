## Section 1: Architecture summary

This Spring Boot application uses both MVC and REST controllers. The Admin and Doctor dashboards are built with Thymeleaf templates, and all other modules (such as Appointments, Patient Dashboard and Patient Records) are served through REST APIs that return JSON. This lets the same backend work with web pages, the JavaScript frontend and other clients such as mobile apps.

The application uses two databases. MySQL stores structured, related data: patients, doctors, appointments and admins. MongoDB stores flexible, document-based data such as prescriptions. All controllers send requests through a common service layer, which holds the business logic and validations. The service layer then calls the right repository. MySQL is accessed through Spring Data JPA using JPA entities, and MongoDB is accessed through Spring Data MongoDB using document models. This three-tier design (presentation, application and data) keeps each layer separate, so the system is easier to maintain, test and scale. It can also be containerized with Docker and checked by CI/CD pipelines.

## Section 2: Numbered flow of data and control

1. The user opens a Thymeleaf page (AdminDashboard or DoctorDashboard) or a REST-based module (Appointments, PatientDashboard, PatientRecord).
2. The request is routed, by its URL and HTTP method, to the right controller: a Thymeleaf controller for HTML pages or a REST controller for JSON APIs.
3. The controller calls the service layer, which applies the business rules and validations. For example, it checks that a doctor is available before an appointment is booked.
4. The service layer calls the right repository: a JPA repository for MySQL data or a MongoDB repository for prescription documents.
5. The repository reads from or writes to the database: MySQL for relational data, MongoDB for flexible document data.
6. The data returned from the database is mapped into Java model classes: `@Entity` classes for MySQL and `@Document` classes for MongoDB.
7. The models are sent back to the user. Thymeleaf controllers render them into HTML pages, and REST controllers convert them to JSON responses, which completes the request–response cycle.
