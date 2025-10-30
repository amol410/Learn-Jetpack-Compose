# Learn Jetpack Compose - Architecture Guide
### A Beginner's Guide to Understanding This Android App

---

## 📱 What This App Does

A quiz application where users can:
- Take multiple-choice quizzes on Jetpack Compose topics
- Use a timer for timed quizzes
- View results with explanations
- Track their history and statistics
- Resume incomplete quizzes
- Export quiz history

---

## 🏗️ Architecture Overview

This app uses **Clean Architecture** with **MVVM** pattern:

```
┌─────────────────────────────────────────────────────────┐
│                   PRESENTATION LAYER                     │
│  (UI Screens, ViewModels - What users see & interact)   │
│                                                          │
│  MainActivity.kt → QuizSelectionScreen → QuizViewModel   │
└────────────────────────┬─────────────────────────────────┘
                         │
                         ↓
┌─────────────────────────────────────────────────────────┐
│                     DOMAIN LAYER                         │
│     (Business Logic, Models - Core app rules)            │
│                                                          │
│        Models.kt ← → QuizRepository (interface)          │
└────────────────────────┬─────────────────────────────────┘
                         │
                         ↓
┌─────────────────────────────────────────────────────────┐
│                      DATA LAYER                          │
│  (Database, Repository Implementation - Data storage)    │
│                                                          │
│    QuizDatabase → DAOs → Entities → RepositoryImpl       │
└─────────────────────────────────────────────────────────┘
```

**Why this structure?**
- **Separation of Concerns**: Each layer has one job
- **Testability**: Easy to test each part independently
- **Maintainability**: Changes in one layer don't break others
- **Reusability**: Domain layer is framework-independent

---

## 📂 File-by-File Breakdown

### 🎯 ROOT LEVEL FILES

#### **MainActivity.kt** - The Entry Point
**Purpose:** The main activity that hosts the entire app

**What it does:**
1. **Creates the app window** when you launch the app
2. **Initializes dependency injection** (AppModule)
3. **Sets up the theme** (JetpackTheme)
4. **Hosts QuizApp composable** - the main navigation hub

**Key Code:**
```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    AppModule.initialize(applicationContext)  // Step 1: Setup dependencies
    enableEdgeToEdge()                        // Step 2: Modern UI
    setContent {                              // Step 3: Set UI content
        JetpackTheme {                        // Step 4: Apply theme
            QuizApp()                         // Step 5: Launch app
        }
    }
}
```

**Also contains:**
- `QuizApp()` - Main navigation composable that manages:
  - Screen navigation (Quiz Selection → Timer → Quiz → Results)
  - Bottom navigation bar (Quizzes, History, Statistics)
  - ViewModels initialization
  - State management (which screen, which quiz, answers)

- `Screen` enum - Defines all app screens
- `BottomNavItem` enum - Defines bottom navigation items
- `ExitConfirmationDialog()` - Shows exit warning dialog

**Think of it as:** The stage manager that coordinates all scenes (screens) of a play

---

#### **AppModule.kt** - Dependency Container
**Purpose:** Central place to create and provide all dependencies

**What it does:**
- Creates the database instance (only once)
- Creates the repository instance
- Provides ViewModels to screens

**Why it exists:**
Without AppModule, every screen would create its own database instance, causing:
- Multiple database connections (inefficient)
- Data inconsistency
- Memory waste

**How it works:**
```kotlin
AppModule.initialize(context)           // Called once in MainActivity
val viewModel = AppModule.provideQuizViewModel()  // Called when needed
```

**Think of it as:** A factory that produces all the tools (database, repository, ViewModels) the app needs

---

#### **QuestionData.kt** - Quiz Content
**Purpose:** Contains all quiz questions and answers

**What it does:**
- Defines `Question` data class (question text, options, correct answer, explanation)
- Defines `Quiz` data class (title, list of questions)
- `DataProvider` object contains 5 quizzes with 10 questions each:
  1. Jetpack Compose Basics
  2. Compose Layouts & Modifiers
  3. Compose State & Events
  4. Compose Navigation & UI
  5. Advanced Compose

