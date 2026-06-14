# Rapsodo Golf Performance Tracker

Android take-home assignment for a Golf Performance Tracker app.

The app displays golf players, performance summaries, player detail analytics, and shot history. Metrics include ball speed, launch angle, carry distance, club type, spin rate, smash factor, consistency, best carry, and fastest ball speed.

The implementation focuses on clean Android architecture, offline-first data flow, reactive UI state, reliable local caching, and a polished mobile experience suitable for reviewing golf performance data.

## Features

* Player list with search and club filtering
* Player detail page with performance summary
* Shot history for each player
* Metrics for ball speed, launch angle, carry distance, club type, spin rate, and smash factor
* Derived analytics for average carry, best carry, fastest ball speed, consistency score, and dominant shot profile
* Offline-first local cache using Room
* Remote sync from MockAPI
* Live connectivity monitoring with cached/offline status handling
* Cached data remains visible when network sync fails
* Automatic refresh flow when connectivity is restored
* UI state handled with ViewModel and StateFlow
* Repository pattern with clear data, domain, and UI boundaries
* Material 3 UI built with Jetpack Compose
* Light and dark mode support with an in-app mode toggle on the home screen
* Splash screen animation using Lottie
* Animated theme toggle for switching between light and dark mode
* Rapsodo branding on app icon, splash screen, app bar, and homepage visual slider
* Player avatars loaded from API `avatarUrl`, with initials fallback when image loading fails
* Local WebP assets used for homepage and marketing visuals only
* Unit tests for domain logic, data mapping, repository behavior, error formatting, and UI state handling

## MockAPI Contract

The app uses this MockAPI base URL:

```txt
https://6a2d62bd2edd4cb330d119ab.mockapi.io/api/v1/
```

Endpoints used:

```txt
GET /players
GET /shots
```

The app does not require a `/players/{id}/shots` endpoint. It fetches players and shots separately, stores both resources into Room, then builds player detail and shot history locally using:

```txt
players.id == shots.playerId
```

## Setup

Open the project root folder in Android Studio.

Make sure this is the folder that contains:

```txt
settings.gradle.kts
build.gradle.kts
gradle.properties
app/
README.md
mockapi-seed.json
```

Then sync and run the app.

## Base URL Configuration

The base URL is configured in:

```txt
app/build.gradle.kts
```

Expected value:

```kotlin
buildConfigField(
    "String",
    "MOCK_API_BASE_URL",
    "\"https://6a2d62bd2edd4cb330d119ab.mockapi.io/api/v1/\""
)
```

The trailing slash is required by Retrofit.

## Data Flow

```txt
MockAPI
  ↓
Retrofit + Moshi
  ↓
Repository refresh
  ↓
Room Database
  ↓
DAO Flow
  ↓
Domain models
  ↓
ViewModel StateFlow
  ↓
Compose UI
```

Room is the app's single source of truth. The UI reads from Room, not directly from the network. When sync succeeds, Room is updated. When sync fails, the latest cached data remains available.

This allows the app to show existing player and shot data even when the device is offline.

## Architecture

```txt
data/
  remote DTOs and Retrofit API
  local Room entities and DAO
  repository implementation
  mappers

domain/
  models
  repository contract
  use cases
  shot metric calculation

ui/
  Compose screens
  ViewModels
  UI models
  reusable components
```

This keeps API models, database models, domain logic, and UI formatting separate.

The project uses Jetpack Compose with StateFlow as the reactive UI layer. This replaces XML DataBinding with a Compose-first approach while still keeping the ViewModel-driven architecture required by the assignment.

## Offline-First Behavior

The app follows an offline-first flow:

```txt
Online + cache empty
  → fetch from MockAPI
  → save into Room
  → render from Room

Online + cache available
  → render cached data first
  → refresh in background
  → update Room when sync succeeds

Offline + cache available
  → continue showing cached Room data

Offline + cache empty
  → show empty/error state and allow retry
```

The app is designed so network failures do not clear the UI. If cached data exists, users can continue browsing the latest successfully fetched player and shot data.

The home screen also reacts to connectivity changes while the app is already running. When internet connectivity is lost after the dashboard is opened, the status changes to cached/offline mode without removing the existing data. When connectivity is restored, the app can refresh again.

## Light and Dark Mode

The app supports both light and dark themes.

Theme mode can be changed from the home screen using the animated mode toggle:

```txt
Mode · Light
Mode · Dark
```

The selected mode is persisted, so the app keeps the user's preference after restart. The player detail page follows the selected theme but does not show another toggle, keeping the detail page focused on player analytics.

## Splash Animation

The splash screen uses Lottie for the animated accent motion and displays the Rapsodo logo as a stable Android drawable resource.

Branding is handled this way:

```txt
rapsodo_logo.png                 → splash logo and app bar logo
rapsodo_splash_logo.json         → Lottie splash accent animation
rapsodo_launcher_foreground_safe → launcher icon foreground
local WebP golf images           → homepage visual slider
avatarUrl from MockAPI           → player avatar
initials fallback                → used when avatar image fails
```

This keeps the official logo stable while still providing a lightweight animation for the splash screen.

## Mock Data

The API seed used for this submission is documented in:

