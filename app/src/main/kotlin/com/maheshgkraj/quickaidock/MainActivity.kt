package com.maheshgkraj.quickaidock

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val LightDockColors = lightColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = Color(0xFF0D9488),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF134E4A),
    background = Color(0xFFF8FAFC),
    surface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569)
)

private val DarkDockColors = darkColorScheme(
    primary = Color(0xFF93C5FD),
    onPrimary = Color(0xFF1E3A8A),
    primaryContainer = Color(0xFF1D4ED8),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF5EEAD4),
    onSecondary = Color(0xFF134E4A),
    secondaryContainer = Color(0xFF115E59),
    onSecondaryContainer = Color(0xFFCCFBF1),
    background = Color(0xFF0F172A),
    surface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialText = intent?.getStringExtra("initial_text").orEmpty()
        setContent {
            QuickAiDockTheme {
                QuickAiDockApp(initialText = initialText)
            }
        }
    }
}

@Composable
private fun QuickAiDockTheme(content: @Composable () -> Unit) {
    val darkTheme = isSystemInDarkTheme()
    val context = LocalContext.current
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && darkTheme -> dynamicDarkColorScheme(context)
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !darkTheme -> dynamicLightColorScheme(context)
        darkTheme -> DarkDockColors
        else -> LightDockColors
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}

@Composable
private fun AmbientBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val verticalGradient = Brush.verticalGradient(
        colors = listOf(
            scheme.primaryContainer.copy(alpha = 0.34f),
            scheme.surface,
            scheme.secondaryContainer.copy(alpha = 0.22f)
        )
    )
    val spotlightGlow = Brush.radialGradient(
        colors = listOf(
            scheme.primary.copy(alpha = 0.16f),
            Color.Transparent
        ),
        center = Offset(240f, 120f),
        radius = 680f
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(verticalGradient)
            .background(spotlightGlow)
    ) {
        content()
    }
}

private enum class BottomTab(val label: String) {
    CREATE("Create"),
    HISTORY("History"),
    TOOLS("AI Guide")
}

private enum class AiTarget(
    val label: String,
    val category: String,
    val bestFor: String,
    val url: String
) {
    GOOGLE_FLOW("Google Flow (Veo)", "Video", "Cinematic shots & 9:16 / 16:9 AI video scenes", "https://flow.google.com/"),
    KLING_AI("Kling AI", "Video", "Dynamic character motion, action & lip-sync video", "https://app.klingai.com/"),
    MIDJOURNEY("Midjourney", "Image", "High-craft posters, dramatic art & thumbnails", "https://www.midjourney.com/"),
    LEONARDO_AI("Leonardo.ai", "Image", "Game assets, characters & concept art", "https://app.leonardo.ai/"),
    GEMINI("Gemini", "Chat & Bilingual", "Kannada ↔ English translation & quick synthesis", "https://gemini.google.com/app"),
    CLAUDE("Claude", "Writing & Notes", "Fact-checked writing, summaries & study notes", "https://claude.ai/"),
    CHATGPT("ChatGPT", "General", "Structured drafts, brainstorming & Q&A", "https://chatgpt.com/"),
    DEEPSEEK("DeepSeek", "Code & Logic", "Programming, debugging, math & step-by-step logic", "https://chat.deepseek.com/")
}

private enum class ContextStyle(val label: String, val instruction: String) {
    BALANCED("Balanced", "Keep the output clear, accurate, and easy to scan."),
    SPOKEN("Spoken / Simple", "Use everyday conversational phrasing and plain words."),
    STUDY("Study / Exam", "Structure with concise headings, definitions, and key takeaways.")
}

private enum class OutputFormat(val label: String, val spec: String) {
    VERTICAL_9_16("9:16 Vertical", "Framing: 9:16 vertical mobile composition with clean headroom."),
    CINEMA_16_9("16:9 Cinema", "Framing: 16:9 widescreen cinematic frame with foreground/background depth."),
    STANDARD_TEXT("Standard Text", "Format: Clean structured text response.")
}

