# Parking Violation Reporting Platform

A full-stack web application for reporting, tracking, and verifying illegal parking incidents. The platform allows users to submit parking violation reports, look up vehicles by registration number, and discover nearby reported violations using geographical coordinates.

The application is built with **Spring Boot, React, TypeScript, PostgreSQL, and PostGIS**, with a REST API connecting the frontend and backend.

## Repositories

| Component | Repository | Technologies |
|---|---|---|
| Backend | [agent-dry-run](https://github.com/BrianRego03/agent-dry-run) | Java 21, Spring Boot |
| Frontend | [agent-frontend](https://github.com/BrianRego03/agent-frontend) | React, TypeScript, Vite |

## Features

### Authentication and User Management
- User registration and login using email and password.
- Password hashing using BCrypt.
- Stateless authentication using JWT access tokens.
- Refresh-token authentication using HttpOnly cookies.
- Automatic session restoration when the frontend is reopened.
- Current user profile retrieval.
- User roles, including USER and ADMIN.
- Protected frontend routes for authenticated users.

### Parking Violation Reporting
- Submit parking violation reports against existing vehicles.
- Register a new vehicle while submitting a parking report.
- Look up vehicles using their registration numbers.
- Retrieve existing vehicle information and associated open reports.
- Record incident coordinates, address, violation type, description, and reported timestamp.
- Retrieve reports submitted by the currently authenticated user.
- View individual parking report details.

### Geospatial Search
- Store geographical information using PostgreSQL and PostGIS.
- Use PostGIS geography points to represent parking report locations.
- Retrieve nearby open parking reports using latitude and longitude.
- Filter reports within a specified geographical radius.
- Order nearby reports by geographical proximity.
- Limit the number of returned results.

The current frontend uses a 5,000-metre search radius and retrieves up to 20 reports per request.

## Technology Stack

### Backend

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.1.2 | Backend application framework |
| Spring Web MVC | REST API development |
| Spring Security | Authentication and authorization |
| JWT (JJWT) | Access and refresh token generation and validation |
| Spring Data JPA | Database persistence |
| Hibernate | ORM and entity management |
| PostgreSQL | Relational database |
| PostGIS | Geospatial data storage and querying |
| Flyway | Database schema migrations |
| MapStruct | Object mapping |
| Spring Validation | Request validation |
| Springdoc OpenAPI | API documentation |
| Maven | Dependency management and build automation |

### Frontend

| Technology | Purpose |
|---|---|
| React 19 | UI development |
| TypeScript | Type-safe JavaScript |
| Vite | Development server and build tooling |
| React Router 7 | Client-side routing |
| Fetch API | Backend HTTP communication |
| Browser Geolocation API | Retrieving the user's current coordinates |

## Architecture

The application follows a client-server architecture.

The React frontend communicates with the Spring Boot backend through REST endpoints. The backend handles authentication, business logic, validation, and database operations.

PostgreSQL stores application data, while PostGIS provides spatial querying capabilities for location-based functionality.

### Application Flow

```text
                 USER
                  |
                  v
       +----------------------+
       |   React Frontend     |
       |   TypeScript + Vite  |
       +----------------------+
                  |
                  | HTTP / JSON
                  | JWT Bearer Token
                  v
       +----------------------+
       |   Spring Boot API    |
       |                      |
       |  Controllers        |
       |  Services           |
       |  Repositories       |
       |  Spring Security    |
       +----------------------+
                  |
                  v
       +----------------------+
       |     PostgreSQL       |
       |                      |
       |  Users               |
       |  Vehicles            |
       |  Parking Reports     |
       +----------------------+
                  |
                  v
       +----------------------+
       |       PostGIS        |
       |                      |
       |  Geography Points    |
       |  Distance Queries    |
       |  Nearby Search       |
       +----------------------+
```

### Authentication Flow

The application uses a combination of short-lived access tokens and longer-lived refresh tokens.

1. The user submits their email and password through the frontend.
2. The backend authenticates the credentials using Spring Security.
3. The backend generates a JWT access token and a refresh token.
4. The access token is returned in the response body.
5. The refresh token is stored in an HttpOnly cookie.
6. The frontend keeps the access token in application memory and attaches it to authenticated API requests using the `Authorization: Bearer` header.
7. When the frontend initializes, it calls `/auth/refresh` to obtain a new access token using the refresh-token cookie.
8. The frontend then calls `/auth/me` to restore the authenticated user's information.

The current token expiration settings are:

| Token | Expiration |
|---|---|
| Access Token | 15 minutes |
| Refresh Token | 7 days |

Logging out clears the refresh-token cookie and the frontend authentication state.

### Parking Report Creation Flow

The report creation workflow supports both existing and previously unregistered vehicles.

1. The user enters a vehicle registration number.
2. The frontend queries the backend to check whether the vehicle already exists.
3. If the vehicle exists, its details and open reports are retrieved.
4. If the vehicle does not exist, the user can provide its make, model, and colour.
5. The user enters the parking incident details, including location, violation type, and description.
6. The frontend submits the report through the appropriate backend endpoint.
7. The backend creates the parking report and associates it with the authenticated reporter and vehicle.
8. The user is redirected to the dashboard.

The backend exposes separate endpoints for reports involving existing and new vehicles.

### Nearby Parking Reports

The application uses PostGIS to retrieve geographically relevant parking reports without fetching the entire report collection.

The frontend obtains geographical coordinates through the browser's Geolocation API or allows coordinates to be entered manually.

These coordinates are sent to the backend, which uses PostGIS spatial queries to:

- Construct a geographical point from the supplied coordinates.
- Find open parking reports within the requested radius using `ST_DWithin`.
- Calculate distances using `ST_Distance`.
- Order results by proximity using the spatial distance operator.
- Return only the requested number of results.

The current frontend requests reports within 5 km and limits the response to 20 records.

This approach allows nearby reports to be retrieved directly from the database instead of loading all reports into the application and calculating distances in the backend.

## Frontend Pages

| Route | Description | Status |
|---|---|---|
| `/` | Landing page | Implemented |
| `/register` | User registration | Implemented |
| `/login` | User login | Implemented |
| `/dashboard` | User dashboard and submitted reports | Implemented |
| `/parking-reports/new` | Create a parking violation report | Implemented |
| `/parking-reports/nearby` | Search nearby parking reports | Implemented |
| `/parking-reports/:id` | View individual report details | Implemented |
| `/admin/dashboard` | Administrative dashboard | To be implemented |

Authenticated routes are protected through a reusable `ProtectedRoute` component.

## Backend API

The following endpoints are currently implemented.

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/login` | Authenticate a user |
| POST | `/auth/refresh` | Generate a new access token |
| GET | `/auth/me` | Retrieve the authenticated user's profile |
| POST | `/auth/logout` | Clear the refresh-token cookie |

### Users

| Method | Endpoint | Description |
|---|---|---|
| POST | `/users` | Register a new user |

### Vehicles

| Method | Endpoint | Description |
|---|---|---|
| GET | `/vehicles/{id}` | Retrieve a vehicle by ID |
| GET | `/vehicles/registration/{registrationNumber}` | Look up a vehicle by registration number, including its open reports |

### Parking Reports

| Method | Endpoint | Description |
|---|---|---|
| POST | `/parking-reports/existing-vehicle` | Create a report for an existing vehicle |
| POST | `/parking-reports/new-vehicle` | Create a new vehicle and its first report |
| GET | `/parking-reports/{id}` | Retrieve an individual parking report |
| GET | `/parking-reports/my` | Retrieve reports submitted by the authenticated user |
| GET | `/parking-reports/nearby` | Retrieve nearby open parking reports |

The nearby endpoint accepts the following query parameters:

| Parameter | Description | Default |
|---|---|---|
| `latitude` | Search centre latitude | Required |
| `longitude` | Search centre longitude | Required |
| `radiusMeters` | Search radius in metres | 5000 |
| `limit` | Maximum number of results | 20 |

### API Documentation

The backend uses Springdoc OpenAPI to expose API documentation.

Once the backend is running, documentation is available at:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI specification: `http://localhost:8080/v3/api-docs`

## Database Design

The application uses PostgreSQL for relational data and PostGIS for geographical operations.

The primary application entities include:

- **User:** Stores user account information and roles.
- **Vehicle:** Stores vehicle registration details, make, model, colour, and offence count.
- **ParkingReport:** Stores individual parking violation reports, their associated vehicle, reporter, incident details, and geographical coordinates.

Parking reports also track distinct lifecycle states:

| Status Category | Values |
|---|---|
| Report Status | `PENDING_REVIEW`, `OPEN`, `CLOSED`, `REJECTED`, `EXPIRED` |
| Verification Status | `PENDING`, `VERIFIED`, `REJECTED`, `NEEDS_MODERATOR` |
| Clearance Status | `NOT_CLEARED`, `CLEARANCE_PENDING`, `CLEARED`, `CLEARANCE_DISPUTED` |

These statuses provide the data model for the report lifecycle and future verification and clearance workflows. Having these statuses in the model does not mean that all corresponding workflows are implemented.

Database schema changes are managed through Flyway migrations and are applied automatically when the backend starts.

## Project Setup

### Prerequisites

Install the following before running the application:

- Java Development Kit 21
- Maven (optional when using the included Maven Wrapper)
- Node.js and npm
- PostgreSQL
- PostGIS extension for PostgreSQL

### 1. Clone the Repositories

```bash
git clone https://github.com/BrianRego03/agent-dry-run.git

git clone https://github.com/BrianRego03/agent-frontend.git
```

### 2. Configure PostgreSQL

Create a PostgreSQL database:

```sql
CREATE DATABASE agentdryrun;
```

Enable PostGIS:

```sql
CREATE EXTENSION IF NOT EXISTS postgis;
```

Ensure that the PostgreSQL user configured for the application has permission to access the database and use the PostGIS extension.

### 3. Configure the Backend

Navigate to the backend repository:

```bash
cd agent-dry-run
```

Create a `.env` file in the backend project root:

```env
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/agentdryrun
SPRING_DATASOURCE_USERNAME=your_postgres_username
SPRING_DATASOURCE_PASSWORD=your_postgres_password

JWT_SECRET=your_long_random_jwt_secret
```

Replace the placeholder values with your local configuration.

The application uses these environment variables through `application.yaml`.

Flyway migrations are executed automatically during application startup.

### 4. Start the Backend

Using the Maven Wrapper:

Windows:

```bash
mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

The backend runs at:

```text
http://localhost:8080
```

### 5. Configure and Start the Frontend

Open another terminal and navigate to the frontend repository:

```bash
cd agent-frontend
```

Install dependencies:

```bash
npm install
```

Start the Vite development server:

```bash
npm run dev
```

The frontend runs at:

```text
http://localhost:5173
```

The frontend currently uses `http://localhost:8080` as its API base URL, configured in `src/services/api.ts`.

If the backend runs on a different host or port, update that configuration accordingly.

## Development Commands

### Backend

```bash
# Start the application
./mvnw spring-boot:run

# Run tests
./mvnw test

# Build the application
./mvnw clean package
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

### Frontend

```bash
# Install dependencies
npm install

# Start development server
npm run dev

# Build for production
npm run build

# Run ESLint
npm run lint

# Preview production build
npm run preview
```

## To Be Implemented

The following features are planned extensions to the current application and are not being presented as completed functionality.

### Report Verification and Voting
- Allow users to vote on whether a reported parking violation is legitimate or bogus.
- Restrict voting based on the voter's geographical proximity to the report.
- Prevent users from submitting multiple active votes for the same report.
- Track report verification outcomes.

### Parking Clearance Confirmation
- Allow users to confirm when a previously reported parking violation has been cleared.
- Require geographical proximity when submitting a clearance confirmation.
- Introduce clearance voting to handle disputed clearance confirmations.
- Track clearance verification and dispute outcomes.

### User Reputation and Restrictions
- Introduce a user reputation or karma system.
- Track the accuracy and reliability of user contributions.
- Introduce red flags for repeatedly submitting misleading reports or votes.
- Restrict or revoke certain privileges based on user reputation and moderation decisions.

### Administration and Moderation
- Implement an administrative dashboard.
- Provide tools for reviewing reports that require moderator intervention.
- Allow moderators to manage report verification and disputes.
- Provide administrative controls for user restrictions and moderation decisions.

### Additional Improvements
- Add supporting image evidence to parking reports.
- Explore OCR-based vehicle registration extraction.
- Introduce image and report similarity detection to identify potentially duplicate reports.
- Improve report filtering and discovery.
- Add automated tests and broader integration testing.

## Current Development Status

The application currently provides the foundation for a location-based parking violation reporting system, including authentication, vehicle management, report creation, personal report retrieval, and geospatial discovery.

The next development stages focus on community-based report verification, parking clearance workflows, user reputation, and administrative moderation.

---

**Author:** [Brian Rego](https://github.com/BrianRego03)

**Backend:** [agent-dry-run](https://github.com/BrianRego03/agent-dry-run)

**Frontend:** [agent-frontend](https://github.com/BrianRego03/agent-frontend)