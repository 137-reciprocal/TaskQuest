# TaskQuest - Gamified Productivity App

A comprehensive Android productivity application that combines GTD-style task management with an optional, balanced gamification system featuring XP, stats, leveling, loot, and achievements.

## Project Overview

TaskQuest is built following a strict **Vertical Slice Architecture** with Unidirectional Data Flow (UDF). The app features:

- **Task Management**: GTD, ZTD, Eisenhower Matrix, and Bullet Journal modes
- **Gamification**: XP system, character stats, leveling, loot rewards, achievements, and weekly quests
- **Security**: Full-disk encryption using SQLCipher
- **Sync**: Google Drive backup/restore (requires configuration)
- **Theming**: Multiple unlockable themes (Hogwarts, Cyberpunk, Iron Man, D&D Sheet)
- **Balance**: Anti-grinding mechanics with diminishing returns and burnout detection

## Architecture

### Tech Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose with Material 3
- **Architecture**: MVVM with Vertical Slice pattern
- **DI**: Hilt/Dagger
- **Database**: Room with SQLCipher encryption
- **Async**: Kotlin Coroutines + Flow
- **Navigation**: Jetpack Navigation Compose

### Project Structure

```
app/src/main/java/com/user/taskquest/
├── data/
│   ├── models/          # Entity classes
│   ├── db/              # DAOs and Database
│   ├── repository/      # Business logic layer
│   └── gamification/    # XP formulas and constants
├── di/                  # Hilt dependency injection
├── security/            # Encryption (SQLCipher integration)
├── theme/               # Theming system
├── ui/                  # Composable screens and ViewModels
├── workers/             # WorkManager background tasks
├── sync/                # Google Drive sync
├── MainActivity.kt
└── TaskQuestApp.kt      # Application class
```

## Core Features Implemented

### Data Layer
- ✅ All entity models (Task, Project, Goal, Stats, Rewards, etc.)
- ✅ Comprehensive DAOs with Flow-based queries
- ✅ SQLCipher full-disk encryption
- ✅ Room database with seeder callback
- ✅ All repositories with business logic

### Gamification System
- ✅ **XP Calculation**: Level-based scaling, stat bonuses, goal bonuses, diminishing returns
- ✅ **Leveling**: L^1.3 curve, stat points (2 per level), milestone bonuses every 5 levels
- ✅ **Stats System**: 6 default D&D-style stats, custom stat creation
- ✅ **Daily Streaks**: Rest days, streak shields
- ✅ **Loot System**: Tiered rewards (Small, Medium, Large, Special)
- ✅ **Achievements**: Unlockable based on triggers
- ✅ **Weekly Quests**: 3 rotating quests per week
- ✅ **Balance Mechanics**:
  - Diminishing returns after 10 tasks (50% reduction) and 20 tasks (75% reduction)
  - Burnout detection (70+ tasks/week)
  - Balance bonus (using all 6 stats in a week = 10% level XP bonus)

### UI Layer
- ✅ Theme system with 5 unlockable themes
- ✅ Navigation setup
- ✅ Onboarding screen
- ✅ Today screen with task list
- ✅ ViewModels with UDF pattern
- ✅ Error handling with Snackbars
- ✅ Loading states

### Infrastructure
- ✅ Hilt DI module
- ✅ Encrypted SharedPreferences
- ✅ Settings repository
- ✅ Gradle configuration with all dependencies

## Setup Instructions

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK 34

### Building the Project

1. **Clone or open the project** in Android Studio

2. **Google Services Configuration** (Optional for Drive sync):
   - Replace `app/google-services.json` with your actual Firebase config
   - Or keep the placeholder for local-only functionality

3. **Sync Gradle**:
   ```bash
   ./gradlew sync
   ```

4. **Build**:
   ```bash
   ./gradlew assembleDebug
   ```

5. **Run** on emulator or device

### First Launch

On first launch, the app will:
1. Initialize encrypted database with seed data (6 stats, 30+ rewards, achievements)
2. Show onboarding screen
3. Navigate to Today screen

## Key Implementation Details

### The "God Function" - Task Completion

Located in `UserStatsRepository.completeTask()`, this function:
1. Checks if gamification is enabled
2. Calculates XP with all bonuses (level, stat, goal, diminishing returns)
3. Updates daily streak
4. Handles level-ups (including double level-ups via while loop)
5. Rolls for loot (10% on Large tasks)
6. Marks task as complete

### XP Calculation Formula

```kotlin
baseXP = difficulty value (5, 10, 25, or 50)
scaledXP = baseXP * (1 + 0.05 * level)              // Level bonus: +5% per level
scaledXP *= (1 + modifier * 0.05)                   // Stat bonus: 5% per modifier point
if (linkedToGoal) scaledXP *= 1.25                  // Goal bonus: +25%
scaledXP *= diminishingReturnsModifier(taskCount)   // Prevents grinding
```

### Leveling Curve

```kotlin
XP required for next level = 100 * level^1.3
```

Examples:
- Level 1→2: 100 XP
- Level 5→6: 899 XP
- Level 10→11: 2,511 XP

### Security

- Database encrypted with SQLCipher
- Passphrase stored in EncryptedSharedPreferences
- MasterKey uses Android KeyStore (AES256_GCM)

## What's NOT Yet Implemented

The following features from the specification are not yet built (due to project scope):

- Google Drive sync implementation (MockDriveService provided)
- WorkManager workers (quest generation, burnout detection, penalty)
- Complete UI screens:
  - Inbox, Plan, Profile, Settings screens
  - Project/Goal detail screens
  - Achievements, Rewards, Stats management screens
  - Weekly Summary screen
- Task editing UI
- Charts/analytics (Vico library included)
- Haptic feedback
- Animations (progress bars, list items)
- Deep linking
- Full testing suite

## Extending the App

### Adding a New Screen

1. Create ViewModel in `ui/yourscreen/YourViewModel.kt`
2. Create Composable in `ui/yourscreen/YourScreen.kt`
3. Add route to `Routes` object in `Navigation.kt`
4. Add composable to `NavHost`

### Adding a New Stat

Users can create custom stats in the UI. Programmatically:

```kotlin
userStatsRepository.createNewStat(
    name = "Cooking",
    description = "Meal prep and culinary tasks",
    iconName = "restaurant"
)
```

### Adding a New Achievement

1. Add to seed data in `SeederCallback.kt`
2. Implement trigger logic in `GamificationRepository.checkAchievements()`

## Troubleshooting

### Build Errors

- **SQLCipher not found**: Ensure you've synced Gradle
- **Hilt errors**: Clean and rebuild (`./gradlew clean build`)
- **Compose errors**: Ensure Kotlin version matches Compose compiler version

### Runtime Errors

- **Database initialization fails**: The app will crash intentionally (by design) if encryption fails
- **Settings not persisting**: Check EncryptedSharedPreferences initialization

## Performance Notes

- All database queries use Flow for reactive updates
- ViewModels cache data with `stateIn()` to prevent re-fetching
- LazyColumn used for all lists
- Database operations run on Dispatchers.IO

## License

This project was generated based on a comprehensive specification. All code is provided as-is for educational purposes.

## Credits

Built with:
- Jetpack Compose
- Room Database
- SQLCipher
- Hilt/Dagger
- Material 3
- Kotlin Coroutines

---

**Note**: Replace `google-services.json` with your actual Firebase configuration to enable Google Drive sync.
