package com.example.eduapp.screen

import android.content.Context
import android.content.res.Configuration
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.eduapp.helper.rememberAssetImage
import com.example.eduapp.viewmodel.AppViewModel

/**
 * The main gameplay screen where the quiz is conducted.
 * Handles sequential question loading, numeric validation, audio feedback, and rotation logic.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    currentContext: Context,
    navController: NavHostController,
    viewModel: AppViewModel,
    userName: String,
    level: String,
    modifier: Modifier = Modifier,
) {
    // Detect screen orientation for responsive layout adjustments
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    // Theme-aware colors synced with AppViewModel state
    val backgroundColor = if (viewModel.isDarkMode) Color(0xFF050B18) else Color(0xFF0D1B3E)
    val cardBgColor = if (viewModel.isDarkMode) Color(0xFF0D162B) else Color(0xFF162A5A)
    val accentColor = Color(0xFFFFB300)
    val secondaryColor = if (viewModel.isDarkMode) Color(0xFF1A2A4E) else Color(0xFF2E4D9C)
    
    // Audio engine for correct/incorrect tones
    val toneGenerator = remember { ToneGenerator(AudioManager.STREAM_MUSIC, 100) }

    // Dynamically scan the assets folder for all images belonging to the selected level and shuffle them
    val quizImages = remember(level) {
        try {
            val files = currentContext.assets.list(level)
            files?.asSequence()
                ?.filter { it.endsWith(".png") || it.endsWith(".jpg") }
                ?.map { "$level/$it" }
                ?.shuffled() // Shuffles the questions for a unique experience every time
                ?.toList() ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    // Persistent state for gameplay progress that survives screen rotation
    var currentQuestionIndex by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var userAnswer by rememberSaveable { mutableStateOf("") }
    var quizFinished by rememberSaveable { mutableStateOf(value = false) }
    var feedbackText by rememberSaveable { mutableStateOf("") }
    var isAnswered by rememberSaveable { mutableStateOf(value = false) }

    // Resolve the current image path based on the sequential index
    val currentImagePath = if (currentQuestionIndex < quizImages.size) {
        quizImages[currentQuestionIndex]
    } else {
        null
    }

    val totalPossibleScore = quizImages.size * 10

    // Extract correct answer from image filename
    val correctAnswer = remember(currentImagePath) {
        com.example.eduapp.helper.extractAnswerFromPath(currentImagePath)
    }

    // Asynchronously load the image bitmap from assets
    val imageBitmap = currentImagePath?.let { rememberAssetImage(it) }

    // Finalize quiz: Save results to Room database and transition to ScoreScreen
    if (quizFinished || (currentQuestionIndex >= quizImages.size)) {
        viewModel.addUser(userName, level, score)
        navController.navigate("score")
        quizFinished = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Level $level Quiz", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = backgroundColor)
            )
        },
        containerColor = backgroundColor
    ) { innerPadding ->
        // Responsive Layout: Use Row for landscape (side-by-side) and Column for portrait (stacked)
        if (isLandscape) {
            Row(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Hemisphere: Image Display
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    QuizImageCard(imageBitmap)
                }

                // Right Hemisphere: Player Stats and Input Control
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    QuizStatsCard(userName, currentQuestionIndex, quizImages.size, score, totalPossibleScore, cardBgColor, accentColor)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    QuizInteractionArea(
                        isAnswered = isAnswered,
                        userAnswer = userAnswer,
                        onAnswerChange = { userAnswer = it },
                        feedbackText = feedbackText,
                        imageBitmap = imageBitmap,
                        correctAnswer = correctAnswer,
                        viewModel = viewModel,
                        secondaryColor = secondaryColor,
                        accentColor = accentColor,
                        cardBgColor = cardBgColor,
                        currentQuestionIndex = currentQuestionIndex,
                        totalQuestions = quizImages.size,
                        onCorrectAnswer = { score += 10 },
                        onFeedbackUpdate = { feedbackText = it },
                        onAnswered = { isAnswered = true },
                        onNextQuestion = {
                            currentQuestionIndex++
                            userAnswer = ""
                            feedbackText = ""
                            isAnswered = false
                        },
                        onFinish = { quizFinished = true },
                        toneGenerator = toneGenerator
                    )
                }
            }
        } else {
            // Standard Portrait layout
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                QuizStatsCard(userName, currentQuestionIndex, quizImages.size, score, totalPossibleScore, cardBgColor, accentColor)
                Spacer(modifier = Modifier.height(32.dp))
                QuizImageCard(imageBitmap)
                Spacer(modifier = Modifier.height(32.dp))
                
                QuizInteractionArea(
                    isAnswered = isAnswered,
                    userAnswer = userAnswer,
                    onAnswerChange = { userAnswer = it },
                    feedbackText = feedbackText,
                    imageBitmap = imageBitmap,
                    correctAnswer = correctAnswer,
                    viewModel = viewModel,
                    secondaryColor = secondaryColor,
                    accentColor = accentColor,
                    cardBgColor = cardBgColor,
                    currentQuestionIndex = currentQuestionIndex,
                    totalQuestions = quizImages.size,
                    onCorrectAnswer = { score += 10 },
                    onFeedbackUpdate = { feedbackText = it },
                    onAnswered = { isAnswered = true },
                    onNextQuestion = {
                        currentQuestionIndex++
                        userAnswer = ""
                        feedbackText = ""
                        isAnswered = false
                    },
                    onFinish = { quizFinished = true },
                    toneGenerator = toneGenerator
                )

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = { quizFinished = true },
                    modifier = Modifier.fillMaxWidth(0.5f),
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.White.copy(alpha = 0.5f))
                ) {
                    Text("Finish Quiz Early")
                }
            }
        }
    }
}

/**
 * Top card component showing username, current progress, and running score.
 */
