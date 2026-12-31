# Device testing checklist (none of these have been run)

Test on Android 8 or 9, 13, and 14 or 15.

## Alarm
- [ ] Enable: notification permission is asked on 13+
- [ ] Exact-alarm prompt appears on 12+ when not granted; returning updates the screen
- [ ] Set 2 minutes ahead, lock phone: rings once, loops, Stop works
- [ ] Snooze rings again after 9 minutes
- [ ] Left alone: stops after 3 minutes and shows "missed"
- [ ] Disable: nothing rings
- [ ] Reboot and unlock: still scheduled (`adb shell dumpsys alarm | grep neetos`)
- [ ] Change time zone: rings at new local time
- [ ] Without exact permission: fallback notification sounds

## Hourly notifications
- [ ] One per hour, first at 08:00 (or after a later alarm), last at 23:00
- [ ] Send test reminder: expanded view shows four readable buttons in light and dark mode
- [ ] Done raises the count on Home; target reached gives praise messages
- [ ] Snooze returns after 10 minutes; Studying gives quieter messages
- [ ] Not studying leads to more roasting at Medium, none at Off
- [ ] Toggling repeatedly creates no duplicates
- [ ] No immediate repeats over a day
- [ ] Airplane mode: no weather messages, reminders still arrive
- [ ] Distressed chat message: next reminders are supportive

## Existing features
- [ ] Install over v5.4 with saved mistakes: they still appear in Mistake Notebook
- [ ] Chapter notes: "Diagram dekho" opens only that chapter; Back returns to the notes
- [ ] Back up, clear app data, restore: progress and reminder settings return
- [ ] Six tabs open; quiz, mistakes, revision, flashcards, highlight and eraser, PDF, import, backup/restore
- [ ] JARVIS chat, photo, voice input, speech output, history, with and without access token
- [ ] Every diagram: pins readable, zoom scrolls, label test reveals
