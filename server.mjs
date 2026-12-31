import http from 'node:http';
import { timingSafeEqual, createHash } from 'node:crypto';
import { pathToFileURL } from 'node:url';
import { buildSystemPrompt } from './prompt.mjs';

const PORT = Number(process.env.PORT || 8080);
const API_KEY = process.env.GEMINI_API_KEY;
const MODEL = process.env.GEMINI_MODEL || 'gemini-2.5-flash';
const ELEVENLABS_API_KEY = process.env.ELEVENLABS_API_KEY;
const ELEVENLABS_VOICE_ID = process.env.ELEVENLABS_VOICE_ID;
const CHAT_RATE_LIMIT = Math.max(1, Number(process.env.CHAT_RATE_LIMIT || 20));
const SPEECH_RATE_LIMIT = Math.max(1, Number(process.env.SPEECH_RATE_LIMIT || 10));
const RATE_WINDOW_MS = 60_000;
const requestBuckets = new Map();
const APP_ACCESS_TOKEN = process.env.APP_ACCESS_TOKEN || '';
const TRUST_PROXY = process.env.TRUST_PROXY === '1';

const digest = value => createHash('sha256').update(String(value)).digest();
const authorised = req => !APP_ACCESS_TOKEN || timingSafeEqual(digest(req.headers['x-app-token'] || ''), digest(APP_ACCESS_TOKEN));

// Collect bytes before decoding, so multi-byte Hindi text split across chunks stays intact.
async function readBody(req, limit) {
  const chunks = [];
  let size = 0;
  for await (const chunk of req) {
    size += chunk.length;
    if (size > limit) return null;
    chunks.push(chunk);
  }
  return Buffer.concat(chunks).toString('utf8');
}

function clientKey(req) {
  // Behind one trusted reverse proxy the last forwarded address is the one that proxy saw.
  const forwarded = TRUST_PROXY ? String(req.headers['x-forwarded-for'] || '').split(',').pop().trim() : '';
  return forwarded || req.socket?.remoteAddress || 'unknown';
}
function allowRequest(req, route, limit) {
  const now = Date.now();
  const key = `${route}:${clientKey(req)}`;
  let bucket = requestBuckets.get(key);
  if (!bucket || now >= bucket.resetAt) bucket = { count: 0, resetAt: now + RATE_WINDOW_MS };
  bucket.count += 1;
  requestBuckets.set(key, bucket);
  if (requestBuckets.size > 5000) {
    for (const [k, v] of requestBuckets) if (now >= v.resetAt) requestBuckets.delete(k);
  }
  return bucket.count <= limit;
}

function send(res, status, data) {
  res.writeHead(status, { 'content-type': 'application/json; charset=utf-8' });
  res.end(JSON.stringify(data));
}