private enum class GroundingLevel(val label: String, val rules: String) {
    STRICT_FACTS(
        "Strict Fact Check",
        """
        - Do NOT guess or fabricate facts, statistics, quotes, URLs, or dates.
        - Explicitly state what cannot be verified if information is missing.
        - Separate confirmed points from assumptions.
        """.trimIndent()
    ),
    SOURCE_ONLY(
        "Source Text Only",
        """
        - Answer ONLY using information explicitly in the provided text.
        - If missing, state: "Not found in the provided text."
        """.trimIndent()
    ),
    REASONED_GUIDE(
        "Clear & Grounded",
        """
        - Give a direct, well-structured answer with practical steps.
        - Label any assumptions clearly.
        """.trimIndent()
    )
}

private data class TaskPreset(
    val id: String,
    val title: String,
    val defaultAi: AiTarget,
    val promptPrefix: String,
    val isVisualShotPreset: Boolean = false,
    val isCustom: Boolean = false
)

private data class StarterSample(
    val label: String,
    val text: String,
    val presetIndex: Int
)

private data class SavedPromptItem(
    val snippet: String,
    val presetTitle: String,
    val aiLabel: String,
    val pinned: Boolean = false
)

private data class AiRecommendation(
    val target: AiTarget,
    val reason: String
)

private val builtInPresets = listOf(
    TaskPreset(
        id = "cinematic_shot",
        title = "Video Shot",
        defaultAi = AiTarget.GOOGLE_FLOW,
        promptPrefix = """
            Expand the rough shot idea below into a vivid, ready-to-use prompt-to-video generation prompt.
            Include subject & action motion, camera framing/movement, lighting/atmosphere, negative constraints (no extra limbs, no text watermarks, no face morphing), and two quick [Setting] / [Mood] variable slots.
        """.trimIndent(),
        isVisualShotPreset = true
    ),
    TaskPreset(
        id = "image_prompt",
        title = "Image",
        defaultAi = AiTarget.MIDJOURNEY,
        promptPrefix = """
            Turn the rough visual idea below into a detailed still-image generation prompt with subject styling, composition, lighting, color mood, and clean negative constraints.
        """.trimIndent(),
        isVisualShotPreset = true
    ),
    TaskPreset(
        id = "hallucination_guard",
        title = "Fact-Check",
        defaultAi = AiTarget.CLAUDE,
        promptPrefix = "Rewrite the request below into a clear, unambiguous prompt and answer it accurately following all guardrails."
    ),
    TaskPreset(
        id = "kn_en",
        title = "Kannada ↔ Eng",
        defaultAi = AiTarget.GEMINI,
        promptPrefix = "Translate and explain clearly in both natural everyday Kannada and clear English, noting helpful phrasing nuances."
    ),
    TaskPreset(
        id = "study_notes",
        title = "Study Notes",
        defaultAi = AiTarget.CLAUDE,
        promptPrefix = "Turn the following material into structured study notes with clear concepts, examples, and summary bullets."
    ),
    TaskPreset(
        id = "deep_breakdown",
        title = "Code & Logic",
        defaultAi = AiTarget.DEEPSEEK,
        promptPrefix = "Break down the following code, logic, or concept step by step with concrete examples and edge cases."
    )
)

private val starterSamples = listOf(
    StarterSample(
        label = "Try: Hero Shot",
        text = "Cinematic shot of hero entering ancient temple courtyard at dusk in rain",
        presetIndex = 0
    ),
    StarterSample(
        label = "Try: Poster Image",
        text = "Dramatic mystery thriller poster with golden clockwork key and misty ruins",
        presetIndex = 1
    ),
    StarterSample(
        label = "Try: Kannada ↔ Eng",
        text = "Explain clearly in Kannada and English how edge caching reduces latency",
        presetIndex = 3
    )
)

