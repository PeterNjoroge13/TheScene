# CLAUDE.md: AI context for The Scene

Read this before you change anything. It is the entry point for any AI assistant (Claude, Copilot, Cursor, Codex, Gemini...). `AGENTS.md` points here.

## What this is

**The Scene** is an Android app for a **university course group project** (UMD CMSC436, Fall 2026). It is a campus events feed: student orgs post events, students browse, filter, follow orgs, save, mark "I'm going", and share with friends.

- **The idea and features:** [docs/02-product.md](docs/02-product.md)
- **What is graded:** [docs/01-assignment.md](docs/01-assignment.md). The rubric drives every decision.
- **Where each rubric item lives in the code:** [docs/04-rubric-checklist.md](docs/04-rubric-checklist.md)
- **How the code is built:** [docs/03-architecture.md](docs/03-architecture.md)
- **Setup / Firebase / running:** [docs/05-dev-setup.md](docs/05-dev-setup.md)

**Deadline:** due Thu **Dec 10, 2026, 11:59 PM**. Live demo to the TA/instructor by Fri Dec 11. Favor small, safe, working changes over big refactors.

## Hard rules (breaking these costs rubric points)

1. **MVC is graded.** Keep the three packages strict:
   - `model/`: data and persistence only. No Activities, Views or `R.layout` references.
   - `view/`: XML layouts in `res/layout`, plus `EventAdapter` and `EventFormat`. No Firebase, no SharedPreferences.
   - `controller/`: Activities. They read and write **only through `SceneModel`**.
2. **All data goes through the Model** (rubric #3). Never call `FirebaseDatabase`, `getSharedPreferences`, `LocalPrefs` or an `EventStore` from a controller or view. Add a method to `SceneModel` instead.
3. **Local persistence** = `LocalPrefs` (SharedPreferences). **Remote persistence** = `FirebaseEventStore` (Realtime DB). Don't mix them: user-specific stuff is local, shared/crowd-sourced stuff is remote.
4. **Keep both "new GUI components" and their listeners:** the `SeekBar` on the feed (listener changes `SceneModel.daysAhead`, which refilters) and the `CalendarView` on the create screen (listener sets the date). Don't swap them for Material equivalents.
5. **Ads must stay Google's test IDs** (`res/values/ads.xml`, manifest meta-data). Never use real AdMob IDs.
6. **`Event` fields must stay `var` with defaults.** Firebase needs a no-arg constructor and setters.
7. **Views, not Compose.** The course teaches XML + ViewBinding. Don't introduce Jetpack Compose, Hilt, Room, Navigation Component or other heavy architecture. Keep it readable for classmates and graders.
8. **Must always build without `google-services.json`.** The Firebase Gradle plugin is applied only if that file exists, and `SceneModel` falls back to `DemoEventStore`. Don't break that.

## Conventions

- Package `com.thescene`. One Activity per screen in `controller/`, named `XxxActivity`, layout `activity_xxx.xml`.
- ViewBinding everywhere (`ActivityFeedBinding.inflate(layoutInflater)`); no `findViewById`.
- Screens observe the model: `SceneModel.addListener(...)` in `onStart`, `removeListener` in `onStop`, and redraw everything in a `render()` function.
- Pass only **ids** between Activities (`EXTRA_EVENT_ID`), then look the object up in `SceneModel`. That is how screens share data (rubric #5).
- Strings in `res/values/strings.xml`; colors in `colors.xml` (`scene_*`); light/dark via `values-night/`.
- Every new string, color or dimension goes in resources, not hard-coded in Kotlin or XML.
- Times are epoch millis (`Long`) in the model; format with `view/EventFormat` (java.time).
- Small comment at the top of each class saying which MVC role it plays and which rubric item it serves.

## Commands

```bash
# Build (Android Studio's JDK 25 is required by gradle-daemon-jvm.properties)
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew assembleDebug

# Install + launch on a running emulator
~/Library/Android/sdk/platform-tools/adb install -r app/build/outputs/apk/debug/app-debug.apk
~/Library/Android/sdk/platform-tools/adb shell am start -n com.thescene/.controller.FeedActivity
```

The local AVD is `Pixel_10a`. Cold start on the emulator takes ~15 s (ads SDK), so wait before tapping.

## Current status (Dec 9, 2026)

Working and checked on the emulator: feed, filters, SeekBar, detail page, I'm going counter, save, follow, share/calendar/maps intents, create event (CalendarView + TimePicker), AdMob test banners, app icon, dark mode colors, demo mode.

**Not done yet:** see the TODO list in [docs/04-rubric-checklist.md](docs/04-rubric-checklist.md). The big one: **create the Firebase project and add `app/google-services.json`** so remote persistence is real for grading.
