# RISHI NOTES — Commercial Release Gate

This checklist separates product polish from actual permission to sell. **Do not call the app production-ready until every blocking item is evidenced and signed off.**

## Product and engineering
- [ ] Build a signed release APK/AAB from a clean checkout with a pinned JDK, Android Gradle Plugin, Gradle and SDK; record build logs and SHA-256.
- [ ] Test install, upgrade, uninstall/reinstall, Android 8+ supported devices, small/large screens, dark mode/system font scaling, offline behaviour, back navigation and process death.
- [ ] Test PDF opening on devices with and without a PDF viewer; test camera/gallery permissions, image upload, speech recognition, audio playback and network failures.
- [ ] Add crash reporting only after privacy disclosure/consent review; establish a monitored support process.
- [ ] Verify all buttons, empty states, loading states, retry states, accessibility labels, contrast and touch targets.
- [ ] Replace all prototype placeholders and verify displayed metrics are real and correctly labelled.

## Content and rights (blocking)
- [ ] Independently review every note for scientific accuracy and syllabus relevance; record reviewer, source edition, chapter, page/section and review date.
- [ ] Verify every question stem, all four options, answer key and explanation; remove duplicates and incomplete records. Do not invent missing options.
- [ ] Add PYQs only with traceable exam/year/source metadata and rights clearance; current bundled data has 0 rows tagged as verified PYQ in the documented audit.
- [ ] Confirm commercial rights for the Master Notes PDF, all notes, question content, diagrams, images, fonts, icons, libraries and branding. Keep a licence/provenance register and copies of permissions.
- [ ] Do not bundle NCERT textbook PDFs or substantial copyrighted extracts without express permission. Link to official sources and use original explanations where permitted.

## Backend and security (blocking for public JARVIS)
- [ ] Deploy only over HTTPS; rotate any previously exposed API keys; store provider secrets in the host's secret manager.
- [ ] Add real user/session authentication, per-account quotas, abuse detection, persistent distributed rate limiting, request logging controls and spend alerts. Current in-memory IP limits are basic only and reset on restart.
- [ ] Configure provider data controls, retention, region, vendor terms and image handling; publish accurate privacy disclosures.
- [ ] Test prompt-injection resistance, image size/type validation, timeouts, retries, provider errors, rate limits and cost ceilings.
- [ ] Add monitoring, backups where needed, incident response, dependency scanning and a key-rotation procedure.

## Legal, store and support (blocking)
- [ ] Complete and publish the Privacy Policy and Terms; replace every template placeholder and obtain legal review.
- [ ] Confirm applicable India data-protection, consumer-protection, tax, child-safety and app-store requirements with qualified counsel.
- [ ] Prepare accurate store listing, screenshots from the real app, content/AI disclosures, age rating, support email and privacy URL.
- [ ] Implement billing, receipts, entitlement checks, cancellation and refund support before advertising any paid tier.
- [ ] Use a clear independent-product disclaimer; do not imply affiliation with NTA, NMC, NCERT or coaching brands.

## Current verified project limitations
- Source archive only; no signed APK/AAB or device QA is included.
- Current question bank has 1,186 rows but includes incomplete option sets; structural audit is not scientific verification.
- Documented bank has 0 rows tagged `pyq`; do not advertise a verified PYQ bank yet.
- NCERT topic tracker is marked `NOT VERIFIED`; no exact page/line mapping is complete.
- No account system/cloud sync, subscription billing, push notifications or automatic JARVIS weak-chapter tracking is implemented.
- JARVIS depends on a separately deployed backend and provider credentials; the backend prototype is not yet hardened for a public paid service.
