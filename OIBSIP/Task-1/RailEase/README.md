# RailEase – Online Railway Reservation System

**Tagline:** *Your Journey, Made Easy.*

RailEase is a beginner-friendly desktop Online Railway Reservation System built with **Java**, **Java Swing**, **SQLite**, and **JDBC**. It provides a clean, modern interface for user authentication, ticket booking with automatic unique PNR generation, reservation lookup, and ticket cancellation.

---

## Features

- **Custom Branding & Logo:** Vector SVG logo (`assets/railease-logo.svg`) and custom Java2D-drawn `LogoPanel` displayed on the login screen, navigation sidebar, and top bars.
- **Login Screen:** Username/password validation against SQLite (`users` table), error feedback, and a one-click **Use Demo** helper (`admin` / `admin123`).
- **Dashboard:** Sidebar navigation, live **Total Reservations** and **Available Trains** cards, quick action buttons, and a **Recent Reservations** table.
- **Book Ticket:** Auto-populates train name, source station, and destination station when a train number is selected; validates passenger name, age, journey date, and stations; generates a unique PNR (`RExxxxxxxx`) and saves to SQLite.
- **View Reservation:** Search any reservation by PNR number and inspect passenger, train, route, class, journey date, and `CONFIRMED` status.
- **Cancel Reservation:** Fetch booking details by PNR, confirm via an *"Are you sure?"* dialog, and remove the reservation from SQLite.

---

## Technology Stack

- **Language:** Java (JDK 17+)
- **GUI:** Java Swing
- **Database:** SQLite (`database/railease.db`)
- **Connectivity:** JDBC (`sqlite-jdbc-3.45.3.0.jar`)
- **IDE:** Visual Studio Code (with Extension Pack for Java)

---

## Folder Structure

```text
RailEase/
├── .vscode/
│   └── settings.json
├── assets/
│   └── railease-logo.svg
├── database/
│   └── railease.db
├── lib/
│   ├── slf4j-api-2.0.13.jar
│   ├── slf4j-nop-2.0.13.jar
│   └── sqlite-jdbc-3.45.3.0.jar
├── out/
├── src/
│   ├── dao/
│   │   ├── ReservationDAO.java
│   │   ├── TrainDAO.java
│   │   └── UserDAO.java
│   ├── database/
│   │   └── DatabaseConnection.java
│   ├── main/
│   │   └── Main.java
│   ├── models/
│   │   ├── Reservation.java
│   │   ├── Train.java
│   │   └── User.java
│   ├── ui/
│   │   ├── CancelReservationFrame.java
│   │   ├── DashboardFrame.java
│   │   ├── LoginFrame.java
│   │   ├── LogoPanel.java
│   │   ├── ReservationFrame.java
│   │   ├── UITheme.java
│   │   └── ViewReservationFrame.java
│   └── utils/
│       ├── PNRGenerator.java
│       └── Validation.java
└── README.md
```

---

## Sample Login Credentials

| Username | Password |
| :--- | :--- |
| `admin` | `admin123` |
| `demo` | `railease123` |

---

## Sample Train Records

The database is automatically seeded on first launch with 8 sample trains:

| Train Number | Train Name | Source Station | Destination Station |
| :--- | :--- | :--- | :--- |
| `12002` | Bhopal Shatabdi Express | New Delhi | Bhopal Junction |
| `12123` | Deccan Queen Express | Mumbai CSMT | Pune Junction |
| `12301` | Howrah Rajdhani Express | Howrah Junction | New Delhi |
| `12627` | Karnataka Express | Bengaluru City | New Delhi |
| `12723` | Telangana Express | Hyderabad Deccan | New Delhi |
| `12839` | Chennai Mail | Howrah Junction | Chennai Central |
| `12951` | Mumbai Rajdhani Express | Mumbai Central | New Delhi |
| `22691` | Bengaluru Rajdhani Express | Bengaluru City | Hazrat Nizamuddin |

---

## How to Run in VS Code

1. Open the `RailEase` folder in **VS Code** (`File -> Open Folder...`).
2. Ensure the **Extension Pack for Java** is installed. `.vscode/settings.json` is already configured to include `lib/**/*.jar`.
3. Open `src/main/Main.java` and click **Run** above `public static void main`.

### Or Run from Terminal (PowerShell)

```powershell
cd RailEase
javac -d out -cp "lib/*" (Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "out;lib/*" main.Main
```

---

## Screenshots

> Add your application screenshots in this section after running RailEase:
> - **Login Screen:** `screenshots/login.png`
> - **Dashboard:** `screenshots/dashboard.png`
> - **Book Ticket:** `screenshots/book-ticket.png`
> - **View Reservation:** `screenshots/view-reservation.png`
> - **Cancel Reservation:** `screenshots/cancel-reservation.png`
