package com.dolphin.jetpack.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizSelectionScreen(
    modifier: Modifier = Modifier,
    onQuizSelected: (com.dolphin.jetpack.Quiz, Boolean) -> Unit,
    hasResumeState: Map<String, Boolean>,
    onResumeQuiz: (com.dolphin.jetpack.Quiz) -> Unit
) {
    var showTimerDialog by remember { mutableStateOf(false) }
    var selectedQuiz by remember { mutableStateOf<com.dolphin.jetpack.Quiz?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select a Quiz") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(com.dolphin.jetpack.DataProvider.quizList) { quiz ->
                QuizCard(
                    quiz = quiz,
                    hasResumeState = hasResumeState[quiz.title] == true,
                    onQuizClick = {
                        selectedQuiz = quiz
                        showTimerDialog = true
                    },
                    onResumeClick = {
                        onResumeQuiz(quiz)
                    }
                )
            }
        }
    }

    if (showTimerDialog && selectedQuiz != null) {
        AlertDialog(
            onDismissRequest = { showTimerDialog = false },
            title = { Text("Start Quiz") },
            text = { Text("Do you want to use a timer for this quiz?") },
            confirmButton = {
                Button(onClick = {
                    showTimerDialog = false
                    onQuizSelected(selectedQuiz!!, true)
                }) {
                    Icon(Icons.Default.Timer, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("With Timer")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = {
                    showTimerDialog = false
                    onQuizSelected(selectedQuiz!!, false)
                }) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("No Timer")
                }
            }
        )
    }
}

@Composable
fun QuizCard(
    quiz: com.dolphin.jetpack.Quiz,
    hasResumeState: Boolean,
    onQuizClick: () -> Unit,
    onResumeClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onQuizClick),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = quiz.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${quiz.questions.size} questions",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (hasResumeState) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onResumeClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text("Resume Quiz")
                }
            }
        }
    }
}