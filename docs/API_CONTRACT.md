# MockAPI Contract

This document describes the MockAPI contract used by the Rapsodo Golf Performance Tracker app.

## Base URL

```txt
https://6a2d62bd2edd4cb330d119ab.mockapi.io/api/v1/
```

The trailing slash is required by Retrofit.

## Endpoints

```txt
GET /players
GET /shots
```

The app does not require a `/players/{id}/shots` endpoint. Players and shots are fetched separately, persisted into Room, and joined locally using the player-shot relationship.

## Player Payload

Example player response:

```json
{
  "createdAt": "2026-06-13T09:00:00.000Z",
  "name": "Ryan Tan Wei Jie",
  "avatarUrl": "",
  "club": "Driver",
  "handicap": 4,
  "country": "Singapore",
  "homeCourse": "Marina Bay Golf Course",
  "updatedAt": 1781352000000,
  "id": "1"
}
```

## Player Field Mapping

```txt
id          → player id
name        → player display name
avatarUrl   → remote player image URL
club        → primary club / club category
handicap    → player handicap
country     → player country
homeCourse  → player home course
updatedAt   → last updated timestamp
```

`createdAt` is part of the MockAPI payload, but it is not required for the app's current domain model.

## Shot Payload

Example shot response:

```json
{
  "id": "1",
  "createdAt": "2026-06-13T10:00:00.000Z",
  "playerId": "1",
  "club": "Driver",
  "ballSpeed": 166.4,
  "launchAngle": 12.8,
  "carryDistance": 284.0,
  "spinRate": 2450,
  "smashFactor": 1.48,
  "shotDate": "2026-06-01T09:30:00Z"
}
```

## Shot Field Mapping

```txt
id             → shot id
playerId       → related player id
club           → club used for the shot
ballSpeed      → ball speed in mph
launchAngle    → launch angle in degrees
carryDistance  → carry distance in yards
spinRate       → spin rate in rpm
smashFactor    → smash factor
shotDate       → shot timestamp used for sorting and display
```

`createdAt` is part of the MockAPI payload, but `shotDate` is used as the shot event timestamp in the app.

## Relationship

```txt
players.id == shots.playerId
```

The repository validates this relationship before persisting remote data into Room.

Shots with a `playerId` that does not exist in the fetched player list are filtered out before saving. This prevents orphan shot records from appearing in player detail screens.

## Local Persistence Contract

The app stores remote data into Room using local entities:

```txt
PlayerDto → PlayerEntity
ShotDto   → ShotEntity
```

Room is the single source of truth for UI data. The UI does not render directly from network DTOs.

## Data Normalization

During mapping, the app normalizes remote values before persisting or rendering them.

```txt
club       → trimmed and title-cased
name       → trimmed
country    → trimmed
homeCourse → trimmed
avatarUrl  → trimmed
shotDate   → parsed into epoch milliseconds
```

Example:

```txt
" driver "       → "Driver"
"  pga driver  " → "PGA Driver"
"  fairway wood" → "Fairway Wood"
```

## Date Handling

`shotDate` is parsed using ISO-8601 format.

Example:

```txt
2026-06-01T09:30:00Z
```

If the date is invalid, the app safely falls back to:

```txt
0L
```

This prevents malformed remote data from crashing the app.

## Shot Profile Derivation

The MockAPI shot payload does not include a dedicated `shotShape` field.

To keep the API contract simple, the app derives a readable shot profile locally using club, ball speed, carry distance, launch angle, and spin rate.

Examples:

```txt
Driver + high ball speed      → Power drive
Wood + long carry             → Long carry
Hybrid                        → Controlled hybrid
Wedge + high spin             → High-spin wedge
Iron + high launch angle      → Precision iron
Fallback                      → Balanced strike
```

This derived value is used for display and analytics only. It does not add any hidden API requirement.

## Offline Behavior

The remote API is used only for synchronization.

After a successful sync:

```txt
MockAPI → Repository → Room → Flow → ViewModel → Compose UI
```

When the device is offline, the app continues to display the latest successfully cached Room data.

When connectivity is restored, the app can refresh data again and update the local cache.
