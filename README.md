# NChat — WhatsApp-Style Android Messaging App

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-green?style=flat-square" />
  <img src="https://img.shields.io/badge/Language-Kotlin-purple?style=flat-square" />
  <img src="https://img.shields.io/badge/Architecture-MVVM%20%2B%20Clean-blue?style=flat-square" />
  <img src="https://img.shields.io/badge/Protocol-XMPP-orange?style=flat-square" />
  <img src="https://img.shields.io/badge/Min%20SDK-29-yellow?style=flat-square" />
</p>

A production-grade, WhatsApp-inspired Android chat application built with modern Android development best practices. Real-time messaging powered by **XMPP (Smack)**, offline persistence via **Room**, dependency injection with **Hilt**, and push notifications through **Firebase Cloud Messaging**.

---

## ✨ Features

### Messaging
- **Real-time text messaging** via XMPP protocol (Smack library)
- **Message delivery receipts** — XEP-0184 (single ✓ → double ✓✓)
- **Read receipts** — XEP-0333 Chat Markers (blue ✓✓)
- **Typing indicators** — XEP-0085 Chat State Notifications
- **Reply to messages** with quoted message preview
- **Offline message queue** — messages sync when connection restores (XEP-0198 Stream Management)

### Presence & Status
- **Online / Offline / Away / DND** presence indicators
- **Last seen** timestamps ("last seen 2 hours ago")
- **Typing indicator** ("typing...")

### Push Notifications
- **FCM push notifications** when XMPP connection is inactive
- **MessagingStyle notifications** with inline reply and mark-as-read actions
- **Deep linking** from notification to specific chat

### UI/UX (WhatsApp-Inspired)
- **Dark-themed toolbar** with contact avatar and status
- **Chat bubbles** with timestamp and delivery status ticks
- **Contact list** with last message, unread badge, and online dot
- **Edge-to-edge** display support (Android 15/16 compatible)
- **Keyboard-aware** input bar that moves with the soft keyboard

### Architecture
- **MVVM + Clean Architecture** (Presentation → Domain → Data layers)
- **Hilt** dependency injection
- **Room** database for offline persistence
- **Kotlin Coroutines + Flow** for reactive data streams
- **Navigation Component** for fragment navigation

---

## 🏗️ Architecture

```
app/
├── data/
│   ├── local/          # Room DB, DAOs, SharedPreferences
│   ├── remote/         # Retrofit API, XMPP managers
│   ├── repository/     # Repository implementations
│   └── mapper/         # Entity ↔ Domain model mappers
├── di/                 # Hilt modules
├── domain/
│   ├── model/          # Domain models (Contact, Message, etc.)
│   ├── repository/     # Repository interfaces
│   ├── usecase/        # Business logic use cases
│   └── crypto/         # Encryption provider interface
├── presentation/
│   ├── auth/           # Login screen
│   ├── main/           # Main activity + navigation
│   ├── contacts/       # Chat list (contacts) fragment
│   ├── chat/           # Chat activity + message adapter
│   ├── calls/          # Calls fragment (stub)
│   └── settings/       # Settings fragment (stub)
├── service/            # XMPP foreground service, FCM service
└── utils/              # Constants, PermissionManager, Extensions
```

---

## 🔧 Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin |
| UI | XML Views, Material Design 3 |
| Architecture | MVVM + Clean Architecture |
| DI | Hilt (Dagger) |
| Database | Room |
| Networking | Retrofit + OkHttp |
| Messaging | XMPP (Smack 4.4.8) |
| Push | Firebase Cloud Messaging |
| Image Loading | Coil |
| Media | Media3 ExoPlayer |
| Navigation | Jetpack Navigation Component |
| Security | EncryptedSharedPreferences |

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Ladybug (2025.1+) with AGP 9.x
- JDK 21
- Android SDK 37 (compileSdk)
- An XMPP server (ejabberd, Prosody, or MongooseIM)
- Firebase project with `google-services.json`

### Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/nikhil914/Nchat.git
   ```

2. **Add Firebase config**
   Place your `google-services.json` in the `app/` directory.

3. **Configure server endpoints**
   Edit `app/src/main/java/com/example/nchat/utils/Constants.kt`:
   ```kotlin
   const val DEMO_MODE = false  // Set to false for production
   const val API_BASE_URL = "https://your-api-server.com/"
   const val XMPP_DOMAIN = "your-xmpp-domain.com"
   const val XMPP_HOST = "your-xmpp-host.com"
   ```

4. **Build & Run**
   ```bash
   ./gradlew installDebug
   ```

### Demo Mode
Set `Constants.DEMO_MODE = true` to run the app without a backend server. Demo mode:
- Accepts any username/password for login
- Seeds 6 sample contacts with varied message states
- Simulates message sending locally

---

## 📋 XMPP Extensions (XEPs) Used

| XEP | Name | Purpose |
|-----|------|---------|
| 0085 | Chat State Notifications | Typing indicators |
| 0184 | Message Delivery Receipts | Single/double tick |
| 0198 | Stream Management | Reliable delivery |
| 0280 | Message Carbons | Multi-device sync |
| 0313 | Message Archive Management | Chat history |
| 0333 | Chat Markers | Read receipts (blue tick) |
| 0357 | Push Notifications | FCM bridge |
| 0363 | HTTP File Upload | Media sharing |

---

## 🔮 Roadmap

- [ ] **Media messaging** — Image, video, audio, voice note, document sharing
- [ ] **Group chats** — MUC (XEP-0045)
- [ ] **Voice & video calls** — WebRTC with Jingle (XEP-0166) signaling
- [ ] **End-to-end encryption** — Signal Protocol (Double Ratchet)
- [ ] **Status/Stories** — 24-hour ephemeral updates
- [ ] **Message reactions** — Emoji reactions on messages
- [ ] **Message search** — Full-text search across all chats
- [ ] **Backup & restore** — Google Drive encrypted backup

---

## 📄 License

This project is for educational and demonstration purposes.

---

## 🙏 Acknowledgements

- [Smack](https://github.com/igniterealtime/Smack) — XMPP client library
- [Material Design](https://material.io/) — UI components
- [Hilt](https://dagger.dev/hilt/) — Dependency injection
- [Room](https://developer.android.com/training/data-storage/room) — Local database
- [Coil](https://coil-kt.github.io/coil/) — Image loading
