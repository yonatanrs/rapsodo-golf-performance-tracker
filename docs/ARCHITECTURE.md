# Architecture and Design Decisions

## Objective

Rapsodo Golf Performance Tracker is built as an offline-first Android application for viewing golf players, shot history, and performance metrics.

The implementation focuses on:

```txt
Clean architecture
Offline-first data access
Reactive UI state
Repository pattern
Single Source of Truth
Maintainable Kotlin code
Testable domain and data logic
```

## Layered Architecture

```txt
app
└── com.yonatan.rapsodogolf
    ├── core
    │   ├── DispatcherProvider
    │   ├── SyncResult
    │   ├── SyncErrorFormatter
    │   └── network/NetworkMonitor
    ├── data
    │   ├── local/Room database, DAO, entities
    │   ├── remote/Retrofit API and DTOs
    │   ├── mapper/DTO-Entity-Domain mappers
    │   └── repository/GolfRepositoryImpl
    ├── domain
    │   ├── model/Domain models
    │   ├── repository/GolfRepository contract
    │   ├── usecase/Use cases
    │   └── metrics/ShotMetricsCalculator
    ├── di/Hilt modules
    └── ui
        ├── Compose screens
        ├── ViewModels
        ├── UI models
        ├── reusable components
        └── theme
```

## Architecture Style

The project follows MVVM with Repository Pattern.

```txt
Compose UI
  ↓
ViewModel
  ↓
UseCase
  ↓
Repository Contract
  ↓
Repository Implementation
  ↓
Room / Retrofit
```

The UI layer depends on ViewModels. ViewModels depend on use cases. Use cases depend on repository contracts. The data layer implements repository contracts and handles Room and Retrofit.

This keeps UI logic, business logic, and data access separated.

## Data Flow

The app uses unidirectional data flow.

```txt
User Action
   ↓
ViewModel
   ↓
UseCase
   ↓
Repository
   ↓             ↘
Room Flow   Retrofit Sync
   ↓             ↙
Domain Model
   ↓
UI State
   ↓
Compose UI
```

Flow details:

1. UI sends user events to the ViewModel.
2. ViewModel updates local UI state and calls use cases.
3. Use cases call the repository contract.
4. Repository refreshes remote data when needed.
5. Remote data is mapped and saved into Room.
6. Room emits observable Flow data.
7. Repository maps Room entities into domain models.
8. ViewModel maps domain models into UI state.
9. Compose renders immutable UI state.

## Offline-First Strategy

Room is the app's Single Source of Truth.

```txt
Network data updates Room.
UI reads from Room.
Cached data remains visible when sync fails.
```

The app follows this behavior:

```txt
Online + empty cache
  → Fetch from MockAPI
  → Save into Room
  → Render from Room

Online + existing cache
  → Render cached data first
  → Refresh in background
  → Update Room on success

Offline + existing cache
  → Continue rendering cached data

Offline + empty cache
  → Show empty/error state and allow retry
```

This design keeps the app usable when the device has unstable or unavailable connectivity.

## Connectivity Handling

`NetworkMonitor` observes connectivity changes while the app is running.

The player list screen reacts to connectivity changes through ViewModel state:

```txt
Internet available
  → show live status
  → allow refresh

Internet disconnected
  → show cached/offline status
  → keep cached data visible

Internet restored
  → update status
  → trigger silent refresh
```

This allows the home screen status to update when the user loses internet after the dashboard is already open.

## API Contract

Base URL:

```txt
https://6a2d62bd2edd4cb330d119ab.mockapi.io/api/v1/
```

Resources:

```txt
GET /players
GET /shots
```

The app intentionally does not require:

```txt
GET /players/{id}/shots
```

Instead, it loads all players and shots, stores them locally, and joins them through Room using:

```txt
players.id == shots.playerId
```

This makes player detail and shot history available offline after the first successful sync.

## Relationship Validation

Before writing remote data into Room, the repository validates player-shot relationships.

```txt
Fetched players
Fetched shots
Valid player ids
Filter shots by valid player ids
Persist players and valid shots
```

Shots with a missing player relationship are ignored. This prevents orphan data from entering the local cache.

## Key Classes

