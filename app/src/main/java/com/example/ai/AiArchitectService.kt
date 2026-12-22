package com.example.ai

import android.util.Log
import com.example.i18n.AppLang
import com.example.model.AiBlueprintResult
import com.example.model.AppProject
import com.example.model.ComponentStyle
import com.example.model.ComponentType
import com.example.model.PreviewPalette
import com.example.model.UiComponent
import com.example.model.UiScreen
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val TAG = "AiArchitectService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class AiArchitectService {

    private val componentSchema = Schema.obj(
        properties = mapOf(
            "type" to Schema.enumeration(
                values = ComponentType.entries.map { it.name },
                description = "Exact Material 3 component type"
            ),
            "labelEn" to Schema.string(description = "Primary label or title in English"),
            "labelAr" to Schema.string(description = "Primary label or title in Arabic"),
            "subTextEn" to Schema.string(description = "Optional secondary text or second metric in English"),
            "subTextAr" to Schema.string(description = "Optional secondary text or second metric in Arabic"),
            "style" to Schema.enumeration(
                values = ComponentStyle.entries.map { it.name },
                description = "Visual style"
            ),
            "iconKey" to Schema.string(description = "One of STAR, HOME, COFFEE, FITNESS, SHOPPING, BOLT, HEART, PERSON, SETTINGS, CHECK, ANALYTICS, BOOKMARK, NOTIFICATION, SEARCH, SPARK, CODE"),
            "progress" to Schema.double(description = "Progress from 0.0 to 1.0 for PROGRESS_BAR")
        ),
        optionalProperties = listOf("subTextEn", "subTextAr", "progress")
    )

    private val screenSchema = Schema.obj(
        properties = mapOf(
            "titleEn" to Schema.string(description = "Short screen title in English"),
            "titleAr" to Schema.string(description = "Short screen title in Arabic"),
            "route" to Schema.string(description = "Lowercase route slug e.g. home, details"),
            "components" to Schema.array(
                items = componentSchema,
                description = "Ordered list of 5 to 8 UI components for this screen"
            )
        )
    )

    private val blueprintSchema = Schema.obj(
        properties = mapOf(
            "nameEn" to Schema.string(description = "Crisp app name in English"),
            "nameAr" to Schema.string(description = "Crisp app name in Arabic"),
            "packageName" to Schema.string(description = "Reverse-DNS Android package name like com.studio.myapp"),
            "description" to Schema.string(description = "Concise one-sentence summary"),
            "paletteKey" to Schema.enumeration(
                values = PreviewPalette.entries.map { it.key },
                description = "Best matching Material 3 color palette preset"
            ),
            "darkPreview" to Schema.boolean(description = "True for luxury dark apps, false for bright editorial/store apps"),
            "summary" to Schema.string(description = "2-sentence overview of the designed UX in the user's language"),
            "screens" to Schema.array(
                items = screenSchema,
                description = "2 cohesive screens (e.g. Home and Detail/Rewards/Settings)"
            )
        )
    )

    private fun blueprintConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = blueprintSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun reviewConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val blueprintSystemInstruction = content {
        text(
            "You are DroidCraft AI Architect, a principal Android & Material 3 UI designer. " +
                "Generate refined, realistic, bilingual (Arabic & English) mobile app blueprints strictly matching the JSON schema. " +
                "Always provide BOTH natural Arabic (labelAr, subTextAr, titleAr, nameAr) and crisp English (labelEn, subTextEn, titleEn, nameEn). " +
                "Start each screen with a TOP_BAR and include realistic, domain-authentic content (no lorem ipsum)."
        )
    }

    private val reviewSystemInstruction = content {
        text(
            "You are a senior Android Jetpack Compose architect. " +
                "Review the provided app structure and generated code concisely, highlighting 3-4 high-impact improvements " +
                "covering accessibility, RTL/Arabic polish, state management, and Material 3 design refinement."
        )
    }

    private val primaryBlueprintModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = blueprintConfig(ThinkingLevel.LOW),
            systemInstruction = blueprintSystemInstruction
        )
    }

    private val fallbackBlueprintModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = blueprintConfig(ThinkingLevel.MINIMAL),
            systemInstruction = blueprintSystemInstruction
        )
    }

    private val primaryReviewModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = reviewConfig(ThinkingLevel.LOW),
            systemInstruction = reviewSystemInstruction
        )
    }

    private val fallbackReviewModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = reviewConfig(ThinkingLevel.MINIMAL),
            systemInstruction = reviewSystemInstruction
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { phrase -> phrase in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateBlueprint(
        userPrompt: String,
        lang: AppLang,
        onStatusProgress: (Int) -> Unit = {}
    ): AiBlueprintResult {
        val fullPrompt = if (lang == AppLang.AR) {
            "صمم تطبيق أندرويد متكامل وأنيق بناءً على الوصف التالي (اكتب حقل summary بالعربية، ووفر النصوص بكل من العربية والإنجليزية): $userPrompt"
        } else {
            "Design a refined Android app blueprint for the following request (write the summary in English, and populate BOTH Arabic and English labels): $userPrompt"
        }

        val jsonText = runWithFallback(primaryBlueprintModel, fallbackBlueprintModel) { model ->
            val buffer = StringBuilder()
            var chunkCount = 0
            model.generateContentStream(fullPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    chunkCount++
                    onStatusProgress(buffer.length)
                }
            }
            buffer.toString()
        }

        require(jsonText.isNotBlank()) { "AI returned an empty response." }
        return parseBlueprint(jsonText)
    }

    suspend fun reviewProjectStream(
        project: AppProject,
        lang: AppLang,
        onChunk: (String) -> Unit
    ): String {
        val screenSummary = project.screens.joinToString("\n") { screen ->
            val cmpList = screen.components.joinToString(", ") { "${it.type.name}(${it.labelEn})" }
            "- Screen '${screen.titleEn}' (${screen.route}): $cmpList"
        }
        val prompt = if (lang == AppLang.AR) {
            "راجع هذا المشروع الأندرويد واقترح تحسينات عملية باللغة العربية:\n" +
                "الاسم: ${project.nameAr} / ${project.nameEn}\n" +
                "الحزمة: ${project.packageName}\n" +
                "minSdk: ${project.minSdk}, targetSdk: ${project.targetSdk}\n" +
                "اللون: ${project.paletteKey}, داكن: ${project.darkPreview}, RTL: ${project.rtlPreview}\n" +
                "الشاشات:\n$screenSummary"
        } else {
            "Review this Android app project and suggest practical improvements in English:\n" +
                "Name: ${project.nameEn} / ${project.nameAr}\n" +
                "Package: ${project.packageName}\n" +
                "minSdk: ${project.minSdk}, targetSdk: ${project.targetSdk}\n" +
                "Palette: ${project.paletteKey}, Dark: ${project.darkPreview}, RTL: ${project.rtlPreview}\n" +
                "Screens:\n$screenSummary"
        }

        return runWithFallback(primaryReviewModel, fallbackReviewModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    private fun parseBlueprint(rawJson: String): AiBlueprintResult {
        val root = JSONObject(rawJson)
        val screensArray = root.getJSONArray("screens")
        val screens = mutableListOf<UiScreen>()
        for (i in 0 until screensArray.length().coerceAtMost(6)) {
            val sObj = screensArray.getJSONObject(i)
            val cmpsArray = sObj.optJSONArray("components")
            val components = mutableListOf<UiComponent>()
            if (cmpsArray != null) {
                for (j in 0 until cmpsArray.length().coerceAtMost(14)) {
                    val cObj = cmpsArray.getJSONObject(j)
                    components.add(
                        UiComponent(
                            id = "ai_${UUID.randomUUID().toString().take(7)}",
                            type = ComponentType.fromName(cObj.optString("type")),
                            labelEn = cObj.optString("labelEn"),
                            labelAr = cObj.optString("labelAr"),
                            subTextEn = cObj.optString("subTextEn"),
                            subTextAr = cObj.optString("subTextAr"),
                            style = ComponentStyle.fromName(cObj.optString("style")),
                            iconKey = cObj.optString("iconKey").ifBlank { "SPARK" },
                            checked = true,
                            progress = cObj.optDouble("progress", 0.65).toFloat().coerceIn(0f, 1f)
                        )
                    )
                }
            }
            screens.add(
                UiScreen(
                    id = "scr_${UUID.randomUUID().toString().take(7)}",
                    titleEn = sObj.optString("titleEn").ifBlank { "Screen ${i + 1}" },
                    titleAr = sObj.optString("titleAr").ifBlank { "شاشة ${i + 1}" },
                    route = sObj.optString("route")
                        .lowercase()
                        .replace(Regex("[^a-z0-9_]"), "")
                        .ifBlank { "screen_${i + 1}" },
                    components = components
                )
            )
        }

        val nameEn = root.optString("nameEn").ifBlank { "AI Studio App" }.take(80)
        val rawPkg = root.optString("packageName").lowercase().replace(Regex("[^a-z0-9._]"), "")
        val packageName = if (rawPkg.contains(".") && rawPkg.length >= 6) rawPkg.take(120)
        else "com.studio.${nameEn.lowercase().replace(Regex("[^a-z0-9]"), "").ifBlank { "app" }}"

        return AiBlueprintResult(
            nameEn = nameEn,
            nameAr = root.optString("nameAr").ifBlank { nameEn }.take(80),
            packageName = packageName,
            description = root.optString("description").take(400),
            paletteKey = PreviewPalette.fromKey(root.optString("paletteKey")).key,
            darkPreview = root.optBoolean("darkPreview", true),
            summary = root.optString("summary").take(600),
            screens = screens.ifEmpty {
                listOf(UiScreen(titleEn = "Home", titleAr = "الرئيسية", route = "home"))
            }
        )
    }
}
