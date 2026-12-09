# Rubric Checklist

Each graded item, where it lives, and how to show it in the demo. ✅ = implemented and checked on the emulator. ⚠️ = needs a team action.

| # | Item (pts) | Status | Where | Demo talking point |
|---|---|---|---|---|
| 1 | App icon (4) | ✅ | `res/drawable/ic_launcher_{background,foreground}.xml`, `res/mipmap-anydpi-v26/ic_launcher.xml` | Map pin + sparkle on indigo→coral gradient; adaptive, with themed-icon support |
| 2 | MVC (8) | ✅ | `model/`, `view/` + `res/layout/`, `controller/` | Show the package tree; controllers never touch storage |
| 3 | All data via Model (8) | ✅ | `model/SceneModel.kt` | Every read/write is a `SceneModel` call; storage hidden behind `LocalPrefs` / `EventStore` |
| 4 | ≥ 3 views (6) | ✅ | Feed, Event Detail, Create Event | Walk through all three |
| 5 | Share/pass data between views (5) | ✅ | `EXTRA_EVENT_ID` Feed → Detail; both read `SceneModel` | Tap *I'm going* on detail → back → card count changed |
| 6 | Local persistent data (6) | ✅ | `model/LocalPrefs.kt` (6 keys) | Set SeekBar to 14 days + Saved chip, kill app, reopen → same state; saved/followed survive |
| 7 | Remote persistent data (10) | ⚠️ code ✅, needs `google-services.json` | `model/FirebaseEventStore.kt` | Post on phone A → appears on phone B / Firebase console; going count is shared |
| 8 | 2 new GUI components (6) | ✅ | SeekBar (feed), CalendarView (create) (+ ProgressBar, TimePicker) | Point them out |
| 9 | Listener on new component (7) | ✅ | `FeedActivity.setUpDaysSeekBar()`, `CreateEventActivity` `setOnDateChangeListener` | Drag the SeekBar: feed filters live and the label updates |
| 10 | Phone app / hardware / Google services (10) | ✅ | `EventDetailActivity`: share sheet, Calendar insert, Google Maps | Tap each of the three buttons |
| 11 | Meaningful + good looking (20) | ✅ | Whole app | Real problem, polished cards, empty states, validation, dark mode |
| 12 | Advertising (10) | ✅ | `AdView` in feed + detail, `res/values/ads.xml`, manifest meta-data | "Test Ad" banner at bottom |

## TODO before submitting (in priority order)

- [ ] **Firebase** (rubric #7, 10 pts): create the project, enable Realtime Database, download `app/google-services.json`, commit it. Steps in [05-dev-setup.md](05-dev-setup.md#firebase-setup-one-person-does-this-once).
- [ ] After Firebase works: open the app → overflow menu → **Load demo events** once, so the feed isn't empty during the presentation.
- [ ] Test on a **real phone or an emulator with Google Play** so Maps / Calendar / share targets exist.
- [ ] Fill in the **team table + participation %** in `README.md` (required by the assignment).
- [ ] Add a name/email header comment to each Kotlin file if the course expects it (Project 6 did this).
- [ ] Zip the project (exclude `build/`, `.gradle/`, `.idea/`) or upload the files to Gradescope.
- [ ] Rehearse the demo script in [05-dev-setup.md](05-dev-setup.md#demo-script-5-minutes).

## Nice-to-have if time remains

- [ ] Category filter row on the feed.
- [ ] RatingBar "hype" rating per event (another new GUI component, remote average).
- [ ] Delete-my-event (track posted ids locally).
- [ ] Orgs list screen (`SceneModel.allOrgs()`).