**Example Question:**
```kotlin
Question(
    "What is the main building block for UI in Jetpack Compose?",
    listOf("View", "Activity", "Composable", "XML"),
    2,  // Index of correct answer (Composable)
    "A 'Composable' is a function that describes a part of your UI."
)
```

**Think of it as:** The question bank for an exam

---

### 🎨 PRESENTATION LAYER (UI & Logic)

#### **presentation/screens/** - UI Screens

##### **QuizSelectionScreen.kt**
**Purpose:** Home screen showing available quizzes

**What it does:**
- Displays list of all quizzes
- Shows "Resume" button if user has unfinished quiz
- Offers "Start with Timer" or "Start without Timer" options
- Navigates to timer settings or quiz screen

**User Flow:**
```
User opens app → Sees quiz list → Clicks quiz → Chooses timer → Starts
```

---

##### **TimerSettingsScreen.kt**
**Purpose:** Let user choose quiz duration

**What it does:**
- Shows time options (5, 10, 15, 20, 30 minutes)
- Saves selected duration
- Navigates to quiz screen

---

##### **QuizInProgressScreen.kt** - The Quiz Screen
**Purpose:** The actual quiz-taking screen

**What it does:**
1. **Displays current question** with 4 multiple-choice options
2. **Shows progress bar** (Question 3 of 10)
3. **Manages timer countdown** if enabled
4. **Auto-saves progress** every 2 seconds (so user can resume)
5. **Handles navigation** between questions (Previous/Next)
6. **Validates selection** (Next button disabled until option selected)
7. **Finishes quiz** and calculates time taken

**Key Features:**
```kotlin
// Timer countdown
LaunchedEffect(timerEnabled, timeRemaining) {
    if (timerEnabled && timeRemaining > 0) {
        delay(1000)  // Wait 1 second
        timeRemaining--  // Decrease timer
        if (timeRemaining == 0) {
            onQuizFinished(answers, timeTaken)  // Time's up!
        }
    }
}

// Auto-save state
LaunchedEffect(currentQuestionIndex, answers) {
    delay(2000)  // Every 2 seconds
    viewModel.saveQuizState(state)  // Save progress
}
```

**Think of it as:** The exam room where you answer questions

---

##### **QuizResultScreen.kt**
**Purpose:** Show quiz results with detailed feedback

**What it does:**
1. **Calculates score** and percentage
2. **Shows congratulatory message** based on performance:
   - 90%+ : "Excellent! 🎉"
   - 70-89%: "Great Job! 👍"
   - 50-69%: "Good Effort! 💪"
   - <50%: "Keep Practicing! 📚"
3. **Displays visual score** (circular badge with percentage)
4. **Shows answer review** for each question:
   - ✓ Green for correct answers
   - ✗ Red for wrong answers
   - Gray for unanswered
   - Shows explanation for learning
5. **Back to quiz selection** button

**Think of it as:** The report card with detailed feedback

---

##### **HistoryScreen.kt**
**Purpose:** Shows all past quiz attempts

**What it does:**
- Displays list of all completed quizzes
- Shows date, score, percentage for each attempt
- Allows filtering by date, quiz type, score range
- Allows exporting history to CSV
- Clicking an attempt opens detail screen

**Example Entry:**
```
Jetpack Compose Basics
March 15, 2024 - 2:30 PM
Score: 8/10 (80%)
```

---

##### **HistoryDetailScreen.kt**
**Purpose:** Shows detailed view of a single quiz attempt

**What it does:**
- Shows all questions from that attempt
- Shows what user answered vs correct answer
- Color-coded: green (correct), red (wrong), gray (unanswered)
- Shows explanations
- Display time taken

---

##### **StatisticsScreen.kt**
**Purpose:** Analytics dashboard

**What it does:**
1. **Overall Stats:**
   - Total quizzes taken
   - Average score
   - Best score

2. **Quiz-wise Performance:**
   - Bar chart showing performance per quiz type

3. **Most Wrong Questions:**
   - List of questions user gets wrong most often

