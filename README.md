# 📚 Daily Study Tracker

A Spring Boot web application to track Prem's AI/ML learning journey — day by day, topic by topic.

## 🚀 Features

- **Daily Entry Logging** — topic, chapter, hours, key learnings, challenges, next session plan
- **Task Manager** — per-day to-do list with priority (High / Medium / Low) and completion toggle
- **Resources Tracker** — log videos, articles, books, docs, GitHub links per session
- **Mood & Energy** — 1–5 emoji-based mood and energy tracking per session
- **Dashboard** — total hours, days studied, current streak, average hours/day, journey progress bar
- **Weekly Summary** — hours and completion rate per week
- **Phase Progress** — view progress across Phase 1 (ML Foundations) and Phase 2 (GenAI)
- **Calendar View** — monthly heat-map of study activity with click-to-log
- **Auto Data Seed** — phases and weeks are seeded automatically on first run

## 🛠 Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 21 · Spring Boot 3.2 · Spring MVC · Spring Data JPA |
| Frontend | Thymeleaf · Bootstrap 5.3 · Bootstrap Icons |
| Database | Microsoft SQL Server |
| Build | Maven |

## ⚙️ Prerequisites

- Java 21+
- Maven 3.8+
- SQL Server running locally on port 1433
- Database: `DARSCMN`

## 🏃 Running Locally

```bash
# Clone the repo
git clone https://github.com/K-PREMNATH/DailyStudyTracker.git
cd DailyStudyTracker

# Switch to development branch
git checkout development

# Run the app
mvn spring-boot:run
```

App will be available at: **http://localhost:8080**

## 🗃 Database

Tables are auto-created by Hibernate (`ddl-auto=update`) on first run:

| Table | Purpose |
|---|---|
| `study_phase` | Phase 1 and Phase 2 of the learning plan |
| `study_week` | Weeks 1–9 within each phase |
| `daily_entry` | One row per study session |
| `task_item` | To-do tasks linked to each entry |
| `resource_item` | URLs/books/videos linked to each entry |

## 📁 Project Structure

```
src/main/java/com/prem/studytracker/
├── StudyTrackerApplication.java
├── controller/
│   ├── DashboardController.java
│   ├── EntryController.java
│   └── ProgressController.java
├── service/
│   └── StudyTrackerService.java
├── repository/
│   ├── DailyEntryRepository.java
│   ├── StudyWeekRepository.java
│   ├── StudyPhaseRepository.java
│   ├── TaskItemRepository.java
│   └── ResourceItemRepository.java
└── entity/
    ├── DailyEntry.java
    ├── StudyPhase.java
    ├── StudyWeek.java
    ├── TaskItem.java
    └── ResourceItem.java

src/main/resources/
├── application.properties
├── static/
│   ├── css/app.css
│   └── js/app.js
└── templates/
    ├── layout.html
    ├── dashboard.html
    ├── progress.html
    ├── weekly.html
    ├── calendar.html
    └── entry/
        ├── form.html
        ├── view.html
        └── list.html
```

## 🗺 URL Routes

| URL | Description |
|---|---|
| `GET /` | Dashboard |
| `GET /entry/new` | New study entry form |
| `GET /entry/new?date=2026-07-01` | New entry for specific date |
| `GET /entry/list` | All entries |
| `GET /entry/view/{id}` | View entry detail |
| `GET /entry/edit/{id}` | Edit entry |
| `POST /entry/save` | Save entry |
| `POST /entry/delete/{id}` | Delete entry |
| `GET /progress` | Phase progress overview |
| `GET /weekly/{weekId}` | Weekly summary |
| `GET /calendar` | Calendar view (current month) |
| `GET /calendar?year=2026&month=7` | Calendar for specific month |

---

*Built for Prem's 9-week AI/ML learning roadmap · 2026*
