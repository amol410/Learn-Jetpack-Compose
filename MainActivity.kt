package com.dolphin.jetpack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dolphin.jetpack.domain.model.QuestionAnswer
import com.dolphin.jetpack.presentation.screens.*
import com.dolphin.jetpack.presentation.viewmodel.HistoryViewModel
import com.dolphin.jetpack.presentation.viewmodel.QuizUiState
import com.dolphin.jetpack.presentation.viewmodel.QuizViewModel
import com.dolphin.jetpack.presentation.viewmodel.StatisticsViewModel
import com.dolphin.jetpack.ui.theme.JetpackTheme

enum class Screen {
    QuizSelection,
    TimerSettings,
    QuizInProgress,
    QuizResult,
    History,
    HistoryDetail,
    Statistics
}

enum class BottomNavItem {
    Quizzes, History, Statistics
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize AppModule
        AppModule.initialize(applicationContext)

        enableEdgeToEdge()
        setContent {
            JetpackTheme {
                QuizApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizApp() {
    var currentScreen by remember { mutableStateOf(Screen.QuizSelection) }
    var selectedBottomNav by remember { mutableStateOf(BottomNavItem.Quizzes) }
    var selectedQuiz by remember { mutableStateOf<com.dolphin.jetpack.Quiz?>(null) }
    var userAnswers by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var timerEnabled by remember { mutableStateOf(false) }
    var timerMinutes by remember { mutableStateOf(10) }
    var showExitDialog by remember { mutableStateOf(false) }
    var selectedAttemptId by remember { mutableStateOf(0L) }

    // ViewModels
    val quizViewModel: QuizViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return AppModule.provideQuizViewModel() as T
            }
        }
    )

