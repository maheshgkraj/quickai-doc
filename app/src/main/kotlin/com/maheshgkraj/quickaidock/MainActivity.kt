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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialText = intent?.getStringExtra("initial_text").orEmpty()
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    QuickAiDockScreen(initialText = initialText)
                }
            }
        }
    }
}

private enum class AiTarget(val label: String, val url: String) {
    GEMINI("Gemini", "https://gemini.google.com/app"),
    CHATGPT("ChatGPT", "https://chatgpt.com/"),
    CLAUDE("Claude", "https://claude.ai/"),
    DEEPSEEK("DeepSeek", "https://chat.deepseek.com/")
}

private enum class ContextStyle(val label: String, val instruction: String) {
    BALANCED("Balanced", "Keep the output clear, accurate, and easy to scan."),
    SPOKEN("Spoken / Simple", "Use everyday conversational phrasing and plain words suitable for speaking out loud."),
    STUDY("Study / Exam", "Structure with concise headings, definitions, key takeaways, and quick revision points.")
}

private enum class OutputFormat(val label: String, val spec: String) {
    VERTICAL_9_16("9:16 Vertical", "Framing: 9:16 vertical mobile/shorts composition with clean vertical headroom and subject centered in the safe zone."),
    CINEMA_16_9("16:9 Cinema", "Framing: 16:9 widescreen cinematic frame with balanced foreground, midground, and background depth."),
    STANDARD_TEXT("Standard Text", "Format: Clean structured text response.")
}

private enum class GroundingLevel(val label: String, val rules: String) {
    STRICT_FACTS(
        "Strict Fact Check",
        """
        - Do NOT guess, fabricate, or extrapolate facts, statistics, quotes, URLs, or dates.
        - If information is missing or uncertain, explicitly say what cannot be verified.
        - Separate confirmed points from any necessary assumptions.
        """.trimIndent()
    ),
    SOURCE_ONLY(
        "Source Text Only",
        """
        - Answer ONLY using information explicitly present in the provided text below.
        - If the answer is not in the provided text, state clearly: "Not found in the provided text."
        - Do not bring in outside facts unless explicitly asked.
        """.trimIndent()
    ),
    REASONED_GUIDE(
        "Clear & Grounded",
        """
        - Give a direct, well-structured answer with practical steps or examples.
        - Clearly label any assumptions or trade-offs.
        - Flag ambiguities in the user's request before answering if needed.
        """.trimIndent()
    )
}

private data class TaskPreset(
    val id: String,
    val title: String,
    val defaultAi: AiTarget,
    val promptPrefix: String,
    val isVisualShotPreset: Boolean = false
)

private data class SavedPromptItem(
    val snippet: String,
    val presetTitle: String,
    val aiLabel: String
)

private val taskPresets = listOf(
    TaskPreset(
        id = "cinematic_shot",
        title = "Cinematic Shot Prompt",
        defaultAi = AiTarget.GEMINI,
        promptPrefix = """
            Expand the rough shot idea below into a vivid, production-ready AI video/image generation prompt.
            Include:
            1. Subject, wardrobe, expression, and exact entrance/action motion.
            2. Shot framing, camera movement, and focal length/lens feel.
            3. Lighting direction, atmosphere/weather, color palette, and depth layers.
            4. Motion consistency and negative constraints (no extra limbs, no text watermarks, no face morphing).
            5. Two quick variable slots ([Setting/Location] and [Mood/Lighting]) so the user can customize in one second.
        """.trimIndent(),
        isVisualShotPreset = true
    ),
    TaskPreset(
        id = "hallucination_guard",
        title = "Anti-Hallucination Prompt",
        defaultAi = AiTarget.CLAUDE,
        promptPrefix = "Rewrite the rough request below into a clear, unambiguous prompt and then answer it accurately following all guardrails."
    ),
    TaskPreset(
        id = "kn_en",
        title = "Kannada ↔ English Helper",
        defaultAi = AiTarget.GEMINI,
        promptPrefix = "Translate and explain clearly in both natural everyday Kannada and clear English. Include key vocabulary or phrasing nuances if helpful."
    ),
    TaskPreset(
        id = "study_notes",
        title = "Lecture & Study Notes",
        defaultAi = AiTarget.CLAUDE,
        promptPrefix = "Turn the following material into structured study notes with clear concepts, examples, and summary bullets."
    ),
    TaskPreset(
        id = "deep_breakdown",
        title = "Step-by-Step Breakdown",
        defaultAi = AiTarget.DEEPSEEK,
        promptPrefix = "Break down the following logic or concept step by step with concrete examples and edge cases."
    )
)

