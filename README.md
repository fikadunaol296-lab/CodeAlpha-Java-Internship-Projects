# Java Internship Projects

Four Java projects for the CodeAlpha internship tasks. Each project is in its own folder and can be compiled and run separately. No third-party libraries are required.

## Projects

| Task | Folder | What it does | Main class |
|---|---|---|---|
| 1 | `CodeAlpha_StudentGradeTracker` | Adds and removes students, records grades, calculates averages and score ranges, and prints a class report. | `GradeTracker` |
| 2 | `CodeAlpha_StockTradingPlatform` | Simulates a stock market with buy and sell operations, portfolio performance, transaction history, and saved sessions. | `TradingPlatform` |
| 3 | `CodeAlpha_AIChatbot` | Uses token processing and TF-IDF similarity to answer FAQs, learn question and answer pairs, and chat through Swing or the console. | `Main` |
| 4 | `CodeAlpha_HotelReservationSystem` | Searches room availability, creates and cancels reservations, simulates payment, and saves bookings. | `HotelApp` |

## Requirements

- JDK 17 or newer
- A terminal or command prompt
- A graphical desktop to use the chatbot window; console mode is available without one

## Compile and run

In PowerShell, start from the repository folder. Run these commands for the project you want to try:

### Student Grade Tracker

```powershell
cd CodeAlpha_StudentGradeTracker
New-Item -ItemType Directory -Force out | Out-Null
javac -d out src\*.java
java -cp out GradeTracker
cd ..
```

### Stock Trading Platform

```powershell
cd CodeAlpha_StockTradingPlatform
New-Item -ItemType Directory -Force out | Out-Null
javac -d out src\*.java
java -cp out TradingPlatform
cd ..
```

### AI Chatbot

```powershell
cd CodeAlpha_AIChatbot
New-Item -ItemType Directory -Force out | Out-Null
javac -d out src\*.java
java -cp out Main
```

The default opens the Swing window. To use the console instead, run `java -cp out Main --console`.

### Hotel Reservation System

```powershell
cd CodeAlpha_HotelReservationSystem
New-Item -ItemType Directory -Force out | Out-Null
javac -d out src\*.java
java -cp out HotelApp
```

Each project's `README.md` contains its features, usage notes, and project-specific run instructions.

## Saved data

The programs save their data in the directory from which they are run:

- Grade Tracker: `students.txt`
- Stock Trading Platform: `portfolio.txt`
- AI Chatbot: `chatbot_learned.txt`
- Hotel Reservation System: `bookings.txt`

The hotel payment options are simulations; they do not charge real cards or mobile money accounts.
