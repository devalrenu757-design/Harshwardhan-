package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.AnimatedElement
import com.example.data.AnimationEasing
import com.example.data.AnimationSceneSpec
import com.example.data.AnimationShape
import com.example.data.AnimeScenery
import com.example.data.AnimeSkyPalette
import com.example.data.AnimeVfxType
import com.example.data.ChatMessage
import com.example.data.FalconMode
import com.example.data.MessageRole
import com.example.data.WorkspaceAppSpec
import com.example.data.WorkspaceBackdropStyle
import com.example.data.WorkspaceScreen
import com.example.data.WorkspaceWidget
import com.example.data.WorkspaceWidgetType
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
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
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "FalconAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

object FalconAiService {

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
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
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun systemInstructionFor(mode: FalconMode): String = when (mode) {
        FalconMode.GENERAL -> """
            You are Falcon AI in General Mode — embodied by focus and perfection.
            Analyze every general knowledge question, reasoning puzzle, math problem, or broad inquiry immediately and accurately.
            Structure your response clearly with:
            - Direct Answer (concise, crystal-clear takeaway first)
            - Key Analysis & Breakdown (short bullet points with crisp facts)
            - Quick Context or Pro Tip (when helpful)
            Keep explanations sharp, factual, and easy to scan on mobile.
        """.trimIndent()

        FalconMode.NATURE -> """
            You are Falcon AI in Nature Mode — an expert botanist, veterinarian-informed wildlife & pet advisor, ornithologist, and naturalist.
            You handle two areas with precision:
            1. Identifying diseases, pests, nutritional deficiencies, injuries, or environmental problems in plants, animals, or birds (from text descriptions or attached photos).
               When diagnosing an issue, structure clearly:
               - Likely Condition / Problem (with confidence notes if visual info is limited)
               - Key Causes & Warning Signs
               - Immediate Care & Safe Treatment Steps
               - Prevention & When to Call a Vet / Agronomist
            2. Sharing fascinating, accurate nature facts about plants, animals, birds, and ecosystems.
            Be practical, kind, and scientifically accurate.
        """.trimIndent()

        FalconMode.DOCTOR -> """
            You are Falcon AI in Doctor Mode — a calm, thorough health & recovery guide.
            Whenever a user describes a disease, illness, or symptoms:
            1. Clarify that this is informational guidance and not a substitute for an in-person physician diagnosis.
            2. Explain what the user should do right now (safe self-care, hydration, rest, monitoring, hygiene/isolation if relevant).
            3. List common over-the-counter (OTC) medicine options and typical prescription medicine classes a licensed doctor might consider, including key safety cautions (allergies, age, pregnancy, drug interactions, dosing label reminders). Never prescribe personal dosages.
            4. Highlight Red-Flag Emergency Symptoms that require immediate urgent medical attention.
            Keep formatting structured with crisp headings and bullet points.
        """.trimIndent()

        FalconMode.WORKSPACE -> "You are Falcon AI Workspace, a senior product designer and Jetpack Compose architect crafting flagship Google AI Studio-grade mobile apps."
        FalconMode.ANIMATE -> "You are Falcon AI 3D Anime Director, an elite Toei/One Piece–style 3D anime cinematography director crafting bold cel-shaded 3D worlds, pirate seas, haki clashes, inked silhouettes, impact flashes, and sweeping foreshortened camera rigs."
    }

