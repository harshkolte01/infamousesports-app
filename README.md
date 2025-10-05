# INFAMOUS ESPORTS (Android)

An Android app to manage esports tournaments for the INFAMOUS ESPORTS organization. It supports Google Sign-In, profile setup, team creation and joining, tournament creation and management (admin), registrations (solo and squad), match details, and in-app notifications powered by Firebase Realtime Database.


## Key Features

- Splash + auth routing: If signed in and user profile exists, go straight to Home; otherwise Landing or Username setup.
- Google Sign-In (Firebase Auth). On first sign-in the user chooses a unique username.
- Global dark theme with the following palette:
  - Primary: #FF005C
  - Secondary: #00FFC6
  - Background: #121212
  - Surface/Card: #1E1E1E
  - Text Primary: #FFFFFF
  - Text Secondary: #B3B3B3
  - Error: #FF3B30
- Landing: branded logo, sign-in button, subtle animation (Lottie) and tagline.
- Home: sections for Live, Ongoing, Upcoming, and Completed tournaments (auto-derived from date/time fields). Horizontal cards with banner, name, prize pool, and entry info.
- Tournament detail: full information, registrations progress, contextual actions based on tournament status, and dynamic “MATCH DETAIL: R{round} G{group}” button.
- Registration flow:
  - Solo: prompt to confirm username; assigns slot, group, and round automatically.
  - Squad: select one of the user’s teams; enforces that the team has 4 players before allowing registration.
- Teams: create team (with game selection and code), invite with code, join via code; leader sees crown, can delete team; only a user’s own team(s) are visible to them.
- Profile: view/update username and avatar; email fixed; profile dropdown with conditional Admin entry (only shown for admins).
- Admin Panel:
  - User Update: search by email, view user, change role between gamer/admin.
  - Create Tournament: complete form (name, banner, reg start/end, match start/end, status, entry type + fee, prize pool, total slots, teams per group, auto-calculated groups, game, game type solo/squad).
  - Manage Tournaments: list tournaments, view details.
- In-app notifications: local notifications triggered by Realtime Database listeners (no FCM required). Only targeted users receive their own notifications.


## Tech Stack

- Language: Java (Android)
- UI: AndroidX, Material Components, Lottie
- Auth: Firebase Authentication (Google provider)
- Data: Firebase Realtime Database (Spark plan)
- Images: Glide or Picasso (choose one; Glide recommended)


## Project Structure (high level)

Important activities/classes (under `app/src/main/java/com/infesports/infamousesports`):

- SplashActivity: decides next screen based on auth + DB profile
- LandingActivity: logo + Google Sign-In
- UsernameSetupActivity: unique username creation
- HomeActivity: sections (Live/Ongoing/Upcoming/Completed)
- TournamentActivity, TournamentAdapter, TournamentDetailActivity, TournamentDetailViewActivity
- CreateTournamentActivity, ManageTournamentActivity
- CreateTeamActivity, JoinTeamActivity, MyTeamActivity, TeamInfoActivity
- ProfileActivity, UserUpdateActivity (admin)
- NotificationService, NotificationHelper (local notifications)
- models/: User, Team, Tournament, RegistrationData
- services/: TournamentSchedulerService (if present)

XML layouts and drawables live in `app/src/main/res/`.


## Data Model (Realtime Database)

Paths used by the app (typical):

- users/{uid}
  - username: string
  - emailid: string
  - profileurl: string
  - role: "gamer" | "admin" (default gamer)
  - createdat: server timestamp
- teams/{teamId}
  - code: short invite code
  - name: team name
  - game: BGMI | FREE FIRE | VALORANT
  - leaderId: uid
  - players/{index}: uid or player record
- tournaments/{tournamentId}
  - name, bannerUrl, game, gameType (solo|squad), status
  - regStartAt, regEndAt, matchStartAt, matchEndAt (millis)
  - entryType: free|paid, entryFee
  - prizePool, totalSlots, teamsPerGroup, totalGroups
- tournamentRegistrations/{tournamentId}/registrations/{registrationId}
  - username or teamName
  - slotno (starts at 1)
  - groupno (starts at 1)
  - roundno (default 1)
- notifications/{userId}/{notificationId}
  - title, message, createdAt

Only the intended user has a listener to their own notifications path, so only they see their notifications locally.


## Setup

1) Prerequisites
- Android Studio Jellyfish/Ladybug or newer
- JDK 17+
- A Firebase project (Spark plan is OK)

2) Clone the project
```
 git clone <this-repo>
```
Or open the existing folder in Android Studio: `C:\Users\Lenovo\AndroidStudioProjects\INFAMOUSESPORTS`.

3) Firebase setup (Auth + Realtime Database)
- Create a Firebase project in the Firebase console.
- Add an Android app with the package name: `com.infesports.infamousesports`.
- Add SHA-1 and SHA-256 of your debug keystore (recommended for Google Sign-In).
- Download `google-services.json` and place it at:
  `app/google-services.json`
- Enable Authentication > Sign-in method > Google.
- Create Realtime Database (in your region). For development, you can start with permissive rules and later lock them down.