4. **Improvement Graph:**
   - Line chart showing score trend over time

**Think of it as:** Your progress report dashboard

---

#### **presentation/viewmodel/** - State Management

##### **QuizViewModel.kt**
**Purpose:** Manages quiz state and business logic

**What it does:**
1. **Manages quiz state** (which question, answers, time)
2. **Saves quiz state** to database (for resume feature)
3. **Loads quiz state** when resuming
4. **Deletes quiz state** after completion
5. **Saves quiz attempt** to history
6. **Checks if quizzes have resume states**

**Key States:**
```kotlin
sealed class QuizUiState {
    object Idle : QuizUiState()           // Initial state
    object Loading : QuizUiState()        // Loading saved state
    data class StateLoaded(state) : QuizUiState()  // State loaded
    data class Error(message) : QuizUiState()      // Error occurred
}
```

**Why ViewModel?**
- Survives screen rotation
- Separates UI from business logic
- Manages coroutines lifecycle safely

**Think of it as:** The quiz coordinator that manages everything happening during a quiz

---

##### **HistoryViewModel.kt**
**Purpose:** Manages quiz history

**What it does:**
- Loads all quiz attempts from database
- Filters history by date, quiz, score
- Deletes attempts
- Exports history to CSV
- Provides data to HistoryScreen and HistoryDetailScreen

---

##### **StatisticsViewModel.kt**
**Purpose:** Manages statistics and analytics

**What it does:**
- Calculates total attempts, average score, best score
- Groups performance by quiz type
- Identifies most wrong questions
- Generates improvement trend data
- Refreshes stats when new quiz completed

---

#### **presentation/components/** - Reusable UI Components

##### **Chart.kt**
**Purpose:** Custom chart composables

**What it does:**
- `BarChart()` - For quiz-wise performance
- `LineChart()` - For improvement trend
- Draws charts using Canvas API

---

#### **presentation/util/** - Utility Functions

##### **HistoryExporter.kt**
**Purpose:** Export history to files

**What it does:**
- Converts quiz history to CSV format
- Saves to device storage
- Handles file permissions

---

### 🏛️ DOMAIN LAYER (Business Logic)

#### **domain/model/Models.kt** - Data Models
**Purpose:** Defines core business objects

**What it contains:**

**1. QuizAttempt** - Represents one completed quiz
```kotlin
data class QuizAttempt(
    val id: Long,              // Unique ID
    val quizTitle: String,     // Which quiz
    val dateTime: Long,        // When taken
    val score: Int,            // How many correct
    val totalQuestions: Int,   // Out of how many
    val percentage: Int,       // Score percentage
    val timeTakenSeconds: Long // How long it took
)
```

**2. QuestionAnswer** - Records answer to one question
```kotlin
data class QuestionAnswer(
    val questionIndex: Int,     // Which question
    val questionText: String,   // Question text
    val selectedAnswer: Int,    // What user chose
    val correctAnswer: Int,     // Right answer
    val isCorrect: Boolean      // Was user correct?
)
```

**3. QuizState** - Saved state for resume feature
```kotlin
data class QuizState(
    val quizTitle: String,
    val currentQuestionIndex: Int,  // Where user left off
    val answers: Map<Int, Int>,     // Answers so far
    val startTime: Long,            // When started
    val timeRemaining: Int?         // Time left
)
```

**4. QuizStatistics** - Aggregated stats
**5. FilterOptions** - For filtering history

**Think of these as:** The official forms and records for the quiz system

---

#### **domain/repository/QuizRepository.kt** - Repository Contract
**Purpose:** Interface defining data operations

**What it does:**
Declares what operations are possible, like:
- `saveQuizAttempt()` - Save completed quiz
- `getAllAttempts()` - Get all history
- `getStatistics()` - Calculate stats
- `saveQuizState()` - Save for resume
- `exportToCSV()` - Export data

**Why interface?**
- Domain layer doesn't know HOW data is stored (could be database, network, file)
- Data layer implements the interface with actual storage code
- Easy to swap storage implementations (e.g., add cloud sync)

