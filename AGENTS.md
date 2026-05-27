# VibeTrack – Agents Guide & Blueprint

## Developer Commands

```powershell
./gradlew build                 # full build
./gradlew test                  # unit tests (host JVM)
./gradlew connectedAndroidTest  # instrumented tests (emulator/device)
./gradlew :app:installDebug     # install on connected device
```

Use the Gradle wrapper (`gradlew` / `gradlew.bat`), never a system Gradle.

## Project Anatomy

- Single module (`:app`), **pure Java** (no Kotlin), minSdk 24, targetSdk 36, compileSdk 36.
- Package: `com.vibetrack.app` (source code), `applicationId = "com.example.vibetrack"` (for Firebase).
- Android Gradle Plugin 9.0.1, Gradle 9.2.1, Java 11 source/target.
- Version catalog at `gradle/libs.versions.toml` — add new deps there, not inline.

## Auth Flow

- `LoginActivity` is the launcher. If `FirebaseUser` exists in `onStart()`, skip to `MainActivity`.
- `RegisterActivity` creates account via `FirebaseAuth.createUserWithEmailAndPassword` and saves display name.
- Both use `FLAG_ACTIVITY_CLEAR_TASK | FLAG_ACTIVITY_NEW_TASK` when navigating to `MainActivity`.
- **Google Sign-In:** Sudah diimplementasikan di `LoginActivity` dan `RegisterActivity` menggunakan `GoogleSignInClient`.
- `app/google-services.json` is required. The `google-services` plugin reads it at build time.

## Firebase

- Firebase BOM (`libs.firebase.bom`) controls analytics, auth, firestore, messaging versions.
- Auth: Email/Password & Google Sign-In (Implemented).
- Storage: Digunakan untuk menyimpan foto profil pengguna (`avatars/{uid}.jpg`).
- Firestore collections:
  - `users`: `{ uid, name, photoUrl, bio, createdAt }`
  - `daily_logs`: `{ id, userId, dateString, moodEmoji, energyLevel, tags, notes, timestamp }`
    Query index on `userId` + `timestamp`.

## UI Style

- **Palette:** Mindful Lavender — Primary `#7B61FF`, Background `#F8F9FA`, Card `#FFFFFF`, Text `#212529`.
- **Shapes:** Rounded corners (`cardCornerRadius="16dp"` on `MaterialCardView`, `app:cornerRadius="12dp"` on buttons).
- **Components:** `MaterialCardView` for cards, `TextInputLayout` + `TextInputEditText` for inputs, `MaterialButton` for actions.
- **Theme:** `Theme.Material3.DayNight.NoActionBar` with `EdgeToEdge` enabled.

## Architecture

- **Arsitektur:** MVVM (Model-View-ViewModel).
- **Update Data:** Menggunakan `addSnapshotListener` untuk sinkronisasi data real-time antar Fragment.
- **Aturan Input Harian:** 1 log per hari kalender (validasi via `dateString` YYYY-MM-DD).
- **Quick Log button in Navbar:** `+` jika belum input hari ini, `Pensil` jika sudah (navigasi ke form edit).
- **5 halaman utama** via Bottom Navigation: Home, Insights, Quick Log, Riwayat, Profil.

## Directory & File Structure (MVVM Pattern)
... (tetap sama sesuai struktur sebelumnya)