4) Gradle configuration
- Ensure these in `settings.gradle(.kts)` and top-level `build.gradle(.kts)` have `google()` in repositories.
- In `app/build.gradle(.kts)`, apply the Google services plugin and add Firebase + Google Sign-In dependencies. Example (Kotlin DSL):

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android") version "<match project>" apply false // if using Kotlin anywhere
    id("com.google.gms.google-services")
}

dependencies {
    implementation(platform("com.google.firebase:firebase-bom:33.5.1"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-database")

    implementation("com.google.android.gms:play-services-auth:21.2.0")

    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.cardview:cardview:1.0.0")

    // Animations
    implementation("com.airbnb.android:lottie:6.4.1")

    // Choose ONE image library and update imports accordingly:
    // Glide (recommended)
    implementation("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")
    // Or Picasso
    // implementation("com.squareup.picasso:picasso:2.8")
}
```

If your project uses Java only, remove the Kotlin plugin line. If it’s already present, keep as-is.

5) Assets and logo
- Put your org logo PNG at: `app/src/main/res/drawable/inf_logo.png`.
- Splash and Landing use this drawable directly (not the launcher icon). If you see a green background, check the splash layout and window background theme; ensure it uses the dark background `#121212` and an ImageView with `@drawable/inf_logo`.

6) Sync and run
- In Android Studio: File > Sync Gradle, then Run.
- Or from Windows cmd at project root:

```bat
gradlew.bat clean assembleDebug
```

Install the APK on an emulator/device and test sign-in.


## How It Works

- SplashActivity checks FirebaseAuth.getCurrentUser(). If present, it verifies the user node exists under `users/{uid}`; otherwise it opens UsernameSetupActivity. If not authenticated, it shows LandingActivity.
- LandingActivity shows your logo and “Sign in with Google” button. After auth succeeds, the app checks the user node and if missing, takes the user to UsernameSetupActivity where they choose a unique username (lower/uppercase letters and digits, no spaces; uniqueness enforced in Realtime DB).
- NotificationService attaches a single listener to `notifications/{uid}` and shows a local notification for new entries. Admin actions (like tournament created) write fan-out notifications per user so only the intended recipients get a notification.
- Team creation emits an invite code; joining by code updates the team node and creates a notification for the team leader.
- Tournament creation stores date/time fields as epoch millis; HomeActivity derives the section (Live/Ongoing/Upcoming/Completed) based on the current time.
- Registration assigns slot, group, and round deterministically based on counts and configured `teamsPerGroup` and `totalGroups`.
- Admin-only UI is gated by the user’s role; the Admin dropdown is hidden for gamers and admin-only activities perform a runtime guard.


## Common Troubleshooting

- Android resource linking failed: “The entity name must immediately follow the ‘&’ …”
  - Replace `&` with `&amp;` in XML attributes/text (e.g., in `activity_create_tournament.xml` lines reported by the build).

- ActivityNotFoundException when opening an Activity
  - Declare the activity in `AndroidManifest.xml` and ensure the package/class name matches. Example:
    ```xml
    <activity android:name=".ManageTournamentActivity" />
    ```

- Cannot resolve symbol: GoogleSignIn / GoogleSignInClient / getSignInIntent
  - Add `implementation("com.google.android.gms:play-services-auth:21.2.0")` and sync.

- Cannot resolve symbol: FirebaseDatabase
  - Add `implementation("com.google.firebase:firebase-database")` and apply the Google services plugin.

- Image loading errors (Glide/Picasso)
  - If using Glide: imports should be `com.bumptech.glide.Glide` and a Glide dependency must be added. If using Picasso: add `com.squareup.picasso:picasso:2.8` and use `Picasso.get().load(url).into(imageView)`.

- Logo not showing or wrong background in Splash
  - Confirm `inf_logo.png` exists under `res/drawable/` and your splash layout/theme uses the dark background. Avoid using the launcher icon in splash.

- Admin options visible to gamers
  - Check both: 1) dropdown visibility bound to `user.role == admin`, 2) in admin activities, enforce a runtime check and `finish()` if role != admin.

- Multiple duplicate notifications
  - Ensure only one ValueEventListener is attached per user notifications path (e.g., start in `onStart()` and remove in `onStop()` or use a singleton service). Write exactly one notification per event.


## Security and Rules (brief)

Start with stricter rules where possible. For development you may temporarily allow read/write for your own UID only. Example sketch (not production-ready):

```json
{
  "rules": {
    "users": {
      "$uid": { ".read": "$uid === auth.uid", ".write": "$uid === auth.uid" }
    },
    "teams": { ".read": "auth != null", ".write": "auth != null" },
    "tournaments": { ".read": true, ".write": "root.child('users').child(auth.uid).child('role').val() === 'admin'" },
    "tournamentRegistrations": { ".read": "auth != null", ".write": "auth != null" },
    "notifications": {
      "$uid": { ".read": "$uid === auth.uid", ".write": "$uid === auth.uid" }
    }
  }
}
```
Adjust to your exact data model and flows before production.


## Contributing

- Use feature branches and pull requests.
- Add/adjust unit tests where public behavior changes.
- Keep UI consistent with the dark theme palette above.


## License

Copyright © INFAMOUS ESPORTS. All rights reserved.