private class DockStore(context: Context) {
    private val prefs = context.getSharedPreferences("quickai_dock_prefs", Context.MODE_PRIVATE)
    private val todayKey: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun loadDailyCounts(): Map<AiTarget, Int> {
        val savedDate = prefs.getString("usage_date", "")
        if (savedDate != todayKey) {
            prefs.edit()
                .putString("usage_date", todayKey)
                .putString("usage_json", "{}")
                .apply()
            return AiTarget.entries.associateWith { 0 }
        }
        val raw = prefs.getString("usage_json", "{}") ?: "{}"
        val obj = runCatching { JSONObject(raw) }.getOrElse { JSONObject() }
        return AiTarget.entries.associateWith { target -> obj.optInt(target.name, 0) }
    }

    fun incrementCount(target: AiTarget): Map<AiTarget, Int> {
        val current = loadDailyCounts().toMutableMap()
        current[target] = (current[target] ?: 0) + 1
        val obj = JSONObject()
        current.forEach { (ai, count) -> obj.put(ai.name, count) }
        prefs.edit()
            .putString("usage_date", todayKey)
            .putString("usage_json", obj.toString())
            .apply()
        return current
    }

    fun loadRecentPrompts(): List<SavedPromptItem> {
        val raw = prefs.getString("recent_prompts", "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrElse { JSONArray() }
        val result = mutableListOf<SavedPromptItem>()
        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            val snippet = item.optString("snippet", "").trim()
            if (snippet.isNotEmpty()) {
                result.add(
                    SavedPromptItem(
                        snippet = snippet,
                        presetTitle = item.optString("preset", taskPresets.first().title),
                        aiLabel = item.optString("ai", AiTarget.GEMINI.label)
                    )
                )
            }
        }
        return result
    }

    fun saveRecentPrompt(snippet: String, presetTitle: String, aiLabel: String): List<SavedPromptItem> {
        val cleaned = snippet.trim()
        if (cleaned.isEmpty()) return loadRecentPrompts()
        val updated = buildList {
            add(SavedPromptItem(cleaned, presetTitle, aiLabel))
            loadRecentPrompts()
                .filterNot { it.snippet == cleaned }
                .take(7)
                .forEach { add(it) }
        }
        val arr = JSONArray()
        updated.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("snippet", item.snippet)
                    put("preset", item.presetTitle)
                    put("ai", item.aiLabel)
                }
            )
        }
        prefs.edit().putString("recent_prompts", arr.toString()).apply()
        return updated
    }

    fun loadPresetAiMap(): Map<String, AiTarget> {
        val raw = prefs.getString("preset_ai_map", "{}") ?: "{}"
        val obj = runCatching { JSONObject(raw) }.getOrElse { JSONObject() }
        return taskPresets.associate { preset ->
            val savedName = obj.optString(preset.id, preset.defaultAi.name)
            val resolved = runCatching { AiTarget.valueOf(savedName) }.getOrDefault(preset.defaultAi)
            preset.id to resolved
        }
    }

    fun setPresetAi(presetId: String, target: AiTarget): Map<String, AiTarget> {
        val updated = loadPresetAiMap().toMutableMap().apply { put(presetId, target) }
        val obj = JSONObject()
        updated.forEach { (id, ai) -> obj.put(id, ai.name) }
        prefs.edit().putString("preset_ai_map", obj.toString()).apply()
        return updated
    }
}

