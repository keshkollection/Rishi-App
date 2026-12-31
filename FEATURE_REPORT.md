# Feature implementation report (v5.5)

"Written" = code is in the project but has NOT been compiled or run on Android.

| Request | State | Evidence / gap |
|---|---|---|
| Six tabs, design, existing screens | Kept | No tab added or removed; new screen is under Tools |
| JARVIS personality and UI | Kept, extended | Backend tests pass with a mocked AI; no live Gemini call made |
| Roast engine | Written | Levels in app and prompt; moods are automatic |
| Morning alarm | Written | Needs device testing |
| Hourly notifications | Written | Needs device testing |
| Message library, rotation, weather | Written | Weather needs one-time coarse location; no background location |
| Actions and excuse detection | Written | Uses button taps only; "ignored" means unanswered |
| NCERT-style notes | Partly | Layout improved; note content not rewritten or verified; no page references |
| Diagrams | Partly | 64 diagrams, 49 of 91 catalogue entries (all 34 Biology entries); see tracker. Previews checked visually on desktop, not on Android |
| Security | Improved | Not production-ready: no user accounts, in-memory limits |
| APK | Not delivered | No Android SDK, Gradle or network in the build environment |

## Known limitations
- 836 questions that had 1-3 options now have 4. They cover only 199 distinct facts (most asked four times with different wording, a few up to 12), so real variety is much lower than 1,186. The new wrong options need subject-expert review.
- Alarms do not survive force-stop, and are rescheduled after reboot only once the phone has been unlocked. Battery optimisation on some brands may delay or block them.
- Without exact-alarm permission delivery can be late (more than 45 minutes late is skipped), opening the app may replace an overdue one, and the alarm uses notification sound.
- Some Android versions may not allow the full-screen alarm style; this app shows a notification with a looping sound, not a full-screen alarm.
- Distress detection is a simple keyword list. It pauses roasting notifications for 24 hours and is not a safety system.
- Reminder settings are not part of the in-app Backup/Restore.
- Extra Dark includes mild gaali in chat and is the default, as in v5.4. Many NEET students are under 18: consider making it opt-in before public release.
- Open-Meteo's free endpoint is for non-commercial use; get a commercial plan or another provider before selling.
- `SCHEDULE_EXACT_ALARM` and the `systemExempted` foreground service need Play policy declarations and review.
- All diagrams and notes need subject-expert review.
