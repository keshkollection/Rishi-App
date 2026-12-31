# RISHI NOTES / NEET-OS — implementation status

## Preserved existing modules
- Daily Routine screen and its locally persisted task-completion ticks.
- NEET JARVIS single-chat screen (automatic response behaviour; no visible mode selector), backend URL setting and chat API connection flow.
- Home dashboard, Study chapter catalogue, Books/Notes, Plan/DPP/Mock flow and Analytics.
- Existing local question-attempt tracking and mistake collection.

## Added in this update
- Product branding updated to **RISHI NOTES** with the tagline **LEARN • UNDERSTAND • REMEMBER**.
- White / ivory surface palette with navy typography and muted-gold accent, while retaining the single app shell and bottom navigation.
- New **Study Tools** destination in the existing navigation; Analytics remains available inside Tools.
- **Smart Revision**: reads topics already added to the Study Plan and surfaces 1, 3, 7, 15 and 30-day checkpoints. Completed checkpoints are saved locally.
- **Mistake Notebook**: displays questions already recorded as incorrect by the existing quiz engine and lets the learner mark them revised.
- **PYQ Bank**: exposes questions tagged `pyq` in the bundled bank and states the current count; no unverified questions are relabelled as PYQs.
- **NCERT Biology Practice**: opens available Biology bank questions. It is explicitly not represented as exact line-by-line NCERT mapping.
- **Formula & Reaction Bank**: small starter revision cards for common Physics/Chemistry/Biology facts.
- **DPP Coverage Audit**: compares each topic in the topic catalogue with matching question rows and shows progress against the requested 20-question target.
- Launcher label changed to RISHI NOTES; Android version metadata raised to 2.8 / versionCode 18.

## Existing content counts checked from bundled JSON
- 91 chapter records: Biology 34, Physics 29, Chemistry 28.
- 212 listed topic labels.
- 1,186 question rows in the current bundled bank.
- Current question types: 1,174 `dpp` and 12 `neet`; there are currently **0 rows tagged `pyq`**. The PYQ screen therefore starts empty until sourced PYQs are added.

## Accuracy and completion limits
- The 1,060 added DPP starter rows are wording variants based on matched note facts, not 1,060 independently authored concepts.
- The requested 20 unique, reviewed MCQs per topic (5 easy, 10 medium, 5 hard) are not yet complete. The DPP Coverage Audit shows the current per-topic counts.
- Current question data has incomplete option sets: 350 questions have 4 options, 212 have 3, 212 have 2 and 412 have only 1. These have not been padded with invented distractors.
- Notes' NCERT anchor uses paraphrased, NCERT-aligned concept lines, not verbatim textbook passages or verified page/line citations.
- JARVIS already has camera/gallery image attachment, Android speech-to-text input, local chat history, Gemini chat integration, and optional ElevenLabs speech output. Actual operation still depends on a deployed backend, valid Gemini credentials, device speech-recognition support, and (for spoken replies) ElevenLabs credentials.
- Not yet implemented: persistent learner-progress context sent automatically to JARVIS, automatic weak-chapter/mistake analysis inside JARVIS, push notifications, cloud sync, full offline PDF annotation, rank prediction, and a complete chapter-wise formula/reaction database.
- Android APK build and device testing have not been completed in this environment because Gradle and Android SDK are not installed and no Gradle wrapper is included. Open the project in Android Studio to build and test.

## Security
- The distributable project intentionally excludes `backend/.env` because the source archive contained a credential. Configure secrets locally from `backend/.env.example` and rotate any previously exposed key. Never distribute `.env`.


## v3.2 update (2026-12-30)
- Added a JARVIS **Test backend connection** control using `/health`; it reports whether the backend is reachable and whether a Gemini key is configured, without exposing the key.
- Backend health response now reports chat configuration and selected model. Invalid JSON is handled as a client error, and Gemini requests have a bounded timeout.
- Android version metadata updated to 3.2 (versionCode 20).
- Voice UI and speech integration were intentionally not changed.
- This update is source-only; APK compilation/device validation still requires Android Studio/SDK and a real configured backend.


## v4.6 update (2026-12-31)
- Added Active Recall flashcards generated from existing question-bank entries with answer reveal and explanation.
- Added an 84-day study activity heatmap based on dates with quiz attempts; it is not a study-hours tracker.
- Added chapter-level attempt/correct counters and lowest-accuracy-first chapter analytics.
- Added import validation: imported MCQs must have four options, a valid answer index, question text and explanation. Existing bundled content is not silently rewritten or padded with invented options.
- Removed the bundled custom debug signing keystore and signing config; standard Android debug signing is used.
- Standardized launcher label and bumped app version to 4.6 (versionCode 29).
- Build verification was not possible here because Gradle/Android SDK are unavailable. No APK is claimed as built or device-tested.

## Still requiring real content / external setup
- Full official PYQ set with verifiable exam-year/source metadata; current bank has no verified PYQ rows.
- 20 independently authored and reviewed four-option MCQs per topic, including balanced difficulty. Existing incomplete bundled questions remain unchanged and must be reviewed/replaced.
- Verified NCERT page/line mapping, full chapter-wise flashcards, and a comprehensive formula/reaction database.
- Actual photo/diagram doubt upload and AI backend capability, push notifications, cloud sync, PDF highlighting/annotation and rank prediction.
- Android Studio build, emulator/device QA, accessibility checks and secure release signing.