private fun recommendAiForRequest(text: String, preset: TaskPreset): AiRecommendation {
    if (preset.isCustom) {
        return AiRecommendation(preset.defaultAi, "Saved default for ${preset.title}")
    }
    val lower = text.lowercase(Locale.ROOT)
    val videoKeywords = listOf("cinematic", "shot", "hero", "video", "scene", "camera", "dolly", "pan", "9:16", "16:9", "animate", "reel", "short", "drama")
    val klingKeywords = listOf("kling", "character motion", "lip sync", "dance", "stunt")
    val leonardoKeywords = listOf("game asset", "sprite", "icon", "concept art", "character design", "leonardo")
    val imageKeywords = listOf("image", "poster", "thumbnail", "illustration", "portrait", "wallpaper", "artwork", "logo", "midjourney")
    val codeKeywords = listOf("code", "kotlin", "python", "sql", "bug", "error", "gradle", "algorithm", "function", "class", "api", "json", "html")
    val kannadaKeywords = listOf("kannada", "ಕನ್ನಡ", "translate", "translation", "meaning")

    return when {
        klingKeywords.any { lower.contains(it) } -> AiRecommendation(AiTarget.KLING_AI, "Best for character motion & video")
        preset.id == "cinematic_shot" || videoKeywords.any { lower.contains(it) } -> AiRecommendation(AiTarget.GOOGLE_FLOW, "Best for prompt-to-video scenes")
        leonardoKeywords.any { lower.contains(it) } -> AiRecommendation(AiTarget.LEONARDO_AI, "Best for game assets & concept art")
        preset.id == "image_prompt" || imageKeywords.any { lower.contains(it) } -> AiRecommendation(AiTarget.MIDJOURNEY, "Best for detailed still visuals")
        codeKeywords.any { lower.contains(it) } || preset.id == "deep_breakdown" -> AiRecommendation(AiTarget.DEEPSEEK, "Best for code & step-by-step logic")
        kannadaKeywords.any { lower.contains(it) } || preset.id == "kn_en" -> AiRecommendation(AiTarget.GEMINI, "Best for Kannada ↔ English & quick answers")
        preset.id == "hallucination_guard" || preset.id == "study_notes" -> AiRecommendation(AiTarget.CLAUDE, "Best for structured notes & fact checks")
        lower.length > 260 -> AiRecommendation(AiTarget.CHATGPT, "Best for organizing long text")
        else -> AiRecommendation(preset.defaultAi, "Recommended for ${preset.title}")
    }
}

