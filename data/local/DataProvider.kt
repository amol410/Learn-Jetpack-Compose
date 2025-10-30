// data/local/DataProvider.kt
package com.dolphin.jetpack.data.local

import com.dolphin.jetpack.domain.model.Quiz
import com.dolphin.jetpack.domain.model.Question

object DataProvider {
    val quizList = listOf(
        Quiz(
            title = "General Knowledge",
            questions = listOf(
                Question(
                    text = "What is the capital of France?",
                    options = listOf("London", "Berlin", "Paris", "Madrid"),
                    correctAnswerIndex = 2
                ),
                Question(
                    text = "Which planet is known as the Red Planet?",
                    options = listOf("Venus", "Mars", "Jupiter", "Saturn"),
                    correctAnswerIndex = 1
                )
                // Add more questions...
            )
        ),
        Quiz(
            title = "Science",
            questions = listOf(
                Question(
                    text = "What is H2O?",
                    options = listOf("Oxygen", "Water", "Hydrogen", "Carbon Dioxide"),
                    correctAnswerIndex = 1
                )
                // Add more questions...
            )
        )
        // Add more quizzes...
    )
}