**Think of it as:** A contract saying "I need these capabilities, someone implement them"

---

### 💾 DATA LAYER (Storage)

#### **data/local/database/QuizDatabase.kt** - Database Setup
**Purpose:** Creates and manages SQLite database

**What it does:**
- Defines database with 3 tables (QuizAttempts, QuestionAnswers, QuizStates)
- Provides DAO access
- Implements singleton pattern (only one database instance)
- Uses Room library for database operations

**Key Code:**
```kotlin
@Database(
    entities = [
        QuizAttemptEntity::class,      // Table 1
        QuestionAnswerEntity::class,   // Table 2
        QuizStateEntity::class         // Table 3
    ],
    version = 1
)
abstract class QuizDatabase : RoomDatabase() {
    abstract fun quizAttemptDao(): QuizAttemptDao
    abstract fun questionAnswerDao(): QuestionAnswerDao
    abstract fun quizStateDao(): QuizStateDao
}
```

**Think of it as:** The filing cabinet where all data is stored

---

#### **data/local/entity/** - Database Tables

##### **QuizAttemptEntity.kt**
**Purpose:** Database table for quiz attempts

**What it is:**
```kotlin
@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val quizTitle: String,
    val dateTime: Long,
    val score: Int,
    val totalQuestions: Int,
    val percentage: Int,
    val timeTakenSeconds: Long
)
```

**Think of it as:** A row in a spreadsheet storing one quiz attempt

---

##### **QuestionAnswerEntity.kt**
**Purpose:** Database table for individual answers

**What it stores:**
- Which attempt this belongs to (attemptId - foreign key)
- Which question
- What user selected
- If it was correct

---

##### **QuizStateEntity.kt**
**Purpose:** Database table for resume states

**What it stores:**
- Current question index
- Answers so far (as JSON string)
- Timer state

---

#### **data/local/dao/** - Database Access Objects

##### **QuizAttemptDao.kt**
**Purpose:** Methods to interact with quiz_attempts table

**What it provides:**
```kotlin
@Insert
suspend fun insertAttempt(attempt: QuizAttemptEntity): Long

@Query("SELECT * FROM quiz_attempts ORDER BY dateTime DESC")
fun getAllAttempts(): Flow<List<QuizAttemptEntity>>

@Query("SELECT * FROM quiz_attempts WHERE id = :attemptId")
suspend fun getAttemptById(attemptId: Long): QuizAttemptEntity?

@Delete
suspend fun deleteAttempt(attempt: QuizAttemptEntity)

@Query("SELECT AVG(percentage) FROM quiz_attempts")
suspend fun getAverageScore(): Double?
```

**Why DAOs?**
- Room library uses DAOs to generate database code
- Type-safe database queries
- Automatic threading (suspend functions)
- Reactive updates (Flow)

**Think of it as:** The librarian who helps you find and store books (data)

---

##### **QuestionAnswerDao.kt**
**Purpose:** Methods for question_answers table

**Key Methods:**
- `insertQuestionAnswers()` - Save answers
- `getQuestionAnswersByAttempt()` - Get all answers for an attempt
- `getMostWrongQuestions()` - Find frequently missed questions

---

##### **QuizStateDao.kt**
**Purpose:** Methods for quiz_states table

**Key Methods:**
- `insertQuizState()` - Save current state
- `getQuizState()` - Load saved state
- `hasQuizState()` - Check if state exists
- `deleteQuizStateByTitle()` - Remove state after completion

---

#### **data/local/converter/Converters.kt**
**Purpose:** Convert complex types for database storage

**What it does:**
Room can only store primitive types (Int, String, Long, etc.).
Converters convert complex types like `Map<Int, Int>` to JSON string.

**Example:**
```kotlin
@TypeConverter
fun fromAnswerMap(map: Map<Int, Int>): String {
    return Json.encodeToString(map)  // {0:2, 1:1, 2:3} → JSON string
}

@TypeConverter
fun toAnswerMap(json: String): Map<Int, Int> {
    return Json.decodeFromString(json)  // JSON string → Map
}
```

---

