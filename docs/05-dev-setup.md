# Dev Setup, Running & Demo

## Prerequisites

- **Android Studio** (recent; ships JDK 25 as its JBR). `gradle/gradle-daemon-jvm.properties` asks for JVM 25, the same setup as the class projects.
- Android SDK platform **37** + build-tools (installed through Android Studio's SDK Manager).
- An emulator (e.g. `Pixel_10a`) or an Android phone with USB debugging. Prefer an image **with Google Play** so Maps and Calendar exist.

## Clone & run

```bash
git clone https://github.com/PeterNjoroge13/TheScene.git
```

1. Android Studio → **Open** → the `TheScene` folder. It creates `local.properties` (SDK path) for you.
2. Wait for Gradle sync → ▶ Run `app`.
3. With no `google-services.json` you'll see **"Demo mode (offline)"** under the title. Everything works, but data is in memory only.

CLI build:

```bash
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.thescene/.controller.FeedActivity
```

## Firebase setup (one person does this once)

1. Go to <https://console.firebase.google.com> → **Add project** → name it `TheScene` (Analytics optional, off is fine).
2. **Build → Realtime Database → Create database** → pick a location → **Start in test mode**.
   - Do this **before** step 3, so the downloaded config includes `firebase_url`.
3. Project overview → **Add app → Android**:
   - Package name: **`com.thescene`** (must match exactly)
   - Nickname: The Scene. SHA-1 is not needed.
   - Download **`google-services.json`** → put it at **`app/google-services.json`**.
4. Sync Gradle and run. The "Demo mode" subtitle disappears and the feed loads from Firebase (empty at first).
5. Overflow menu (⋮) → **Load demo events** to upload the sample events. Do it **once**; it adds copies each time.
6. **Commit `app/google-services.json`** so every teammate and the grader hits the same database. For an Android client this file isn't a secret; access is controlled by database rules.

### Database rules

Test mode expires after 30 days. For the class demo, set **Realtime Database → Rules** to:

```json
{
  "rules": {
    "events": {
      ".read": true,
      ".write": true,
      ".indexOn": ["startTime"]
    }
  }
}
```

(No auth in this project. Fine for a class demo; mention auth/moderation as future work.)

### Check it really is remote

- Post an event → it appears in the Firebase console under `events/`.
- Run on two emulators/phones: a post or *I'm going* on one shows up live on the other.

## Ads

Nothing to set up. The app uses Google's public **test** IDs, which always serve a "Test Ad" banner:

- App ID: `ca-app-pub-3940256099942544~3347511713` (`AndroidManifest.xml`)
- Banner: `ca-app-pub-3940256099942544/6300978111` (`res/values/ads.xml`)

The banner can take a few seconds to appear on a cold emulator. It needs internet.

## Troubleshooting

| Symptom | Fix |
|---|---|
| Feed spinner never stops | `google-services.json` exists but the Realtime Database wasn't created, or the json predates it (no `firebase_url`). Recreate the DB and re-download the json. Also check rules. |
| "Permission denied" in Logcat (`FirebaseEventStore`) | Rules expired or are locked. Apply the rules above. |
| "No app on this phone can do that" | The emulator has no Calendar/Maps. Use a Google Play image or a real phone. |
| Gradle: wrong JVM / toolchain | Use Android Studio's JBR (Settings → Build Tools → Gradle → Gradle JDK = JetBrains Runtime 25). |
| `Failed file name validation ... bg_date_badge 2.xml` | iCloud/Finder made `" 2"` copies inside `build/`. Run **Build → Clean Project** (or `rm -rf app/build`). Check `find . -name "* 2*"` finds nothing in `app/src`. |
| App takes ~15 s to open on emulator | Normal cold start with the ads SDK; it's quick on a phone. |

## Git workflow

- `main` is the shared branch. Pull before you start, keep commits small, and push often. The deadline is tight.
- If two people edit the same layout XML, coordinate. XML merge conflicts are painful.
- Don't commit `build/`, `.gradle/`, `.idea/`, or `local.properties` (already in `.gitignore`).

## Demo script (~5 minutes)

1. **Icon** on the home screen → open the app.
2. **Feed** (view 1): "every campus event in one place." Point out cards, free food tag, going counts.
3. Drag the **SeekBar** (new component + listener): feed narrows/widens live. Tap **Following / Saved** chips.
4. Tap an event → **Detail** (view 2, same data passed by id).
   - **I'm going** → count goes up → back → feed card shows the new count (shared data).
   - **Follow** the org → back → *Following* chip shows it.
   - **Save** → *Saved* chip.
   - **Send to friends** (share sheet), **Calendar** (Calendar app), **Directions** (Google Maps): phone apps / Google services.
5. **Post event** (view 3): org is pre-filled (local pref), pick a date on the **CalendarView** (new component #2), pick a time, post → appears at the top of the feed.
6. Show the event in the **Firebase console** (remote, crowd-sourced data).
7. Kill and reopen the app: SeekBar value, chip, saved and followed persist (**local data**).
8. Point at the **Test Ad** banner.
9. Show the `model/ view/ controller/` package tree and `SceneModel` (**MVC + all data through the Model**).
