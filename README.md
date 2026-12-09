# Scam Drill SG (Android)

An anti-scam practice game for Singapore. An AI plays a scammer over a simulated **phone call** (spoken aloud, you answer by voice) or a **WhatsApp-style chat**. After the conversation you get a debrief showing the red flags you missed, what you gave away, and what to do if it happens for real.

Languages: English, Mandarin, Malay, Tamil, Cantonese, Hokkien, Teochew, Hakka, Hainanese.

## Run it

1. Open this folder (`ScamDrillSG`) in Android Studio and let Gradle sync. If Android Studio offers to upgrade the Android Gradle Plugin, accept.
2. Get an AI key. The default is Google Gemini (free tier available): https://aistudio.google.com/apikey
3. Add it to `local.properties` in this folder (Android Studio creates the file; it is git-ignored):
   ```properties
   LLM_API_KEY=your-key-here
   # Optional overrides. Any OpenAI-compatible chat completions API works:
   # LLM_BASE_URL=https://generativelanguage.googleapis.com/v1beta/openai
   # LLM_MODEL=gemini-2.5-flash
   ```
4. Run on a **real phone** if you can. Emulators often have no microphone input or speech voices.

## Voice support by language

The app uses the phone's built-in speech engines (Google Text-to-speech and Google speech recognition).

| Language | Voice call | Notes |
|---|---|---|
| English, Mandarin, Malay, Tamil | Yes | Voice may need downloading: Settings › Text-to-speech › Google › Install voice data |
| Cantonese | Yes | Needs the Cantonese (Hong Kong) voice installed, otherwise the app falls back to text |
| Hokkien, Teochew, Hakka, Hainanese | Chat only | No phone speech engine supports them. The AI writes Han characters plus a romanisation line |

If a voice isn't installed, the call still works: the scammer's lines appear as text and you can type replies.

## Known limits

- **Dialect quality.** AI text in Hokkien, Teochew, Hakka and Hainanese is weaker than in Mandarin and often drifts into Mandarin. Have native speakers check it before a demo.
- **Translations.** The Chinese, Malay and Tamil interface text in `data/Strings.kt` was machine-drafted. Get native speakers to review it.
- **API key in the APK.** The key is compiled into the app, so anyone with the APK can extract it. That's fine for a hackathon demo with a spending-capped key. For a public release, route requests through a small server.
- **Privacy.** Replies are sent to the AI provider. The app tells players to use made-up details.

## Code map

```
app/src/main/java/sg/scamdrill/
  MainActivity.kt        screen switching, microphone permission
  game/GameViewModel.kt  session logic: turns, 12-reply / 3-minute limits, voice flow, debrief
  ai/LlmClient.kt        OpenAI-compatible HTTP client
  ai/Prompts.kt          scammer and coach prompts, reply/JSON parsing
  voice/VoiceEngine.kt   Android TextToSpeech + SpeechRecognizer wrapper
  data/Languages.kt      languages, speech locale codes, AI style instructions
  data/Scenarios.kt      scam scenarios (bank, police, "guess who", job, tickets, WhatsApp OTP)
  data/Strings.kt        interface text in English, Chinese, Malay, Tamil
  ui/                    Home, Call, Chat, Debrief screens
```

To add a scenario, add an entry to `Scenarios.all`. To add a language, add an entry to `Languages.all`.
