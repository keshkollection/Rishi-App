# RISHI NOTES — Privacy Policy (publication template)

**Status: DRAFT — not ready to publish.** Replace every bracketed field, confirm the actual production data flows, and obtain a qualified privacy/legal review before release.

- App/operator: [Legal entity or publisher name]
- Contact: [Support/privacy email]
- Effective date: [DD Month YYYY]
- Public policy URL: [HTTPS URL]

## Information handled

The current Android source stores study activity, routine ticks, quiz attempts, mistake/revision state, highlights and JARVIS conversation history locally on the device using app storage/preferences. The current source does not implement user accounts or cloud sync. Device backup behaviour and retention must be tested and explicitly configured before publication.

When a learner sends a JARVIS message or image, the app can transmit that content to the operator's configured backend. The backend forwards text and, when attached, image content to the configured Google Gemini service to generate a response. If optional spoken replies are enabled, text may also be sent to ElevenLabs. Configure provider contracts, retention settings, regions, and disclosures before launch. Do not enable optional providers until this section has been reviewed against the deployed setup.

## Purposes

Information is used to provide study planning, quiz tracking, notes, AI responses, troubleshooting and service security. Do not claim analytics, advertising, account sync or other processing unless it is actually implemented and disclosed.

## Sharing and service providers

AI messages and attached images may be processed by the configured AI providers. Hosting providers may process request metadata such as IP address for service delivery and abuse prevention. Add the exact provider names, links, purposes and retention terms for the production deployment here.

## Retention and deletion

Local study data and chat history remain on the device until the user clears app data or uninstalls the app, subject to Android backup behaviour. Backend logs and provider-side data retention depend on the selected host/provider configuration. Publish exact retention periods and a deletion/contact process before launch; do not promise deletion until it is implemented and tested.

## Children and student users

The app is intended for exam preparation. Determine the applicable age/guardian-consent requirements for the markets in which it will be distributed. Add an age-appropriate notice and consent flow if required before collecting or processing personal information from minors.

## Security

API keys must remain in private server-side environment secrets and must never be embedded in the APK. Use HTTPS, access controls, abuse monitoring, dependency updates and a documented incident-response process. The current prototype's in-memory IP rate limit is only a basic safeguard and is not a complete public-service security system.

## User choices and rights

Describe the rights and request process applicable in each launch jurisdiction, including access, correction, deletion, withdrawal of consent and grievance contact where required. Provide a working contact channel.

## Changes

Publish the date and summary of material policy changes. The in-app and store-linked policy must match the deployed app and backend.

## Reminders, location and JARVIS context (v5.5)
- Reminder settings and button responses are stored on the device.
- If weather humour is enabled, approximate coordinates (rounded to one decimal) are stored on the device and sent to Open-Meteo. Turning it off deletes them.
- Chat requests to your backend include today's study-block, snooze, "not studying" and unanswered counts, the daily target and the current weather condition, and your AI provider receives these in the prompt.
