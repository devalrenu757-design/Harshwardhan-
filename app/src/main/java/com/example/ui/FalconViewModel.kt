package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.FalconAiService
import com.example.data.AnimateGenState
import com.example.data.AnimatedElement
import com.example.data.AnimationEasing
import com.example.data.AnimationSceneSpec
import com.example.data.AnimationShape
import com.example.data.ChatMessage
import com.example.data.ChatMessageEntity
import com.example.data.FalconDatabase
import com.example.data.FalconMode
import com.example.data.FalconPresets
import com.example.data.MessageRole
import com.example.data.ModeUiState
import com.example.data.NatureSubMode
import com.example.data.NatureTarget
import com.example.data.SavedAnimationEntity
import com.example.data.SavedWorkspaceEntity
import com.example.data.WorkspaceAppSpec
import com.example.data.WorkspaceState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max

private const val TAG = "FalconViewModel"

class FalconViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = FalconDatabase.getInstance(application).falconDao()

    private val _activeMode = MutableStateFlow(FalconMode.GENERAL)
    val activeMode: StateFlow<FalconMode> = _activeMode.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    // --- Conversational Modes (General, Nature, Doctor) ---
    private val _generalMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val generalMessages: StateFlow<List<ChatMessage>> = _generalMessages.asStateFlow()

    private val _natureMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val natureMessages: StateFlow<List<ChatMessage>> = _natureMessages.asStateFlow()

    private val _doctorMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val doctorMessages: StateFlow<List<ChatMessage>> = _doctorMessages.asStateFlow()

    private val _generalState = MutableStateFlow<ModeUiState>(ModeUiState.Idle)
    val generalState: StateFlow<ModeUiState> = _generalState.asStateFlow()

    private val _natureState = MutableStateFlow<ModeUiState>(ModeUiState.Idle)
    val natureState: StateFlow<ModeUiState> = _natureState.asStateFlow()

    private val _doctorState = MutableStateFlow<ModeUiState>(ModeUiState.Idle)
    val doctorState: StateFlow<ModeUiState> = _doctorState.asStateFlow()

    private val _natureSubMode = MutableStateFlow(NatureSubMode.DIAGNOSE)
    val natureSubMode: StateFlow<NatureSubMode> = _natureSubMode.asStateFlow()

    private val _natureTarget = MutableStateFlow(NatureTarget.PLANT)
    val natureTarget: StateFlow<NatureTarget> = _natureTarget.asStateFlow()

    private val _attachedImage = MutableStateFlow<Bitmap?>(null)
    val attachedImage: StateFlow<Bitmap?> = _attachedImage.asStateFlow()

    // --- Workspace Mode ---
    private val _workspaceState = MutableStateFlow<WorkspaceState>(
        WorkspaceState.Ready(FalconPresets.defaultWorkspaceSpec)
    )
    val workspaceState: StateFlow<WorkspaceState> = _workspaceState.asStateFlow()

    val savedWorkspaces: StateFlow<List<WorkspaceAppSpec>> = dao.observeWorkspaces()
        .map { list ->
            list.mapNotNull { entity ->
                runCatching {
                    FalconAiService.parseWorkspaceJson(entity.rawJson).copy(id = entity.id)
                }.getOrNull()
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // --- Animate Mode ---
    private val _currentAnimation = MutableStateFlow(FalconPresets.animationPresets.first())
    val currentAnimation: StateFlow<AnimationSceneSpec> = _currentAnimation.asStateFlow()

    private val _animateGenState = MutableStateFlow<AnimateGenState>(AnimateGenState.Idle)
    val animateGenState: StateFlow<AnimateGenState> = _animateGenState.asStateFlow()

    val savedAnimations: StateFlow<List<AnimationSceneSpec>> = dao.observeAnimations()
        .map { list ->
            list.mapNotNull { entity ->
                runCatching {
                    FalconAiService.parseAnimationJson(entity.rawJson).copy(id = entity.id)
                }.getOrNull()
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        loadSavedMessages()
    }

    private fun loadSavedMessages() {
        viewModelScope.launch(Dispatchers.IO) {
            listOf(FalconMode.GENERAL, FalconMode.NATURE, FalconMode.DOCTOR).forEach { mode ->
                val saved = dao.getMessagesForMode(mode.name).map { entity ->
                    ChatMessage(
                        id = entity.id,
                        mode = mode,
                        role = MessageRole.valueOf(entity.roleName),
                        text = entity.text,
                        timestampMs = entity.timestampMs,
                        hasImageBadge = entity.hasImageBadge
                    )
                }
                stateFlowForMessages(mode).value = saved
            }
        }
    }

    private fun stateFlowForMessages(mode: FalconMode): MutableStateFlow<List<ChatMessage>> =
        when (mode) {
            FalconMode.GENERAL -> _generalMessages
            FalconMode.NATURE -> _natureMessages
            FalconMode.DOCTOR -> _doctorMessages
            else -> _generalMessages
        }

    private fun stateFlowForUi(mode: FalconMode): MutableStateFlow<ModeUiState> =
        when (mode) {
            FalconMode.GENERAL -> _generalState
            FalconMode.NATURE -> _natureState
            FalconMode.DOCTOR -> _doctorState
            else -> _generalState
        }

    fun selectMode(mode: FalconMode) {
        _activeMode.value = mode
        _attachedImage.value = null
    }

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun setNatureSubMode(subMode: NatureSubMode) {
        _natureSubMode.value = subMode
    }

    fun setNatureTarget(target: NatureTarget) {
        _natureTarget.value = target
    }

    fun attachImageFromUri(uri: Uri) {
        viewModelScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                decodeSampledBitmap(uri, maxDimension = 1024)
            }
            if (bitmap != null) {
                _attachedImage.value = bitmap
            }
        }
    }

    fun clearAttachedImage() {
        _attachedImage.value = null
    }

    private fun decodeSampledBitmap(uri: Uri, maxDimension: Int): Bitmap? {
        return try {
            val resolver = getApplication<Application>().contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val largestSide = max(bounds.outWidth, bounds.outHeight)
            var sampleSize = 1
            while (largestSide / sampleSize > maxDimension) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to decode attached image", e)
            null
        }
    }

    fun sendChatPrompt(mode: FalconMode, rawText: String) {
        val image = _attachedImage.value
        val trimmed = rawText.trim()
        if (trimmed.isEmpty() && image == null) return

        val effectivePrompt = when {
            mode == FalconMode.NATURE && _natureSubMode.value == NatureSubMode.DIAGNOSE -> {
                val targetLabel = _natureTarget.value.label
                val userDesc = trimmed.ifEmpty { "Please inspect this $targetLabel photo and identify any disease, pest, or problem." }
                "[Nature Diagnosis - $targetLabel] $userDesc"
            }
            mode == FalconMode.NATURE && _natureSubMode.value == NatureSubMode.FACTS -> {
                val targetLabel = _natureTarget.value.label
                "[Nature Facts - $targetLabel] $trimmed"
            }
            else -> trimmed.ifEmpty { "Analyze this image in detail." }
        }

        val uiFlow = stateFlowForUi(mode)
        if (uiFlow.value is ModeUiState.Loading || uiFlow.value is ModeUiState.Streaming) return

        val messagesFlow = stateFlowForMessages(mode)
        val historySnapshot = messagesFlow.value

        val userMsg = ChatMessage(
            mode = mode,
            role = MessageRole.USER,
            text = trimmed.ifEmpty { "Attached photo for analysis" },
            imageBitmap = image,
            hasImageBadge = image != null
        )
        messagesFlow.value = historySnapshot + userMsg
        _attachedImage.value = null

        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                dao.insertMessage(
                    ChatMessageEntity(
                        modeName = mode.name,
                        roleName = MessageRole.USER.name,
                        text = userMsg.text,
                        timestampMs = userMsg.timestampMs,
                        hasImageBadge = userMsg.hasImageBadge
                    )
                )
            }

            uiFlow.value = ModeUiState.Loading
            try {
                val reply = FalconAiService.streamConversationalReply(
                    mode = mode,
                    history = historySnapshot,
                    userPrompt = effectivePrompt,
                    image = image
                ) { partial ->
                    uiFlow.value = ModeUiState.Streaming(partial)
                }

                if (reply.isNotBlank()) {
                    val modelMsg = ChatMessage(
                        mode = mode,
                        role = MessageRole.MODEL,
                        text = reply
                    )
                    messagesFlow.value = messagesFlow.value + modelMsg
                    uiFlow.value = ModeUiState.Success
                    withContext(Dispatchers.IO) {
                        dao.insertMessage(
                            ChatMessageEntity(
                                modeName = mode.name,
                                roleName = MessageRole.MODEL.name,
                                text = modelMsg.text,
                                timestampMs = modelMsg.timestampMs,
                                hasImageBadge = false
                            )
                        )
                    }
                } else {
                    uiFlow.value = ModeUiState.Error("Falcon AI returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat generation timed out for $mode", e)
                uiFlow.value = ModeUiState.Error("Request timed out. Check your connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat generation failed for $mode", e)
                uiFlow.value = ModeUiState.Error(e.localizedMessage ?: "Unable to complete AI analysis.")
            }
        }
    }

    fun clearModeChat(mode: FalconMode) {
        stateFlowForMessages(mode).value = emptyList()
        stateFlowForUi(mode).value = ModeUiState.Idle
        viewModelScope.launch(Dispatchers.IO) {
            dao.clearModeMessages(mode.name)
        }
    }

    // --- Workspace Actions ---

    fun buildWorkspaceApp(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty()) return
        if (_workspaceState.value is WorkspaceState.Building) return

        viewModelScope.launch {
            _workspaceState.value = WorkspaceState.Building
            try {
                val spec = FalconAiService.generateWorkspaceApp(clean)
                _workspaceState.value = WorkspaceState.Ready(spec)
                withContext(Dispatchers.IO) {
                    dao.insertWorkspace(
                        SavedWorkspaceEntity(
                            id = spec.id,
                            appName = spec.appName,
                            tagline = spec.tagline,
                            themeColorHex = spec.themeColorHex,
                            rawJson = spec.rawJson,
                            createdAtMs = System.currentTimeMillis()
                        )
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Workspace build timed out", e)
                _workspaceState.value = WorkspaceState.Error("App build timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Workspace build failed", e)
                _workspaceState.value = WorkspaceState.Error(e.localizedMessage ?: "Failed to build app blueprint.")
            }
        }
    }

    fun loadWorkspace(spec: WorkspaceAppSpec) {
        _workspaceState.value = WorkspaceState.Ready(spec)
    }

    fun deleteWorkspace(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteWorkspace(id)
        }
    }

    // --- Animate Actions ---

    fun generateAnimation(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty()) return
        if (_animateGenState.value is AnimateGenState.Generating) return

        viewModelScope.launch {
            _animateGenState.value = AnimateGenState.Generating
            try {
                val scene = FalconAiService.generateAnimationScene(clean)
                _currentAnimation.value = scene
                _animateGenState.value = AnimateGenState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Animation generation timed out", e)
                _animateGenState.value = AnimateGenState.Error("Animation generation timed out. Try a simpler prompt.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Animation generation failed", e)
                _animateGenState.value = AnimateGenState.Error(e.localizedMessage ?: "Failed to generate animation.")
            }
        }
    }

    fun selectAnimationPreset(scene: AnimationSceneSpec) {
        _currentAnimation.value = scene
        _animateGenState.value = AnimateGenState.Idle
    }

    fun updateCurrentAnimation(updated: AnimationSceneSpec) {
        _currentAnimation.value = updated
    }

    fun addQuickElement(shape: AnimationShape, colorHex: String) {
        val current = _currentAnimation.value
        val idx = current.elements.size
        val yOffset = (0.28f + (idx % 4) * 0.14f).coerceIn(0.18f, 0.80f)
        val newElement = AnimatedElement(
            label = "${shape.label} ${idx + 1}",
            shape = shape,
            colorHex = colorHex,
            startX = 0.22f,
            startY = yOffset,
            endX = 0.78f,
            endY = yOffset - 0.08f,
            startScale = 0.9f,
            endScale = 1.15f,
            startRotation = 0f,
            endRotation = if (shape == AnimationShape.MAGIC_CIRCLE || shape == AnimationShape.STAR || shape == AnimationShape.PLANET) 360f else 0f,
            sizeDp = 62f,
            easing = AnimationEasing.EASE_IN_OUT
        )
        _currentAnimation.value = current.copy(elements = current.elements + newElement)
    }

    fun removeAnimationElement(elementId: String) {
        val current = _currentAnimation.value
        if (current.elements.size <= 1) return
        _currentAnimation.value = current.copy(
            elements = current.elements.filterNot { it.id == elementId }
        )
    }

    fun saveCurrentAnimation() {
        val scene = _currentAnimation.value
        viewModelScope.launch(Dispatchers.IO) {
            val json = FalconAiService.animationToJson(scene)
            dao.insertAnimation(
                SavedAnimationEntity(
                    id = scene.id,
                    title = scene.title,
                    description = scene.description,
                    backgroundHex = scene.backgroundHex,
                    durationMs = scene.durationMs,
                    rawJson = json,
                    createdAtMs = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteSavedAnimation(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteAnimation(id)
        }
    }
}
