# The Scene: Architecture

## MVC at a glance

```
          ┌──────────────────────── CONTROLLER (controller/) ────────────────────────┐
          │ FeedActivity          EventDetailActivity          CreateEventActivity     │
          │  - chips, SeekBar      - save/follow/going           - form validation    │
          │  - opens detail(id)    - share/calendar/maps intents  - CalendarView       │
          └──────▲──────┬──────────────────▲──────┬─────────────────────┬────────────┘
       render()  │      │ calls             │      │                     │ postEvent()
     on change   │      ▼                   │      ▼                     ▼
          ┌──────┴────────────────────── MODEL (model/) ──────────────────────────────┐
          │                         SceneModel (object)                                │
          │   feedEvents() getEvent() toggleSaved() toggleFollow() toggleGoing()       │
          │   postEvent() daysAhead feedFilter lastOrgName  addListener()              │
          │          │                                      │                          │
          │     LocalPrefs                          EventStore (interface)             │
          │   (SharedPreferences)          FirebaseEventStore  |  DemoEventStore       │
          └──────────────────────────────────────────────┼─────────────────────────────┘
                                                         ▼
                                         Firebase Realtime Database /events

          VIEW (view/ + res/layout/): activity_feed.xml, activity_event_detail.xml,
          activity_create_event.xml, item_event.xml, EventAdapter, EventFormat
```

- **Model** knows nothing about the UI. It exposes plain methods and an observer list (`addListener` / `removeListener`). When data changes (Firebase push, a toggle, a setting), it calls every listener.
- **Controllers** register a listener in `onStart`, unregister in `onStop`, and do a full `render()` from the model each time. User actions call model methods, never storage directly.
- **Views** are XML layouts plus two Kotlin helpers: `EventAdapter` (RecyclerView cards, takes lambdas for clicks) and `EventFormat` (time to text). No data access.
- **`SceneApp`** (Application subclass) calls `SceneModel.init(context)` once and starts `MobileAds`.

## Files

| File | Role |
|---|---|
| `SceneApp.kt` | App startup: model init + ads init |
| `model/SceneModel.kt` | **The Model facade.** Every read and write in the app goes through here. |
| `model/Event.kt` | Event data class (Firebase-mappable: all `var` + defaults) |
| `model/Category.kt` | Category enum with display labels |
| `model/FeedFilter.kt` | `ALL`, `FOLLOWING`, `SAVED` |
| `model/LocalPrefs.kt` | SharedPreferences wrapper (local persistence) |
| `model/EventStore.kt` | Remote store interface |
| `model/FirebaseEventStore.kt` | Realtime DB implementation (listen, push, transaction) |
| `model/DemoEventStore.kt` | In-memory fallback when there is no `google-services.json` |
| `model/SeedData.kt` | Sample UMD events dated relative to today |
| `view/EventAdapter.kt` | RecyclerView adapter for `item_event.xml` |
| `view/EventFormat.kt` | "Today · 7:00 PM", month/day badge, long date range |
| `controller/FeedActivity.kt` | Launcher. Feed, chips, SeekBar, FAB, ad, overflow "Load demo events" |
| `controller/EventDetailActivity.kt` | One event; actions + external intents; ad |
| `controller/CreateEventActivity.kt` | Post form with CalendarView + TimePicker |

## Screens & navigation

```
FeedActivity ──tap card (EXTRA_EVENT_ID)──▶ EventDetailActivity
     │
     └──"Post event" FAB──▶ CreateEventActivity ──post──▶ finish() → feed updates via listener
```

