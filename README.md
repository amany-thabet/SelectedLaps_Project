# Task Management System

## 1. Project Overview

The Task Management System is a Java desktop application designed to help users organize, manage, and track their tasks efficiently.

The system provides task management functionalities and notification services to improve productivity and task organization.

## 2. Main Features

- Create and manage tasks.
- Organize tasks based on their types.
- Manage different user roles.
- Receive notifications about tasks.
- Track and update task information.

## 3. Technologies Used

- Java
- Java Swing (if applicable)
- SQL Server (if applicable)
- Object-Oriented Programming
- Git & GitHub

## 4. SOLID Principles

### Single Responsibility Principle (SRP)
Each class should have one main responsibility. For example, task management and notification handling are separated into different classes.

### Open/Closed Principle (OCP)
The system should allow adding new task types or functionality without modifying existing core logic.

### Liskov Substitution Principle (LSP)
Subclasses should be usable wherever their parent classes are expected without breaking the system.

### Interface Segregation Principle (ISP)
Classes should depend only on the interfaces and methods they actually need.

### Dependency Inversion Principle (DIP)
High-level modules should depend on abstractions rather than concrete implementations.

## 5. Design Patterns

### Singleton Pattern
Used in the Notification Manager to ensure that only one shared notification manager instance exists throughout the application.

### Factory Pattern
Used to create different task types and user roles without exposing the object creation logic to the client code.

## 6. How to Run the Project

1. Clone the repository.
2. Open the project in IntelliJ IDEA.
3. Configure the required dependencies.
4. Configure the database connection if required.
5. Run the main application class.

## 7. Team Members

Add the names and IDs of all team members here.
