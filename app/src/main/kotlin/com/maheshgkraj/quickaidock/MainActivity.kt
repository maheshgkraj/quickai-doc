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
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

private val LightDockColors = lightColorScheme(
    primary = Color(0xFF2B59C3),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE4FF),
    onPrimaryContainer = Color(0xFF00174B),
    secondary = Color(0xFF006874),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF97F0FF),
    onSecondaryContainer = Color(0xFF001F24),
    background = Color(0xFFF7F9FC),
    surface = Color(0xFFF7F9FC),
    surfaceVariant = Color(0xFFE3E8F2),
    onSurfaceVariant = Color(0xFF434753)
)

private val DarkDockColors = darkColorScheme(
    primary = Color(0xFFB4C5FF),
    onPrimary = Color(0xFF00297A),
    primaryContainer = Color(0xFF0B3FA8),
    onPrimaryContainer = Color(0xFFDCE4FF),
    secondary = Color(0xFF4FD8EB),
    onSecondary = Color(0xFF00363D),
    secondaryContainer = Color(0xFF004F58),
    onSecondaryContainer = Color(0xFF97F0FF),
    background = Color(0xFF10131A),
    surface = Color(0xFF10131A),
    surfaceVariant = Color(0xFF252A36),
    onSurfaceVariant = Color(0xFFC3C6D4)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialText = intent?.getStringExtra("initial_text").orEmpty()
        setContent {
            QuickAiDockTheme {
                QuickAiDockScreen(initialText = initialText)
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

private enum class AiTarget(val label: String, val url: String) {
    GOOGLE_FLOW("Google Flow (Veo)", "https://flow.google.com/"),
    KLING_AI("Kling AI", "https://app.klingai.com/"),
    MIDJOURNEY("Midjourney", "https://www.midjourney.com/"),
    LEONARDO_AI("Leonardo.ai", "https://app.leonardo.ai/"),
    GEMINI("Gemini", "https://gemini.google.com/app"),
    CLAUDE("Claude", "https://claude.ai/"),
    CHATGPT("ChatGPT", "https://chatgpt.com/"),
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
    val subtitle: String,
    val defaultAi: AiTarget,
    val promptPrefix: String,
    val isVisualShotPreset: Boolean = false
)

private data class SavedPromptItem(
    val snippet: String,
    val presetTitle: String,
    val aiLabel: String
)

private data class AiRecommendation(
    val target: AiTarget,
    val reason: String
)

private val taskPresets = listOf(
    TaskPreset(
        id = "cinematic_shot",
        title = "Cinematic Shot",
        subtitle = "Prompt-to-video scene builder for Google Flow (Veo) & Kling AI",
        defaultAi = AiTarget.GOOGLE_FLOW,
        promptPrefix = """
            Expand the rough shot idea below into a vivid, ready-to-use prompt-to-video generation prompt.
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
        id = "image_prompt",
        title = "AI Image Prompt",
        subtitle = "Still image, poster, character & asset prompt builder",
        defaultAi = AiTarget.MIDJOURNEY,
        promptPrefix = """
            Turn the rough visual idea below into a rich, detailed still-image generation prompt.
            Include:
            1. Main subject, styling/details, pose or focal object, and composition.
            2. Lighting style, color palette, atmosphere, and camera/lens aesthetic.
            3. Environment details and depth separation.
            4. Clean negative constraints (no blurry artifacts, no extra limbs, no watermarks).
            5. Two quick variable slots ([Style/Medium] and [Lighting/Mood]) for instant tweaking.
        """.trimIndent(),
        isVisualShotPreset = true
    ),
    TaskPreset(
        id = "hallucination_guard",
        title = "Anti-Hallucination",
        subtitle = "Refine vague requests with strict fact & assumption checks",
        defaultAi = AiTarget.CLAUDE,
        promptPrefix = "Rewrite the rough request below into a clear, unambiguous prompt and then answer it accurately following all guardrails."
    ),
    TaskPreset(
        id = "kn_en",
        title = "Kannada ↔ English",
        subtitle = "Natural bilingual translation with everyday phrasing nuances",
        defaultAi = AiTarget.GEMINI,
        promptPrefix = "Translate and explain clearly in both natural everyday Kannada and clear English. Include key vocabulary or phrasing nuances if helpful."
    ),
    TaskPreset(
        id = "study_notes",
        title = "Study Notes",
        subtitle = "Convert raw passages into structured exam-ready summaries",
        defaultAi = AiTarget.CLAUDE,
        promptPrefix = "Turn the following material into structured study notes with clear concepts, examples, and summary bullets."
    ),
    TaskPreset(
        id = "deep_breakdown",
        title = "Step Breakdown",
        subtitle = "Deconstruct complex logic with concrete examples & edge cases",
        defaultAi = AiTarget.DEEPSEEK,
        promptPrefix = "Break down the following logic or concept step by step with concrete examples and edge cases."
    )
)

private fun recommendAiForRequest(text: String, preset: TaskPreset): AiRecommendation {
    val lower = text.lowercase(Locale.ROOT)
    val videoKeywords = listOf(
        "cinematic", "shot", "hero", "video", "scene", "camera", "dolly", "pan",
        "zoom", "9:16", "16:9", "animate", "animation", "reel", "short", "drama",
        "lighting", "slow motion", "action"
    )
    val klingKeywords = listOf("kling", "character motion", "lip sync", "dance", "stunt", "b-roll")
    val leonardoKeywords = listOf("game asset", "sprite", "icon", "concept art", "character design", "environment art", "leonardo")
    val imageKeywords = listOf(
        "image", "poster", "thumbnail", "illustration", "portrait", "wallpaper",
        "artwork", "painting", "logo", "midjourney", "still", "photo"
    )
    val codeKeywords = listOf(
        "code", "kotlin", "python", "sql", "bug", "error", "stacktrace", "gradle",
        "algorithm", "complexity", "function", "class", "api", "json", "regex", "html"
    )
    val kannadaKeywords = listOf("kannada", "ಕನ್ನಡ", "translate", "translation", "meaning", "spoken")

    return when {
        klingKeywords.any { lower.contains(it) } -> AiRecommendation(
            target = AiTarget.KLING_AI,
            reason = "Auto-matched Kling AI for motion & character video generation"
        )
        preset.id == "cinematic_shot" || videoKeywords.any { lower.contains(it) } -> AiRecommendation(
            target = AiTarget.GOOGLE_FLOW,
            reason = "Auto-matched Google Flow (Veo) for prompt-to-video scene generation"
        )
        leonardoKeywords.any { lower.contains(it) } -> AiRecommendation(
            target = AiTarget.LEONARDO_AI,
            reason = "Auto-matched Leonardo.ai for game assets & stylized concept art"
        )
        preset.id == "image_prompt" || imageKeywords.any { lower.contains(it) } -> AiRecommendation(
            target = AiTarget.MIDJOURNEY,
            reason = "Auto-matched Midjourney for high-craft still image & visual art generation"
        )
        codeKeywords.any { lower.contains(it) } || preset.id == "deep_breakdown" -> AiRecommendation(
            target = AiTarget.DEEPSEEK,
            reason = "Auto-matched DeepSeek for code, technical logic & step-by-step analysis"
        )
        kannadaKeywords.any { lower.contains(it) } || preset.id == "kn_en" -> AiRecommendation(
            target = AiTarget.GEMINI,
            reason = "Auto-matched Gemini for bilingual Kannada ↔ English & quick synthesis"
        )
        preset.id == "hallucination_guard" || preset.id == "study_notes" -> AiRecommendation(
            target = AiTarget.CLAUDE,
            reason = "Auto-matched Claude for structured notes & careful anti-hallucination reasoning"
        )
        lower.length > 260 -> AiRecommendation(
            target = AiTarget.CHATGPT,
            reason = "Auto-matched ChatGPT for long-text structuring & clear responses"
        )
        else -> AiRecommendation(
            target = preset.defaultAi,
            reason = "Default for ${preset.title}"
        )
    }
}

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
                        aiLabel = item.optString("ai", AiTarget.GOOGLE_FLOW.label)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAiDockScreen(initialText: String = "") {
    val context = LocalContext.current
    val store = remember { DockStore(context) }

    var selectedPresetIndex by remember { mutableStateOf(0) }
    var selectedStyleIndex by remember { mutableStateOf(0) }
    var selectedFormatIndex by remember { mutableStateOf(0) }
    var selectedGroundingIndex by remember { mutableStateOf(0) }
    var autoPickAi by remember { mutableStateOf(true) }
    var cleanLineBreaks by remember { mutableStateOf(true) }
    var structuredOutput by remember { mutableStateOf(true) }
    var showAdvancedOptions by remember { mutableStateOf(false) }
    var showPromptPreview by remember { mutableStateOf(false) }
    var inputText by remember(initialText) { mutableStateOf(initialText) }

    val presetAiMap = remember {
        mutableStateMapOf<String, AiTarget>().apply { putAll(store.loadPresetAiMap()) }
    }
    val currentPreset = taskPresets[selectedPresetIndex]
    val recommendation = remember(inputText, currentPreset) {
        recommendAiForRequest(inputText, currentPreset)
    }

    LaunchedEffect(autoPickAi, inputText, selectedPresetIndex) {
        if (autoPickAi) {
            presetAiMap.putAll(store.setPresetAi(currentPreset.id, recommendation.target))
        }
    }

    val selectedAi = presetAiMap[currentPreset.id] ?: recommendation.target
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
    val totalToday = dailyCounts.values.sum()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "QuickAI Dock",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Smart AI Router · $totalToday launches today",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(50.dp)
                    ) {
                        Text("Copy Only")
                    }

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
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text(
                            text = "Copy & Open ${selectedAi.label}",
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = currentPreset.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "→ ${selectedAi.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = currentPreset.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }

            SectionLabel("1. Choose Prompt Mode")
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
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(preset.title) }
                    )
                }
            }

            SectionLabel("2. Recommended & Target AI Tool")
            Text(
                text = if (autoPickAi) recommendation.reason else "Manual override active for ${currentPreset.title}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiTarget.entries.forEach { target ->
                    val count = dailyCounts[target] ?: 0
                    FilterChip(
                        selected = selectedAi == target,
                        onClick = {
                            autoPickAi = false
                            presetAiMap.putAll(store.setPresetAi(currentPreset.id, target))
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        label = {
                            Text(if (count > 0) "${target.label} ($count)" else target.label)
                        }
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "3. Your Request, Shot or Image Idea",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${preparedInput.length} chars",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text("e.g. cinematic shot of hero entering temple at dusk...")
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp)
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
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Paste Clipboard")
                        }

                        OutlinedButton(
                            onClick = { inputText = "" },
                            enabled = inputText.isNotEmpty(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Clear")
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showAdvancedOptions = !showAdvancedOptions }
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto-Router, Guardrails & Framing",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${if (autoPickAi) "Auto AI: ON" else "Auto AI: OFF"} · ${selectedFormat.label} · ${selectedGrounding.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = if (showAdvancedOptions) "Hide" else "Customize",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    AnimatedVisibility(visible = showAdvancedOptions) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HorizontalDivider()

                            SwitchOptionRow(
                                title = "Auto-recommend AI tool from request",
                                checked = autoPickAi,
                                onCheckedChange = { autoPickAi = it }
                            )

                            Text("Format / Framing", style = MaterialTheme.typography.labelMedium)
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

                            Text("Hallucination Guard", style = MaterialTheme.typography.labelMedium)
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

                            Text("Response Style", style = MaterialTheme.typography.labelMedium)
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

                            SwitchOptionRow(
                                title = "Clean wrapped line breaks",
                                checked = cleanLineBreaks,
                                onCheckedChange = { cleanLineBreaks = it }
                            )
                            SwitchOptionRow(
                                title = "Require Assumptions & Uncertain sections",
                                checked = structuredOutput,
                                onCheckedChange = { structuredOutput = it }
                            )
                            SwitchOptionRow(
                                title = "Show live refined prompt preview",
                                checked = showPromptPreview,
                                onCheckedChange = { showPromptPreview = it }
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = showPromptPreview) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Refined Prompt Preview",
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

            if (recentPrompts.isNotEmpty()) {
                SectionLabel("Recent Snippets (Tap to Load)")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recentPrompts.forEach { item ->
                        Card(
                            onClick = { inputText = item.snippet },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = item.aiLabel.take(2).uppercase(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.snippet,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "${item.presetTitle} · ${item.aiLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Composable
private fun SwitchOptionRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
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