# The Scene

**Everything happening on campus, in one place.**

The Scene is an Android app (Kotlin, XML views) for UMD students. Student orgs post their events in about a minute. Students scroll one feed instead of checking five group chats and a pile of Instagram stories. Follow the orgs you like, see what's coming up this week, save what you want to go to, and send it to friends so you actually go together.

It covers the big stuff (concerts, games) and the small stuff (a club social, free food on a Tuesday). If something is happening on campus, it should be on The Scene, so nobody finds out about it the day after.

> CMSC436 (Fall 2026) group project. Due **Thu Dec 10, 11:59 PM** on Gradescope. Present to the instructor/TA by **Fri Dec 11**.

---

## Features

| | |
|---|---|
| **Feed** | Every upcoming event, soonest first, as cards with date badge, org, time, place, category, free-food tag and "N going". |
| **Filters** | `All` / `Following` / `Saved` chips, plus a **SeekBar** for "next 1–30 days". Both are remembered between launches. |
| **Event page** | Full details. **I'm going** (shared live counter), **Save**, **Follow org**, **Send to friends** (share sheet), **Add to Calendar**, **Directions** (Google Maps). |
| **Post an event** | Title, org (remembered from last time), place, details, category, length, free food, a **CalendarView** for the date and a TimePicker. Shows up for everyone instantly. |
| **Ads** | Google AdMob *test* banner on the feed and event page. |
| **Demo mode** | With no Firebase config, the app runs offline with sample events so the UI always works. |

## Tech

- Kotlin, Android Views + ViewBinding (no Compose), AGP 9.4 / Gradle 9.6, compileSdk 37, minSdk 26
- **MVC**: `model/` (data + `SceneModel` facade) · `view/` (XML layouts, adapter, formatters) · `controller/` (Activities)
- **Remote data**: Firebase Realtime Database (`/events`)
- **Local data**: SharedPreferences (saved, followed, going, days-ahead, filter, last org)
- **Ads**: Google Mobile Ads SDK with Google's public test IDs

## Quick start

1. Open this folder in **Android Studio** and let Gradle sync.
2. Run on an emulator or phone. Without Firebase it starts in **Demo mode (offline)**.
3. For live shared data, add `app/google-services.json`. See [docs/05-dev-setup.md](docs/05-dev-setup.md).

Command line (uses Android Studio's bundled JDK):

```bash
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew assembleDebug
```

## Project layout

```
app/src/main/
├── java/com/thescene/
│   ├── SceneApp.kt                 # Application: inits Model + ads
│   ├── model/                      # M: data, local + remote persistence
│   │   ├── SceneModel.kt           #    the ONE facade controllers talk to
│   │   ├── Event.kt, Category.kt, FeedFilter.kt
│   │   ├── LocalPrefs.kt           #    SharedPreferences
│   │   ├── EventStore.kt           #    remote interface
│   │   ├── FirebaseEventStore.kt   #    real remote store
│   │   ├── DemoEventStore.kt       #    offline fallback
│   │   └── SeedData.kt             #    sample events
│   ├── view/                       # V: adapter + display formatting
│   │   ├── EventAdapter.kt
│   │   └── EventFormat.kt
│   └── controller/                 # C: one Activity per screen
│       ├── FeedActivity.kt
│       ├── EventDetailActivity.kt
│       └── CreateEventActivity.kt
└── res/layout/                     # V: activity_feed, activity_event_detail,
                                    #    activity_create_event, item_event
```

## Documentation

| Doc | What's in it |
|---|---|
| [CLAUDE.md](CLAUDE.md) / [AGENTS.md](AGENTS.md) | Start here if you are an AI assistant. Rules and context. |
| [docs/01-assignment.md](docs/01-assignment.md) | The CMSC436 assignment and grading rubric. |
| [docs/02-product.md](docs/02-product.md) | The idea, users, features, user flows, scope. |
| [docs/03-architecture.md](docs/03-architecture.md) | MVC layout, data model, Firebase schema, prefs keys, screen flow. |
| [docs/04-rubric-checklist.md](docs/04-rubric-checklist.md) | Each rubric item → where it is in the code, plus remaining TODOs. |
| [docs/05-dev-setup.md](docs/05-dev-setup.md) | Android Studio, Firebase setup, AdMob, running, demo script, git. |

## Team

| Name | Role | Participation % |
|---|---|---|
| _TBD_ | | |
| _TBD_ | | |
| _TBD_ | | |
| _TBD_ | | |

The assignment requires participation percentages. Fill this in before submitting.
