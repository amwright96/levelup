# ⚔️ LevelUp — Gamify Your Life

An Android app that turns real-life activities into RPG character progression.

---

## Features

| Feature | Status |
|---|---|
| Activity logging (workouts, study, etc.) | ✅ |
| XP + multi-stat character system | ✅ |
| Character levels, titles, evolving avatar | ✅ |
| Streak tracking + streak shields | ✅ |
| Missions / Challenges (daily, weekly, boss) | ✅ |
| Progress dashboard (30-day stats) | ✅ |
| Heat map calendar | ✅ |
| Dark RPG theme | ✅ |
| Level-up + mission complete dialogs | ✅ |
| Swipe-to-delete challenges | ✅ |

---

## Architecture

```
app/
├── data/
│   ├── db/           → Room database, DAOs, type converters
│   ├── model/        → Entities (ActivityLog, Character, Challenge, DailyStat)
│   └── repository/   → GameRepository (single source of truth)
├── di/               → Hilt DI module
├── navigation/       → Bottom nav + route definitions
├── ui/
│   ├── components/   → Reusable: StatBar, XpProgressBar
│   ├── screens/
│   │   ├── home/     → HomeScreen, LevelUpDialog, ChallengeCompleteDialog
│   │   ├── character/→ CharacterScreen
│   │   ├── challenges/→ ChallengesScreen
│   │   ├── stats/    → StatsScreen (bar chart, heat map)
│   │   └── tasks/    → LogActivitySheet (bottom sheet)
│   └── theme/        → LevelUpTheme (dark RPG palette)
├── util/             → XpEngine (all XP calculations)
└── viewmodel/        → GameViewModel (state + events)
```

---

## Tech Stack

- **Kotlin** + **Jetpack Compose** (UI)
- **Room** (local SQLite persistence)
- **Hilt** (dependency injection)
- **Navigation Compose** (bottom nav)
- **Coroutines + Flow** (reactive state)
- **Material 3** (design system)

---

## XP System

| Category | Base XP | Stat |
|---|---|---|
| Workout | 60 | 💪 Strength |
| Study | 50 | 🧠 Intelligence |
| Productivity | 55 | 🧠 Intelligence |
| Creativity | 45 | ✨ Charisma |
| Meditation | 40 | 🧘 Wisdom |
| Social | 35 | ✨ Charisma |
| Sleep | 30 | ❤️ Vitality |
| Nutrition | 25 | ❤️ Vitality |

**Duration bonus:** +10 XP per 10 minutes  
**Difficulty multipliers:** Easy (×0.75) → Medium (×1.0) → Hard (×1.5) → Legendary (×2.5)

**Leveling curve:** `level = floor(sqrt(totalXp / 100)) + 1`

---

## Streak System

- Logging any activity on consecutive days increases your streak
- Miss a day? A **streak shield** protects you (earn more via gameplay)
- Shields stack up to 3 by default

---

## Character Evolution

| Level | Title | Avatar |
|---|---|---|
| 1–4 | Novice | 🧑 |
| 5–9 | Initiate | 🌱 |
| 10–14 | Apprentice | 🦸 |
| 15–19 | Journeyman | 🦸 |
| 20–29 | Adept | 🛡️ |
| 30–39 | Veteran | 🏆 |
| 40–49 | Champion | ⚔️ |
| 50+ | Legendary | 🐉 |

---

## Building

### Requirements
- Android Studio Hedgehog or later
- JDK 17
- Android SDK 35

### Steps
```bash
git clone <your-repo-url>
cd levelup
# Open in Android Studio and Run, or:
./gradlew assembleDebug
```

---

## Roadmap

- [ ] Widget for home screen quick-logging
- [ ] Daily/weekly push notifications
- [ ] Social features (friends, guilds)
- [ ] Firebase backend for cross-device sync
- [ ] Custom challenge creator UI
- [ ] Loot drops & cosmetic rewards
- [ ] Prestige system
- [ ] Voice input for activity logging
- [ ] Seasonal events