export const server = http.createServer(async (req, res) => {
  res.setHeader('x-content-type-options', 'nosniff');
  res.setHeader('cache-control', 'no-store');
  res.setHeader('referrer-policy', 'no-referrer');
  if (req.method === 'GET' && req.url === '/health') return send(res, 200, { ok: true, service: 'rishi-notes-jarvis-backend', chatConfigured: Boolean(API_KEY), model: MODEL, speechConfigured: Boolean(ELEVENLABS_API_KEY && ELEVENLABS_VOICE_ID) });
  if (req.method === 'POST' && (req.url === '/speech' || req.url === '/chat') && !authorised(req)) return send(res, 401, { error: 'Wrong or missing access token. Set it in JARVIS settings.' });
  if (req.method === 'POST' && req.url === '/speech') {
    if (!allowRequest(req, 'speech', SPEECH_RATE_LIMIT)) return send(res, 429, { error: 'Too many speech requests. Please wait a minute and try again.' });
    if (!ELEVENLABS_API_KEY || !ELEVENLABS_VOICE_ID) return send(res, 503, { error: 'Cloned voice is not configured. Add ELEVENLABS_API_KEY and ELEVENLABS_VOICE_ID in your backend host secrets.' });
    try {
      const raw = await readBody(req, 24000);
      if (raw === null) return send(res, 413, { error: 'Speech text too large.' });
      let body;
      try { body = JSON.parse(raw || '{}') || {}; } catch { return send(res, 400, { error: 'Invalid JSON body.' }); }
      const speechText = String(body.text || '').trim().slice(0, 4500);
      if (!speechText) return send(res, 400, { error: 'Text is required.' });
      const voiceUrl = `https://api.elevenlabs.io/v1/text-to-speech/${encodeURIComponent(ELEVENLABS_VOICE_ID)}?output_format=mp3_44100_128`;
      const upstream = await fetch(voiceUrl, {
        method: 'POST',
        headers: { 'xi-api-key': ELEVENLABS_API_KEY, 'content-type': 'application/json', accept: 'audio/mpeg' },
        body: JSON.stringify({
          text: speechText,
          model_id: 'eleven_multilingual_v2',
          voice_settings: { stability: 0.48, similarity_boost: 0.82, style: 0.28, use_speaker_boost: true }
        })
      });
      if (!upstream.ok) {
        console.error('Voice provider error', upstream.status);
        return send(res, 502, { error: 'Voice provider error. Check the backend logs and voice settings.' });
      }
      const audio = Buffer.from(await upstream.arrayBuffer());
      res.writeHead(200, { 'content-type': 'audio/mpeg', 'content-length': audio.length, 'cache-control': 'no-store' });
      return res.end(audio);
    } catch (err) {
      console.error('Speech failed:', err?.message);
      return send(res, 500, { error: 'Unexpected speech error.' });
    }
  }
  if (req.method !== 'POST' || req.url !== '/chat') return send(res, 404, { error: 'Not found' });
  if (!allowRequest(req, 'chat', CHAT_RATE_LIMIT)) return send(res, 429, { error: 'Too many chat requests. Please wait a minute and try again.' });
  if (!API_KEY) return send(res, 503, { error: 'Backend secret GEMINI_API_KEY is not configured.' });

  try {
    const raw = await readBody(req, 6_000_000);
    if (raw === null) return send(res, 413, { error: 'Request too large' });
    let body;
    try { body = JSON.parse(raw || '{}') || {}; } catch { return send(res, 400, { error: 'Invalid JSON body.' }); }
    const message = String(body.message || '').trim().slice(0, 8000);
    if (!message) return send(res, 400, { error: 'Message is required.' });
    const history = Array.isArray(body.history) ? body.history.slice(-12).filter(item => item && typeof item === 'object') : [];
    const system = buildSystemPrompt(body);

    const upstream = await fetch(`https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(MODEL)}:generateContent`, {
      method: 'POST',
      headers: { 'content-type': 'application/json', 'x-goog-api-key': API_KEY },
      signal: AbortSignal.timeout(55000),
      body: JSON.stringify({
        system_instruction: { parts: [{ text: system }] },
        contents: [...history.flatMap(item => [{ role: 'user', parts: [{ text: String(item.user || '').slice(0, 3000) }] }, { role: 'model', parts: [{ text: String(item.assistant || '').slice(0, 4000) }] }]), { role: 'user', parts: [{ text: message }, ...(body.image ? [{ inline_data: { mime_type: 'image/jpeg', data: String(body.image) } }] : [])] }],
        generationConfig: { temperature: 0.65, maxOutputTokens: 4096, ...(MODEL.includes('2.5-flash') ? { thinkingConfig: { thinkingBudget: body.image ? 1024 : 0 } } : {}) }
      })
    });
    const data = await upstream.json();
    if (!upstream.ok) {
      console.error('Gemini error', upstream.status, data?.error?.status);
      return send(res, upstream.status === 429 ? 429 : 502, { error: upstream.status === 429 ? 'AI quota reached. Try again shortly.' : 'AI provider request failed.' });
    }
    const reply = data?.candidates?.[0]?.content?.parts?.map(p => p.text || '').join('\n').trim();
    return send(res, 200, { reply: reply || 'Gemini returned no text.' });
  } catch (err) {
    const timedOut = err?.name === 'TimeoutError' || err?.name === 'AbortError';
    return send(res, timedOut ? 504 : 500, { error: timedOut ? 'Gemini request timed out. Please try again.' : 'Unexpected backend error.' });
  }
});

if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) {
  server.listen(PORT, () => console.log(`NEET JARVIS backend listening on ${PORT}`));
}
