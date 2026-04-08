package com.example.quizapp

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

class QuizActivity : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var tvProgress: TextView
    private lateinit var tvQuestion: TextView
    private lateinit var radioGroupOptions: RadioGroup
    private lateinit var rbOption1: RadioButton
    private lateinit var rbOption2: RadioButton
    private lateinit var rbOption3: RadioButton
    private lateinit var rbOption4: RadioButton
    private lateinit var btnSubmit: Button
    private lateinit var btnNext: Button
    private lateinit var btnThemeToggle: Button
    private lateinit var sharedPreferences: SharedPreferences

    private var currentQuestionIndex = 0
    private var score = 0
    private var answerSubmitted = false
    private lateinit var userName: String

    private val questions = listOf(
        Question("What is the capital of France?", listOf("Berlin", "Madrid", "Paris", "Rome"), 2),
        Question("Which planet is known as the Red Planet?", listOf("Earth", "Mars", "Jupiter", "Venus"), 1),
        Question("What is 5 + 3?", listOf("6", "7", "8", "9"), 2),
        Question("Which language is used for Android development?", listOf("Kotlin", "Python", "Swift", "C#"), 0),
        Question("Which ocean is the largest?", listOf("Indian", "Atlantic", "Pacific", "Arctic"), 2)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        sharedPreferences = getSharedPreferences("QuizAppPrefs", MODE_PRIVATE)
        applySavedTheme()

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)

        userName = intent.getStringExtra("USER_NAME") ?: ""

        progressBar = findViewById(R.id.progressBar)
        tvProgress = findViewById(R.id.tvProgress)
        tvQuestion = findViewById(R.id.tvQuestion)
        radioGroupOptions = findViewById(R.id.radioGroupOptions)
        rbOption1 = findViewById(R.id.rbOption1)
        rbOption2 = findViewById(R.id.rbOption2)
        rbOption3 = findViewById(R.id.rbOption3)
        rbOption4 = findViewById(R.id.rbOption4)
        btnSubmit = findViewById(R.id.btnSubmit)
        btnNext = findViewById(R.id.btnNext)
        btnThemeToggle = findViewById(R.id.btnThemeToggle)

        updateThemeButtonText()

        btnThemeToggle.setOnClickListener {
            val isDarkMode = sharedPreferences.getBoolean("dark_mode", false)
            val newMode = !isDarkMode

            sharedPreferences.edit().putBoolean("dark_mode", newMode).apply()

            if (newMode) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }

            recreate()
        }

        loadQuestion()

        btnSubmit.setOnClickListener {
            if (!answerSubmitted) {
                checkAnswer()
            }
        }

        btnNext.setOnClickListener {
            currentQuestionIndex++

            if (currentQuestionIndex < questions.size) {
                loadQuestion()
            } else {
                val intent = Intent(this, ResultActivity::class.java)
                intent.putExtra("FINAL_SCORE", score)
                intent.putExtra("TOTAL_QUESTIONS", questions.size)
                intent.putExtra("USER_NAME", userName)
                startActivity(intent)
                finish()
            }
        }
    }

    private fun updateThemeButtonText() {
        val isDarkMode = sharedPreferences.getBoolean("dark_mode", false)
        btnThemeToggle.text = if (isDarkMode) "Light Mode" else "Dark Mode"
    }

    private fun loadQuestion() {
        answerSubmitted = false
        btnNext.isEnabled = false
        btnSubmit.isEnabled = true

        radioGroupOptions.clearCheck()

        val radioButtons = listOf(rbOption1, rbOption2, rbOption3, rbOption4)
        radioButtons.forEach {
            it.isChecked = false
            it.isEnabled = true
            it.setBackgroundResource(R.drawable.bg_option)
        }

        val currentQuestion = questions[currentQuestionIndex]

        tvQuestion.text = currentQuestion.questionText
        rbOption1.text = currentQuestion.options[0]
        rbOption2.text = currentQuestion.options[1]
        rbOption3.text = currentQuestion.options[2]
        rbOption4.text = currentQuestion.options[3]

        val progressPercent = ((currentQuestionIndex + 1) * 100) / questions.size
        progressBar.progress = progressPercent
        tvProgress.text = "Question ${currentQuestionIndex + 1} of ${questions.size}"

        if (currentQuestionIndex == questions.size - 1) {
            btnNext.text = "See Results"
        } else {
            btnNext.text = "Next Question"
        }
    }

    private fun checkAnswer() {
        val selectedId = radioGroupOptions.checkedRadioButtonId

        if (selectedId == -1) {
            Toast.makeText(this, "Please select an answer", Toast.LENGTH_SHORT).show()
            return
        }

        answerSubmitted = true
        btnSubmit.isEnabled = false
        btnNext.isEnabled = true

        val selectedIndex = when (selectedId) {
            R.id.rbOption1 -> 0
            R.id.rbOption2 -> 1
            R.id.rbOption3 -> 2
            R.id.rbOption4 -> 3
            else -> -1
        }

        val correctIndex = questions[currentQuestionIndex].correctAnswerIndex
        val radioButtons = listOf(rbOption1, rbOption2, rbOption3, rbOption4)

        radioButtons.forEach { it.isEnabled = false }

        radioButtons[correctIndex].setBackgroundColor(
            resources.getColor(R.color.correct_bg, theme)
        )

        if (selectedIndex != correctIndex) {
            radioButtons[selectedIndex].setBackgroundColor(
                resources.getColor(R.color.wrong_bg, theme)
            )
        } else {
            score++
        }
    }

    private fun applySavedTheme() {
        val isDarkMode = sharedPreferences.getBoolean("dark_mode", false)
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }
}