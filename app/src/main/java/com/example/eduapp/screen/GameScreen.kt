package com.example.eduapp.screen

import android.content.Context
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.eduapp.helper.rememberAssetImage
import com.example.eduapp.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    currentContext: Context,
    navController: NavHostController,
    viewModel: AppViewModel,
    userName: String,
    level: String,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (viewModel.isDarkMode) Color(0xFF050B18) else Color(0xFF0D1B3E)
    val cardBgColor = if (viewModel.isDarkMode) Color(0xFF0D162B) else Color(0xFF162A5A)
    val accentColor = Color(0xFFFFB300)
    val secondaryColor = if (viewModel.isDarkMode) Color(0xFF1A2A4E) else Color(0xFF2E4D9C)
    
    val toneGenerator = remember { ToneGenerator(AudioManager.STREAM_MUSIC, 100) }

    // Load all images in the level folder
    val quizImages = remember(level) {
        try {
            val files = currentContext.assets.list(level)
            files?.asSequence()
                ?.filter { it.endsWith(".png") || it.endsWith(".jpg") }
                ?.map { "$level/$it" }
                ?.toList() ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var userAnswer by remember { mutableStateOf("") }
    var quizFinished by remember { mutableStateOf(value = false) }
    var feedbackText by remember { mutableStateOf("") }
    var isAnswered by remember { mutableStateOf(value = false) }

    val currentImagePath = if (currentQuestionIndex < quizImages.size) {
        quizImages[currentQuestionIndex]
    } else {
        null
    }

    val totalPossibleScore = quizImages.size * 10

    val correctAnswer = remember(currentImagePath) {
        currentImagePath?.substringBeforeLast(".")?.substringAfterLast("_") ?: ""
    }

    val imageBitmap = currentImagePath?.let { rememberAssetImage(it) }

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
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Stats Row
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardBgColor),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = userName, color = accentColor, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(text = "Question ${currentQuestionIndex + 1} / ${quizImages.size}", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                    }
                    Box(
                        modifier = Modifier
                            .background(accentColor, RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "$score / $totalPossibleScore",
                            color = Color.Black,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Quiz Image Card
            Card(
                modifier = Modifier
                    .size(280.dp)
                    .border(2.dp, secondaryColor, RoundedCornerShape(24.dp)),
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

            Spacer(modifier = Modifier.height(32.dp))

            if (!isAnswered) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(cardBgColor, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    OutlinedTextField(
                        value = userAnswer,
                        onValueChange = { userAnswer = it },
                        placeholder = { Text("Enter your answer", color = Color.Gray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            cursorColor = Color.Black,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black
                        )
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        isAnswered = true
                        val isCorrect = userAnswer.trim().equals(correctAnswer, ignoreCase = true)
                        
                        if (isCorrect) {
                            score += 10
                            feedbackText = "CORRECT! 🎉"
                            if (viewModel.isSoundEnabled) {
                                toneGenerator.startTone(ToneGenerator.TONE_PROP_ACK, 200)
                            }
                        } else {
                            feedbackText = if (viewModel.showAnswerAfterWrong) {
                                "WRONG! It was $correctAnswer"
                            } else {
                                "INCORRECT! ❌"
                            }
                            if (viewModel.isSoundEnabled) {
                                toneGenerator.startTone(ToneGenerator.TONE_PROP_NACK, 200)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    enabled = userAnswer.isNotBlank() && imageBitmap != null
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("SUBMIT", color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    }
                }
            } else {
                val isCorrect = feedbackText.startsWith("CORRECT")
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCorrect) Color(0xFF4CAF50).copy(alpha = 0.2f) else Color(0xFFF44336).copy(alpha = 0.2f)
                    ),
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

                Button(
                    onClick = {
                        if (currentQuestionIndex < quizImages.size - 1) {
                            currentQuestionIndex++
                            userAnswer = ""
                            feedbackText = ""
                            isAnswered = false
                        } else {
                            quizFinished = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(0.8f).height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = secondaryColor)
                ) {
                    Text(
                        if (currentQuestionIndex < quizImages.size - 1) "NEXT QUESTION" else "SEE RESULTS",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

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
