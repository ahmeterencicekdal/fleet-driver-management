# Fleet & Driver Management System

A full-stack fleet and driver management platform built with a layered, object-oriented backend architecture. The system combines relational persistence, in-memory caching, distributed file storage, and a local LLM assistant for operational querying.

## Key Features
- **Fleet & Driver Lifecycle:** Full CRUD operations for vehicles, drivers, and assignments structured with clean OOP principles and layered architecture.
- **High-Performance Caching:** Redis caching layer to reduce database overhead and speed up frequent read queries.
- **Distributed Media Storage:** Vehicle and driver document/image persistence handled via Apache Hadoop HDFS.
- **Local AI Assistant:** Integrated local LLM chat interface powered by Ollama (`llama3.2`) for natural-language fleet queries without external API dependencies.
- **Modern Web Interface:** Responsive single-page application built with React and Vite.

## Tech Stack
- **Backend:** Java, Spring Boot, Spring Data JPA, Gradle
- **Frontend:** React, Vite, JavaScript
- **Database & Caching:** PostgreSQL, Redis
- **Distributed Storage:** Apache Hadoop HDFS
- **AI / LLM:** Ollama (Llama 3.2)

## Architecture Overview
- **Controller Layer:** Exposes RESTful APIs, handles request validation, and manages DTO mapping.
- **Service Layer:** Encapsulates core business logic, Redis caching policies, HDFS file operations, and Ollama client orchestration.
- **Repository Layer:** Manages relational data persistence with PostgreSQL via Spring Data JPA.

## Project Structure
```text
fleet-driver-management/
├── backend/          # Spring Boot REST API (Java / Gradle)
└── reactui/          # React + Vite frontend application
```

## Getting Started

### Prerequisites
- Java 17+
- Node.js 18+
- PostgreSQL, Redis, and Apache Hadoop (HDFS)
- Ollama with `llama3.2` pulled (`ollama pull llama3.2`)

### Backend Setup
1. Copy the example configuration file:
   ```bash
   cp backend/src/main/resources/application.properties.example backend/src/main/resources/application.properties
   ```
2. Update `backend/src/main/resources/application.properties` with your local PostgreSQL, Redis, HDFS, and Ollama credentials.
3. Run the Spring Boot application from the project root:
   ```bash
   ./gradlew bootRun
   ```

### Frontend Setup
1. Navigate to the frontend directory:
   ```bash
   cd reactui
   ```
2. Install dependencies and start the development server:
   ```bash
   npm install
   npm run dev
   ```