| Class                        | Responsibility                                                                       |
| ---------------------------- | ------------------------------------------------------------------------------------ |
| `GolfApiService`             | Defines REST endpoints for players and shots                                         |
| `PlayerDto`, `ShotDto`       | Match MockAPI payload field names                                                    |
| `GolfMappers`                | Normalizes clubs, converts dates, infers shot profile, maps DTO/entity/domain models |
| `GolfDao`                    | Provides local persistence and observable Room queries                               |
| `GolfRepository`             | Domain contract for player list, player detail, club filters, and refresh            |
| `GolfRepositoryImpl`         | Handles sync orchestration, relationship validation, and Room writes                 |
| `ObservePlayersUseCase`      | Exposes filtered player summaries                                                    |
| `ObservePlayerDetailUseCase` | Exposes selected player detail and shot analytics                                    |
| `ObserveClubFiltersUseCase`  | Exposes distinct club filters                                                        |
| `RefreshGolfDataUseCase`     | Runs explicit sync operation                                                         |
| `NetworkMonitor`             | Emits connectivity status changes                                                    |
| `PlayerListViewModel`        | Handles search, filtering, sync, connectivity, and list screen state                 |
| `PlayerDetailViewModel`      | Handles player detail state and refresh                                              |
| `ShotMetricsCalculator`      | Calculates reusable golf performance metrics                                         |
| `SyncErrorFormatter`         | Converts technical errors into user-safe messages                                    |

## Domain Metrics

The domain layer contains reusable shot metric logic.

Calculated metrics include:

```txt
average ball speed
average carry distance
average launch angle
average spin rate
best carry distance
fastest ball speed
consistency score
dominant shot profile
```

The metric calculator is pure Kotlin, so it can be tested without Android framework dependencies.

## Shot Profile Strategy

The MockAPI shot payload does not include a dedicated `shotShape` field.

The app derives an explainable profile locally:

```txt
Driver + high ball speed      → Power drive
Wood + long carry             → Long carry
Hybrid                        → Controlled hybrid
Wedge + high spin             → High-spin wedge
Iron + high launch angle      → Precision iron
Fallback                      → Balanced strike
```

This keeps the API simple while still providing useful golf-performance labeling in the UI.

## UI/UX Design

The UI uses a performance-analytics style suitable for a sports tracking app.

Design choices:

```txt
Card-based layout
Clear metric hierarchy
Readable labels and units
Search and club filters
Offline/cached status messaging
Light and dark theme support
Animated splash screen
Animated light/dark mode toggle
Homepage visual slider
Remote avatar with initials fallback
```

The player list focuses on quick discovery and filtering. The player detail screen focuses on performance summary, shot history, and derived metrics.

## Theme Strategy

The app supports both light and dark themes.

The mode toggle is available on the home screen:

```txt
Mode · Light
Mode · Dark
```

The selected mode is persisted and applied across the app. The player detail screen follows the selected theme but does not show another toggle, keeping the detail view focused on analytics.

## Visual Asset Strategy

Visual assets are handled in a controlled way.

```txt
rapsodo_logo.png                 → splash logo and app bar logo
rapsodo_splash_logo.json         → Lottie splash accent animation
rapsodo_launcher_foreground_safe → launcher icon foreground
local WebP golf images           → homepage visual slider
avatarUrl from MockAPI           → player avatar
initials fallback                → used when avatar image fails
```

The app does not depend on remote player images to remain visually usable. If `avatarUrl` is blank or image loading fails, initials are displayed.

## Error Handling

Network and sync errors are converted into user-safe messages through `SyncErrorFormatter`.

Examples:

```txt
UnknownHostException      → offline or remote service unreachable message
SocketTimeoutException    → timeout message
IOException               → network connection message
Unknown exception         → generic refresh message
```

When cached data already exists, sync errors do not clear the UI. The user can continue browsing cached data.

## Dependency Injection

The app uses Hilt for dependency injection.

Injected dependencies include:

```txt
Retrofit API service
Room database
DAO
Repository implementation
Use cases
DispatcherProvider
NetworkMonitor
```

This keeps construction logic outside feature classes and makes dependencies easier to replace in tests.

## Testability

The project includes unit tests for domain logic, mapping logic, repository behavior, error formatting, and UI state behavior.

Unit test classes:

```txt
ShotMetricsCalculatorTest
GolfMappersTest
SyncErrorFormatterTest
GolfRepositoryImplTest
PlayerListViewModelTest
```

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
Shot profile inference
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

The full unit test and debug build verification can be run with:

```bash
./gradlew clean :app:testDebugUnitTest :app:assembleDebug
```

## Future Improvements

Given more time, these improvements can be added:

```txt
Paging 3 for large shot history
WorkManager periodic sync
Room migrations with schema history
Screenshot tests for Compose UI
A chart screen for carry-distance trend
More advanced performance visualization
Multi-module split: core, data, domain, feature-player-list, feature-player-detail
```