Feed and Detail **share the same Event data**: only the id is passed, and both read `SceneModel`. Tapping "I'm going" on Detail changes the count shown on the Feed card (rubric #5).

## Data model

### `Event` (remote)

| Field | Type | Notes |
|---|---|---|
| `id` | String | Firebase push key (also stored inside the object) |
| `title` | String | required |
| `orgName` | String | required; also the key for "follow" |
| `description` | String | optional |
| `location` | String | required; used for Maps search and Calendar |
| `category` | String | `Category.name` (e.g. `"SPORTS"`) |
| `startTime` | Long | epoch millis |
| `durationMinutes` | Int | default 60; `endTime` is computed |
| `freeFood` | Boolean | |
| `goingCount` | Int | crowd-sourced; changed only via transaction |
| `createdAt` | Long | epoch millis |

### Firebase Realtime Database layout

```json
{
  "events": {
    "-NxAbc123": {
      "id": "-NxAbc123",
      "title": "Free Pizza + Game Night",
      "orgName": "Computer Science Club",
      "description": "Smash, Mario Kart and way too much pizza.",
      "location": "Iribe Center 0318",
      "category": "SOCIAL",
      "startTime": 1765324800000,
      "durationMinutes": 120,
      "freeFood": true,
      "goingCount": 42,
      "createdAt": 1765200000000
    }
  }
}
```

- Read: one `ValueEventListener` on `/events` keeps the whole list live (fine at class-project scale).
- Write: `push()` + `setValue()` for new events; `runTransaction` on `/events/{id}/goingCount` for +1/−1 so simultaneous taps don't lose counts.

### Local persistent data (`LocalPrefs`, file `the_scene_prefs`)

| Key | Type | Meaning |
|---|---|---|
| `saved_event_ids` | StringSet | bookmarked events |
| `followed_orgs` | StringSet | org names you follow |
| `going_event_ids` | StringSet | events you tapped "I'm going" on (prevents double counting) |
| `days_ahead` | Int (1–30, default 7) | SeekBar value |
| `feed_filter` | String (`FeedFilter`) | last selected chip |
| `last_org_name` | String | pre-fills the org field when posting |

Why the split: personal choices only matter to this phone → local. Events and going-counts are shared by everyone and crowd-sourced → remote.

## Feed filtering rules (`SceneModel.feedEvents`)

- Events that started more than **2 hours ago** are hidden (assumed over).
- `ALL`: start ≤ now + `daysAhead` days.
- `FOLLOWING`: same window, org in `followed_orgs`.
- `SAVED`: every upcoming saved event, **ignoring the window**.
- Always sorted by `startTime`.

## Phone apps / Google services used (rubric #10)

All implicit intents in `EventDetailActivity`, wrapped in `ActivityNotFoundException` handling:

| Button | Intent |
|---|---|
| Send to friends | `ACTION_SEND` text/plain via `createChooser` |
| Calendar | `ACTION_INSERT` on `CalendarContract.Events.CONTENT_URI` with begin/end/title/location/description |
| Directions | `ACTION_VIEW` `geo:0,0?q=<location>, University of Maryland, College Park, MD` (Google Maps) |

`<queries>` in the manifest declares the calendar and geo intents for Android 11+ package visibility.

## New GUI components (rubric #8, #9)

| Component | Where | Listener → effect |
|---|---|---|
| **SeekBar** | `activity_feed.xml` `@id/days_seek_bar` | `OnSeekBarChangeListener` → `SceneModel.daysAhead = progress + 1` → persisted + feed refilters live |
| **CalendarView** | `activity_create_event.xml` `@id/calendar` | `setOnDateChangeListener` → sets `selectedDate`, updates label (note: month is 0-based) |
| ProgressBar (extra) | feed | shown until the first data load |
| TimePicker (extra) | create screen | spinner mode |

## Ads (rubric #12)

- SDK: `com.google.android.gms:play-services-ads`.
- App ID (manifest meta-data): `ca-app-pub-3940256099942544~3347511713` (Google's public **test** app).
- Banner unit: `ca-app-pub-3940256099942544/6300978111` (Google's **test** banner) in `res/values/ads.xml`.
- `AdView` at the bottom of `activity_feed.xml` and `activity_event_detail.xml`; `loadAd(AdRequest.Builder().build())` in each controller's `onCreate`.

## Build setup

- AGP 9.4 with built-in Kotlin (no separate Kotlin plugin), Gradle 9.6, daemon JVM 25 (Android Studio's JBR).
- compileSdk/targetSdk 37, minSdk 26, Java 11 bytecode, ViewBinding on.
- Versions in `gradle/libs.versions.toml` (Firebase BoM 35.2.0, google-services 4.6.0, play-services-ads 25.5.0, Material 1.13.0).
- `app/build.gradle.kts` applies `com.google.gms.google-services` **only if** `app/google-services.json` exists.
- targetSdk 37 forces edge-to-edge. Each activity's root layout uses `android:fitsSystemWindows="true"` with the dark brand color behind the system bars, and the content areas set their own light background.
