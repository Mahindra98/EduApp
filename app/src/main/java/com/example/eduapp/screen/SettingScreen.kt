package com.example.eduapp.screen

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.navigation.NavHostController
import com.example.eduapp.viewmodel.AppViewModel

import androidx.compose.runtime.saveable.rememberSaveable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingScreen(
    currentContext: Context,
    navController: NavHostController,
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (viewModel.isDarkMode) Color(0xFF050B18) else Color(0xFF0D1B3E)
    val cardBgColor = if (viewModel.isDarkMode) Color(0xFF0D162B) else Color(0xFF162A5A)
    val accentColor = Color(0xFFFFB300)

    var expandedLanguage by rememberSaveable { mutableStateOf(false) }
    val languages = listOf("English", "Chinese", "Hindi")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", color = Color.White, fontWeight = FontWeight.Bold) },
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
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // 1. General Settings
            Text("General", fontWeight = FontWeight.Bold, color = accentColor, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(12.dp))
            
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = cardBgColor)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    SettingToggleItem(
                        title = "Enable Sound",
                        subtitle = "Play audio feedback",
                        checked = viewModel.isSoundEnabled,
                        onCheckedChange = { viewModel.isSoundEnabled = it },
                        accentColor = accentColor
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(horizontal = 16.dp))
                    SettingToggleItem(
                        title = "Dark Mode",
                        subtitle = "Apply dark theme",
                        checked = viewModel.isDarkMode,
                        onCheckedChange = { viewModel.isDarkMode = it },
                        accentColor = accentColor
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(horizontal = 16.dp))
                    SettingToggleItem(
                        title = "Show Answer",
                        subtitle = "Reveal answer on fail",
                        checked = viewModel.showAnswerAfterWrong,
                        onCheckedChange = { viewModel.showAnswerAfterWrong = it },
                        accentColor = accentColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2. Language Selection
            Text("Preferences", fontWeight = FontWeight.Bold, color = accentColor, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(12.dp))
            
            ExposedDropdownMenuBox(
                expanded = expandedLanguage,
                onExpandedChange = { expandedLanguage = !expandedLanguage },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = viewModel.selectedLanguage,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("App Language", color = Color.White.copy(alpha = 0.6f)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedLanguage) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                        cursorColor = accentColor
                    )
                )
                ExposedDropdownMenu(
                    expanded = expandedLanguage,
                    onDismissRequest = { expandedLanguage = false },
                    modifier = Modifier.background(cardBgColor)
                ) {
                    languages.forEach { language ->
                        DropdownMenuItem(
                            text = { Text(language, color = Color.White) },
                            onClick = {
                                viewModel.selectedLanguage = language
                                expandedLanguage = false
                                Toast.makeText(currentContext, "Language changed to $language", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 3. Database Actions
            Button(
                onClick = { 
                    viewModel.clearUsers()
                    Toast.makeText(currentContext, "History cleared!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336).copy(alpha = 0.2f), contentColor = Color(0xFFF44336))
            ) {
                Icon(Icons.Default.Delete, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("CLEAR PROGRESS", fontWeight = FontWeight.Black)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 4. About Section
            Text("About", fontWeight = FontWeight.Bold, color = accentColor, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(12.dp))
            
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = cardBgColor)
            ) {
                Column {
                    AboutItem(icon = Icons.Default.Info, title = "App Version", subtitle = "1.0.4")
                    AboutItem(icon = Icons.Default.Lock, title = "Privacy Policy") {
                        val intent = Intent(Intent.ACTION_VIEW, "https://example.com/privacy".toUri())
                        currentContext.startActivity(intent)
                    }
                    AboutItem(icon = Icons.Default.Star, title = "Rate App") {
                        Toast.makeText(currentContext, "Redirecting...", Toast.LENGTH_SHORT).show()
                    }
                    AboutItem(icon = Icons.Default.Share, title = "Share App") {
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, "Check out CALC QUIZ!")
                            type = "text/plain"
                        }
                        currentContext.startActivity(Intent.createChooser(sendIntent, null))
                    }
                    AboutItem(icon = Icons.Default.Email, title = "Contact Developer") {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = "mailto:support@eduapp.com".toUri()
                            putExtra(Intent.EXTRA_SUBJECT, "Feedback")
                        }
                        currentContext.startActivity(intent)
                    }
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun SettingToggleItem(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, accentColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Color.White, fontWeight = FontWeight.Bold)
            Text(text = subtitle, color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
        }
        Switch(
            checked = checked, 
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = accentColor,
                checkedTrackColor = accentColor.copy(alpha = 0.5f),
                uncheckedThumbColor = Color.White.copy(alpha = 0.6f),
                uncheckedTrackColor = Color.White.copy(alpha = 0.1f)
            )
        )
    }
}

@Composable
fun AboutItem(icon: ImageVector, title: String, subtitle: String? = null, onClick: (() -> Unit)? = null) {
    ListItem(
        headlineContent = { Text(title, color = Color.White, fontWeight = FontWeight.Medium) },
        supportingContent = subtitle?.let { { Text(it, color = Color.White.copy(alpha = 0.5f)) } },
        leadingContent = { Icon(icon, contentDescription = null, tint = Color.White.copy(alpha = 0.7f)) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clickable(enabled = onClick != null) { onClick?.invoke() }
    )
}
