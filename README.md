# 🤱 MamaCare+

> **Smart Pregnancy Companion App** — Empowering expectant mothers with real-time tracking, AI-powered risk detection, and automated antenatal care scheduling.

---

## 📖 About

MamaCare+ is a mobile application (Android & iOS) built to support pregnant women throughout every stage of their pregnancy journey. It bridges the gap between medical knowledge and everyday maternal health by delivering personalized weekly updates, intelligent symptom triage, and automated antenatal care reminders — all in one accessible platform.

The app is designed with a clear mission: **to reduce maternal health risks by ensuring no appointment is missed, no warning sign is ignored, and no mother feels alone in her journey.**

---

## ✨ Features

### 1. 📅 Weekly Pregnancy Tracking
The heartbeat of MamaCare+. Transforms static medical data into a dynamic, personalized week-by-week journey.

- User enters their **Last Menstrual Period (LMP)** or **Estimated Due Date (EDD)**
- System automatically calculates the current **gestational age**
- Each week, the UI updates with:
  - 🍋 **Baby size** (using relatable fruit comparisons)
  - 🌿 **Physical changes** the mother should expect
  - 🥗 **Tailored nutrition & health advice** for that specific week
- Powered by a curated **Medical Knowledge Base** linked to the user's profile

---

### 2. 🤖 AI Risk Prediction *(Symptom Checker)*
A preliminary triage tool that acts as a first line of defence between a symptom and a medical emergency.

- Users select from a **predefined symptom list** or describe discomfort in **natural language**
- Input is sent to an **AI Risk Engine** that classifies severity against established obstetric safety rules
- Results are mapped to a **3-level Risk Meter:**

  | Level | Color | Action |
  |-------|-------|--------|
  | Low Risk | 🟢 Green | General advice & self-care tips |
  | Medium Risk | 🟡 Yellow | Monitor closely, see a doctor soon |
  | High Risk | 🔴 Red | **Immediate emergency action triggered** |

- On **High Risk** detection, the app bypasses standard advice and:
  - Provides direct **emergency contact dialling**
  - Maps the **route to the nearest hospital**

---

### 3. 🔔 ANC Appointment Alerts
Antenatal Care (ANC) is critical for a healthy pregnancy. This feature ensures no visit is ever missed.

- Upon entering LMP, the system generates a **WHO-aligned ANC visit schedule** automatically
- Integrates with the **Android/iOS Alarm System** to send push notifications **24 hours before** each visit
- Users can:
  - ➕ Manually add **hospital-specific appointments**
  - ✅ Mark visits as **Completed** to build a traceable medical history
  - 📋 View their full **antenatal care timeline** at a glance

---

## 🏗️ System Architecture

```
MamaCare+
├── User Profile Module
│   ├── LMP / EDD Input
│   └── Gestational Age Calculator
│
├── Weekly Tracking Engine
│   ├── Knowledge Base (weekly pregnancy data)
│   └── UI Dashboard (baby size, symptoms, nutrition)
│
├── AI Risk Engine
│   ├── Symptom Input Parser (list + NLP)
│   ├── Obstetric Rule Classifier
│   ├── Risk Meter (Green / Yellow / Red)
│   └── Emergency Handler (call / map)
│
└── ANC Scheduler
    ├── WHO Schedule Generator
    ├── Notification Service (24hr alerts)
    └── Visit History Tracker
```

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Mobile Frontend | Android (Java/Kotlin) / iOS (Swift) |
| AI/ML Engine | Rule-based classifier + NLP symptom parser |
| Notifications | Android AlarmManager / iOS UNUserNotificationCenter |
| Data Storage | Local SQLite + Cloud sync |
| Knowledge Base | Curated weekly pregnancy dataset |

---

## 📐 Diagrams

Each core feature is documented with three UML/System diagrams located in `/docs/diagrams/`:

```
docs/
└── diagrams/
    ├── feature1-weekly-tracking/
    │   ├── use-case-diagram.png
    │   ├── class-diagram.png
    │   └── dfd-diagram.png
    ├── feature2-ai-risk-prediction/
    │   ├── use-case-diagram.png
    │   ├── class-diagram.png
    │   └── dfd-diagram.png
    └── feature3-anc-alerts/
        ├── use-case-diagram.png
        ├── class-diagram.png
        └── dfd-diagram.png
```

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio** (Koala or newer recommended)
- **JDK 17 or 21**
- **Docker** (Optional, but highly recommended for PostgreSQL)

### Installation

```bash
# Clone the repository
git clone https://gitlab.com/kewacoe/final_project_CE.git

# Navigate to the project directory
cd mama-care-by-group-ce

# Make Gradle executable (Linux/Mac)
chmod +x gradlew
```

---

## 🖥️ Backend & Database Setup

The app uses an **Offline-First** architecture. It works locally using SQLite (via SQLDelight), but can sync data to a **PostgreSQL** cloud database via our Ktor backend.

### 1. Starting the Database (The Easy Way)
If you have Docker installed, simply run:
```bash
docker compose up -d
```
This starts a PostgreSQL instance on `localhost:5432` with the correct credentials pre-configured.

### 2. Running the Backend Server
The backend is located in the `:server` module. 

> [!TIP]
> **Auto-Table Creation:** You don't need to create tables manually. The server will automatically detect the database and create all necessary tables (like `users`) upon the first successful connection.

#### Option A: Permanent Setup (Recommended)
To avoid typing credentials every time, add these lines to your `local.properties` file in the root directory:

```properties
db.url=jdbc:postgresql://localhost:5432/mamacare
db.user=mama_admin
db.password=mama_password
```

#### Option B: Quick Run (Command Line)
If you prefer the command line:

```bash
# Linux / Mac
DB_URL=jdbc:postgresql://localhost:5432/mamacare \
DB_USER=mama_admin \
DB_PASSWORD=mama_password \
./gradlew :server:run

# Windows (PowerShell)
$env:DB_URL="jdbc:postgresql://localhost:5432/mamacare"; $env:DB_USER="mama_admin"; $env:DB_PASSWORD="mama_password"; ./gradlew :server:run
```

If you don't provide these settings, the server will **automatically fall back** to a local H2 database file (`mamacare_db`).

### 3. Running the Mobile App
Open the project in **Android Studio** and run the `:app` configuration.

---

## 📁 Project Structure

```
mamacar-plus/
├── src/
│   ├── screens/          # UI screens
│   ├── components/       # Reusable components
│   ├── engine/           # AI Risk Engine & Tracking logic
│   ├── scheduler/        # ANC appointment logic
│   └── data/             # Knowledge base & local DB
├── docs/
│   ├── diagrams/         # UML & DFD diagrams
│   └── setup.md          # Detailed setup guide
├── tests/                # Unit & integration tests
├── README.md
└── package.json
```

---

## 🎯 Target Users

- Pregnant women at **any trimester**
- First-time mothers seeking guidance
- Women in areas with **limited access to healthcare professionals**
- Mothers wanting to actively track and manage their pregnancy health

---

## 🤝 Contributing

Contributions are welcome! Please open an issue first to discuss what you'd like to change. For major features, create a separate branch and submit a merge request.

```bash
git checkout -b feature/your-feature-name
git commit -m "feat: add your feature description"
git push origin feature/your-feature-name
```

---

## 👩‍💻 Authors

- Chikeluba Stanley  K 25276 — Project Lead & Developer.

- Manishmwe Kwizera Jean Luc 26972

- Akanyana Lesly 26594

- George Sade 26915

- Daniel Bwala Dauda 26007

 - Ngoga Mizero Joconde 26441

- Umukamisha Celine  27400

- Ndatimana Assa 26773

- Nishimwe Diane 26314*

---

<p align="center">
  Built with ❤️ to support every mother's journey — one week at a time.
</p>