#### **data/repository/QuizRepositoryImpl.kt** - Repository Implementation
**Purpose:** Implements QuizRepository interface using Room database

**What it does:**
1. **Bridges domain and data layers**
   - Takes domain models (QuizAttempt) from ViewModels
   - Converts to entities (QuizAttemptEntity) for database
   - Saves to database via DAOs

2. **Handles all data operations:**
   - Saving quiz attempts
   - Loading history
   - Calculating statistics
   - Saving/loading quiz states
   - Exporting to CSV

**Example Flow:**
```kotlin
// ViewModel calls:
repository.saveQuizAttempt(quizAttempt)  // Domain model

// Repository converts and saves:
val entity = quizAttempt.toEntity()      // Convert to entity
quizAttemptDao.insertAttempt(entity)     // Save to database
```

**Extension functions** at bottom convert between domain models and entities:
```kotlin
private fun QuizAttemptEntity.toDomain(): QuizAttempt { ... }
private fun QuizAttempt.toEntity(): QuizAttemptEntity { ... }
```

**Think of it as:** The translator between business logic and database

---

### 🎨 UI/THEME LAYER

#### **ui/theme/Theme.kt**
**Purpose:** Defines app's visual theme

**What it does:**
- Sets up Material 3 color scheme
- Supports light/dark mode
- Supports dynamic colors (Android 12+)
- Applies typography

---

#### **ui/theme/Color.kt**
**Purpose:** Defines color palette

**What it contains:**
```kotlin
val Purple80 = Color(0xFFD0BCFF)   // Primary color (dark theme)
val Purple40 = Color(0xFF6650a4)   // Primary color (light theme)
// etc.
```

---

#### **ui/theme/Type.kt**
**Purpose:** Defines text styles (typography)

**What it contains:**
Font families, sizes, weights for all text in the app.

---

## 🔄 Data Flow Example: Taking a Quiz

Let's trace what happens when a user takes a quiz:

### 1. User Opens App
```
MainActivity.onCreate()
  ↓
AppModule.initialize()  // Creates database, repository
  ↓
QuizApp() composable shown
  ↓
QuizSelectionScreen displayed
```

### 2. User Selects Quiz
```
User clicks "Jetpack Compose Basics"
  ↓
MainActivity stores: selectedQuiz = quiz
  ↓
Navigates to: currentScreen = Screen.TimerSettings
  ↓
TimerSettingsScreen displayed
```

### 3. User Sets Timer
```
User selects 10 minutes
  ↓
MainActivity stores: timerMinutes = 10, timerEnabled = true
  ↓
Navigates to: currentScreen = Screen.QuizInProgress
  ↓
QuizInProgressScreen displayed
```

### 4. User Answers Questions
```
QuizInProgressScreen
  ↓
User selects option → selectedOption = 2
  ↓
User clicks "Next" → answers = {0: 2}
  ↓
Every 2 seconds → viewModel.saveQuizState()
                    ↓
                  QuizViewModel.saveQuizState()
                    ↓
                  repository.saveQuizState()
                    ↓
                  quizStateDao.insertQuizState()
                    ↓
                  Database saves state
```

### 5. User Finishes Quiz
```
User answers last question
  ↓
onQuizFinished() called with answers and time
  ↓
MainActivity calculates score: correctCount = 8
  ↓
MainActivity calls: viewModel.saveQuizAttempt()
  ↓
QuizViewModel.saveQuizAttempt()
  ↓
repository.saveQuizAttempt() + repository.saveQuestionAnswers()
  ↓
quizAttemptDao.insertAttempt() + questionAnswerDao.insertQuestionAnswers()
  ↓
Database saves:
  - 1 row in quiz_attempts table
  - 10 rows in question_answers table
  ↓
viewModel.deleteQuizState()  // Remove resume state
  ↓
Navigates to: currentScreen = Screen.QuizResult
  ↓
QuizResultScreen shows score and feedback
```

