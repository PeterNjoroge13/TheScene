# CMSC436 Group Project: Assignment & Rubric

Source: `CMSC436_GroupProjectFall2026.pdf` (CMSC 436 01, assigned Nov 1, 2026). This is a faithful summary; the PDF is the authority.

## Dates

| What | When |
|---|---|
| Group composition + topic | Nov 16, 2026, 11:59 PM (Google Sheet), 5 pt penalty if late |
| **Final project due** | **Thu Dec 10, 2026, 11:59 PM, on Gradescope** |
| **Presentation** to instructor or TA | Dec 7–11. **Must be done on or before Fri Dec 11.** |

## Submission

- Upload individual files (don't forget any) **or** the zipped project.
- Group of 3–4 students.
- The topic must differ from any app you already made or that was made in class. **Code it from scratch.**
- **Include each member's percentage participation** (approximate is fine, e.g. 25% each). Lower contribution should be reflected (e.g. 40/40/20). Individual grades take these into account.

## Requirements

- Nice-looking **app icon**.
- **Model-View-Controller** architecture.
- A **Model** for the app.
- **At least 3 views**; at least 2 views "use" the same data (sharing or passing it).
- **Local, persistent, meaningful data**, with at least **2 persistent variables** (e.g. user preferences).
- **Remote, persistent, meaningful data** (Firebase, or the CMSC424 server). It must be different from, and larger than, the local data. Ideally crowd-sourced. It should make sense to store it remotely (if it could live locally, it doesn't count).
- **Meaningful use** of a phone **app** (email, voice recognition...), **hardware** (GPS, accelerometer...), or **Google services** (Maps...).
- At least **two new GUI components not studied in class** (rating bar, seek bar, progress bar, analog clock, calendar view...).
- A **listener on at least one** of those two new components that does something meaningful.
- **Advertising**: a fake ad pulled from Google services.
- A meaningful, good-looking app with real functionality: clean, user friendly, intuitive.

## Grading (100 pts)

| # | Item | Pts |
|---|---|---|
| 1 | Nice looking icon for the app | 4 |
| 2 | Model View Controller architecture | 8 |
| 3 | Using the Model: all data read from and written to Model | 8 |
| 4 | At least 3 views | 6 |
| 5 | Sharing data or passing data from view to view | 5 |
| 6 | Local persistent (and meaningful) data (read and write) | 6 |
| 7 | Remote persistent (and meaningful) data (read and write) | 10 |
| 8 | New GUI components (2 of them) | 6 |
| 9 | Event-driven code on at least one of the 2 new GUI components | 7 |
| 10 | Uses an app or phone hardware or Google services | 10 |
| 11 | Meaningful and good looking app with nice functionality (10 functionality + 10 looks/flow) | 20 |
| 12 | Has advertising (fake ad from Google, in addition to #10) | 10 |

How The Scene meets each item: [04-rubric-checklist.md](04-rubric-checklist.md).