@Composable
fun QuizStatsCard(userName: String, currentIndex: Int, totalCount: Int, score: Int, totalPossible: Int, bgColor: Color, accentColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = userName, color = accentColor, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(text = "Question ${currentIndex + 1} / $totalCount", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
            }
            Box(
                modifier = Modifier.background(accentColor, RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(text = "$score / $totalPossible", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 16.sp)
            }
        }
    }
}

/**
 * Visual card for displaying the quiz question image.
 */
@Composable
fun QuizImageCard(imageBitmap: androidx.compose.ui.graphics.ImageBitmap?) {
    Card(
        modifier = Modifier.size(280.dp).border(2.dp, Color(0xFF2E4D9C), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = "Quiz Image",
                    modifier = Modifier.fillMaxSize().padding(16.dp)
                )
            } else {
                Text("Loading...", color = Color.Gray)
            }
        }
    }
}

/**
 * Logic and UI for the input field, submit button, and post-answer feedback.
 */
@Composable
fun QuizInteractionArea(
    isAnswered: Boolean,
    userAnswer: String,
    onAnswerChange: (String) -> Unit,
    feedbackText: String,
    imageBitmap: Any?,
    correctAnswer: String,
    viewModel: AppViewModel,
    secondaryColor: Color,
    accentColor: Color,
    cardBgColor: Color,
    currentQuestionIndex: Int,
    totalQuestions: Int,
    onCorrectAnswer: () -> Unit,
    onFeedbackUpdate: (String) -> Unit,
    onAnswered: () -> Unit,
    onNextQuestion: () -> Unit,
    onFinish: () -> Unit,
    toneGenerator: ToneGenerator
) {
    // Numeric validation: ensures button is only enabled when valid digits are entered
    val isInputInvalid = userAnswer.isNotEmpty() && !userAnswer.all { it.isDigit() }

    if (!isAnswered) {
        Box(
            modifier = Modifier.fillMaxWidth().background(cardBgColor, RoundedCornerShape(16.dp)).padding(16.dp)
        ) {
            Column {
                OutlinedTextField(
                    value = userAnswer,
                    onValueChange = onAnswerChange,
                    placeholder = { Text("Enter your answer", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White),
                    singleLine = true,
                    isError = isInputInvalid,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isInputInvalid) MaterialTheme.colorScheme.error else Color.Transparent,
                        unfocusedBorderColor = if (isInputInvalid) MaterialTheme.colorScheme.error else Color.Transparent,
                        errorBorderColor = MaterialTheme.colorScheme.error,
                        cursorColor = Color.Black,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        errorTextColor = Color.Black
                    )
                )
                if (isInputInvalid) {
                    Text(
                        text = "Numbers only, please!",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                onAnswered()
                val isCorrect = userAnswer.trim().equals(correctAnswer, ignoreCase = true)
                
                if (isCorrect) {
                    onCorrectAnswer()
                    onFeedbackUpdate("CORRECT! 🎉")
                    // Play success tone if sound is enabled
                    if (viewModel.isSoundEnabled) {
                        toneGenerator.startTone(ToneGenerator.TONE_PROP_ACK, 200)
                    }
                } else {
                    // Logic to optionally reveal the answer based on settings
                    onFeedbackUpdate(if (viewModel.showAnswerAfterWrong) "WRONG! It was $correctAnswer" else "INCORRECT! ❌")
                    // Play error tone if sound is enabled
                    if (viewModel.isSoundEnabled) {
                        toneGenerator.startTone(ToneGenerator.TONE_PROP_NACK, 200)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(0.8f).height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                disabledContainerColor = accentColor.copy(alpha = 0.5f)
            ),
            enabled = (userAnswer.isNotBlank() && !isInputInvalid && imageBitmap != null)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text("SUBMIT", color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            }
        }
    } else {
        // Result display after user has submitted an answer
        val isCorrect = feedbackText.startsWith("CORRECT")
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = if (isCorrect) Color(0xFF4CAF50).copy(alpha = 0.2f) else Color(0xFFF44336).copy(alpha = 0.2f)),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, if (isCorrect) Color(0xFF4CAF50) else Color(0xFFF44336))
        ) {
            Text(
                text = feedbackText,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = if (isCorrect) Color(0xFF81C784) else Color(0xFFE57373),
                modifier = Modifier.padding(24.dp).align(Alignment.CenterHorizontally)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Navigation to next step
        Button(
            onClick = {
                if (currentQuestionIndex < totalQuestions - 1) {
                    onNextQuestion()
                } else {
                    onFinish()
                }
            },
            modifier = Modifier.fillMaxWidth(0.8f).height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = secondaryColor)
        ) {
            Text(if (currentQuestionIndex < totalQuestions - 1) "NEXT QUESTION" else "SEE RESULTS", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}
