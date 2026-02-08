# Kalix Dear Diary - Java Spring Boot API

A modern Java 17+ Spring Boot 3.x backend for the Kalix Dear Diary application, providing REST APIs for personal diary, task management, and mood tracking with Telegram integration.

## Requirements

- **Java 17+** (required by Spring Boot 3.x)
- **Maven 3.9+** or use included wrapper (`./mvnw`)
- **PostgreSQL 13+** (via Docker or external)
- **Docker** (optional, for containerized deployment)

> ⚠️ **Note**: This project uses Java 17+ features (records, text blocks, switch expressions). If your local JDK is older, use Docker to build and run.

## Project Structure

```
src/main/java/com/kalix/diary/
├── KalixDiaryApplication.java    # Main entry point
├── config/                        # Configuration classes
│   ├── CorsConfig.java           # CORS settings
│   ├── SecurityConfig.java       # Spring Security
│   └── WebSocketConfig.java      # WebSocket/STOMP
├── controller/                    # REST controllers
│   ├── AuthController.java       # Authentication endpoints
│   ├── DiaryController.java      # Diary CRUD
│   ├── HealthController.java     # Health check
│   ├── MoodController.java       # Mood tracking
│   ├── StatsController.java      # Analytics
│   └── TodoController.java       # Todo CRUD
├── dto/                          # Request/Response DTOs
├── entity/                       # JPA entities
├── exception/                    # Exception handling
├── repository/                   # JPA repositories
├── security/                     # JWT & auth filters
└── service/                      # Business logic
```

## API Endpoints

### Auth (`/api/auth`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/register` | Register with email/password |
| POST | `/login` | Login (email+password or loginCode) |
| POST | `/refresh` | Refresh access token |
| POST | `/logout` | Logout (revoke tokens) |
| POST | `/telegram/upsert` | Upsert Telegram user (service token) |
| GET | `/me` | Get current user |
| PATCH | `/me` | Update profile |

### Todos (`/api/todos`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/` | Create todo |
| GET | `/` | List todos (filter: range, status) |
| GET | `/{id}` | Get todo |
| PATCH | `/{id}` | Update todo |
| POST | `/{id}/complete` | Complete todo |
| DELETE | `/{id}` | Delete todo |

### Diary (`/api/diary`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/` | Create entry |
| GET | `/` | List entries (filter: range, search) |
| GET | `/{id}` | Get entry |
| DELETE | `/{id}` | Delete entry |

### Moods (`/api/moods`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/` | Log mood (1-5) |
| GET | `/` | List mood logs |
| GET | `/{id}` | Get mood log |
| DELETE | `/{id}` | Delete mood log |

### Stats (`/api/stats`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/overview` | Dashboard overview |
| GET | `/todos/timeseries` | Todos timeseries |
| GET | `/moods/timeseries` | Mood timeseries |
| GET | `/heatmap` | Activity heatmap |
| GET | `/activity` | Recent activity |

## Running Locally

### Option 1: With Docker (Recommended)

```bash
# Start all services
cd /Users/calculated/Kalix-dear-diary-java
docker-compose up -d

# Or build and run just the API
cd apps/api-java
docker build -t kalix-diary-api-java .
docker run -p 3001:3001 \
  -e DATABASE_URL=jdbc:postgresql://host.docker.internal:5433/kalix_diary \
  -e JWT_SECRET=your-secret-key \
  -e SERVICE_TOKEN=your-service-token \
  kalix-diary-api-java
```

### Option 2: With Java 17+ Installed

```bash
# Start PostgreSQL
cd /Users/calculated/Kalix-dear-diary-java
docker-compose up -d postgres

# Run the API
cd apps/api-java
./mvnw spring-boot:run
```

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `API_PORT` | 3001 | Server port |
| `DATABASE_URL` | `jdbc:postgresql://localhost:5433/kalix_diary` | JDBC URL |
| `POSTGRES_USER` | kalix | Database username |
| `POSTGRES_PASSWORD` | kalix | Database password |
| `JWT_SECRET` | ⚠️ required | JWT signing secret (min 256 bits) |
| `SERVICE_TOKEN` | ⚠️ required | n8n service token |
| `DEFAULT_TIMEZONE` | Europe/Berlin | Default user timezone |
| `FRONTEND_URL` | http://localhost:3011 | Frontend URL for CORS |

## API Documentation

- **Swagger UI**: http://localhost:3001/docs
- **OpenAPI JSON**: http://localhost:3001/api-docs

## WebSocket

Connect to `/ws` for real-time updates. Subscribe to:
- `/topic/user/{userId}` - User-specific events

Event types: `TODO_CREATED`, `TODO_UPDATED`, `TODO_DELETED`, `DIARY_CREATED`, `MOOD_LOGGED`

## Database Migrations

Flyway automatically runs migrations on startup from `src/main/resources/db/migration/`.

Current migrations:
- `V1__initial_schema.sql` - Creates all tables, indexes, functions, and triggers

## Technology Stack

- **Framework**: Spring Boot 3.2.2
- **Language**: Java 17
- **Database**: PostgreSQL 13+ with JPA/Hibernate
- **Migrations**: Flyway
- **Security**: Spring Security + JWT
- **WebSocket**: STOMP over SockJS
- **API Docs**: SpringDoc OpenAPI 3
- **Build**: Maven
