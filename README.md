# Convlytics-LLM 🎙️

**AI-Powered Real-Time Interview Practice & Pronunciation Analytics Platform**

Convlytics-LLM is an intelligent conversational AI platform engineered to help candidates prepare for interviews through real-time voice interactions. Powered by Spring Boot, Spring AI, dual specialized LLMs, and Deepgram speech services, it delivers instantaneous, natural voice responses and in-depth acoustic and linguistic analytics—including word-level confidence scoring, pronunciation categorization, and LLM-driven performance coaching.

<div align="center">

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.9-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring AI](https://img.shields.io/badge/Spring%20AI-1.1.2-2D72D9?style=for-the-badge)
![Redis](https://img.shields.io/badge/Redis-Memory%20Store-DC382D?style=for-the-badge&logo=redis&logoColor=white)
![Deepgram](https://img.shields.io/badge/Deepgram-STT%20%2F%20TTS-13EF93?style=for-the-badge)
![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)

<br/>

**🚀 [Live Demo](https://convlytics-llm.onrender.com/)** • **[Report Bug](https://github.com/gaurabhkr/Convlytics-LLM/issues)** • **[Request Feature](https://github.com/gaurabhkr/Convlytics-LLM/issues)**

</div>

---

## 📸 Screenshots & UI Showcase

<div align="center">
  <h3>🏠 Landing Experience</h3>
  <img src="docs/images/landing-hero.png" alt="Convlytics-LLM Landing Page" width="750" />
  <p><sub><em>Themed Landing Page featuring custom Silk Canvas motion, typography, and one-click navigation to interview sessions.</em></sub></p>
</div>

<br/>

<table align="center" width="100%">
  <tr>
    <td width="50%" align="center" valign="top">
      <h4>🎙️ AI Interview Session</h4>
      <img src="docs/images/interview-session.png" alt="AI Interview Room" width="380" />
      <p align="left"><sub>State-reactive sound-wave sphere, microphone controls, meeting timers, turn counters, and audio playback.</sub></p>
    </td>
    <td width="50%" align="center" valign="top">
      <h4>🔐 Split-Layout Authentication</h4>
      <img src="docs/images/login-screen.png" alt="Authentication Page" width="380" />
      <p align="left"><sub>Spring Security authentication with edge-anchored ASCII art and smooth transition states.</sub></p>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center" valign="top">
      <h4>📊 Pronunciation Analysis Dashboard</h4>
      <img src="docs/images/analysis-dashboard.png" alt="Pronunciation Dashboard" width="380" />
      <p align="left"><sub>Real-time score gauge, word accuracy donut chart, and word breakdown buckets ("Needs Work", "Almost There").</sub></p>
    </td>
    <td width="50%" align="center" valign="top">
      <h4>📝 Frequency Metrics & Feedback</h4>
      <img src="docs/images/analysis-feedback.png" alt="Word Frequency and AI Feedback" width="380" />
      <p align="left"><sub>Mispronunciation frequency distribution, speech transcript copy engine, and personalized LLM-generated coaching.</sub></p>
    </td>
  </tr>
</table>

---

## ✨ Key Features

### 🎙️ Real-Time Conversational AI
- **Low-Latency Voice Turnaround**: Streams audio directly to Deepgram Nova-3 STT for instant transcription with word-level confidence ratings.
- **Natural Voice Synthesis**: Uses Deepgram Aura models to speak AI responses back with high vocal realism.
- **Sliding-Window Memory**: Contextual conversation flow backed by Redis-powered sliding window storage.

### 🎯 Deep Speech & Pronunciation Analytics
- **Confidence Scoring Engine**: Evaluates individual word confidence scores $(0.0 - 1.0)$ directly from speech signals.
- **Acoustic Categorization**:
  - 🚨 **Needs Work ($< 0.60$)**: Flags words requiring articulation or phoneme practice.
  - ⚠️ **Almost There ($0.60 - 0.80$)**: Identifies words with minor clarity issues.
  - ✅ **Excellent ($> 0.80$)**: Validates fluently pronounced speech.
- **Mispronunciation Frequency**: Visualizes word distributions to expose recurring speech habits.
- **Live Analysis Dashboard**: Opening `Analysis.html` after ending a meeting automatically loads the current session from the backend — transcription, word-score gauge, donut breakdown, low/mid word tags, ranked frequency chart, and LLM feedback.

### 🤖 Dual LLM Intelligence (Groq)
- **Conversation Engine**: Fast-response Groq model for low-latency, natural, adaptive interview questions. Default is `openai/gpt-oss-20b`; the current deployment uses `qwen/qwen3.8-27b` via `CONVERSATION_MODEL`.
- **Evaluator & Feedback Engine**: Stronger `openai/gpt-oss-120b` on Groq that digests the full session transcript to deliver grammar reviews, communication advice, and concrete corrections (override with `FEEDBACK_MODEL`).
- **Free-tier note**: Groq retired Llama (`llama-3.3-70b-versatile`, `llama-3.1-8b-instant`) for Free/Developer accounts; use `openai/gpt-oss-20b`, `openai/gpt-oss-120b`, or the `qwen/qwen3.8-27b` preview instead.

### 🖥️ Frontend Experience
- **No-Reload Login**: `login.html` authenticates with `fetch('/login')`; wrong credentials show the inline error immediately without reloading the page, and success navigates to `/`.
- **Interview Controls**: Hardened Sound check with MIME negotiation and clean audio playback, reactive 9-bar audio level meter driven by live voice-frequency bins, retrying New Meeting reset, and inline favicon.
- **Brand Fonts on Login**: `/fonts/**` is publicly permitted so the login page serves `Fixedsys62.woff` correctly before authentication.
- **AI Feedback Toggle**: `Analysis.html` collapses long feedback to the first 3 blocks with a "View more" / "View less" toggle.

### 🎨 Refined Design System
- **Aesthetic**: Warm umber/stone palette, hairline borders, and dark base (`#08080d`).
- **Smooth Motion**: Lenis smooth scrolling and GSAP scroll triggers for seamless interaction.
- **Responsive**: Fully optimized for mobile, tablet, and widescreen desktop experiences.

---

## 🧠 System Architecture

```mermaid
flowchart TD
    subgraph Client ["Client Browser"]
        U["User Mic / Audio"]
        UI["Web Interface (Tailwind / GSAP)"]
        SPK["Audio Playback (Aura TTS)"]
    end

    subgraph Controller ["Controller Layer"]
        C["ConvolyticsLLMController (/api)"]
    end

    subgraph Service ["Service Layer & Speech Processing"]
        S["ConvlyticsLLMService"]
        STT["Deepgram STT (nova-3)"]
        TTS["Deepgram TTS (Aura)"]
    end

    subgraph LLM ["Dual LLM Cluster (Groq)"]
        CL["Conversation Model: qwen/qwen3.8-27b"]
        FL["Feedback Model: openai/gpt-oss-120b"]
    end

    subgraph Storage ["Session & State"]
        R[("Redis Chat Memory")]
        MEM[("Concurrent In-Memory Analytics")]
    end

    U -->|Audio Blob| UI
    UI -->|POST /api/llm-conversation| C
    C --> S
    S -->|Stream Audio| STT
    STT -->|Transcript + Confidence Scores| S
    S -->|Store Scores & Words| MEM
    S -->|Prompt + Context| CL
    CL <-->|Sliding Window History| R
    CL -->|AI Text Response| S
    S -->|Text Payload| TTS
    TTS -->|Voice Audio Stream| S
    S -->|Audio Response + Score Data| C
    C -->|Playback & Real-time Update| UI
    UI --> SPK

    UI -.->|GET /api/llm-final-trascription| C
    C -.->|Analyze Entire Session| FL
    FL -.->|Grammar & Performance Report| UI
```

---

## 🛠️ Tech Stack

### **Backend & Frameworks**
| Technology | Version | Purpose |
|------------|---------|---------|
| **Java** | 21 (LTS) | Core application runtime |
| **Spring Boot** | 3.5.9 | Microframework and REST API hosting |
| **Spring AI** | 1.1.2 | LLM client abstraction and routing |
| **Spring Security** | Built-in | Security filter chain and authentication controls |
| **Spring Data Redis** | Built-in | Distributed sliding-window conversation memory |
| **Maven** | 3.8+ | Dependency management and build packaging |

### **AI Services & Speech Engines**
| Provider | Model / Endpoint | Role |
|----------|------------------|------|
| **Groq** | `qwen/qwen3.8-27b` | Current conversation model (Groq free preview; set via `CONVERSATION_MODEL`); default is `openai/gpt-oss-20b` |
| **Groq** | `openai/gpt-oss-120b` | Current feedback model — comprehensive session grammar & performance review (set via `FEEDBACK_MODEL`) |
| **Deepgram** | `nova-3` (`en-IN` / `en-US`) | Real-time speech-to-text and confidence scoring |
| **Deepgram** | Aura (`aura-2-zeus-en`, etc.) | High-fidelity text-to-speech generation |

### **Frontend & Motion**
- **HTML5 & Modern Vanilla JavaScript (ES6+)**
- **Tailwind CSS v4** (Modern CDN-based utilities)
- **GSAP & ScrollTrigger** (Interactive timeline animations)
- **Lenis** (Inertial smooth scrolling engine)

---

## 📁 Repository Structure

```
Convlytics-LLM/
├── docs/
│   └── images/                                   # Application screenshots for documentation
│       ├── landing-hero.png
│       ├── interview-session.png
│       ├── login-screen.png
│       ├── analysis-dashboard.png
│       └── analysis-feedback.png
├── src/
│   └── main/
│       ├── java/com/convlytics/Convlytics_LLM/
│       │   ├── Configuration/
│       │   │   ├── ConvolyticsLLMConfiguration.java       # Dual LLM & ChatMemory bean configuration
│       │   │   ├── ConvlyticsLLMSecurityConfiguration.java # Spring Security filter chain setup
│       │   │   ├── ConvlyticsLLMUserConfig.java           # User credentials & role definitions
│       │   │   └── RedisChatMemoryRepository.java         # Redis conversation memory repository
│       │   ├── Controller/
│       │   │   └── ConvolyticsLLMController.java          # REST API endpoints
│       │   ├── Services/
│       │   │   ├── ConvlyticsLLMService.java              # Orchestration & scoring service
│       │   │   ├── DeepgramSTT.java                       # Deepgram transcription client
│       │   │   └── DeepgramTTS.java                       # Deepgram audio synthesizer
│       │   └── ConvlyticsLlmApplication.java              # Main entry point
│       └── resources/
│           ├── Preprompt                                  # System prompt for conversational interviewer
│           ├── FeedbackPreprompt                          # System prompt for final evaluation
│           ├── application.properties                     # App properties & API credentials
│           └── static/
│               ├── index.html                             # Themed landing page
│               ├── login.html                             # Themed authentication page
│               ├── Conversations.html                     # AI Interview interface
│               └── Analysis.html                          # Pronunciation analytics dashboard
├── pom.xml                                                # Maven project configuration
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites

- **Java 21 JDK** or newer
- **Maven 3.8+**
- **Redis Server** (Local or cloud-hosted instance such as Upstash / Redis Cloud)
- **Deepgram API Key** ([deepgram.com](https://deepgram.com))
- **Groq API Key** ([console.groq.com](https://console.groq.com))
- **Redis URL** (local or a cloud instance) — see the Redis TLS note below for whether `REDIS_SSL` should be `true` or `false`
- **Groq model IDs** — optional `CONVERSATION_MODEL` / `FEEDBACK_MODEL` overrides (defaults: `openai/gpt-oss-20b` / `openai/gpt-oss-120b`)

### Local Setup

1. **Clone the repository:**
   ```bash
   git clone https://github.com/gaurabhkr/Convlytics-LLM.git
   cd Convlytics-LLM
   ```

2. **Configure Environment Variables:**

   `src/main/resources/application.properties` reads all secrets from environment variables:
   ```properties
   spring.ai.openai.api-key=${SPRING_AI_OPENAI_API_KEY}
   spring.ai.openai.base-url=${SPRING_AI_OPENAI_BASE_URL}
   deepgram.api-key=${DEEPGRAM_API_KEY}
   deepgram.base-url=${DEEPGRAM_BASE_URL}
   spring.data.redis.url=${REDIS_URL}
   spring.data.redis.ssl.enabled=${REDIS_SSL:true}
   conversation.model=${CONVERSATION_MODEL:openai/gpt-oss-20b}
   feedback.model=${FEEDBACK_MODEL:openai/gpt-oss-120b}
   ```
   Expected values:
   ```properties
   # Groq (OpenAI-compatible endpoint)
   SPRING_AI_OPENAI_API_KEY=gsk_YOUR_GROQ_API_KEY
   SPRING_AI_OPENAI_BASE_URL=https://api.groq.com/openai
   CONVERSATION_MODEL=qwen/qwen3.8-27b    # current setup (Groq free preview; default openai/gpt-oss-20b)
   FEEDBACK_MODEL=openai/gpt-oss-120b     # current setup (default openai/gpt-oss-120b)

   # Deepgram Speech Services
   DEEPGRAM_API_KEY=YOUR_DEEPGRAM_API_KEY
   DEEPGRAM_BASE_URL=https://api.deepgram.com/v1/speak

   # Redis — external/cloud URL (TLS is the default; REDIS_SSL=true optional)
   REDIS_URL=rediss://default:YOUR_PASSWORD@YOUR_HOST:YOUR_PORT

   # Redis — Render internal URL (plaintext private network)
   # REDIS_URL=redis://red-xxxxxxxx:6379
   # REDIS_SSL=false

   # Login users (see ConvlyticsLLMUserConfig.java)
   u1=YOUR_USERNAME
   p1=YOUR_PASSWORD
   u2=YOUR_SECOND_USERNAME
   p2=YOUR_SECOND_PASSWORD
   ```
   **Redis SSL (`REDIS_SSL`):**
   - **External/cloud (`rediss://...`)** → `REDIS_SSL=true` (default; no need to set it).
   - **Render internal (`redis://red-xxxx:6379`)** → set `REDIS_SSL=false` (no IP allowlist needed, same account + region required).

   A local `.env` file in the project root is gitignored and can be loaded into the process before starting:
   ```powershell
   # PowerShell
   Get-Content .env | ForEach-Object {
     $line = $_.Trim()
     if ($line -and -not $line.StartsWith('#')) {
       $k, $v = $line -split '=', 2
       [Environment]::SetEnvironmentVariable($k.Trim(), $v.Trim(), 'Process')
     }
   }
   ```

   > [!CAUTION]
   > Never commit real keys, tokens, or private connection strings to version control. Keep credentials in `.env` / local environment variables, not in tracked files.

3. **Build & Package:**
   ```bash
   ./mvnw clean install
   # Windows: .\mvnw.cmd clean install
   ```

4. **Run the Application:**
   ```bash
   ./mvnw spring-boot:run
   # Windows: .\mvnw.cmd spring-boot:run
   ```

5. **Open in Browser:**
   Visit `http://localhost:8080` and sign in via `login.html`. After recording an interview and ending the meeting, open `Analysis.html` to load the live session results.

---

## 🔌 API Reference

### Voice & Conversation Endpoints
| HTTP | Path | Description |
|:---:|---|---|
| `POST` | `/api/llm-conversation` | Accepts recorded audio blob, runs STT, saves analytics, queries conversation LLM, and streams back synthesized audio |
| `POST` | `/api/speech-to-text` | Standalone audio-to-text transcription with word confidences |
| `POST` | `/api/text-to-speech` | Synthesizes arbitrary text to audio binary |
| `GET` | `/api/llm/{message}` | Sends raw text input to conversation LLM |

### Analytics & Reporting Endpoints
| HTTP | Path | Description |
|:---:|---|---|
| `GET` | `/api/word-score` | Returns overall pronunciation score percentage |
| `GET` | `/api/low-words` | Returns list of words categorized under "Needs Work" |
| `GET` | `/api/mid-words` | Returns list of words categorized under "Almost There" |
| `GET` | `/api/total-word` | Returns total count of spoken words in the active session |
| `GET` | `/api/conversation-transcription` | Returns full transcript of the conversation |
| `GET` | `/api/llm-final-trascription` | Returns formatted markdown LLM analysis of interview answers |
| `GET` | `/api/files/clear` | Clears active session analytics and resets conversation memory |

---

## 🤝 Contributing

Contributions are welcomed! Follow these steps:

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/NewFeature`)
3. Commit your Changes (`git commit -m 'Add NewFeature'`)
4. Push to the Branch (`git push origin feature/NewFeature`)
5. Open a Pull Request

---

## 📝 License

Distributed under the MIT License. See [`LICENSE`](LICENSE) for more information.

---

## 📧 Author & Acknowledgements

* **Author**: [Gaurabh Kumar](https://github.com/gaurabhkr)
* **Speech Processing**: [Deepgram](https://deepgram.com/)
* **Language Models**: [Groq](https://groq.com/)
* **Framework**: [Spring AI](https://spring.io/projects/spring-ai)

<div align="center">
  <sub>Built with ❤️ using Spring Boot, Spring AI & Deepgram</sub>
</div>
