package com.example.application1

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

data class Question(
    val text: String,
    val answers: List<String>,
    val correctAnswer: Int
)

class QuizActivity : AppCompatActivity() {

    private lateinit var tvQuestionNumber: TextView
    private lateinit var tvQuestion: TextView
    private lateinit var tvScore: TextView
    private lateinit var progressBar: ProgressBar

    private lateinit var answerButtons: List<Button>

    private var questions = listOf<Question>()
    private var currentQuestion = 0
    private var score = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)

        tvQuestionNumber = findViewById(R.id.tvQuestionNumber)
        tvQuestion = findViewById(R.id.tvQuestion)
        tvScore = findViewById(R.id.tvScore)
        progressBar = findViewById(R.id.progressBar)

        answerButtons = listOf(
            findViewById(R.id.btnAnswer1),
            findViewById(R.id.btnAnswer2),
            findViewById(R.id.btnAnswer3),
            findViewById(R.id.btnAnswer4)
        )

        questions = loadQuestions()

        if (questions.isEmpty()) {
            Toast.makeText(
                this,
                "Не удалось загрузить вопросы",
                Toast.LENGTH_LONG
            ).show()
            finish()
            return
        }

        progressBar.max = questions.size

        showQuestion()
    }

    private fun loadQuestions(): List<Question> {
        val result = mutableListOf<Question>()

        try {
            assets.open("questions.txt").bufferedReader().useLines { lines ->
                lines.forEach { line ->
                    val parts = line.split('|')

                    if (parts.size == 6) {
                        val correct = parts[5].trim().toIntOrNull()

                        if (correct != null && correct in 1..4) {
                            result.add(
                                Question(
                                    text = parts[0].trim(),
                                    answers = parts.subList(1, 5)
                                        .map { it.trim() },
                                    correctAnswer = correct - 1
                                )
                            )
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return result
    }

    private fun showQuestion() {
        val question = questions[currentQuestion]

        tvQuestionNumber.text =
            "Вопрос ${currentQuestion + 1} из ${questions.size}"

        tvQuestion.text = question.text

        tvScore.text = "Счёт: $score"

        progressBar.progress = currentQuestion + 1

        answerButtons.forEachIndexed { index, button ->
            button.text = question.answers[index]

            button.setOnClickListener {
                checkAnswer(index)
            }
        }
    }

    private fun checkAnswer(selectedAnswer: Int) {
        val question = questions[currentQuestion]

        if (selectedAnswer == question.correctAnswer) {
            score++
            Toast.makeText(
                this,
                "Правильно!",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            Toast.makeText(
                this,
                "Неправильно!",
                Toast.LENGTH_SHORT
            ).show()
        }

        currentQuestion++

        if (currentQuestion < questions.size) {
            showQuestion()
        } else {
            openResults()
        }
    }

    private fun openResults() {
        val intent = Intent(this, ResultActivity::class.java)

        intent.putExtra("SCORE", score)
        intent.putExtra("TOTAL", questions.size)

        startActivity(intent)
        finish()
    }
}
