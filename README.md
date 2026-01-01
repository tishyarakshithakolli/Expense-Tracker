# Expense Tracker

A full-stack Expense Tracker application to manage your daily finances.

## Tech Stack

*   **Frontend**: HTML, CSS, JavaScript
*   **Backend**: Java, Spring Boot
*   **Database**: MySQL

## Features

*   **User Authentication**: Secure Login and Signup functionality.
*   **Expense Management**: Add, edit, and delete expenses easily.
*   **Filtering**: Filter expenses by category and date (monthly/yearly).
*   **Monthly Summary**: Dashboard view with visual analytics and insights.
*   **Admin Dashboard**: Manage users and view system stats (Admin role required).

## Setup & Running

1.  Clone the repository.
2.  Configure your database in `src/main/resources/application.properties` (rename `application.properties.example` to `application.properties`).
3.  Run the application:
    ```bash
    mvn spring-boot:run
    ```
4.  Access the app at `http://localhost:8081`.

## Database Configuration

Copy `src/main/resources/application.properties.example` to `src/main/resources/application.properties` and update the credentials:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/expensetracker?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
```
