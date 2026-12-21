# Task Management System

## Project Overview

A Java Swing desktop application designed to help teams organize, manage, and track their tasks efficiently. The system supports multiple user roles, task types, notifications, and task status tracking.

The project demonstrates the practical application of **SOLID Principles** and **Design Patterns** in object-oriented software development.

## Table of Contents

- [Project Idea](#project-idea)
- [Features](#features)
- [Design Patterns Applied](#design-patterns-applied)
- [SOLID Principles](#solid-principles)
- [Project Structure](#project-structure)
- [Roles and Permissions](#roles-and-permissions)
- [Getting Started](#getting-started)
- [Try It](#try-it)
- [Team Members](#team-members)

---

## Project Idea

The Task Management System provides a centralized desktop application where team members can create, assign, organize, and monitor tasks.

It supports three user roles:

- **Admin**
- **Developer**
- **Tester**

The application also supports different task types, including Bug, Feature, and Improvement.

## Features

- Create and manage tasks.
- Assign tasks to team members.
- Support multiple task types.
- Track task status: To Do, In Progress, and Done.
- Create tasks using predefined templates.
- Duplicate existing tasks.
- Display notifications and task statistics.
- Check upcoming deadlines and overdue tasks.
- Sort tasks using the table columns.
- Highlight overdue tasks in red and completed tasks in green.
- Apply role-based permissions to control user actions.

---

## Design Patterns Applied

The project implements five design patterns to improve code organization, flexibility, and maintainability.

| Design Pattern | Where It Is Used | Purpose |
|---|---|---|
| Singleton | TaskManager, NotificationSystem | Ensure a single shared instance. |
| Factory Method | TaskCreator, UserCreator | Create different task and user types. |
| Observer | TaskObserver, NotificationListener | Notify components when changes occur. |
| Prototype | Task.clone(), TaskTemplateRegistry | Duplicate existing tasks and create tasks from templates. |
| Proxy | TaskServiceProxy | Control access to task operations. |

### 1. Singleton Pattern

**Where:** `singleton` package.

**Classes:** `TaskManager`, `NotificationSystem`.

**How:** Both classes use private constructors and a `getInstance()` method. They use initialization-on-demand holder to provide a single instance.

**Why:** To provide centralized access to task management and notification services and avoid creating multiple instances.

### 2. Factory Method Pattern

**Where:** `factory` package.

**Classes:** `TaskCreator`, `UserCreator`, `BugTaskCreator`, `FeatureTaskCreator`, `ImprovementTaskCreator`, `AdminCreator`, `DeveloperCreator`, `TesterCreator`, and `CreatorRegistry`.

**How:** Different creator classes are responsible for creating specific task and user types.

**Why:** To separate object creation from the code that uses the objects and make it easier to introduce new types.

### 3. Observer Pattern

**Where:** `observer` package.

**Classes and interfaces:** `TaskObserver`, `NotificationListener`, `NotificationObserver`, and `StatisticsObserver`.

**How:** Components subscribe to notifications and receive updates when relevant changes happen.

**Why:** To keep different parts of the application synchronized without tightly coupling them.

### 4. Prototype Pattern

**Where:** `prototype` package and task model.

**How:** The `Task` class provides a `clone()` method, while `TaskTemplateRegistry` stores predefined task templates.

**Why:** To create new tasks by duplicating existing tasks or using predefined templates instead of creating every task from scratch.

### 5. Proxy Pattern

**Where:** `proxy` package.

**Classes and interfaces:** `TaskService`, `TaskManager`, and `TaskServiceProxy`.

**How:** `TaskServiceProxy` controls access to task operations such as creating, deleting, assigning, and updating task status. It checks the current user's permissions before allowing an operation.

Unauthorized operations are rejected, and an access-denied notification is sent.

**Why:** To separate permission checking from the actual task management logic and provide controlled access to the system.

---

## SOLID Principles

The project applies the five SOLID principles to improve maintainability, flexibility, and code organization.

### 1. Single Responsibility Principle (SRP)

Each class has a specific responsibility:

- `TaskManager`: Manages task data and announces changes.
- `TaskServiceProxy`: Handles permission checking.
- `NotificationSystem`: Manages notifications.
- `StatisticsObserver`: Tracks task statistics.
- Factory classes: Handle object creation.
- User subclasses: Define role-specific behavior and permissions.

`MainFrame` is responsible for connecting the graphical user interface with the application's services.

### 2. Open/Closed Principle (OCP)

The system can be extended with new task types and user roles without changing the existing creation structure significantly.

New task types can be introduced through new task classes, creator classes, and registry entries. The observer and template mechanisms also support extension.

### 3. Liskov Substitution Principle (LSP)

Subclasses can be used wherever their parent types are expected.

For example:

- Different task types can be handled through the common `Task` abstraction.
- Different user roles can be handled through the common `User` abstraction.
- `TaskServiceProxy` can be used wherever the `TaskService` interface is expected.

### 4. Interface Segregation Principle (ISP)

The project uses focused interfaces instead of forcing classes to implement unrelated methods.

Examples include:

- `TaskObserver`
- `NotificationListener`
- `StatisticsView`
- `TaskService`

This keeps interfaces focused on the operations required by their clients.

### 5. Dependency Inversion Principle (DIP)

The project uses abstractions to reduce direct dependencies between components.

Examples:

- `TaskManager` communicates with observers through `TaskObserver`.
- `TaskServiceProxy` depends on the `TaskService` abstraction.
- `StatisticsObserver` uses a callback abstraction to update statistics.
- Factory and GUI components work with abstract task and user types where appropriate.

---

## Project Structure

```text
TaskManagementSystem/
│
├── src/
│   └── taskmanager/
│       ├── Main.java
│       ├── ConsoleDemo.java
│       │
│       ├── model/
│       ├── factory/
│       ├── singleton/
│       ├── observer/
│       ├── prototype/
│       ├── proxy/
│       └── ui/
│
├── docs/
│   └── screenshots/
│
├── nbproject/
├── build.xml
└── README.md
```

---

## Roles and Permissions

The system provides different permissions depending on the user's role.

| Operation | Admin | Developer | Tester |
|---|---|---|---|
| Create tasks | Yes | Yes | Bug only |
| Assign tasks | Yes | No | No |
| Update task status | Any task | Own assigned tasks | Own assigned tasks |
| Delete tasks | Yes | No | No |

---

## Getting Started

### Requirements

- Java Development Kit (JDK 8 or later).
- NetBeans IDE (recommended).

### Running the Project Using NetBeans

1. Clone or download the repository.
2. Open NetBeans IDE.
3. Select **File → Open Project**.
4. Choose the project folder.
5. Run the project using the `taskmanager.Main` class.

### Running from the Command Line

Compile the Java source files and run the main class:

```bash
javac -d out -sourcepath src src/taskmanager/Main.java
java -cp out taskmanager.Main
```

---

## Try It

The project also includes `ConsoleDemo.java`, which can be used to demonstrate some of the design pattern implementations through console output.

---

## Team Members

- Amany Thabet Abd ElRazek Fadel
- Asmaa Khaled Rabie Mohammed
- Mariam Ramadan Mohamed Abdel Aziz
- Wesam Shaban Mousa Ali
