# The Phantom Express Railway
### *A Victorian Gothic Train Ticketing System*

> *"All journeys begin in darkness..."*

A Spring Boot REST API implementing a fully-featured train ticketing system with a Victorian Gothic theme. Trains have names like **The Midnight Phantom** and **The Iron Spectre**; stations include **Ravensworth**, **Blackmoor**, and **Wraith's End**.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Framework | Spring Boot 3.2 |
| Persistence | Spring Data JPA + H2 (in-memory) |
| Email | Spring Mail (console simulation mode) |
| Validation | Jakarta Bean Validation |
| Build | Maven |
| Java | 17+ |

---

## Running the App

```bash
# Build and run
mvn spring-boot:run

# Or build a jar
mvn package
java -jar target/phantom-express-1.0.0.jar
```

The server starts on **http://localhost:8080**.  
H2 console: **http://localhost:8080/h2-console** (JDBC URL: `jdbc:h2:mem:phantomdb`, user: `phantom`, password: `shadow`)

**Email mode:** By default `phantom.mail.simulation=true` — all emails are logged to console as formatted "telegrams". Set to `false` and configure a real SMTP server in `application.properties` to send real emails.

---

## Railway Network

```
Ravensworth (RVW) ──[MP-001]──► Grimhaven (GHV) ──► Blackmoor (BLM) ──► Thornfield (THF)
                                                          │
                                                    [IS-002]
                                                          ▼
                                     Blackmoor (BLM) ──► Ashgate (ASH) ──► Duskvale (DSV) ──► Wraith's End (WRE)

Ravensworth (RVW) ──[SF-003]──► Mournington (MRN) ──► Duskvale (DSV)

Mournington (MRN) ──[CL-004]──► Thornfield (THF) ──► Wraith's End (WRE)
```

**Trains:**
| Code | Name | Seats |
|------|------|-------|
| MP-001 | The Midnight Phantom | 80 |
| IS-002 | The Iron Spectre | 120 |
| SF-003 | The Shadow Flyer | 60 |
| CL-004 | The Cursed Locomotive | 100 |

Schedules are auto-generated for the next 7 days on startup.

---

## API Reference

### Journey Search

#### Search for journeys between two stations
```
GET /api/journeys/search?from={CODE}&to={CODE}&date={YYYY-MM-DD}
```
Returns both **direct** journeys and **single-transfer** journeys (with ≥10 min connection time).

**Example — Direct journey:**
```
GET /api/journeys/search?from=RVW&to=THF&date=2026-05-08
```
```json
{
  "success": true,
  "message": "Found 1 journey option(s) through the shadows.",
  "data": [
    {
      "type": "DIRECT",
      "segments": [{
        "trainName": "The Midnight Phantom",
        "trainCode": "MP-001",
        "routeName": "The Northern Shadow Run",
        "scheduleId": 1,
        "fromStation": "Ravensworth",
        "toStation": "Thornfield",
        "departureTime": "07:00",
        "arrivalTime": "12:00",
        "delayed": false,
        "delayMinutes": 0
      }]
    }
  ]
}
```

**Example — Journey requiring a transfer:**
```
GET /api/journeys/search?from=RVW&to=WRE&date=2026-05-08
```
```json
{
  "success": true,
  "message": "Found 2 journey option(s) through the shadows.",
  "data": [
    {
      "type": "TRANSFER at Blackmoor",
      "segments": [
        {
          "trainName": "The Midnight Phantom",
          "fromStation": "Ravensworth",
          "toStation": "Blackmoor",
          "departureTime": "07:00",
          "arrivalTime": "10:15"
        },
        {
          "trainName": "The Iron Spectre",
          "fromStation": "Blackmoor",
          "toStation": "Wraith's End",
          "departureTime": "11:00",
          "arrivalTime": "16:00"
        }
      ]
    },
    {
      "type": "TRANSFER at Mournington",
      "segments": [...]
    }
  ]
}
```

**Example — No route exists:**
```
GET /api/journeys/search?from=GHV&to=WRE&date=2026-05-08
```
```json
{
  "success": false,
  "message": "No journeys found between Grimhaven and Wraith's End on 2026-05-08. The shadows offer no passage this day."
}
```

---

### Bookings

#### Book ticket(s)
```
POST /api/bookings
Content-Type: application/json

{
  "scheduleId": 2,
  "customerName": "Edgar Blackwood",
  "customerEmail": "edgar@shadowmail.co.uk",
  "seats": 2,
  "fromStationCode": "BLM",
  "toStationCode": "WRE"
}
```
```json
{
  "success": true,
  "message": "Booking confirmed! Your confirmation code: PHX-A3F7B12C",
  "data": {
    "id": 1,
    "confirmationCode": "PHX-A3F7B12C",
    "customerName": "Edgar Blackwood",
    "customerEmail": "edgar@shadowmail.co.uk",
    "seats": 2,
    "fromStation": "Blackmoor",
    "toStation": "Wraith's End",
    "bookedAt": "2026-05-08T10:30:00"
  }
}
```
A confirmation **telegram** (email) is sent automatically.

**Overbooking prevention example:**
```json
{
  "success": false,
  "message": "Overbooking prevented. Requested 5 seats but only 3 remain on this service."
}
```

#### Look up a booking
```
GET /api/bookings/PHX-A3F7B12C
```

#### Check seat availability
```
GET /api/bookings/schedule/2/availability
```
```json
{ "success": true, "message": "Available seats: 118", "data": 118 }
```

#### List all bookings for a schedule
```
GET /api/bookings/schedule/2
```

---

### Admin Endpoints

All admin operations are under `/api/admin/**`.

