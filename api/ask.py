"""Gemini ask endpoint — wrapped from Fred's ai_studio_code.py for Vercel.

POST /api/ask  {"input": "your question"}
Returns JSON from Gemini (google_search + url_context tools enabled).

Env vars (set in Vercel project settings, never in code):
  GEMINI_API_KEY  (required)
  GEMINI_MODEL    (optional, default below)
"""
import json
import os
from http.server import BaseHTTPRequestHandler

from google import genai

DEFAULT_MODEL = "gemini-4-hydrogen"  # Interactions API wants the bare model id, no "models/" prefix


class handler(BaseHTTPRequestHandler):
    def do_POST(self):
        length = int(self.headers.get("Content-Length") or 0)
        try:
            body = json.loads(self.rfile.read(length) or b"{}")
        except json.JSONDecodeError:
            return self._send(400, {"error": "Body must be JSON."})

        prompt = (body.get("input") or "").strip()
        if not prompt:
            return self._send(400, {"error": 'Send {"input": "your question"}.'})

        api_key = os.environ.get("GEMINI_API_KEY")
        if not api_key:
            return self._send(500, {"error": "GEMINI_API_KEY is not set in Vercel env vars."})

        client = genai.Client(api_key=api_key)
        try:
            interaction = client.interactions.create(
                model=os.environ.get("GEMINI_MODEL", DEFAULT_MODEL),
                input=prompt,
                tools=[{"type": "google_search"}, {"type": "url_context"}],
                # Light config: high thinking + 65k tokens hung past 60s on a
                # one-sentence test (2026-12-14). Low thinking answers fast.
                generation_config={"max_output_tokens": 2048, "thinking_level": "low"},
            )
        except Exception as exc:  # surface the real error, don't hide it
            return self._send(502, {"error": f"Gemini call failed: {exc}"})

        text = getattr(interaction, "output_text", None)
        if not text:
            last = interaction.steps[-1] if getattr(interaction, "steps", None) else None
            text = str(last) if last is not None else str(interaction)
        return self._send(200, {"result": text})

    def do_GET(self):
        return self._send(200, {"ok": True, "usage": 'POST /api/ask {"input": "your question"}'})

    def _send(self, status, payload):
        data = json.dumps(payload).encode()
        self.send_response(status)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)
