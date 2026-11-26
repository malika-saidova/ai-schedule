# AI Schedule

A Spring Boot REST API that generates university class timetables with a **genetic algorithm**. Given groups, teachers, subjects and rooms, it evolves a schedule that minimises conflicts.

## How it works

Each candidate timetable is an individual in a population. The algorithm runs tournament selection, crossover and mutation, and scores every candidate with a penalty-based fitness function (maximum 100):

| Constraint | Penalty per violation |
|---|---|
| Teacher teaching two lessons at once | 50 |
| Group attending two lessons at once | 45 |
| Room double-booked | 40 |
| Room too small for the group | 20 |
| Teacher time constraint broken | 15 |

Default parameters: population 100, 500 generations, crossover rate 0.8, mutation rate 0.1, tournament size 5.

## Tech stack

- Java 21, Spring Boot 3.3 (Web, Data JPA)
- PostgreSQL, Hibernate
- Lombok, Maven

## Project structure

```
src/main/java/uz/university/aischedule/
├── algorithm/    GeneticAlgorithm, Population, Individual, FitnessCalculator
├── controller/   REST controllers
├── service/      ScheduleService
├── repository/   Spring Data JPA repositories
├── entity/       Group, Teacher, Subject, Room, Lesson, Schedule
└── dto/          Request/response objects
```

## API

| Resource | Base path | Operations |
|---|---|---|
| Groups | `/api/groups` | CRUD, find by name |
| Teachers | `/api/teachers` | CRUD, search |
| Subjects | `/api/subjects` | CRUD, search |
| Rooms | `/api/rooms` | CRUD, find by number |
| Schedule | `/api/schedule` | generate, list, get, activate, delete |

Generate a timetable for a group:

```
POST /api/schedule/generate/{groupId}
```

Other schedule endpoints: `GET /api/schedule`, `GET /api/schedule/{id}`, `GET /api/schedule/group/{groupId}`, `GET /api/schedule/active`, `PUT /api/schedule/{id}/activate`, `DELETE /api/schedule/{id}`.

## Running locally

1. Create a PostgreSQL database named `ai_schedule_db` (the default config expects it on `localhost:5433`).
2. Provide the database password in one of two ways:
   - set the `DB_PASSWORD` environment variable, or
   - create `application-local.properties` in the project root containing `spring.datasource.password=your_password` (this file is git-ignored).
3. Start the application:

```
./mvnw spring-boot:run
```

The API is served at `http://localhost:8080`.
