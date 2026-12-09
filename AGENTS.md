# AGENTS.md

All AI-assistant instructions for this repo live in **[CLAUDE.md](CLAUDE.md)**. Read it first, then the files in [`docs/`](docs/).

Short version:
- Android app, Kotlin + XML Views + ViewBinding, **strict MVC** (`model/`, `view/`, `controller/`).
- Controllers read/write data **only through `SceneModel`**.
- Remote data = Firebase Realtime DB (`/events`); local data = SharedPreferences (`LocalPrefs`).
- Keep the SeekBar + CalendarView listeners, the AdMob **test** ads, and the no-`google-services.json` demo mode working.
- This is a graded course project due Dec 10, 2026. See `docs/01-assignment.md` for the rubric.
