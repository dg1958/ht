# Gamified Habit Tracker

A native Android app for tracking habits with gamification features including points, levels, streaks, and reflection capabilities.

## Features

### 1. Habit Planning
- Create and manage habits with custom names, descriptions, and categories
- Set point values and target days for each habit
- Choose custom colors for visual identification
- Support for different frequencies (daily, weekly, monthly)

### 2. Habit Logging
- Easy logging interface for completing habits
- Track difficulty level for each completion
- Add notes to each log entry
- Visual feedback with streak counters and point displays

### 3. Scoring System
- Base point values for each habit
- Streak bonuses (10% per consecutive day, up to 100%)
- Level progression system based on total points
- Achievement system (placeholder implementation)

### 4. Statistics & Graphs
- Visual graphs showing point accumulation over time
- Multiple time views: Weekly, Monthly, All-Time
- Track current level and total points
- Achievement tracking

### 5. Reflection System
- Log successful habit attempts
- Document challenges and failures
- Track what worked and what didn't
- Record lessons learned
- Mood tracking for each reflection

## Architecture

### Tech Stack
- **Language**: Kotlin
- **Architecture**: MVVM (Model-View-ViewModel)
- **Database**: Room (SQLite)
- **UI**: Material Design Components
- **Navigation**: Navigation Component
- **Charting**: MPAndroidChart
- **Async**: Kotlin Coroutines + LiveData

### Project Structure
```
app/src/main/java/com/habittracker/
├── data/
│   ├── model/          # Data models (Habit, HabitLog, Reflection, Score)
│   ├── dao/            # Database access objects
│   ├── database/       # Room database
│   └── repository/     # Repository pattern implementation
├── ui/
│   ├── habits/         # Habit management screen
│   ├── logging/        # Habit logging screen
│   ├── stats/          # Statistics and graphs screen
│   └── reflection/     # Reflection management screen
├── viewmodel/          # ViewModels for each screen
└── utils/              # Utility classes (ScoringSystem)
```

## Database Schema

### Habit
- id, name, description, frequency, category
- pointValue, targetDays, color
- streak, bestStreak, isActive

### HabitLog
- id, habitId (FK), completedAt
- pointsEarned, notes, difficulty

### Reflection
- id, habitId (FK), reflectionType
- reflectionText, whatWorked, whatDidntWork
- lessonsLearned, mood, createdAt

### Score
- id, date, totalPoints
- habitsCompleted, level, bonus

## Scoring System

### Point Calculation
- Base points defined per habit
- Streak bonus: +10% per consecutive day (max 100%)
- Example: 10 point habit with 5-day streak = 15 points

### Level System
- Level 1: 0-99 points
- Level 2: 100-249 points
- Level 3: 250-499 points
- Level 4: 500-999 points
- Level 5: 1000-1999 points
- Continues with increasing thresholds...

### Achievements (Placeholder)
- Week Warrior (7-day streak)
- Month Master (30-day streak)
- Century Streak (100-day streak)
- Getting Started (10 habits completed)
- Century Club (100 habits completed)
- Habit Legend (1000 habits completed)

## Building the Project

### Prerequisites
- Android Studio Arctic Fox or later
- JDK 17
- Android SDK with API 24+ (Android 7.0+)

### Build Steps
1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Run on emulator or physical device (API 24+)

### Dependencies
- AndroidX Core, AppCompat, Material Design
- Room Database (2.6.0)
- Navigation Component (2.7.5)
- Lifecycle Components (2.6.2)
- Kotlin Coroutines (1.7.3)
- MPAndroidChart (3.1.0)

## Usage

1. **Create a Habit**: Tap the + button on the Habits screen
2. **Log Completion**: Navigate to the Log tab and tap "Log" on any habit
3. **View Progress**: Check the Stats tab for graphs and achievements
4. **Add Reflections**: Use the Reflect tab to journal about your journey

## Future Enhancements

- Push notifications for habit reminders
- Widget support for quick logging
- Social features (friends, challenges)
- Data export/import
- More detailed analytics
- Custom achievement creation
- Habit templates and recommendations
- Dark mode support
- Backup to cloud storage

## License

This project is open source and available for educational purposes.
