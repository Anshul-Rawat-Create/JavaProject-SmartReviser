# SmartReviser

A Java Swing desktop application for daily programming quiz revision.
Supports **C**, **C++**, and **Java** multiple-choice questions with a daily scheduler,
scoring system, progress analytics, and a global leaderboard.

---

## Prerequisites

| Tool | Minimum Version |
|------|----------------|
| JDK  | 8+             |

No external libraries required — pure Java SE + Swing.

---

## Project Structure

```
SmartReviser/
├── src/com/smartreviser/
│   ├── Main.java                   ← Entry point + question seeder
│   ├── model/                      ← POJOs (User, Question, Attempt)
│   ├── csv/                        ← CSVHelper + DAO layer
│   ├── service/                    ← Business logic (Auth, Scheduler, Scoring, Analytics)
│   └── ui/                         ← Swing frames & panels
└── data/                           ← Auto-created CSV files on first run
    ├── users.csv
    ├── questions.csv
    └── attempts.csv
```

---

## Build & Run

### Option A — Command Line

```bash
# From the SmartReviser/ directory

# 1. Compile all sources
javac -d out -sourcepath src $(find src -name "*.java")

# 2. Run
java -cp out com.smartreviser.Main
```

### Option B — IntelliJ IDEA

1. Open → select the `SmartReviser/` folder as the project root.
2. Mark `src/` as **Sources Root**.
3. Set `com.smartreviser.Main` as the Run Configuration main class.
4. Run ▶

### Option C — Eclipse

1. File → New → Java Project → uncheck "Use default location" → point to `SmartReviser/`.
2. Right-click project → Build Path → Use as Source Folder (`src/`).
3. Run As → Java Application → select `Main`.

---

## First Launch

On first run:

1. **15 sample questions** are seeded automatically (5 each for C, C++, Java).
2. Click **Sign Up** to create your account.
3. Return to the Login screen and sign in.

---

## Features

| Feature | Details |
|---------|---------|
| Auth | SHA-256 hashed passwords, streak tracking |
| Daily Quiz | 5 questions/day, balanced difficulty (2E + 2M + 1H) |
| Scoring | Easy = 5 pts · Medium = 10 pts · Hard = 20 pts |
| Result Review | Per-question feedback with explanation |
| Progress | Accuracy by topic & language, daily score chart, weak-topic alerts |
| Leaderboard | All users ranked by total score |

---

## Adding More Questions

Edit `data/questions.csv` directly (created after first run), or extend the
seed block in `Main.java`. CSV column order:

```
question_id,language,topic,difficulty,question_text,
option_a,option_b,option_c,option_d,correct_option,explanation
```

---

## Architecture

```
UI Layer  (Swing)
    ↕
Service Layer  (AuthService · SchedulerService · ScoringService · AnalyticsService)
    ↕
DAO Layer  (UserDAO · QuestionDAO · AttemptDAO)
    ↕
CSVHelper  (generic read/write)
    ↕
data/*.csv
```