private fun normalizeSourceText(raw: String, cleanLineBreaks: Boolean): String {
    if (!cleanLineBreaks) return raw.trim()
    return raw
        .replace("\r\n", "\n")
        .replace(Regex("(?<!\\n)\\n(?!\\n)"), " ")
        .replace(Regex("[ \\t]+"), " ")
        .replace(Regex("\\n{3,}"), "\n\n")
        .trim()
}

private fun buildRefinedPrompt(
    preset: TaskPreset,
    style: ContextStyle,
    format: OutputFormat,
    grounding: GroundingLevel,
    preparedInput: String,
    requireStructuredSections: Boolean
): String {
    return buildString {
        append("Objective:\n")
        append(preset.promptPrefix)
        append("\n\n")
        append(format.spec)
        append("\nStyle: ")
        append(style.instruction)
        append("\n\nAnti-Hallucination & Consistency Rules:\n")
        append(grounding.rules)
        if (requireStructuredSections && !preset.isVisualShotPreset) {
            append("\n- Format the output with clear headings: 'Answer', 'Assumptions & Limits', and 'Uncertain / Needs Verification'.")
        }
        append("\n\nRough Input:\n")
        append(preparedInput)
    }
}

@Composable
fun QuickAiDockScreen(initialText: String = "") {
    val context = LocalContext.current
    val store = remember { DockStore(context) }

    var selectedPresetIndex by remember { mutableStateOf(0) }
    var selectedStyleIndex by remember { mutableStateOf(0) }
    var selectedFormatIndex by remember { mutableStateOf(0) }
    var selectedGroundingIndex by remember { mutableStateOf(0) }
    var cleanLineBreaks by remember { mutableStateOf(true) }
    var structuredOutput by remember { mutableStateOf(true) }
    var showPromptPreview by remember { mutableStateOf(false) }
    var inputText by remember(initialText) { mutableStateOf(initialText) }

    val presetAiMap = remember {
        mutableStateMapOf<String, AiTarget>().apply { putAll(store.loadPresetAiMap()) }
    }
    val currentPreset = taskPresets[selectedPresetIndex]
    val selectedAi = presetAiMap[currentPreset.id] ?: currentPreset.defaultAi
    val selectedStyle = ContextStyle.entries[selectedStyleIndex]
    val selectedFormat = OutputFormat.entries[selectedFormatIndex]
    val selectedGrounding = GroundingLevel.entries[selectedGroundingIndex]

    var dailyCounts by remember { mutableStateOf(store.loadDailyCounts()) }
    var recentPrompts by remember { mutableStateOf(store.loadRecentPrompts()) }

    val preparedInput = normalizeSourceText(inputText, cleanLineBreaks)
    val finalPrompt = buildRefinedPrompt(
        preset = currentPreset,
        style = selectedStyle,
        format = selectedFormat,
        grounding = selectedGrounding,
        preparedInput = preparedInput,
        requireStructuredSections = structuredOutput
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "QuickAI Dock",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Today's Launches",
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = AiTarget.entries.joinToString(" · ") { "${it.label}: ${dailyCounts[it] ?: 0}" },
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Text(text = "Task Preset", style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            taskPresets.forEachIndexed { index, preset ->
                FilterChip(
                    selected = selectedPresetIndex == index,
                    onClick = {
                        selectedPresetIndex = index
                        if (preset.isVisualShotPreset && selectedFormatIndex == OutputFormat.STANDARD_TEXT.ordinal) {
                            selectedFormatIndex = OutputFormat.VERTICAL_9_16.ordinal
                        }
                    },
                    label = { Text(preset.title) }
                )
            }
        }

        Text(text = "Format / Framing", style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutputFormat.entries.forEachIndexed { index, fmt ->
                FilterChip(
                    selected = selectedFormatIndex == index,
                    onClick = { selectedFormatIndex = index },
                    label = { Text(fmt.label) }
                )
            }
        }

        Text(text = "Hallucination Guard", style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GroundingLevel.entries.forEachIndexed { index, level ->
                FilterChip(
                    selected = selectedGroundingIndex == index,
                    onClick = { selectedGroundingIndex = index },
                    label = { Text(level.label) }
                )
            }
        }

        Text(text = "Response Style", style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ContextStyle.entries.forEachIndexed { index, style ->
                FilterChip(
                    selected = selectedStyleIndex == index,
                    onClick = { selectedStyleIndex = index },
                    label = { Text(style.label) }
                )
            }
        }

        Text(text = "Route To", style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AiTarget.entries.forEach { target ->
                FilterChip(
                    selected = selectedAi == target,
                    onClick = {
                        presetAiMap.putAll(store.setPresetAi(currentPreset.id, target))
                    },
                    label = { Text(target.label) }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Clean wrapped line breaks",
                style = MaterialTheme.typography.bodyMedium
            )
            Switch(
                checked = cleanLineBreaks,
                onCheckedChange = { cleanLineBreaks = it }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Require Assumptions & Uncertain sections",
                style = MaterialTheme.typography.bodyMedium
            )
            Switch(
                checked = structuredOutput,
                onCheckedChange = { structuredOutput = it }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Preview refined prompt",
                style = MaterialTheme.typography.bodyMedium
            )
            Switch(
                checked = showPromptPreview,
                onCheckedChange = { showPromptPreview = it }
            )
        }

        OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            label = { Text("Rough Request, Shot Idea, or Source Text") },
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    val pasted = readClipboardText(context)
                    if (pasted.isNotBlank()) {
                        inputText = pasted
                        Toast.makeText(context, "Pasted from clipboard", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Paste Clipboard")
            }

            OutlinedButton(
                onClick = { inputText = "" },
                modifier = Modifier.weight(1f)
            ) {
                Text("Clear")
            }
        }

        if (showPromptPreview) {
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Refined Prompt Preview",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = finalPrompt,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Button(
            onClick = {
                copyPromptToClipboard(context, finalPrompt)
                dailyCounts = store.incrementCount(selectedAi)
                recentPrompts = store.saveRecentPrompt(
                    snippet = preparedInput,
                    presetTitle = currentPreset.title,
                    aiLabel = selectedAi.label
                )
                openInCustomTab(context, selectedAi.url)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Copy & Open ${selectedAi.label}")
        }

        OutlinedButton(
            onClick = {
                copyPromptToClipboard(context, finalPrompt)
                recentPrompts = store.saveRecentPrompt(
                    snippet = preparedInput,
                    presetTitle = currentPreset.title,
                    aiLabel = selectedAi.label
                )
                Toast.makeText(context, "Refined prompt copied", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Copy Refined Prompt")
        }

        if (recentPrompts.isNotEmpty()) {
            Text(text = "Recent Snippets", style = MaterialTheme.typography.titleSmall)
            recentPrompts.forEach { item ->
                OutlinedCard(
                    onClick = { inputText = item.snippet },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = item.snippet,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "${item.presetTitle} · Last used ${item.aiLabel}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

private fun readClipboardText(context: Context): String {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = clipboard.primaryClip ?: return ""
    if (clip.itemCount == 0) return ""
    return clip.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
}

private fun copyPromptToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("QuickAI Prompt", text))
}

private fun openInCustomTab(context: Context, url: String) {
    val uri = Uri.parse(url)
    try {
        val customTabsIntent = CustomTabsIntent.Builder().build()
        customTabsIntent.launchUrl(context, uri)
    } catch (_: Exception) {
        try {
            val fallbackIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallbackIntent)
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open $url", Toast.LENGTH_SHORT).show()
        }
    }
}