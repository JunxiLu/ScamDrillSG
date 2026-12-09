# Scam Drill SG

**A fire drill for scams, in the language your family speaks.**

Scam Drill SG is an Android app where an AI plays a scammer, such as a fake bank officer, a fake police inspector or an old friend with a new number. It calls you or messages you in one of nine languages used in Singapore. You try not to fall for it. Afterwards, a debrief shows the exact lines that should have warned you, what you gave away, and what to do if it happens for real.

## Try the no-key web demo

The browser demo is a lightweight, scripted version of the practice flow. It needs no API key, account, server or build step; messages stay in your browser and are not sent anywhere. It includes the six scam scenarios and a coaching debrief, but does not use AI, voice input or the Android app's language support.

To publish it, set **Settings → Pages → Build and deployment → Source** to **GitHub Actions**. The **Deploy GitHub Pages** workflow publishes `docs/` when changes are pushed to `master`; it can also be started manually from the Actions tab. The Android app's original source remains separate under `app/`.

<!-- Add screenshots: home screen, call screen, dialect chat, debrief -->
<!-- ![Call screen](docs/call.png) ![Debrief](docs/debrief.png) -->

## Why we built it

Scammers in Singapore impersonate banks, the police and friends, and they use whatever language works on the victim. Many elderly Singaporeans are most comfortable in Mandarin or a Chinese dialect, while most anti-scam practice material is in English. Knowing "never share your OTP" is also different from staying calm when a "police officer" says your account is linked to money laundering.

Government tools like [ScamShield](https://www.scamshield.gov.sg/) and [Scam Vaccine](https://scamvaccine.gov.sg/) already help people block and practise against scams. Scam Drill SG works alongside them and adds:

- **Dialects.** Practice in Cantonese, Hokkien, Teochew, Hakka and Hainanese, as well as English, Mandarin, Malay and Tamil.
- **Practice on demand.** Pick a scam and start whenever you like, as many times as you like.
- **An immediate debrief.** See your own conversation picked apart, red flag by red flag.

## Features

- **Two channels.** A simulated **phone call**, where the scammer speaks aloud and you answer by voice, or a **WhatsApp-style chat**.
- **An AI scammer that adapts.** It responds to what you actually say and escalates with urgency, authority, fear and secrecy, the way real scammers do.
- **Six scenarios** based on Singapore Police Force and ScamShield advisories:
  - 🏦 Bank fraud officer: a "suspicious transfer" that needs your OTP to cancel
  - 👮 Police officer: your account is "linked to money laundering", so move your savings to a "safety account"
  - 🤔 "Guess who?": a friend with a new number who suddenly needs money
  - 💼 Part-time job: easy online tasks, but you must top up money first
  - 🎫 Concert tickets on Carousell: pay by PayNow before you receive anything
  - 🔢 WhatsApp code "sent by mistake": a hacked friend asking for your 6-digit code
- **A debrief after every session:**
  - an outcome (resisted, gave away some information, or scammed) and a score out of 100
  - the scammer's exact lines that were red flags, and why
  - what you gave away, what you did well, and tips
  - real-world steps: hang up, call the ScamShield Helpline **1799**, call your bank on its official number, use your bank's kill switch, make a police report, and tell your family
- **Interface in four languages.** Menus and the debrief switch to English, Chinese, Malay or Tamil to match the chosen language.
- **Limits that keep it short.** Each session ends after 12 replies or 3 minutes. Saying or typing "stop" ends it at any time.

## Languages

| Language | Phone call | Chat |
|---|---|---|
| English, Mandarin (华语), Malay, Tamil (தமிழ்) | ✓ | ✓ |
| Cantonese (廣東話) | ✓ if the Cantonese voice is installed on the phone | ✓ |
| Hokkien (福建话), Teochew (潮州话), Hakka (客家话), Hainanese (海南话) | Not yet | ✓ with romanisation under each message |

Phone speech engines don't support the Chinese dialects yet, so those are chat only. Each dialect message has a romanisation line, because many dialect speakers don't read Chinese characters.

## How it works

```
Player ⇄ App ⇄ AI scammer (Gemini)
                 │
                 └─ transcript ─▶ AI coach (Gemini) ─▶ Debrief
```

- **App:** Kotlin with Jetpack Compose. Minimum Android 8.0 (API 26).
- **AI:** Google Gemini through its OpenAI-compatible API. One prompt plays the scammer in character in the chosen language. A second prompt reviews the transcript and returns the debrief as structured JSON. Any OpenAI-compatible provider works.
- **Voice:** Android's built-in text-to-speech and speech recognition. Nothing extra to install.

### Safety by design
- The AI only uses fake links (ending in `.example`) and obviously fake phone numbers.
- It never repeats sensitive details back in full.
- If a player seems genuinely distressed, it steps out of character, explains that this is a simulation and points to 999 or 1799.
- Players are told to use made-up details only, because their replies are sent to the AI provider.

## Run it

1. Clone this repository and open it in Android Studio. Let Gradle sync. If Android Studio asks for a Gradle JDK, choose JDK 21.
2. Get a free Gemini API key at https://aistudio.google.com/apikey.
3. Add it to `local.properties` in the project root. Android Studio creates this file, and Git ignores it:
   ```properties
   LLM_API_KEY=your-key-here
   LLM_MODEL=gemini-3.5-flash-lite
   # Optional: any OpenAI-compatible endpoint
   # LLM_BASE_URL=https://generativelanguage.googleapis.com/v1beta/openai
   ```
4. Sync Gradle and click ▶ Run. A real phone works best for voice calls, because emulators often have no microphone or speech voices.

If a voice isn't installed for a language, the call still works with text: the scammer's lines appear on screen and you type your replies. To add voices, go to **Settings › Text-to-speech › Google › Install voice data**.

## Known limitations

- **Dialect quality.** AI text in Hokkien, Teochew, Hakka and Hainanese is less accurate than in Mandarin and sometimes slips into Mandarin.
- **Translations.** The Chinese, Malay and Tamil interface text was machine-drafted and still needs native-speaker review.
- **API key in the app.** For this prototype the key is compiled into the APK. A public release would send requests through a small server instead.

## What's next

- Voice for the dialects, built with native speakers.
- Native-speaker review of every language.
- **Family mode:** a grandchild sets up a practice scam for a grandparent, and they review the debrief together.
- New scenarios as the police publish advisories on new scam types.
- A backend so the AI key isn't stored in the app.

## Project structure

```
docs/
  index.html             no-key static GitHub Pages demo
  app.js                 scripted browser-only practice and debrief
  styles.css             responsive demo styling
app/src/main/java/sg/scamdrill/
  ...                    original Android app source
  MainActivity.kt        screen switching, microphone permission
  game/GameViewModel.kt  session logic: turns, reply and time limits, voice flow, debrief
  ai/LlmClient.kt        OpenAI-compatible HTTP client
  ai/Prompts.kt          scammer and coach prompts, reply and JSON parsing
  voice/VoiceEngine.kt   wrapper for Android TextToSpeech and SpeechRecognizer
  data/Languages.kt      languages, speech locale codes, AI style instructions
  data/Scenarios.kt      the six scam scenarios
  data/Strings.kt        interface text in English, Chinese, Malay and Tamil
  ui/                    Home, Call, Chat and Debrief screens
```

To add a scenario, add an entry to `Scenarios.all`. To add a language, add an entry to `Languages.all`.

## Team

<!-- Add names and roles -->
- Lu Junxi - Developer
- Chua Jia Jun - Developer
- Nicholas Lee - Developer

Built for Hackrift, 2026.