```txt
mockapi-seed.json
```

This file is for documentation and reviewer reference. The app does not read from this JSON file at runtime. Runtime data comes from MockAPI through the configured base URL.

Included sample players:

* Ryan Tan Wei Jie
* Nur Aisyah Rahman
* Daniel Lim Jun Hao
* Arjun Menon
* Sophia Lee Jia Min

The `shots` resource contains performance records linked to players by `playerId`.

## API Mapping

Example shot payload:

```json
{
  "club": "Driver",
  "ballSpeed": 166.4,
  "launchAngle": 12.8,
  "carryDistance": 284.0,
  "spinRate": 2450,
  "smashFactor": 1.48,
  "shotDate": "2026-06-01T09:30:00Z"
}
```

The app maps these fields into domain metrics:

```txt
ballSpeed      → ball speed in mph
launchAngle    → launch angle in degrees
carryDistance  → carry distance in yards
spinRate       → spin rate in rpm
smashFactor    → smash factor
shotDate       → display date and sorting value
```

Some analytics are derived locally from shot data, including:

```txt
average carry
best carry
fastest ball speed
consistency score
dominant shot profile
```

Because the submitted MockAPI shot payload does not include a shot-shape field, the app derives an explainable shot profile from club, speed, carry, launch angle, and spin rate.

## Offline Test

To verify offline-first behavior:

1. Run the app with internet enabled.
2. Wait for the first sync or tap **Sync**.
3. Confirm the player list is loaded.
4. Open a player detail page and confirm shot history appears.
5. Turn off internet while the app is still open.
6. Confirm the home screen status changes to cached/offline mode.
7. Close and reopen the app.
8. Player list and detail should still load from Room cache.
9. Turn internet back on.
10. The app refreshes again when connectivity is available.

If the emulator shows `Connected / No internet access`, fix the emulator network first and verify that the MockAPI URL can be opened from Chrome inside the emulator.

## Tests and Build Verification

Run all debug unit tests:

```bash
./gradlew clean :app:testDebugUnitTest
```

Run the shot metric calculator test specifically:

```bash
./gradlew :app:testDebugUnitTest --tests "*ShotMetricsCalculatorTest"
```

Run the full final verification before submission:

```bash
./gradlew clean :app:testDebugUnitTest :app:assembleDebug
```

The project was verified with the full unit test and debug build command:

```bash
./gradlew clean :app:testDebugUnitTest :app:assembleDebug
```

The final verification completed successfully.

## Unit Test Coverage

The implemented unit tests cover the most important business logic, mapping logic, repository behavior, error handling, and UI state behavior.

Covered areas:

```txt
Shot metric calculation
Average metrics
Average spin-rate rounding
Best carry distance
Fastest ball speed
Empty-shot handling
Single-shot consistency
Zero-carry consistency safety
Bounded consistency score
Consistency behavior for tight and wide carry-distance spread
Dominant shot profile derivation
Dominant shot profile whitespace normalization
Blank shot profile fallback
Deterministic dominant shot profile tie behavior
DTO to entity mapping
Entity to domain mapping
Player summary mapping
Player detail mapping
Shot date parsing
Invalid date fallback
Club name normalization
Shot profile inference from club, speed, carry, launch angle, and spin rate
Network error message formatting
Repository refresh success
Repository refresh failure
Cache preservation on refresh failure
Filtering orphan shots
Replacing stale cache with latest remote snapshot
Search by player name, club, country, and home course
Selected club filtering
Club filter generation
Player detail lookup
Missing player detail handling
Connectivity-driven UI state handling
Silent refresh behavior when connection is restored
Error suppression when cached data is already available
```

Unit test classes:

```txt
ShotMetricsCalculatorTest
GolfMappersTest
SyncErrorFormatterTest
GolfRepositoryImplTest
PlayerListViewModelTest
```

The test suite validates that the app keeps cached data safe, maps API data correctly, computes analytics consistently, formats network errors safely, and updates UI state correctly when connectivity changes.

## Build

Build the debug APK with:

```bash
./gradlew :app:assembleDebug
```

Run a full clean verification with:

```bash
./gradlew clean :app:testDebugUnitTest :app:assembleDebug
```

A successful debug build generates the APK under:

```txt
app/build/outputs/apk/debug/
```

## Submission Checklist

Before submitting:

1. Run the app online and confirm players are loaded from MockAPI.
2. Open at least one player detail page.
3. Confirm shot history and performance metrics are visible.
4. Turn off internet and confirm cached data still appears from Room.
5. Confirm the home screen status changes to cached/offline mode when internet is disconnected.
6. Turn internet back on and confirm the app can refresh again.
7. Confirm search works by player, country, home course, or club.
8. Confirm club filtering works.
9. Confirm light and dark mode can be switched from the home screen.
10. Confirm the player detail screen follows the selected theme.
11. Confirm the splash animation displays correctly.
12. Confirm the Rapsodo logo and launcher icon display correctly.
13. Confirm unit tests complete successfully.
14. Confirm debug build completes successfully.
15. Confirm `mockapi-seed.json` is included for reviewer reference.
16. Add screenshots or a short demo video if submitting through a repository.
17. Submit the GitHub repository link or ZIP file.