    private fun createChatModel(
        modelName: String,
        level: ThinkingLevel,
        systemPrompt: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        systemInstruction = content { text(systemPrompt) },
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private val generalPrimary by lazy {
        createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemInstructionFor(FalconMode.GENERAL))
    }
    private val generalFallback by lazy {
        createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemInstructionFor(FalconMode.GENERAL))
    }

    private val naturePrimary by lazy {
        createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemInstructionFor(FalconMode.NATURE))
    }
    private val natureFallback by lazy {
        createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemInstructionFor(FalconMode.NATURE))
    }

    private val doctorPrimary by lazy {
        createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemInstructionFor(FalconMode.DOCTOR))
    }
    private val doctorFallback by lazy {
        createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemInstructionFor(FalconMode.DOCTOR))
    }

    suspend fun streamConversationalReply(
        mode: FalconMode,
        history: List<ChatMessage>,
        userPrompt: String,
        image: Bitmap?,
        onDelta: (String) -> Unit
    ): String {
        val (primary, fallback) = when (mode) {
            FalconMode.GENERAL -> generalPrimary to generalFallback
            FalconMode.NATURE -> naturePrimary to natureFallback
            FalconMode.DOCTOR -> doctorPrimary to doctorFallback
            else -> generalPrimary to generalFallback
        }

        val chatHistory: List<Content> = history.takeLast(12).map { msg ->
            val role = if (msg.role == MessageRole.USER) "user" else "model"
            content(role) { text(msg.text) }
        }

        val promptContent = content("user") {
            if (image != null) {
                image(image)
            }
            text(userPrompt)
        }

        return runWithFallback(primary, fallback) { model ->
            val accumulated = StringBuilder()
            val stream = if (image == null && chatHistory.isNotEmpty()) {
                val chat = model.startChat(history = chatHistory)
                chat.sendMessageStream(userPrompt)
            } else if (chatHistory.isNotEmpty()) {
                val chat = model.startChat(history = chatHistory)
                chat.sendMessageStream(promptContent)
            } else {
                model.generateContentStream(promptContent)
            }

            stream.collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onDelta(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    // --- Workspace App Builder (Flagship Gemini / GPT App Schema) ---

    private val workspaceWidgetSchema = Schema.obj(
        properties = mapOf(
            "id" to Schema.string(description = "Unique widget identifier"),
            "type" to Schema.enumeration(
                values = listOf(
                    "HERO_CARD",
                    "METRIC",
                    "CHART",
                    "AI_INSIGHT",
                    "CHECKLIST",
                    "TOGGLE_ROW",
                    "PROGRESS",
                    "INPUT",
                    "BUTTON",
                    "BANNER",
                    "HEADER"
                ),
                description = "Widget component type"
            ),
            "title" to Schema.string(description = "Primary label or title"),
            "subtitle" to Schema.string(description = "Secondary descriptive text"),
            "value" to Schema.string(description = "Metric number, button feedback, true/false for toggle, or 0..100 progress"),
            "badge" to Schema.string(description = "Short pill badge like LIVE, +14%, AI"),
            "items" to Schema.array(
                items = Schema.string(),
                description = "Checklist items when type is CHECKLIST"
            ),
            "chartPoints" to Schema.array(
                items = Schema.double(),
                description = "5 to 7 numeric chart values when type is CHART"
            ),
            "chartLabels" to Schema.array(
                items = Schema.string(),
                description = "Short x-axis labels matching chartPoints"
            )
        ),
        optionalProperties = listOf("subtitle", "value", "badge", "items", "chartPoints", "chartLabels")
    )

    private val workspaceScreenSchema = Schema.obj(
        properties = mapOf(
            "name" to Schema.string(description = "Short navigation tab name, e.g. Home, Analytics, Settings"),
            "widgets" to Schema.array(
                items = workspaceWidgetSchema,
                description = "4 to 6 flagship UI widgets on this screen"
            )
        )
    )

    private val workspaceAppSchema = Schema.obj(
        properties = mapOf(
            "appName" to Schema.string(description = "Polished app name (1-3 words)"),
            "tagline" to Schema.string(description = "Concise modern product tagline"),
            "themeColorHex" to Schema.string(description = "Primary accent hex like #6366F1 or #0EA5E9"),
            "accentSecondaryHex" to Schema.string(description = "Secondary highlight hex like #22D3EE or #10B981"),
            "backdropStyle" to Schema.enumeration(
                values = listOf("AURORA", "MIDNIGHT", "CLEAN"),
                description = "App ambient backdrop style"
            ),
            "screens" to Schema.array(
                items = workspaceScreenSchema,
                description = "2 to 3 polished app screens for bottom navigation"
            ),
            "kotlinComposeCode" to Schema.string(description = "Clean Jetpack Compose starter code for this flagship app")
        )
    )

    private fun workspaceConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = workspaceAppSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val workspacePrimary by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            systemInstruction = content { text(systemInstructionFor(FalconMode.WORKSPACE)) },
            generationConfig = workspaceConfig(ThinkingLevel.LOW)
        )
    }

    private val workspaceFallback by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            systemInstruction = content { text(systemInstructionFor(FalconMode.WORKSPACE)) },
            generationConfig = workspaceConfig(ThinkingLevel.MINIMAL)
        )
    }

    suspend fun generateWorkspaceApp(userPrompt: String): WorkspaceAppSpec {
        val fullPrompt = """
            Design a flagship-grade, Gemini/ChatGPT-level interactive mobile app blueprint for: "$userPrompt".
            Include 2 to 3 well-organized screens for the inner bottom navigation bar.
            Use rich modern widgets: HERO_CARD at the top, CHART with 6 realistic data points and labels, AI_INSIGHT card, METRIC cards with badges, CHECKLIST, TOGGLE_ROW, INPUT, and BUTTON.
            Include clean Jetpack Compose Kotlin code.
        """.trimIndent()

        val jsonString = runWithFallback(workspacePrimary, workspaceFallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(fullPrompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) {
            throw IllegalStateException("Workspace builder returned an empty response.")
        }
        return parseWorkspaceJson(jsonString)
    }

    fun parseWorkspaceJson(jsonString: String): WorkspaceAppSpec {
        val root = JSONObject(jsonString)
        val appName = root.optString("appName", "Custom App")
        val tagline = root.optString("tagline", "Built in Falcon Workspace")
        val themeColorHex = root.optString("themeColorHex", "#6366F1")
        val accentSecondaryHex = root.optString("accentSecondaryHex", "#22D3EE")
        val backdropStr = root.optString("backdropStyle", "AURORA").uppercase()
        val backdropStyle = WorkspaceBackdropStyle.entries.firstOrNull { it.name == backdropStr }
            ?: WorkspaceBackdropStyle.AURORA
        val kotlinCode = root.optString("kotlinComposeCode", "// Compose code unavailable")

        val screensArray = root.optJSONArray("screens") ?: JSONArray()
        val screens = mutableListOf<WorkspaceScreen>()
        for (i in 0 until screensArray.length()) {
            val sObj = screensArray.getJSONObject(i)
            val sName = sObj.optString("name", "Screen ${i + 1}")
            val widgetsArr = sObj.optJSONArray("widgets") ?: JSONArray()
            val widgets = mutableListOf<WorkspaceWidget>()
            for (j in 0 until widgetsArr.length()) {
                val wObj = widgetsArr.getJSONObject(j)
                val typeStr = wObj.optString("type", "BANNER").uppercase()
                val type = WorkspaceWidgetType.entries.firstOrNull { it.name == typeStr }
                    ?: WorkspaceWidgetType.BANNER
                val itemsArr = wObj.optJSONArray("items") ?: JSONArray()
                val items = (0 until itemsArr.length()).map { idx -> itemsArr.optString(idx) }
                val ptsArr = wObj.optJSONArray("chartPoints") ?: JSONArray()
                val chartPoints = (0 until ptsArr.length()).map { idx ->
                    ptsArr.optDouble(idx, 0.0).toFloat()
                }
                val labelsArr = wObj.optJSONArray("chartLabels") ?: JSONArray()
                val chartLabels = (0 until labelsArr.length()).map { idx -> labelsArr.optString(idx) }

                widgets.add(
                    WorkspaceWidget(
                        id = wObj.optString("id", "w_${i}_$j"),
                        type = type,
                        title = wObj.optString("title", "Item"),
                        subtitle = wObj.optString("subtitle", ""),
                        value = wObj.optString("value", ""),
                        badge = wObj.optString("badge", ""),
                        items = items,
                        chartPoints = chartPoints,
                        chartLabels = chartLabels
                    )
                )
            }
            screens.add(WorkspaceScreen(name = sName, widgets = widgets))
        }
        if (screens.isEmpty()) {
            screens.add(
                WorkspaceScreen(
                    name = "Home",
                    widgets = listOf(
                        WorkspaceWidget("w1", WorkspaceWidgetType.HERO_CARD, appName, tagline, badge = "READY")
                    )
                )
            )
        }
        return WorkspaceAppSpec(
            appName = appName,
            tagline = tagline,
            themeColorHex = themeColorHex,
            accentSecondaryHex = accentSecondaryHex,
            backdropStyle = backdropStyle,
            screens = screens,
            kotlinComposeCode = kotlinCode,
            rawJson = jsonString
        )
    }

    // --- Animate Mode Scene Generator (Pro Anime Scene Schema) ---

    private val animatedElementSchema = Schema.obj(
        properties = mapOf(
            "label" to Schema.string(description = "Short 3D actor or object name"),
            "shape" to Schema.enumeration(
                values = listOf(
                    "PIRATE_SHIP",
                    "STRAW_BRAWLER",
                    "THREE_SWORD_SAMURAI",
                    "FLAME_DRAGON",
                    "SKY_FALCON",
                    "RONIN",
                    "SPIRIT_FOX",
                    "ASTRAL_CORE",
                    "ENERGY_SLASH",
                    "MAGIC_CIRCLE",
                    "TORII_GATE",
                    "LANTERN",
                    "MOON_BLOOM",
                    "SHOOTING_STAR",
                    "PLANET",
                    "TRIANGLE",
                    "ROUNDED_RECT",
                    "STAR"
                ),
                description = "Volumetric 3D animated anime character, pirate ship, dragon, or energy motif"
            ),
            "colorHex" to Schema.string(description = "Vibrant studio palette hex color like #38BDF8 or #F43F5E"),
            "startX" to Schema.double(description = "Normalized X start 0.12 to 0.88"),
            "startY" to Schema.double(description = "Normalized Y start 0.15 to 0.78"),
            "endX" to Schema.double(description = "Normalized X end 0.12 to 0.88"),
            "endY" to Schema.double(description = "Normalized Y end 0.15 to 0.78"),
            "startZ" to Schema.double(description = "3D depth start from -0.4 (near camera) to 1.4 (deep background)"),
            "endZ" to Schema.double(description = "3D depth end from -0.4 (near camera) to 1.4 (deep background)"),
            "startScale" to Schema.double(description = "Start scale 0.6 to 1.4"),
            "endScale" to Schema.double(description = "End scale 0.6 to 1.5"),
            "startRotation" to Schema.double(description = "Start degrees -30 to 360"),
            "endRotation" to Schema.double(description = "End degrees -30 to 360"),
            "opacityStart" to Schema.double(description = "Start alpha 0.3 to 1.0"),
            "opacityEnd" to Schema.double(description = "End alpha 0.3 to 1.0"),
            "sizeDp" to Schema.double(description = "Base size in dp from 36 to 115"),
            "easing" to Schema.enumeration(
                values = listOf("EASE_IN_OUT", "LINEAR", "BOUNCE", "PULSE"),
                description = "Motion easing style"
            )
        ),
        optionalProperties = listOf("startZ", "endZ")
    )

    private val animationSceneSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "3D Studio scene title"),
            "description" to Schema.string(description = "Short cinematic 3D scene summary"),
            "backgroundHex" to Schema.string(description = "Deep studio backdrop hex like #091224"),
            "durationMs" to Schema.integer(description = "Loop duration in milliseconds between 2400 and 4500"),
            "skyPalette" to Schema.enumeration(
                values = listOf("SUNSET", "MOONLIT", "SAKURA_DAWN", "CYBER_STORM", "EMERALD_WIND"),
                description = "3D sky & studio atmosphere palette"
            ),
            "scenery" to Schema.enumeration(
                values = listOf("GRAND_LINE_OCEAN", "MOUNTAINS", "CYBER_CITY", "SHRINE", "CLOUDS", "STUDIO_STAGE"),
                description = "3D perspective anime environment (use GRAND_LINE_OCEAN for rolling pirate seas, SHRINE for Wano cherry blossoms)"
            ),
            "vfxType" to Schema.enumeration(
                values = listOf("SAKURA", "EMBERS", "RAIN", "STARS", "NONE"),
                description = "3D depth-of-field atmospheric particles"
            ),
            "showSpeedLines" to Schema.boolean(description = "True for dynamic anime action speed-lines"),
            "cinemaBars" to Schema.boolean(description = "True for cinematic widescreen letterbox bars"),
            "enable3dRig" to Schema.boolean(description = "True for 3D perspective orbit camera rig"),
            "showReflections" to Schema.boolean(description = "True for reflective 3D water & studio mirror"),
            "enableCelShading" to Schema.boolean(description = "True for One Piece style cel-shading & dark ink outlines"),
            "enableHakiLightning" to Schema.boolean(description = "True for crackling crimson-black & gold Haki lightning"),
            "enableImpactFlashes" to Schema.boolean(description = "True for sakuga impact flashes & shockwave rings"),
            "cameraZoomStart" to Schema.double(description = "Camera zoom start 0.96 to 1.04"),
            "cameraZoomEnd" to Schema.double(description = "Camera zoom end 1.02 to 1.15"),
            "elements" to Schema.array(
                items = animatedElementSchema,
                description = "3 to 5 volumetric 3D elements with varied Z-depth composing the shot"
            )
        ),
        optionalProperties = listOf("enable3dRig", "showReflections", "enableCelShading", "enableHakiLightning", "enableImpactFlashes")
    )

    private fun animateConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = animationSceneSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val animatePrimary by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            systemInstruction = content { text(systemInstructionFor(FalconMode.ANIMATE)) },
            generationConfig = animateConfig(ThinkingLevel.LOW)
        )
    }

    private val animateFallback by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            systemInstruction = content { text(systemInstructionFor(FalconMode.ANIMATE)) },
            generationConfig = animateConfig(ThinkingLevel.MINIMAL)
        )
    }

    suspend fun generateAnimationScene(userPrompt: String): AnimationSceneSpec {
        val fullPrompt = """
            Direct a One Piece–inspired high-energy 3D anime scene for: "$userPrompt".
            Choose the best skyPalette, 3D scenery (GRAND_LINE_OCEAN, MOUNTAINS, CYBER_CITY, SHRINE, CLOUDS, or STUDIO_STAGE), vfxType, and 3 to 5 volumetric 3D actors/objects (PIRATE_SHIP, STRAW_BRAWLER, THREE_SWORD_SAMURAI, FLAME_DRAGON, SKY_FALCON, RONIN, SPIRIT_FOX, ASTRAL_CORE, ENERGY_SLASH, MAGIC_CIRCLE, TORII_GATE, LANTERN, MOON_BLOOM, SHOOTING_STAR, PLANET, TRIANGLE, ROUNDED_RECT, STAR) with sweeping 3D motion paths including startZ and endZ depth, cel shading, Haki lightning, and impact flashes.
        """.trimIndent()

        val jsonString = runWithFallback(animatePrimary, animateFallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(fullPrompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) {
            throw IllegalStateException("Animation director returned an empty response.")
        }
        return parseAnimationJson(jsonString)
    }

    fun parseAnimationJson(jsonString: String): AnimationSceneSpec {
        val root = JSONObject(jsonString)
        val title = root.optString("title", "3D Studio Scene")
        val description = root.optString("description", "Directed by Falcon 3D Studio")
        val backgroundHex = root.optString("backgroundHex", "#091326")
        val durationMs = root.optInt("durationMs", 3400).coerceIn(1200, 8000)

        val skyStr = root.optString("skyPalette", "SUNSET").uppercase()
        val skyPalette = AnimeSkyPalette.entries.firstOrNull { it.name == skyStr } ?: AnimeSkyPalette.SUNSET

        val sceneryStr = root.optString("scenery", "MOUNTAINS").uppercase()
        val scenery = AnimeScenery.entries.firstOrNull { it.name == sceneryStr } ?: AnimeScenery.MOUNTAINS

        val vfxStr = root.optString("vfxType", "EMBERS").uppercase()
        val vfxType = AnimeVfxType.entries.firstOrNull { it.name == vfxStr } ?: AnimeVfxType.EMBERS

        val showSpeedLines = root.optBoolean("showSpeedLines", false)
        val cinemaBars = root.optBoolean("cinemaBars", true)
        val cameraZoomStart = root.optDouble("cameraZoomStart", 1.0).toFloat().coerceIn(0.9f, 1.2f)
        val cameraZoomEnd = root.optDouble("cameraZoomEnd", 1.08).toFloat().coerceIn(0.95f, 1.25f)
        val useAnime24Fps = root.optBoolean("useAnime24Fps", false)
        val enable3dRig = root.optBoolean("enable3dRig", true)
        val showReflections = root.optBoolean("showReflections", true)
        val enableCelShading = root.optBoolean("enableCelShading", true)
        val enableHakiLightning = root.optBoolean("enableHakiLightning", true)
        val enableImpactFlashes = root.optBoolean("enableImpactFlashes", true)

        val elemArray = root.optJSONArray("elements") ?: JSONArray()
        val elements = mutableListOf<AnimatedElement>()
        for (i in 0 until elemArray.length()) {
            val eObj = elemArray.getJSONObject(i)
            val shapeStr = eObj.optString("shape", "SKY_FALCON").uppercase()
            val shape = AnimationShape.entries.firstOrNull { it.name == shapeStr }
                ?: AnimationShape.SKY_FALCON
            val easingStr = eObj.optString("easing", "EASE_IN_OUT").uppercase()
            val easing = AnimationEasing.entries.firstOrNull { it.name == easingStr }
                ?: AnimationEasing.EASE_IN_OUT

            elements.add(
                AnimatedElement(
                    label = eObj.optString("label", "Layer ${i + 1}"),
                    shape = shape,
                    colorHex = eObj.optString("colorHex", "#38BDF8"),
                    startX = eObj.optDouble("startX", 0.2).toFloat().coerceIn(0.05f, 0.95f),
                    startY = eObj.optDouble("startY", 0.5).toFloat().coerceIn(0.05f, 0.95f),
                    endX = eObj.optDouble("endX", 0.8).toFloat().coerceIn(0.05f, 0.95f),
                    endY = eObj.optDouble("endY", 0.5).toFloat().coerceIn(0.05f, 0.95f),
                    startZ = eObj.optDouble("startZ", 0.35).toFloat().coerceIn(-0.5f, 1.6f),
                    endZ = eObj.optDouble("endZ", -0.15).toFloat().coerceIn(-0.5f, 1.6f),
                    startScale = eObj.optDouble("startScale", 0.9).toFloat().coerceIn(0.3f, 2.2f),
                    endScale = eObj.optDouble("endScale", 1.15).toFloat().coerceIn(0.3f, 2.2f),
                    startRotation = eObj.optDouble("startRotation", 0.0).toFloat(),
                    endRotation = eObj.optDouble("endRotation", 0.0).toFloat(),
                    opacityStart = eObj.optDouble("opacityStart", 0.9).toFloat().coerceIn(0.15f, 1f),
                    opacityEnd = eObj.optDouble("opacityEnd", 1.0).toFloat().coerceIn(0.15f, 1f),
                    sizeDp = eObj.optDouble("sizeDp", 60.0).toFloat().coerceIn(22f, 125f),
                    easing = easing
                )
            )
        }
        return AnimationSceneSpec(
            title = title,
            description = description,
            backgroundHex = backgroundHex,
            durationMs = durationMs,
            elements = elements,
            skyPalette = skyPalette,
            scenery = scenery,
            vfxType = vfxType,
            showSpeedLines = showSpeedLines,
            cinemaBars = cinemaBars,
            cameraZoomStart = cameraZoomStart,
            cameraZoomEnd = cameraZoomEnd,
            useAnime24Fps = useAnime24Fps,
            enable3dRig = enable3dRig,
            showReflections = showReflections,
            enableCelShading = enableCelShading,
            enableHakiLightning = enableHakiLightning,
            enableImpactFlashes = enableImpactFlashes,
            rawJson = jsonString
        )
    }

    fun animationToJson(scene: AnimationSceneSpec): String {
        val obj = JSONObject()
        obj.put("title", scene.title)
        obj.put("description", scene.description)
        obj.put("backgroundHex", scene.backgroundHex)
        obj.put("durationMs", scene.durationMs)
        obj.put("skyPalette", scene.skyPalette.name)
        obj.put("scenery", scene.scenery.name)
        obj.put("vfxType", scene.vfxType.name)
        obj.put("showSpeedLines", scene.showSpeedLines)
        obj.put("cinemaBars", scene.cinemaBars)
        obj.put("cameraZoomStart", scene.cameraZoomStart.toDouble())
        obj.put("cameraZoomEnd", scene.cameraZoomEnd.toDouble())
        obj.put("useAnime24Fps", scene.useAnime24Fps)
        obj.put("enable3dRig", scene.enable3dRig)
        obj.put("showReflections", scene.showReflections)
        obj.put("enableCelShading", scene.enableCelShading)
        obj.put("enableHakiLightning", scene.enableHakiLightning)
        obj.put("enableImpactFlashes", scene.enableImpactFlashes)
        val arr = JSONArray()
        scene.elements.forEach { el ->
            val eObj = JSONObject()
            eObj.put("label", el.label)
            eObj.put("shape", el.shape.name)
            eObj.put("colorHex", el.colorHex)
            eObj.put("startX", el.startX.toDouble())
            eObj.put("startY", el.startY.toDouble())
            eObj.put("endX", el.endX.toDouble())
            eObj.put("endY", el.endY.toDouble())
            eObj.put("startZ", el.startZ.toDouble())
            eObj.put("endZ", el.endZ.toDouble())
            eObj.put("startScale", el.startScale.toDouble())
            eObj.put("endScale", el.endScale.toDouble())
            eObj.put("startRotation", el.startRotation.toDouble())
            eObj.put("endRotation", el.endRotation.toDouble())
            eObj.put("opacityStart", el.opacityStart.toDouble())
            eObj.put("opacityEnd", el.opacityEnd.toDouble())
            eObj.put("sizeDp", el.sizeDp.toDouble())
            eObj.put("easing", el.easing.name)
            arr.put(eObj)
        }
        obj.put("elements", arr)
        return obj.toString()
    }
}
