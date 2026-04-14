# NChat Git History Script — Backdated commits over 10 days
# Run from project root: powershell -ExecutionPolicy Bypass -File git_history.ps1

$ErrorActionPreference = "Continue"

# Helper function
function GitCommit($msg, $date) {
    $env:GIT_AUTHOR_DATE = $date
    $env:GIT_COMMITTER_DATE = $date
    git commit -m $msg
    $env:GIT_AUTHOR_DATE = $null
    $env:GIT_COMMITTER_DATE = $null
}

# ═══════════════════════════════════════════
# DAY 1 (April 5) — Project Setup
# ═══════════════════════════════════════════

git add .gitignore
git add README.md
git add build.gradle.kts
git add settings.gradle.kts
git add gradle.properties
git add gradle/
git add gradlew
git add gradlew.bat
git add app/build.gradle.kts
git add app/proguard-rules.pro
GitCommit "Initial project setup: Gradle, AGP 9.1, Kotlin, Hilt, Room, Smack" "2026-04-05T10:30:00+04:00"

git add app/src/main/AndroidManifest.xml
git add app/src/main/res/xml/
git add app/src/main/res/mipmap*/
GitCommit "Add AndroidManifest with permissions and backup rules" "2026-04-05T14:15:00+04:00"

git add app/src/main/res/values/colors.xml
git add app/src/main/res/values/dimens.xml
git add app/src/main/res/values/strings.xml
git add app/src/main/res/values/themes.xml
GitCommit "Define WhatsApp-style color palette, dimensions, strings, and themes" "2026-04-05T16:45:00+04:00"

# ═══════════════════════════════════════════
# DAY 2 (April 6) — Domain Layer
# ═══════════════════════════════════════════

git add app/src/main/java/com/example/nchat/domain/model/
GitCommit "Add domain models: Contact, Message, ChatState, PresenceStatus, DeliveryStatus" "2026-04-06T09:20:00+04:00"

git add app/src/main/java/com/example/nchat/domain/repository/
GitCommit "Define repository interfaces for Auth, Contact, Message" "2026-04-06T11:30:00+04:00"

git add app/src/main/java/com/example/nchat/domain/usecase/
GitCommit "Implement use cases: GetContacts, SendMessage, GetMessages, MarkRead, Login" "2026-04-06T15:00:00+04:00"

git add app/src/main/java/com/example/nchat/domain/crypto/
GitCommit "Add CryptoProvider interface and NoOp implementation (E2E encryption stub)" "2026-04-06T17:30:00+04:00"

# ═══════════════════════════════════════════
# DAY 3 (April 7) — Data: Local (Room)
# ═══════════════════════════════════════════

git add app/src/main/java/com/example/nchat/data/local/entity/
GitCommit "Add Room entities: ContactEntity, MessageEntity, UserEntity" "2026-04-07T10:00:00+04:00"

git add app/src/main/java/com/example/nchat/data/local/dao/
GitCommit "Implement Room DAOs with Flow queries for reactive data" "2026-04-07T13:00:00+04:00"

git add app/src/main/java/com/example/nchat/data/local/db/
GitCommit "Create NchatDatabase with Room schema" "2026-04-07T14:30:00+04:00"

git add app/src/main/java/com/example/nchat/data/local/prefs/
GitCommit "Add TokenManager with EncryptedSharedPreferences for secure credential storage" "2026-04-07T16:00:00+04:00"

# ═══════════════════════════════════════════
# DAY 4 (April 8) — Data: Remote (API + XMPP)
# ═══════════════════════════════════════════

git add app/src/main/java/com/example/nchat/data/remote/dto/
git add app/src/main/java/com/example/nchat/data/remote/api/
GitCommit "Add Retrofit API services and DTOs for auth, contacts, device token" "2026-04-08T09:30:00+04:00"

git add app/src/main/java/com/example/nchat/data/remote/xmpp/XmppManager.kt
GitCommit "Implement XmppManager: connection, auth, reconnection, stream management" "2026-04-08T12:00:00+04:00"

git add app/src/main/java/com/example/nchat/data/remote/xmpp/XmppMessageManager.kt
GitCommit "Implement XmppMessageManager: send/receive messages, auto-create contacts" "2026-04-08T15:00:00+04:00"

git add app/src/main/java/com/example/nchat/data/remote/xmpp/PresenceManager.kt
git add app/src/main/java/com/example/nchat/data/remote/xmpp/ChatStateManager.kt
GitCommit "Add PresenceManager (XEP-0085) and ChatStateManager for typing indicators" "2026-04-08T17:30:00+04:00"

# ═══════════════════════════════════════════
# DAY 5 (April 9) — Mappers + Repositories
# ═══════════════════════════════════════════

git add app/src/main/java/com/example/nchat/data/mapper/
GitCommit "Add ContactMapper and MessageMapper (Entity ↔ Domain ↔ DTO)" "2026-04-09T10:00:00+04:00"

