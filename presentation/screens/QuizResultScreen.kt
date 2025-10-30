package com.dolphin.jetpack.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizResultScreen(
    modifier: Modifier = Modifier,
    quiz: com.dolphin.jetpack.Quiz,
    userAnswers: Map<Int, Int>,
    onBackToSelection: () -> Unit
) {
    val correctCount = userAnswers.count { (index, answer) ->
        quiz.questions[index].correctAnswerIndex == answer
    }
    val totalQuestions = quiz.questions.size
    val percentage = (correctCount * 100) / totalQuestions

    val resultColor = when {
        percentage >= 90 -> Color(0xFF4CAF50)
        percentage >= 70 -> Color(0xFF2196F3)
        percentage >= 50 -> Color(0xFFFF9800)
        else -> Color(0xFFF44336)
    }

    val resultMessage = when {
        percentage >= 90 -> "Excellent! 🎉"
        percentage >= 70 -> "Great Job! 👍"
        percentage >= 50 -> "Good Effort! 💪"
        else -> "Keep Practicing! 📚"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quiz Results") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Score card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = resultColor.copy(alpha = 0.1f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = resultMessage,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = resultColor
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Box(
                            modifier = Modifier
                                .size(150.dp)
                                .clip(CircleShape)
                                .background(resultColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$percentage%",
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "$correctCount/$totalQuestions",
                                    fontSize = 20.sp,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = quiz.title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Question breakdown
            item {
                Text(
                    "Answer Review",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            itemsIndexed(quiz.questions) { index, question ->
                val userAnswer = userAnswers[index]
                val isCorrect = userAnswer == question.correctAnswerIndex
                val wasAnswered = userAnswer != null

                QuizResultQuestionCard(
                    questionNumber = index + 1,
                    question = question,
                    userAnswer = userAnswer,
                    isCorrect = isCorrect,
                    wasAnswered = wasAnswered
                )
            }

            // Back button
            item {
                Button(
                    onClick = onBackToSelection,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                ) {
                    Text("Back to Quiz Selection")
                }
            }
        }
    }
}

@Composable
fun QuizResultQuestionCard(
    questionNumber: Int,
    question: com.dolphin.jetpack.Question,
    userAnswer: Int?,
    isCorrect: Boolean,
    wasAnswered: Boolean
) {
    val backgroundColor = when {
        !wasAnswered -> Color.Gray.copy(alpha = 0.1f)
        isCorrect -> Color(0xFF4CAF50).copy(alpha = 0.1f)
        else -> Color(0xFFF44336).copy(alpha = 0.1f)
    }

    val iconColor = when {
        !wasAnswered -> Color.Gray
        isCorrect -> Color(0xFF4CAF50)
        else -> Color(0xFFF44336)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = if (isCorrect || !wasAnswered) Icons.Default.CheckCircle else Icons.Default.Close,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Question $questionNumber",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = question.text,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider()
            Spacer(modifier = Modifier.height(12.dp))

            when {
                !wasAnswered -> {
                    Text(
                        text = "Not answered",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Correct answer: ${question.options[question.correctAnswerIndex]}",
                        fontSize = 14.sp,
                        color = Color(0xFF4CAF50)
                    )
                }
                isCorrect -> {
                    Text(
                        text = "✓ Your answer: ${question.options[userAnswer!!]}",
                        fontSize = 14.sp,
                        color = Color(0xFF4CAF50),
                        fontWeight = FontWeight.Medium
                    )
                }
                else -> {
                    Text(
                        text = "✗ Your answer: ${question.options[userAnswer!!]}",
                        fontSize = 14.sp,
                        color = Color(0xFFF44336),
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "✓ Correct answer: ${question.options[question.correctAnswerIndex]}",
                        fontSize = 14.sp,
                        color = Color(0xFF4CAF50),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (question.explanation.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Explanation:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = question.explanation,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
    }
}