# NEET JARVIS backend

This small Node.js 20+ server keeps the Gemini API key off the Android APK.

## Deploy

1. Deploy this `backend` folder to a Node.js hosting service that supports private environment variables.
2. Set `GEMINI_API_KEY` in the host's secret/environment-variable settings. Paste the new key there only; do not commit `.env` or share the key in chat.
3. Optionally set `GEMINI_MODEL` (default: `gemini-2.5-flash`).
4. Start command: `node server.mjs`.
5. Check `https://YOUR-HOST/health`; it reports `ok`, `chatConfigured`, and the selected model without revealing secrets. `chatConfigured: true` means the Gemini key exists in the host environment; it does not by itself prove Gemini requests succeed.
6. In RISHI NOTES > JARVIS, enter `https://YOUR-HOST` as Backend URL and tap Save backend URL.

The Android app sends prompts to `/chat`; this server calls Gemini and returns `{ "reply": "..." }`. The `/speech` route converts JARVIS replies to MP3 using your configured ElevenLabs voice clone and returns audio bytes directly.

## Local test

```sh
GEMINI_API_KEY='your-key' node server.mjs
curl -X POST http://localhost:8080/chat \
  -H 'Content-Type: application/json' \
  -d '{"message":"Explain photosynthesis simply","mode":"Teacher","subject":"Biology","chapter":"Photosynthesis"}'
```

Do not expose the API key in client code, APK assets, GitHub commits, screenshots, or chat messages. The backend currently includes basic in-memory per-IP limits (`CHAT_RATE_LIMIT` and `SPEECH_RATE_LIMIT`, defaults 20 and 10 requests per minute) and basic response headers. Limits reset on restart, are local to one process, and use the direct socket address; behind a reverse proxy, configure trusted proxy/network controls rather than trusting arbitrary forwarded headers. This is still a private prototype backend: add authentication/session controls, distributed per-account quotas, monitoring and spend limits before public production use. The Android JARVIS screen now includes a **Test backend connection** check so you can distinguish an unreachable server from a server missing its Gemini key. A successful health check still needs a real chat request to confirm Gemini API access.


## JARVIS cloned-voice output

The Android AI Tutor includes a **Speak in my voice** control. It calls the backend `/speech` route, which uses ElevenLabs multilingual text-to-speech with a confident, slightly deeper delivery profile. The app never stores a provider API key.

1. Create a voice clone in your ElevenLabs account using only your own voice recording and follow the provider's consent/verification requirements.
2. Set `ELEVENLABS_API_KEY` and `ELEVENLABS_VOICE_ID` as private environment secrets on the backend host (see `.env.example`).
3. Redeploy the backend. Keep both values out of the APK and source control.
4. In the app, save the backend URL and tap **Speak in my voice** below a JARVIS answer.
5. Check `/health`; `speechConfigured` should be `true` once both voice secrets are present.

Voice delivery is tuned for a rich, confident sound while keeping the clone's identity. The supplied reference recording is about 26 seconds; a clean 1–3 minute recording is recommended for a more faithful clone. Voice playback remains unavailable until the provider clone and backend secrets are configured.


## JARVIS behaviour preservation (v5.3)
The AI prompt, Gemini model default, automatic mode guidance, desi Hinglish tone, playful roast/Extra Dark guidance and request payload are restored from the archived v4.5 roast backend. The rate-limit and response-header wrapper is transport protection only and does not modify the AI instructions.
