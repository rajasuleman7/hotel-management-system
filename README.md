# Hotel Management System — The Lobby Lab

A full-featured hotel management desktop application built with **Java**, **JavaFX**, and **SQLite**. Developed across three Agile sprints, the system covers front desk operations, facility management, and the complete guest lifecycle from registration to check-out with invoice generation.

---

## Features

### Front Desk & Guest Management (Sprint 1)
- View all rooms with availability status
- Guest registration with input validation
- Guest list with search capability

### Facility Bookings (Sprint 2)
- Spa appointment scheduling
- Gym session booking with time slots
- Pool access management
- Real-time facility availability tracking

### Reservations & Billing (Sprint 3)
- Room reservation with date selection
- Check-in processing with room status update
- Check-out with automatic invoice generation
- View and manage all reservations

---

## Tech Stack

| Component | Technology |
|---|---|
| Language | Java 17 |
| UI Framework | JavaFX |
| Database | SQLite (via JDBC) |
| Build | IntelliJ IDEA / manual classpath |

---

## Project Structure

```
hotel-management-system/
├── src/
│   ├── Main.java                        # Entry point
│   ├── models/
│   │   └── HotelManagementSystem.java   # Full JavaFX application (all screens)
│   └── database/
│       └── DatabaseManager.java         # SQLite connection and all queries
├── assets/
│   └── bg.png                           # UI background asset
└── database_schema.sql                  # SQLite schema with seed data
```

---

## Database Schema

Five SQLite tables:

- **rooms** — room catalogue with type (Single/Double/Suite), pricing, and availability status
- **guests** — guest registry with contact details
- **reservations** — room bookings linking guests and rooms with check-in/out dates
- **bookings** — facility appointments (spa, gym, pool) with time slots
- **invoices** — check-out billing records with calculated totals

The database is auto-created by `DatabaseManager` on first run using SQLite's `CREATE TABLE IF NOT EXISTS` pattern.

---

## Setup and Installation

### Prerequisites

- Java JDK 17+
- JavaFX SDK 17+ (download from [gluonhq.com](https://gluonhq.com/products/javafx/))
- SQLite JDBC driver (`sqlite-jdbc-x.x.x.jar`)

### 1. Clone the repository

```bash
git clone https://github.com/rajasuleman7/hotel-management-system.git
cd hotel-management-system
```

### 2. Compile (command line)

```bash
javac --module-path /path/to/javafx/lib \
      --add-modules javafx.controls,javafx.fxml \
      -cp sqlite-jdbc-3.x.x.jar \
      -d out \
      src/Main.java src/models/HotelManagementSystem.java src/database/DatabaseManager.java
```

### 3. Run

```bash
java --module-path /path/to/javafx/lib \
     --add-modules javafx.controls,javafx.fxml \
     -cp out:sqlite-jdbc-3.x.x.jar \
     Main
```

### IntelliJ IDEA Setup

1. Open the project folder in IntelliJ IDEA
2. Add VM options under Run Configuration:
   ```
   --module-path "PATH_TO_JAVAFX_LIB" --add-modules javafx.controls,javafx.fxml
   ```
3. Add `sqlite-jdbc-3.x.x.jar` to the project libraries
4. Run `Main.java`

The SQLite database (`hotel.db`) is created automatically in the project root on first launch.

---

## Development Process

Built using **Agile Scrum** methodology across three two-week sprints:

| Sprint | Focus | Deliverables |
|---|---|---|
| 1 | Front desk operations | Room viewing, guest registration, guest listing |
| 2 | Facility management | Spa, gym, pool booking with availability tracking |
| 3 | Reservations and billing | Room reservations, check-in, check-out, invoice generation |

---

## Key Technical Implementations

- **Auto-initialising database** — `DatabaseManager` creates all tables on first run with no manual setup
- **MVC separation** — UI logic in `HotelManagementSystem.java`, all data operations in `DatabaseManager.java`
- **JavaFX TableView** with `SimpleStringProperty` bindings for reactive data display
- **Date-based conflict detection** for overlapping reservations
- **Dynamic invoice calculation** — nightly rate × number of nights computed at check-out

---

## Team

- Raja Suleman
- Haris Shahid
- Ayaan Naveed

---

## Future Improvements

- Convert to Maven/Gradle for dependency management
- Add a reporting dashboard for occupancy rates and revenue
- Implement staff login and role-based access
- Add email confirmation for reservations