#### Stations

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/admin/stations` | List all stations |
| POST | `/api/admin/stations` | Add a new station |
| PUT | `/api/admin/stations/{id}` | Update a station |
| DELETE | `/api/admin/stations/{id}` | Remove a station |

**Add station example:**
```
POST /api/admin/stations
{ "name": "Darkhollow", "code": "DKH", "description": "A new stop in the shadows" }
```

#### Trains

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/admin/trains` | List all trains |
| POST | `/api/admin/trains` | Add a new train |
| PUT | `/api/admin/trains/{id}` | Modify a train |
| DELETE | `/api/admin/trains/{id}` | Remove a train |

**Add train example:**
```
POST /api/admin/trains
{ "name": "The Bone Collector", "code": "BC-005", "totalSeats": 50, "description": "..." }
```

#### Routes

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/admin/routes` | List all routes |
| POST | `/api/admin/routes` | Create a route with ordered stops |
| PUT | `/api/admin/routes/{id}/name?name=X` | Rename a route |
| DELETE | `/api/admin/routes/{id}` | Delete a route |
| GET | `/api/admin/routes/{id}/schedules` | View all schedules for a route |

**Create route example:**
```json
POST /api/admin/routes
{
  "name": "The Bone Collector Express",
  "trainId": 5,
  "stops": [
    { "stationCode": "RVW", "departureTime": "06:00" },
    { "stationCode": "DKH", "arrivalTime": "07:30", "departureTime": "07:45" },
    { "stationCode": "WRE", "arrivalTime": "09:00", "departureTime": "09:00" }
  ]
}
```

#### Schedules

```
POST /api/admin/schedules?routeId=1&date=2026-06-01   — Create a schedule
GET  /api/admin/schedules                              — List all schedules
```

#### Delays

```
POST /api/admin/schedules/{scheduleId}/delay?minutes=30
```
Sets a 30-minute delay on the schedule. All passengers with bookings on that schedule are **automatically notified** via email telegram.

```
POST /api/admin/schedules/{scheduleId}/delay?minutes=0
```
Clears the delay.

**Response:**
```json
{
  "success": true,
  "message": "Delay set to 30 min. Passenger telegrams dispatched.",
  "data": { "id": 2, "delayed": true, "delayMinutes": 30, ... }
}
```

#### View bookings for a train

```
GET /api/admin/trains/{trainId}/bookings
```
```json
{
  "success": true,
  "message": "Found 3 booking(s) for this locomotive.",
  "data": [...]
}
```

---

## Email / Telegram Format

When `phantom.mail.simulation=true`, emails are logged to console in the style of Victorian telegrams:

```
═════════════════════════════════════════════════════════════════
  PHANTOM TELEGRAPH  (simulated email)
  To      : edgar@shadowmail.co.uk
  Subject : The Phantom Express - Booking Confirmation #PHX-A3F7B12C
─────────────────────────────────────────────────────────────────

    ╔══════════════════════════════════════════════════════╗
    ║         THE PHANTOM EXPRESS RAILWAY COMPANY         ║
    ║              ~ Tickets to the Unknown ~              ║
    ╚══════════════════════════════════════════════════════╝

    Dear Passenger Edgar Blackwood,
    ...
═════════════════════════════════════════════════════════════════
```

---

## Architecture

```
com.phantomexpress/
├── PhantomExpressApplication.java
├── config/
│   └── DataInitializer.java        ← Seeds gothic data on startup
├── model/
│   ├── Station.java                ← A stop in the network
│   ├── Train.java                  ← A locomotive
│   ├── Route.java                  ← Ordered sequence of stops on a train
│   ├── RouteStop.java              ← One stop on a route (with times)
│   ├── Schedule.java               ← A route running on a specific date
│   └── Booking.java                ← A passenger's ticket reservation
├── repository/                     ← Spring Data JPA interfaces
├── service/
│   ├── JourneyService.java         ← BFS-based direct + transfer journey finder
│   ├── BookingService.java         ← Ticket booking with overbooking guard
│   ├── AdminService.java           ← Delay management + passenger notification
│   ├── RouteService.java           ← Route/schedule CRUD
│   ├── TrainService.java           ← Train CRUD
│   ├── StationService.java         ← Station CRUD
│   └── EmailService.java           ← Confirmation & delay telegrams
├── controller/
│   ├── JourneyController.java      ← GET /api/journeys/search
│   ├── BookingController.java      ← POST/GET /api/bookings/**
│   ├── AdminController.java        ← /api/admin/**
│   └── GlobalExceptionHandler.java ← Unified error responses
└── dto/
    ├── ApiResponse.java            ← Wrapper: { success, message, data }
    ├── JourneyOption.java          ← Search result with Segment list
    ├── BookingRequest.java
    ├── RouteRequest.java
    ├── TrainRequest.java
    └── StationRequest.java
```

**Journey search algorithm:** For each pair of stations, the service scans all schedules for the requested date. It finds direct connections (station A appears before station B on the same route) and single-transfer connections (reach an intermediate station on route 1, then continue on route 2 with ≥10 minutes connection time).

---

## Problem 2 (Optional)

**The Shadow Scheduler** — *Optimal Crew Assignment for a Ghost Railway*

**Problem definition:** Given N trains running M routes on a given day, assign the minimum number of crew pairs (driver + conductor) such that:
- Each route segment is covered by exactly one crew pair
- A crew pair may work multiple consecutive segments **only if** their total working time ≤ 8 hours
- After finishing a route, a crew must rest ≥ 30 minutes before the next one

This is a variant of the **Crew Scheduling Problem** (a well-known NP-hard combinatorial optimisation problem in railway operations). A practical approach is modelling it as a **minimum flow** problem on a time-expanded network, or approximating with a **greedy interval scheduling** algorithm for small inputs.

A reference implementation demonstrating the greedy approach can be added as a separate module (`shadow-scheduler/`).
"# phantom-express" 