private class DockStore(context: Context) {
    private val prefs = context.getSharedPreferences("quickai_dock_prefs", Context.MODE_PRIVATE)
    private val todayKey: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun loadDailyCounts(): Map<AiTarget, Int> {
        val savedDate = prefs.getString("usage_date", "")
        if (savedDate != todayKey) {
            prefs.edit().putString("usage_date", todayKey).putString("usage_json", "{}").apply()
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
        prefs.edit().putString("usage_date", todayKey).putString("usage_json", obj.toString()).apply()
        return current
    }

    fun resetDailyCounts(): Map<AiTarget, Int> {
        prefs.edit().putString("usage_date", todayKey).putString("usage_json", "{}").apply()
        return AiTarget.entries.associateWith { 0 }
    }

    fun loadCustomPresets(): List<TaskPreset> {
        val raw = prefs.getString("custom_presets", "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrElse { JSONArray() }
        val result = mutableListOf<TaskPreset>()
        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            val title = item.optString("title", "").trim()
            val prefix = item.optString("prefix", "").trim()
            if (title.isNotEmpty() && prefix.isNotEmpty()) {
                val aiName = item.optString("ai", AiTarget.GEMINI.name)
                val targetAi = AiTarget.entries.firstOrNull { it.name == aiName } ?: AiTarget.GEMINI
                result.add(
                    TaskPreset(
                        id = item.optString("id", UUID.randomUUID().toString()),
                        title = title,
                        defaultAi = targetAi,
                        promptPrefix = prefix,
                        isVisualShotPreset = item.optBoolean("visual", false),
                        isCustom = true
                    )
                )
            }
        }
        return result
    }

    private fun persistCustomPresets(list: List<TaskPreset>): List<TaskPreset> {
        val arr = JSONArray()
        list.forEach { preset ->
            arr.put(
                JSONObject().apply {
                    put("id", preset.id)
                    put("title", preset.title)
                    put("prefix", preset.promptPrefix)
                    put("ai", preset.defaultAi.name)
                    put("visual", preset.isVisualShotPreset)
                }
            )
        }
        prefs.edit().putString("custom_presets", arr.toString()).apply()
        return list
    }

    fun addCustomPreset(
        title: String,
        promptPrefix: String,
        defaultAi: AiTarget,
        isVisual: Boolean
    ): List<TaskPreset> {
        val updated = loadCustomPresets() + TaskPreset(
            id = "custom_${UUID.randomUUID()}",
            title = title.trim(),
            defaultAi = defaultAi,
            promptPrefix = promptPrefix.trim(),
            isVisualShotPreset = isVisual,
            isCustom = true
        )
        return persistCustomPresets(updated)
    }

    fun deleteCustomPreset(id: String): List<TaskPreset> {
        val updated = loadCustomPresets().filterNot { it.id == id }
        return persistCustomPresets(updated)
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
                        presetTitle = item.optString("preset", builtInPresets.first().title),
                        aiLabel = item.optString("ai", AiTarget.GOOGLE_FLOW.label),
                        pinned = item.optBoolean("pinned", false)
                    )
                )
            }
        }
        return result.sortedByDescending { it.pinned }
    }

    private fun persistPrompts(list: List<SavedPromptItem>): List<SavedPromptItem> {
        val sorted = list.sortedByDescending { it.pinned }.take(15)
        val arr = JSONArray()
        sorted.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("snippet", item.snippet)
                    put("preset", item.presetTitle)
                    put("ai", item.aiLabel)
                    put("pinned", item.pinned)
                }
            )
        }
        prefs.edit().putString("recent_prompts", arr.toString()).apply()
        return sorted
    }

    fun saveRecentPrompt(snippet: String, presetTitle: String, aiLabel: String): List<SavedPromptItem> {
        val cleaned = snippet.trim()
        if (cleaned.isEmpty()) return loadRecentPrompts()
        val existing = loadRecentPrompts()
        val wasPinned = existing.firstOrNull { it.snippet == cleaned }?.pinned ?: false
        val updated = buildList {
            add(SavedPromptItem(cleaned, presetTitle, aiLabel, pinned = wasPinned))
            existing.filterNot { it.snippet == cleaned }.forEach { add(it) }
        }
        return persistPrompts(updated)
    }

    fun togglePin(snippet: String): List<SavedPromptItem> {
        val updated = loadRecentPrompts().map {
            if (it.snippet == snippet) it.copy(pinned = !it.pinned) else it
        }
        return persistPrompts(updated)
    }

    fun deletePrompt(snippet: String): List<SavedPromptItem> {
        val updated = loadRecentPrompts().filterNot { it.snippet == snippet }
        return persistPrompts(updated)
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
        append("\n\nRules:\n")
        append(grounding.rules)
        if (requireStructuredSections && !preset.isVisualShotPreset) {
            append("\n- Include clear headings: 'Answer', 'Assumptions', and 'Uncertain / Needs Verification'.")
        }
        append("\n\nInput:\n")
        append(preparedInput)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAiDockApp(initialText: String = "") {
    val context = LocalContext.current
    val store = remember { DockStore(context) }

    var customPresets by remember { mutableStateOf(store.loadCustomPresets()) }
    val allPresets = remember(customPresets) { builtInPresets + customPresets }

    var currentTab by remember { mutableStateOf(BottomTab.CREATE) }
    var selectedPresetIndex by remember { mutableStateOf(0) }
    var selectedStyleIndex by remember { mutableStateOf(0) }
    var selectedFormatIndex by remember { mutableStateOf(0) }
    var selectedGroundingIndex by remember { mutableStateOf(0) }
    var autoPickAi by remember { mutableStateOf(true) }
    var manualAi by remember { mutableStateOf(AiTarget.GOOGLE_FLOW) }
    var cleanLineBreaks by remember { mutableStateOf(true) }
    var structuredOutput by remember { mutableStateOf(true) }
    var showPreview by remember { mutableStateOf(false) }

    var showOptionsSheet by remember { mutableStateOf(false) }
    var showAiPickerSheet by remember { mutableStateOf(false) }
    var showNewPresetSheet by remember { mutableStateOf(false) }

    var inputText by remember(initialText) { mutableStateOf(initialText) }
    var dailyCounts by remember { mutableStateOf(store.loadDailyCounts()) }
    var recentPrompts by remember { mutableStateOf(store.loadRecentPrompts()) }

    val safePresetIndex = selectedPresetIndex.coerceIn(0, allPresets.lastIndex)
    val currentPreset = allPresets[safePresetIndex]
    val recommendation = remember(inputText, currentPreset) {
        recommendAiForRequest(inputText, currentPreset)
    }

    LaunchedEffect(inputText, safePresetIndex) {
        if (autoPickAi) {
            manualAi = recommendation.target
        }
    }

    val activeAi = if (autoPickAi) recommendation.target else manualAi
    val selectedStyle = ContextStyle.entries[selectedStyleIndex]
    val selectedFormat = OutputFormat.entries[selectedFormatIndex]
    val selectedGrounding = GroundingLevel.entries[selectedGroundingIndex]

    val preparedInput = normalizeSourceText(inputText, cleanLineBreaks)
    val finalPrompt = buildRefinedPrompt(
        preset = currentPreset,
        style = selectedStyle,
        format = selectedFormat,
        grounding = selectedGrounding,
        preparedInput = preparedInput,
        requireStructuredSections = structuredOutput
    )

    val cardBorder = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (currentTab) {
                            BottomTab.CREATE -> "QuickAI Dock"
                            BottomTab.HISTORY -> "Saved & Recent"
                            BottomTab.TOOLS -> "AI Tool Guide"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    if (currentTab == BottomTab.CREATE) {
                        IconButton(onClick = { showOptionsSheet = true }) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = "Prompt Settings"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        bottomBar = {
            Column {
                if (currentTab == BottomTab.CREATE) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        tonalElevation = 4.dp,
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (preparedInput.isBlank()) {
                                        Toast.makeText(context, "Enter or paste text first", Toast.LENGTH_SHORT).show()
                                        return@OutlinedButton
                                    }
                                    copyPromptToClipboard(context, finalPrompt)
                                    recentPrompts = store.saveRecentPrompt(
                                        snippet = preparedInput,
                                        presetTitle = currentPreset.title,
                                        aiLabel = activeAi.label
                                    )
                                    Toast.makeText(context, "Prompt copied", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                modifier = Modifier.height(50.dp)
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy")
                            }

                            Button(
                                onClick = {
                                    if (preparedInput.isBlank()) {
                                        Toast.makeText(context, "Enter or paste text first", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    copyPromptToClipboard(context, finalPrompt)
                                    dailyCounts = store.incrementCount(activeAi)
                                    recentPrompts = store.saveRecentPrompt(
                                        snippet = preparedInput,
                                        presetTitle = currentPreset.title,
                                        aiLabel = activeAi.label
                                    )
                                    openInCustomTab(context, activeAi.url)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Text(
                                    text = "Copy & Open ${activeAi.label}",
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                ) {
                    NavigationBarItem(
                        selected = currentTab == BottomTab.CREATE,
                        onClick = { currentTab = BottomTab.CREATE },
                        icon = {
                            Icon(
                                if (currentTab == BottomTab.CREATE) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome,
                                contentDescription = "Create"
                            )
                        },
                        label = { Text("Create") }
                    )
                    NavigationBarItem(
                        selected = currentTab == BottomTab.HISTORY,
                        onClick = { currentTab = BottomTab.HISTORY },
                        icon = {
                            Icon(
                                if (currentTab == BottomTab.HISTORY) Icons.Rounded.History else Icons.Outlined.History,
                                contentDescription = "History"
                            )
                        },
                        label = { Text("History") }
                    )
                    NavigationBarItem(
                        selected = currentTab == BottomTab.TOOLS,
                        onClick = { currentTab = BottomTab.TOOLS },
                        icon = {
                            Icon(
                                if (currentTab == BottomTab.TOOLS) Icons.Rounded.BarChart else Icons.Outlined.BarChart,
                                contentDescription = "AI Guide"
                            )
                        },
                        label = { Text("AI Guide") }
                    )
                }
            }
        }
    ) { innerPadding ->
        AmbientBackdrop {
            when (currentTab) {
                BottomTab.CREATE -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            border = cardBorder,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = inputText,
                                    onValueChange = { inputText = it },
                                    placeholder = {
                                        Text("Describe a shot, image, question, or paste text...")
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(155.dp)
                                )

                                if (inputText.isBlank()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        starterSamples.forEach { sample ->
                                            AssistChip(
                                                onClick = {
                                                    inputText = sample.text
                                                    selectedPresetIndex = sample.presetIndex
                                                },
                                                label = { Text(sample.label, style = MaterialTheme.typography.labelSmall) }
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        TextButton(
                                            onClick = {
                                                val pasted = readClipboardText(context)
                                                if (pasted.isNotBlank()) {
                                                    inputText = pasted
                                                } else {
                                                    Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp)
                                        ) {
                                            Icon(Icons.Outlined.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Paste")
                                        }
                                        if (inputText.isNotEmpty()) {
                                            TextButton(
                                                onClick = { inputText = "" },
                                                contentPadding = PaddingValues(horizontal = 8.dp)
                                            ) {
                                                Text("Clear")
                                            }
                                        }
                                    }

                                    TextButton(
                                        onClick = { showPreview = !showPreview },
                                        contentPadding = PaddingValues(horizontal = 8.dp)
                                    ) {
                                        Text(if (showPreview) "Hide Prompt" else "Preview Prompt")
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            allPresets.forEachIndexed { index, preset ->
                                FilterChip(
                                    selected = safePresetIndex == index,
                                    onClick = {
                                        selectedPresetIndex = index
                                        if (preset.isVisualShotPreset && selectedFormatIndex == OutputFormat.STANDARD_TEXT.ordinal) {
                                            selectedFormatIndex = OutputFormat.VERTICAL_9_16.ordinal
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    label = { Text(preset.title) }
                                )
                            }

                            AssistChip(
                                onClick = { showNewPresetSheet = true },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.Add,
                                        contentDescription = "New Preset",
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("New") }
                            )
                        }

                        Card(
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { showAiPickerSheet = true }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (autoPickAi) "Recommended: ${activeAi.label}" else "Selected: ${activeAi.label}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = if (autoPickAi) recommendation.reason else "${activeAi.category} · Tap to switch",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Text(
                                        text = "Change",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        if (showPreview) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                border = cardBorder,
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Generated Prompt",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = finalPrompt,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }

                BottomTab.HISTORY -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (recentPrompts.isEmpty()) {
                            Text(
                                text = "No saved snippets yet. Copy or launch a prompt from Create to see it here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            recentPrompts.forEach { item ->
                                Card(
                                    onClick = {
                                        inputText = item.snippet
                                        val matchedIndex = allPresets.indexOfFirst { it.title == item.presetTitle }
                                        if (matchedIndex >= 0) {
                                            selectedPresetIndex = matchedIndex
                                        }
                                        currentTab = BottomTab.CREATE
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    border = cardBorder,
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.snippet,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = "${item.presetTitle} · ${item.aiLabel}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = {
                                            copyPromptToClipboard(context, item.snippet)
                                            Toast.makeText(context, "Snippet copied", Toast.LENGTH_SHORT).show()
                                        }) {
                                            Icon(
                                                imageVector = Icons.Outlined.ContentCopy,
                                                contentDescription = "Copy Snippet",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { recentPrompts = store.togglePin(item.snippet) }) {
                                            Icon(
                                                imageVector = if (item.pinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                                                contentDescription = "Pin",
                                                tint = if (item.pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { recentPrompts = store.deletePrompt(item.snippet) }) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = "Delete",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                BottomTab.TOOLS -> {
                    val totalToday = dailyCounts.values.sum()
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Today's Launches: $totalToday",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (totalToday > 0) {
                                TextButton(onClick = {
                                    dailyCounts = store.resetDailyCounts()
                                    Toast.makeText(context, "Today's counts reset", Toast.LENGTH_SHORT).show()
                                }) {
                                    Text("Reset Today")
                                }
                            }
                        }

                        AiTarget.entries.forEach { target ->
                            val count = dailyCounts[target] ?: 0
                            Card(
                                onClick = {
                                    autoPickAi = false
                                    manualAi = target
                                    currentTab = BottomTab.CREATE
                                },
                                shape = RoundedCornerShape(16.dp),
                                border = cardBorder,
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${target.label} · ${target.category}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = target.bestFor,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer)
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "$count today",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewPresetSheet) {
        var newTitle by remember { mutableStateOf("") }
        var newInstruction by remember { mutableStateOf("") }
        var newDefaultAi by remember { mutableStateOf(AiTarget.GEMINI) }
        var newIsVisual by remember { mutableStateOf(false) }

        ModalBottomSheet(onDismissRequest = { showNewPresetSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "New Custom Preset",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text("Preset Name (e.g. Drama Scene)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = newInstruction,
                    onValueChange = { newInstruction = it },
                    label = { Text("Prompt Instruction") },
                    placeholder = { Text("e.g. Expand into a 9:16 tense thriller scene with dialogue...") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                )

                Text("Default AI Tool", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AiTarget.entries.forEach { target ->
                        FilterChip(
                            selected = newDefaultAi == target,
                            onClick = { newDefaultAi = target },
                            label = { Text(target.label) }
                        )
                    }
                }

                SwitchRow("Visual / Video preset (skip text headings)", newIsVisual) {
                    newIsVisual = it
                }

                Button(
                    onClick = {
                        if (newTitle.isBlank() || newInstruction.isBlank()) {
                            Toast.makeText(context, "Enter both name and instruction", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        customPresets = store.addCustomPreset(
                            title = newTitle,
                            promptPrefix = newInstruction,
                            defaultAi = newDefaultAi,
                            isVisual = newIsVisual
                        )
                        selectedPresetIndex = builtInPresets.size + customPresets.lastIndex
                        showNewPresetSheet = false
                        Toast.makeText(context, "Custom preset saved", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Save Preset", fontWeight = FontWeight.SemiBold)
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showAiPickerSheet) {
        ModalBottomSheet(onDismissRequest = { showAiPickerSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Choose AI Tool",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Auto", style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.width(6.dp))
                        Switch(
                            checked = autoPickAi,
                            onCheckedChange = {
                                autoPickAi = it
                                if (it) showAiPickerSheet = false
                            }
                        )
                    }
                }

                AiTarget.entries.forEach { target ->
                    Card(
                        onClick = {
                            autoPickAi = false
                            manualAi = target
                            showAiPickerSheet = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (activeAi == target) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "${target.label} (${target.category})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = target.bestFor,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showOptionsSheet) {
        ModalBottomSheet(onDismissRequest = { showOptionsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Prompt Options",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text("Framing / Ratio", style = MaterialTheme.typography.labelLarge)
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

                Text("Accuracy Guardrail", style = MaterialTheme.typography.labelLarge)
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

                Text("Tone & Style", style = MaterialTheme.typography.labelLarge)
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

                HorizontalDivider()

                SwitchRow("Clean wrapped line breaks", cleanLineBreaks) { cleanLineBreaks = it }
                SwitchRow("Include Assumptions & Verify sections", structuredOutput) { structuredOutput = it }

                if (customPresets.isNotEmpty()) {
                    HorizontalDivider()
                    Text("Your Custom Presets", style = MaterialTheme.typography.labelLarge)
                    customPresets.forEach { preset ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(preset.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "Default: ${preset.defaultAi.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = {
                                customPresets = store.deleteCustomPreset(preset.id)
                                selectedPresetIndex = 0
                                Toast.makeText(context, "Deleted ${preset.title}", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete Custom Preset")
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SwitchRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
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