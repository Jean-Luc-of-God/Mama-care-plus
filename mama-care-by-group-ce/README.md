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
- Android Studio / Xcode
- Java
- Git

### Installation

```bash
# Clone the repository
git clone https://gitlab.com/kewacoe/final_project_CE.git

# Navigate to the project directory
cd mamacare-plus

# Install dependencies
npm install   # or follow platform-specific setup in /docs/setup.md
```

### Running the App

```bash
# Android
npm run android

# iOS
npm run ios
```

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