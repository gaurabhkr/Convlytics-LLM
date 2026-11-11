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

### 🤖 Dual LLM Intelligence
- **Conversation Engine**: Specialized fast-response LLM (`cohere/north-mini-code:free` via OpenRouter) focused on natural, adaptive interview questioning.
- **Evaluator & Feedback Engine**: High-capacity feedback LLM (`nemotron-3-super-120b-a12b:free` via OpenRouter) that digests the full session transcript to deliver grammar reviews, communication advice, and concrete corrections.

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

    subgraph LLM ["Dual LLM Cluster (OpenRouter)"]
        CL["Conversation Model: Cohere North-Mini"]
        FL["Feedback Model: Nvidia Nemotron 120B"]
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
| **OpenRouter** | `cohere/north-mini-code:free` | Low-latency voice interview interaction |
| **OpenRouter** | `nemotron-3-super-120b-a12b:free` | Comprehensive session grammar & performance review |
| **Deepgram** | `nova-3` (`en-IN` / `en-US`) | Real-time speech-to-text and confidence scoring |
| **Deepgram** | Aura (`aura-angus-en`, `aura-2-zeus-en`, etc.) | High-fidelity text-to-speech generation |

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
- **OpenAI-compatible API Key** (e.g. [OpenRouter](https://openrouter.ai))

### Local Setup

1. **Clone the repository:**
   ```bash
   git clone https://github.com/gaurabhkr/Convlytics-LLM.git
   cd Convlytics-LLM
   ```

2. **Configure Environment Keys:**
   
   Open `src/main/resources/application.properties` and provide your API keys:
   ```properties
   # OpenRouter / OpenAI API Configuration
   spring.ai.openai.api-key=YOUR_OPENROUTER_API_KEY
   spring.ai.openai.base-url=https://openrouter.ai/api/v1
   
   # Deepgram Speech Services
   deepgram.api-key=YOUR_DEEPGRAM_API_KEY
   deepgram.base-url=https://api.deepgram.com/v1/speak
   
   # Redis Memory Store
   spring.data.redis.url=redis://default:YOUR_PASSWORD@YOUR_HOST:YOUR_PORT
   spring.data.redis.ssl.enabled=true
   ```

   > [!CAUTION]
   > Never commit real keys or private connection strings to version control. Keep credentials confined to `.properties` files ignored by git or pass them as system environment variables.

3. **Build & Package:**
   ```bash
   mvn clean install
   ```

4. **Run the Application:**
   ```bash
   mvn spring-boot:run
   ```

5. **Open in Browser:**
   Visit `http://localhost:8080` to launch the platform.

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
* **Language Models**: [OpenRouter](https://openrouter.ai/)
* **Framework**: [Spring AI](https://spring.io/projects/spring-ai)

<div align="center">
  <sub>Built with ❤️ using Spring Boot, Spring AI & Deepgram</sub>
</div>