    val historyViewModel: HistoryViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return AppModule.provideHistoryViewModel() as T
            }
        }
    )

    val statsViewModel: StatisticsViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return AppModule.provideStatisticsViewModel() as T
            }
        }
    )

    // Check for resume states
    LaunchedEffect(Unit) {
        val quizTitles = com.dolphin.jetpack.DataProvider.quizList.map { it.title }
        quizViewModel.checkResumeStates(quizTitles)
    }

    BackHandler(enabled = currentScreen != Screen.QuizSelection && selectedBottomNav == BottomNavItem.Quizzes) {
        when (currentScreen) {
            Screen.QuizInProgress -> showExitDialog = true
            Screen.QuizResult, Screen.TimerSettings -> {
                currentScreen = Screen.QuizSelection
                selectedQuiz = null
                userAnswers = emptyMap()
            }
            else -> {}
        }
    }

    if (showExitDialog) {
        ExitConfirmationDialog(
            onDismiss = { showExitDialog = false },
            onConfirm = {
                showExitDialog = false
                currentScreen = Screen.QuizSelection
                selectedQuiz = null
                userAnswers = emptyMap()
            }
        )
    }

    Scaffold(
        bottomBar = {
            if (currentScreen in listOf(Screen.QuizSelection, Screen.History, Screen.Statistics)) {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = "Quizzes") },
                        label = { Text("Quizzes") },
                        selected = selectedBottomNav == BottomNavItem.Quizzes,
                        onClick = {
                            selectedBottomNav = BottomNavItem.Quizzes
                            currentScreen = Screen.QuizSelection
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.History, contentDescription = "History") },
                        label = { Text("History") },
                        selected = selectedBottomNav == BottomNavItem.History,
                        onClick = {
                            selectedBottomNav = BottomNavItem.History
                            currentScreen = Screen.History
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.TrendingUp, contentDescription = "Statistics") },
                        label = { Text("Statistics") },
                        selected = selectedBottomNav == BottomNavItem.Statistics,
                        onClick = {
                            selectedBottomNav = BottomNavItem.Statistics
                            currentScreen = Screen.Statistics
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {
                Screen.QuizSelection -> {
                    QuizSelectionScreen(
                        modifier = Modifier.fillMaxSize(),
                        onQuizSelected = { quiz, withTimer ->
                            selectedQuiz = quiz
                            timerEnabled = withTimer
                            if (withTimer) {
                                currentScreen = Screen.TimerSettings
                            } else {
                                currentScreen = Screen.QuizInProgress
                            }
                            userAnswers = emptyMap()
                        },
                        hasResumeState = quizViewModel.hasResumeState.collectAsState().value,
                        onResumeQuiz = { quiz ->
                            selectedQuiz = quiz
                            quizViewModel.loadQuizState(quiz.title)
                        }
                    )

                    // Handle resume state loading
                    val quizUiState by quizViewModel.uiState.collectAsState()
                    LaunchedEffect(quizUiState) {
                        if (quizUiState is QuizUiState.StateLoaded) {
                            currentScreen = Screen.QuizInProgress
                        }
                    }
                }

                Screen.TimerSettings -> {
                    TimerSettingsScreen(
                        modifier = Modifier.fillMaxSize(),
                        selectedMinutes = timerMinutes,
                        onMinutesSelected = { minutes ->
                            timerMinutes = minutes
                            currentScreen = Screen.QuizInProgress
                        },
                        onBack = { currentScreen = Screen.QuizSelection }
                    )
                }

                Screen.QuizInProgress -> {
                    QuizInProgressScreen(
                        modifier = Modifier.fillMaxSize(),
                        quiz = selectedQuiz!!,
                        timerEnabled = timerEnabled,
                        timerMinutes = timerMinutes,
                        viewModel = quizViewModel,
                        onQuizFinished = { answers, timeTaken ->
                            userAnswers = answers

                            // Save quiz attempt
                            val questions = selectedQuiz!!.questions
                            val correctCount = answers.count { (index, answer) ->
                                questions[index].correctAnswerIndex == answer
                            }

                            val questionAnswers = answers.map { (index, answer) ->
                                QuestionAnswer(
                                    attemptId = 0L,
                                    questionIndex = index,
                                    questionText = questions[index].text,
                                    selectedAnswer = answer,
                                    correctAnswer = questions[index].correctAnswerIndex,
                                    isCorrect = questions[index].correctAnswerIndex == answer
                                )
                            }

                            quizViewModel.saveQuizAttempt(
                                quizTitle = selectedQuiz!!.title,
                                score = correctCount,
                                totalQuestions = questions.size,
                                timeTakenSeconds = timeTaken,
                                timerEnabled = timerEnabled,
                                timerMinutes = timerMinutes,
                                questionAnswers = questionAnswers
                            )

                            currentScreen = Screen.QuizResult
                        }
                    )
                }

                Screen.QuizResult -> {
                    QuizResultScreen(
                        modifier = Modifier.fillMaxSize(),
                        quiz = selectedQuiz!!,
                        userAnswers = userAnswers,
                        onBackToSelection = {
                            currentScreen = Screen.QuizSelection
                            selectedQuiz = null
                            userAnswers = emptyMap()
                            statsViewModel.refresh()
                        }
                    )
                }

                Screen.History -> {
                    HistoryScreen(
                        viewModel = historyViewModel,
                        onAttemptClick = { attemptId ->
                            selectedAttemptId = attemptId
                            currentScreen = Screen.HistoryDetail
                        }
                    )
                }

                Screen.HistoryDetail -> {
                    HistoryDetailScreen(
                        viewModel = historyViewModel,
                        attemptId = selectedAttemptId,
                        onBack = {
                            currentScreen = Screen.History
                        }
                    )
                }

                Screen.Statistics -> {
                    StatisticsScreen(
                        viewModel = statsViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun ExitConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Default.Close,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = { Text("Exit Quiz?") },
        text = { Text("Are you sure you want to exit? Your progress will be lost.") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Exit")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Continue Quiz")
            }
        }
    )
}