### 6. User Views History
```
User clicks "History" tab
  ↓
HistoryScreen displayed
  ↓
historyViewModel.loadHistory()
  ↓
repository.getAllAttempts() returns Flow<List<QuizAttempt>>
  ↓
quizAttemptDao.getAllAttempts() queries database
  ↓
Flow emits list whenever database changes
  ↓
HistoryScreen displays list
```

---

## 🎓 Key Android/Compose Concepts Used

### 1. **Composables** (@Composable)
Functions that describe UI:
```kotlin
@Composable
fun QuizCard(quiz: Quiz) {
    Card { Text(quiz.title) }
}
```

### 2. **State Management**
```kotlin
var selectedOption by remember { mutableStateOf<Int?>(null) }
```
When `selectedOption` changes, UI automatically recomposes.

### 3. **Side Effects**
```kotlin
LaunchedEffect(key) {
    // Runs when composable enters composition or key changes
}
```

### 4. **Flow**
Reactive stream that emits values over time:
```kotlin
repository.getAllAttempts(): Flow<List<QuizAttempt>>
// Emits new list whenever database changes
```

### 5. **Coroutines** (suspend functions)
Run operations without blocking UI:
```kotlin
suspend fun saveQuizAttempt() {
    // Runs on background thread
}
```

### 6. **Room Database**
SQLite with type safety and coroutines support:
```kotlin
@Database(entities = [QuizAttemptEntity::class], version = 1)
abstract class QuizDatabase : RoomDatabase()
```

### 7. **Navigation**
Managed by state:
```kotlin
when (currentScreen) {
    Screen.QuizSelection -> QuizSelectionScreen()
    Screen.QuizInProgress -> QuizInProgressScreen()
}
```

### 8. **Material Design 3**
Modern Android UI guidelines with components like:
- Scaffold
- TopAppBar
- NavigationBar
- Card
- Button

---

## 📚 Learning Path for Building Your Own Apps

### 1. Start with Simple Structure
```
MyApp/
  ├── MainActivity.kt        (Entry point)
  ├── ui/theme/              (Colors, fonts)
  └── screens/               (UI screens)
      ├── HomeScreen.kt
      └── DetailScreen.kt
```

### 2. Add Data Layer When Needed
```
MyApp/
  ├── MainActivity.kt
  ├── database/
  │   ├── AppDatabase.kt
  │   ├── MyDao.kt
  │   └── MyEntity.kt
  └── screens/
```

### 3. Add ViewModels for Complex State
```
MyApp/
  ├── MainActivity.kt
  ├── database/
  ├── viewmodel/
  │   └── MyViewModel.kt
  └── screens/
```

### 4. Apply Clean Architecture for Large Apps
```
MyApp/
  ├── MainActivity.kt
  ├── domain/          (Models, Repository interfaces)
  ├── data/            (Database, Repository implementation)
  └── presentation/    (UI, ViewModels)
```

---

## 🔑 Key Takeaways

1. **MainActivity** is the entry point - sets everything up
2. **ViewModels** manage state and business logic
3. **Screens** (Composables) display UI based on state
4. **Repository** abstracts data storage
5. **DAOs** provide database operations
6. **Entities** define database tables
7. **Models** define business objects
8. **Data flows**: Database → Repository → ViewModel → Screen → User

---

## 💡 Tips for New Developers

1. **Start with UI** - Build screens first, add database later
2. **Use remember** - For simple state in composables
3. **Use ViewModel** - For state that survives rotation
4. **Use Room** - For persistent storage
5. **Think in layers** - UI → Logic → Data
6. **Follow Material Design** - Use standard components
7. **Test frequently** - Run app after each feature
8. **Read errors carefully** - Error messages guide you

---

## 🚀 Next Steps

1. **Modify this app:**
   - Add new quiz topics
   - Add difficulty levels
   - Add user profiles
   - Add achievements

2. **Build similar apps:**
   - Flashcard app
   - Todo list with categories
   - Expense tracker
   - Recipe app

3. **Learn more:**
   - Jetpack Compose documentation
   - Material Design guidelines
   - Room database guides
   - Kotlin coroutines

---

*This guide was created to help you understand Android app architecture. Use it as a reference when building your own apps!*