## v5.0 notes access update (2026-12-31)
- Packaged the existing NEET Master Notes PDF (Class XI/XII Biology, Physics and Chemistry) inside Android app assets so it ships with the app and is available offline.
- Added an "Open NEET Master Short Notes" entry at the top of Books & Notes; it launches the bundled PDF through Android's document viewer using the existing FileProvider.
- Preserved the existing per-concept two-slide notes, Hinglish explanation, examples, NEET traps, colour highlights, eraser and recall lab.
- Bumped Android version metadata to 5.0 / versionCode 32.
- Source notes remain original NCERT-aligned paraphrases, not verbatim textbook text. Exact NCERT edition/page/line citations are not fabricated; they still require official textbook PDFs and a chapter-by-chapter verification pass. APK/device build remains unverified without Android SDK/Gradle.


## v5.1 NCERT source workflow (2026-12-31)
- Added an in-app link from Books & Notes to the official NCERT textbook portal (`https://ncert.nic.in/textbook.php`).
- Corrected the slide label from “NCERT PAGE” to “NCERT CONCEPT” so paraphrased notes are not mistaken for textbook page reproductions.
- Added `docs/NCERT_Verification_Tracker.csv` with one row for each existing topic note (446 topic rows based on the bundled chapter data). All rows start as `NOT VERIFIED`; no page numbers or citations were guessed.
- The learner/reviewer must select the relevant official class, subject, textbook edition/reprint and verify each concept before entering page/section references.
- No NCERT textbook content was copied into the app; the app links to the official source portal.
- JARVIS capabilities clarified: camera/gallery image attachment and backend image-question handling are implemented in source; Android speech-to-text is implemented; spoken replies use an optional ElevenLabs backend route and require credentials. These features have not yet been device-tested.
- Android version metadata updated to 5.1 / versionCode 33. Build/device validation remains pending because this environment has no Android SDK/Gradle installation.

- Added `docs/Question_Bank_Audit.csv` in v5.1: all 1,186 bundled question rows are listed with option count, answer-index validity, explanation presence, type/topic tags, duplicate-stem flag and review status. This is a structural audit, not proof that the science or answer key has been independently verified.


## v5.2 product polish & commercial readiness groundwork (2026-12-31)
- Warmed the main app background to ivory; Home greeting no longer assumes the learner is named Rishi.
- Replaced the hard-coded `10h planned` metric with a neutral target-setting prompt so the dashboard does not display an invented study target.
- Added basic per-IP in-memory limits for JARVIS `/chat` and `/speech`, configurable through `CHAT_RATE_LIMIT` and `SPEECH_RATE_LIMIT`, plus no-store and basic security response headers. This is not production-grade abuse prevention: limits reset on restart and are not shared across instances. Public release still requires authentication/session controls, distributed quotas, monitoring and spend limits.
- Added draft privacy/terms templates, commercial release checklist and content/licence register. They require publisher details, rights evidence, deployment-specific review and qualified legal review.
- Version metadata updated to 5.2 / versionCode 34.
- This remains source-only. No signed APK/AAB, Android build, device QA, app-store submission or payment flow is claimed.

## Commercial blockers (do not sell as production-ready yet)
- 1,186 question rows are not all complete or scientifically verified; the structural audit identifies incomplete option sets.
- Documented question bank has 0 rows tagged as PYQ; no verified PYQ catalogue should be advertised.
- NCERT verification tracker rows remain `NOT VERIFIED`; exact page/line references are not complete.
- Commercial rights for notes PDF, question bank, branding, images and all dependencies need evidence in the licence register.
- Privacy Policy and Terms are draft templates, not legal advice or completed compliance.
- JARVIS backend is still a prototype; public deployment needs authentication, distributed rate limits, abuse controls, privacy/vendor review, monitoring and cost limits.
- No production billing, subscriptions, cloud accounts/sync, support workflow or entitlement enforcement is implemented.


## v5.3 JARVIS behaviour restoration & preservation (2026-12-31)
- Restored `backend/server.mjs` from the archived `server-v4_5-roast.mjs` JARVIS implementation so its original Gemini model default (`gemini-2.5-flash`), automatic behaviour, desi Hinglish, playful roasting, Extra Dark gaali guidance, response instructions and request payload remain intact.
- Re-applied only the v5.2 transport safeguards around that original backend: basic in-memory per-IP chat/speech limits and `no-store`, `nosniff`, and `no-referrer` response headers. These safeguards do not change the JARVIS prompt or model.
- `AiTutor.kt` was not edited; its SHA-256 is unchanged from v5.0, v5.1 and v5.2.
- Android version metadata updated to 5.3 / versionCode 35.
- Source-only update. Android APK build and device QA remain unverified; rate limiting is process-local and is not a substitute for production authentication, distributed quotas or monitoring.


## Diagram & Explanation (v5.4)
- Six original schematic diagrams added across Biology, Physics and Chemistry, with explanations, NEET highlights and one recall prompt per diagram.
- Coverage is a starter set, not complete Class 11/12 chapter coverage. Diagram accuracy and alignment should be reviewed by a qualified subject teacher before commercial release.
