# Task Manager API

A personal task manager built with Spring Boot 4, H2 in-memory database, and an AI-powered task breakdown feature using GPT-4.

## Requirements

- Java 17
- Maven wrapper included (no separate Maven install needed)
- An OpenAI API key (for the AI breakdown endpoint)

## Setup

**1. Clone the repository**

```bash
git clone https://github.com/ricardotk002/task-manager-api.git
cd api
```

**2. Create a `.env` file in the project root**

```bash
cp .env.example .env
```

Then open `.env` and replace the placeholder with your actual OpenAI API key.

## Run

```bash
./mvnw spring-boot:run
```

The API starts on **http://localhost:8080**.

## Test

```bash
./mvnw test
```

All tests run against an in-memory H2 database. The OpenAI call is mocked — no API key required to run tests.

## Frontend

Open **http://localhost:8080** in a browser to interact with the API through a minimal HTML interface. You can:

- View all tasks in a table
- Create a new task using the form
- Click **"Break down"** next to any task to generate AI-suggested subtasks inline

## H2 Console

The H2 in-memory database console is available at **http://localhost:8080/h2-console/**

| Field    | Value                |
| -------- | -------------------- |
| JDBC URL | `jdbc:h2:mem:taskdb` |
| Username | `sa`                 |
| Password | _(leave blank)_      |

## API Reference

### Task endpoints

| Method   | Path          | Description    | Success |
| -------- | ------------- | -------------- | ------- |
| `POST`   | `/tasks`      | Create a task  | 201     |
| `GET`    | `/tasks`      | List all tasks | 200     |
| `GET`    | `/tasks/{id}` | Get a task     | 200     |
| `PUT`    | `/tasks/{id}` | Update a task  | 200     |
| `DELETE` | `/tasks/{id}` | Delete a task  | 204     |

### AI-powered breakdown endpoint

```
POST /tasks/{id}/breakdown
```

Calls GPT-4o to suggest up to 3 concrete subtasks for the given task. The call is stateless (nothing is persisted).

Requires a valid `OPENAI_API_KEY` in `.env`.

#### Example request

```bash
curl -X POST http://localhost:8080/tasks/1/breakdown
```

#### Example response

```json
{
  "taskId": 1,
  "taskTitle": "Migrate the database",
  "subtasks": [
    {
      "title": "Audit the existing schema",
      "description": "Review all current tables, indexes, and constraints before starting the migration."
    },
    {
      "title": "Write and test migration scripts",
      "description": "Create SQL scripts for each table and validate them against a staging environment."
    },
    {
      "title": "Schedule a maintenance window",
      "description": "Coordinate with stakeholders to plan a low-traffic cutover window with a rollback plan ready."
    }
  ]
}
```

#### Error responses

| Status | Cause                                                |
| ------ | ---------------------------------------------------- |
| 404    | Task with the given `id` not found                   |
| 500    | OpenAI API call failed or returned unexpected output |