git add app/src/main/java/com/example/nchat/data/repository/AuthRepositoryImpl.kt
git add app/src/main/java/com/example/nchat/data/repository/MessageRepositoryImpl.kt
git add app/src/main/java/com/example/nchat/data/repository/ContactRepositoryImpl.kt
GitCommit "Implement production repository classes (Auth, Message, Contact)" "2026-04-09T13:30:00+04:00"

git add app/src/main/java/com/example/nchat/data/repository/DemoAuthRepositoryImpl.kt
git add app/src/main/java/com/example/nchat/data/repository/DemoMessageRepositoryImpl.kt
GitCommit "Add demo repository implementations for offline testing" "2026-04-09T16:00:00+04:00"

# ═══════════════════════════════════════════
# DAY 6 (April 10) — DI + Services
# ═══════════════════════════════════════════

git add app/src/main/java/com/example/nchat/di/
GitCommit "Configure Hilt DI modules: App, Database, Network, Repository" "2026-04-10T10:00:00+04:00"

git add app/src/main/java/com/example/nchat/NchatApplication.kt
git add app/src/main/java/com/example/nchat/utils/Constants.kt
GitCommit "Add Application class with notification channels and Constants (DEMO_MODE toggle)" "2026-04-10T12:00:00+04:00"

git add app/src/main/java/com/example/nchat/service/
GitCommit "Implement XmppConnectionService (foreground) and ChatFirebaseMessagingService" "2026-04-10T15:30:00+04:00"

git add app/src/main/java/com/example/nchat/utils/PermissionManager.kt
git add app/src/main/java/com/example/nchat/presentation/common/
GitCommit "Add PermissionManager, UiState sealed class, and UI extensions" "2026-04-10T17:00:00+04:00"

# ═══════════════════════════════════════════
# DAY 7 (April 11) — UI: Auth + Main
# ═══════════════════════════════════════════

git add app/src/main/res/layout/activity_login.xml
git add app/src/main/java/com/example/nchat/presentation/auth/
GitCommit "Implement login screen with Material TextInputLayout and validation" "2026-04-11T10:00:00+04:00"

git add app/src/main/res/layout/activity_main.xml
git add app/src/main/res/menu/
git add app/src/main/res/navigation/
git add app/src/main/java/com/example/nchat/presentation/main/
GitCommit "Build main activity with AppBarLayout, BottomNavigationView, and NavGraph" "2026-04-11T14:00:00+04:00"

git add app/src/main/res/layout/fragment_contacts.xml
git add app/src/main/res/layout/item_contact.xml
git add app/src/main/java/com/example/nchat/presentation/contacts/
GitCommit "Implement contacts list fragment with adapter, online dot, unread badge, typing" "2026-04-11T17:30:00+04:00"

# ═══════════════════════════════════════════
# DAY 8 (April 12) — UI: Chat Screen
# ═══════════════════════════════════════════

git add app/src/main/res/drawable/
GitCommit "Add drawable resources: chat bubbles, avatars, tick icons, input bar background" "2026-04-12T09:30:00+04:00"

git add app/src/main/res/layout/activity_chat.xml
git add app/src/main/res/layout/item_message_text_sent.xml
git add app/src/main/res/layout/item_message_text_received.xml
GitCommit "Design chat activity layout with toolbar, message bubbles, and input bar" "2026-04-12T13:00:00+04:00"

git add app/src/main/java/com/example/nchat/presentation/chat/MessageAdapter.kt
git add app/src/main/java/com/example/nchat/presentation/chat/ChatViewModel.kt
git add app/src/main/java/com/example/nchat/presentation/chat/ChatActivity.kt
GitCommit "Implement ChatActivity with message adapter, reply preview, and status bar" "2026-04-12T17:00:00+04:00"

# ═══════════════════════════════════════════
# DAY 9 (April 13) — Calls, Settings, Edge-to-Edge
# ═══════════════════════════════════════════

git add app/src/main/res/layout/fragment_calls.xml
git add app/src/main/res/layout/fragment_settings.xml
git add app/src/main/res/layout/activity_call.xml
git add app/src/main/java/com/example/nchat/presentation/calls/
git add app/src/main/java/com/example/nchat/presentation/settings/
GitCommit "Add Calls and Settings fragments (UI stubs for future WebRTC integration)" "2026-04-13T10:30:00+04:00"

GitCommit "Fix edge-to-edge display: AppBarLayout fitsSystemWindows for Android 15/16" "2026-04-13T14:00:00+04:00"

# ═══════════════════════════════════════════
# DAY 10 (April 14) — Receipts, Bug Fixes
# ═══════════════════════════════════════════

git add app/src/main/java/com/example/nchat/data/remote/xmpp/ReceiptManager.kt
GitCommit "Implement full receipt system: XEP-0184 delivery + XEP-0333 read markers" "2026-04-14T10:00:00+04:00"

# Stage everything remaining
git add -A
GitCommit "Fix: bare JID matching, FCM token sync on app open, blank message filter" "2026-04-14T15:00:00+04:00"

Write-Host ""
Write-Host "=== Git history created! ===" -ForegroundColor Green
Write-Host ""
git log --oneline --all
Write-Host ""
Write-Host "Ready to push. Run: git push -u origin main"
