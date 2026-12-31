# RISHI NOTES v5.5 (versionCode 37)

## Build fix
- v5.4 did not compile: `AiTutor.kt` called `toByteArray()` on a `JSONObject`. Fixed. No Android build has been run since, so other compile errors may still exist.

## Added
- Morning alarm (default 7:00, off until enabled), Stop and 9-minute Snooze, rescheduling after reboot, update and time changes.
- Hourly local notifications 8:00–23:00 with Studying / Done / Snooze / Not studying buttons (expand the notification).
- 16 message categories with rotation; optional affectionate and weather messages.
- Roast intensity: Off, Light, Medium, Funny, Extra Dark (default, as before). Daily study-block target.
- JARVIS receives the day's self-reported counts and fresh weather, if any.
- Diagram library grown from 6 to 64, redrawn as data with numbered pins, zoom, label test, traps and answer explanations.
- Books & Notes: short revision notes, key words, clearer "paraphrase" marking; repeated example/trap text removed from slide 2.
- Unit tests (not yet run) and backend tests.

## Backend
- Prompt moved to `prompt.mjs`: base wording and model default unchanged; added roast levels, mood guidance, reported facts and a crisis instruction.
- Optional access token, trusted-proxy rate limiting, UTF-8 safe body reading, generic provider errors.

## Changed behaviour
- Chat history button is disabled while a reply is loading (switching chats could misplace the reply).
- Reminder, location and access-token preferences are excluded from Android cloud backup.

## Question bank, notes and backup
- 836 questions with 1-3 options now have 4, with stems that no longer contain the answer. Saved mistakes are renamed to match (`Migration.kt`).
- The quiz header hides a topic label when it would give away the answer.
- Chapter notes have a "Diagram dekho" button where diagrams exist.
- Backup now includes reminder settings (not location or token), shows the last backup date, and Restore migrates old mistakes and reschedules alarms.
