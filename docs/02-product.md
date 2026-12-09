# The Scene: Product

## The pitch (team's own words)

> The Scene is just the easiest way to know what is actually happening on campus. Student orgs can post their events in a minute, and students can scroll through everything in one place instead of checking five different group chats and Instagram stories and hoping they did not miss something good. You can follow the orgs you like, see what is coming up this week, save the events you want to go to, and send them to friends so you can actually go together. It is for the big stuff like concerts and games and for the small stuff too, like a club social or a free food event on a Tuesday. Basically, if something is happening on campus, it should be on The Scene, so you never have to find out about it the day after it happened.

## The problem

Campus events are scattered across org group chats, Instagram stories, flyers, Discord servers and email lists. Stories disappear after 24 hours, group chats bury posts, and you only hear about the good stuff after it happened.

## Users

| User | Wants | In the app |
|---|---|---|
| **Student** (main user) | "What's happening this week that I'd actually go to?" | Feed, filters, save, follow, I'm going, share |
| **Org officer** | Get people to show up without spamming 5 platforms | Post an event in under a minute; org name is remembered |
| **Friend group** | Go together | "Send to friends" share sheet, shared "N going" count |

There are no accounts. Anyone can post (crowd-sourced), and personal state (saved / following / going) lives on the phone.

## Features (implemented)

1. **One feed for everything.** All upcoming events, soonest first. Each card shows a date badge, title, org, "Today · 7:00 PM", location, category tag, a FREE FOOD tag, and how many are going.
2. **This week, or further.** A SeekBar picks "Today and tomorrow" … "Next 30 days". Remembered between launches.
3. **Follow orgs.** Follow from any event page. The **Following** chip shows only those orgs.
4. **Save events.** Bookmark from a card or the event page. The **Saved** chip shows everything saved (ignores the day window).
5. **I'm going.** A shared live counter. Your own tap is remembered so you can't double-count; tapping again un-goes.
6. **Send to friends.** The Android share sheet (Messages, WhatsApp, GroupMe, email...) with a ready-made message.
7. **Add to calendar.** Opens the Calendar app pre-filled with title, time, place and details.
8. **Directions.** Opens Google Maps searching the location at UMD College Park.
9. **Post in a minute.** Title, org (pre-filled from last time), place, optional details, category, length, free-food switch, CalendarView date, TimePicker time. Validates required fields and rejects past times. Live for everyone immediately.
10. **Ads.** AdMob test banner at the bottom of the feed and event page.
11. **Demo mode.** Works offline with sample UMD events if Firebase isn't configured. With Firebase, the overflow menu has **Load demo events** to fill an empty database for a presentation.

## User flows

**Find something tonight:** open app → feed (All, next 7 days) → tap "Free Pizza + Game Night" → *I'm going* → *Send to friends* → pick group chat.

**Follow a club:** event page → *Follow* → back → *Following* chip → only that club's events.

**Plan the week:** drag the SeekBar to 7 days → bookmark 3 events → *Saved* chip later → *Calendar* on each.

**Org posts an event:** *Post event* → fill title / place (org already filled) → tap a date on the calendar → set time → *Post to The Scene* → it appears in everyone's feed.

## Categories

Social · Sports · Music & Arts · Academic · Career · Culture · Free Food · Other (`model/Category.kt`). "Free food" is also a separate boolean so any category can be flagged.

## Out of scope (on purpose, for the deadline)

Accounts/login, org verification, editing or deleting events, images/flyers, comments, push notifications, moderation. Mention them in the presentation as "next steps".

## Stretch ideas (only if everything else is done)

- Category filter chips on the feed.
- RatingBar "hype" rating per event (would be a 3rd new GUI component).
- Delete your own event (store a local list of ids you posted).
- "Orgs" screen listing `SceneModel.allOrgs()` with follow toggles.
- Theme/accent color preference (another local persistent variable).

## Look & feel

Deep indigo "night out" header (`scene_primary_dark #2E1A8C`), coral-red action color (`scene_accent #FF4D5E`), gold highlights (`scene_gold #FFC93C`), rounded white cards on a pale lavender background. Dark-mode colors in `values-night/colors.xml`. The app icon is a white map pin with a sparkle on an indigo→coral gradient: "something's happening on campus."
