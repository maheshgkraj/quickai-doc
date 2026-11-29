package com.maheshgkraj.quickaidock

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

enum class AiTarget(val label: String, val url: String) {
    GEMINI("Gemini", "https://gemini.google.com/app"),
    CHATGPT("ChatGPT", "https://chatgpt.com/"),
    CLAUDE("Claude", "https://claude.ai/new"),
    DEEPSEEK("DeepSeek", "https://chat.deepseek.com/")
}

data class TaskPreset(val title: String, val prefix: String)

val defaultPresets = listOf(
    TaskPreset("Fix & Polish English", "Rewrite this clearly and politely in natural English:\n\n"),
    TaskPreset("Kannada ↔ English Helper", "Translate and explain clearly in both English and Kannada:\n\n"),
    TaskPreset("Explain Simply", "Explain this in simple, easy-to-understand points:\n\n"),
    TaskPreset("Key Summary", "Summarize the key points concisely:\n\n")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                QuickAiDockScreen(initialText = "")
            }
        }
    }
}

class ProcessTextActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val selectedText = intent?.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString().orEmpty()
        setContent {
            MaterialTheme {
                QuickAiDockScreen(initialText = selectedText)
            }
        }
    }
}

@Composable
fun QuickAiDockScreen(initialText: String = "") {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf(initialText) }
    var selectedPreset by remember { mutableStateOf(defaultPresets.first()) }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("QuickAI Dock", style = MaterialTheme.typography.headlineSmall)

            Text("1. Choose Task", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                defaultPresets.take(2).forEach { preset ->
                    FilterChip(
                        selected = selectedPreset == preset,
                        onClick = { selectedPreset = preset },
                        label = { Text(preset.title, maxLines = 1) }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                defaultPresets.drop(2).forEach { preset ->
                    FilterChip(
                        selected = selectedPreset == preset,
                        onClick = { selectedPreset = preset },
                        label = { Text(preset.title, maxLines = 1) }
                    )
                }
            }

            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                label = { Text("Enter or paste your text") }
            )

            Text("2. Open with Prompt Copied", style = MaterialTheme.typography.titleSmall)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AiTarget.entries) { target ->
                    Button(
                        onClick = {
                            val finalPrompt = selectedPreset.prefix + inputText.trim()
                            copyPromptToClipboard(context, finalPrompt)
                            openInCustomTab(context, target.url)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Copy & Open ${target.label}")
                    }
                }
            }
        }
    }
}

private fun copyPromptToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("QuickAI Prompt", text))
    Toast.makeText(context, "Prompt copied — paste in chat", Toast.LENGTH_SHORT).show()
}

private fun openInCustomTab(context: Context, url: String) {
    val customTabsIntent = CustomTabsIntent.Builder()
        .setShowTitle(true)
        .build()
    customTabsIntent.launchUrl(context, Uri.parse(url))
}