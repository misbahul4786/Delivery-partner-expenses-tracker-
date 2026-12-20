package com.example.ui.viewmodel

import android.app.Application
import android.media.MediaPlayer
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.ChatMessageUi
import com.example.data.ai.ChatTurnState
import com.example.data.ai.GeminiChatRole
import com.example.data.ai.GeneratedTrackUi
import com.example.data.ai.LyriaMode
import com.example.data.ai.MapsUiState
import com.example.data.ai.MusicGenUiState
import com.example.data.ai.RiderAiService
import com.example.util.formatHours
import com.example.util.formatInr
import com.example.util.formatKm
import com.google.firebase.ai.Chat
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.util.UUID

private const val TAG = "AiStudioViewModel"
private const val AI_TIMEOUT_MS = 60_000L

data class ChatTabUiState(
    val selectedRole: GeminiChatRole = GeminiChatRole.GENERAL,
    val messagesByRole: Map<GeminiChatRole, List<ChatMessageUi>> = emptyMap(),
    val turnState: ChatTurnState = ChatTurnState.Idle
) {
    val activeMessages: List<ChatMessageUi>
        get() = messagesByRole[selectedRole].orEmpty()
}

data class MusicStudioUiState(
    val selectedMode: LyriaMode = LyriaMode.CLIP,
    val genState: MusicGenUiState = MusicGenUiState.Idle,
    val tracks: List<GeneratedTrackUi> = emptyList(),
    val playingTrackId: String? = null,
    val isPlaying: Boolean = false,
    val playbackProgress: Float = 0f,
    val playbackPositionMs: Int = 0,
    val playbackDurationMs: Int = 0
)

class AiStudioViewModel(application: Application) : AndroidViewModel(application) {

    private val aiService = RiderAiService(application.applicationContext)
    private val chatSessions = mutableMapOf<GeminiChatRole, Chat>()

    private val _chatState = MutableStateFlow(ChatTabUiState())
    val chatState: StateFlow<ChatTabUiState> = _chatState.asStateFlow()

    private val _mapsState = MutableStateFlow<MapsUiState>(MapsUiState.Idle)
    val mapsState: StateFlow<MapsUiState> = _mapsState.asStateFlow()

    private val _currentCoordinates = MutableStateFlow<Pair<Double, Double>?>(null)
    val currentCoordinates: StateFlow<Pair<Double, Double>?> = _currentCoordinates.asStateFlow()

    private val _musicState = MutableStateFlow(MusicStudioUiState())
    val musicState: StateFlow<MusicStudioUiState> = _musicState.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    fun selectChatRole(role: GeminiChatRole) {
        _chatState.update { it.copy(selectedRole = role, turnState = ChatTurnState.Idle) }
    }

    fun clearActiveChat() {
        val role = _chatState.value.selectedRole
        chatSessions.remove(role)
        _chatState.update { state ->
            state.copy(
                messagesByRole = state.messagesByRole - role,
                turnState = ChatTurnState.Idle
            )
        }
    }

    fun sendChatMessage(
        userPrompt: String,
        dashboardData: GigDashboardData?
    ) {
        val trimmed = userPrompt.trim()
        if (trimmed.isEmpty()) return
        if (_chatState.value.turnState is ChatTurnState.Loading ||
            _chatState.value.turnState is ChatTurnState.Streaming
        ) return

        val role = _chatState.value.selectedRole
        val userMsg = ChatMessageUi(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = trimmed,
            role = role
        )

        _chatState.update { state ->
            val currentList = state.messagesByRole[role].orEmpty()
            state.copy(
                messagesByRole = state.messagesByRole + (role to (currentList + userMsg)),
                turnState = ChatTurnState.Loading
            )
        }

        viewModelScope.launch {
            val accumulated = StringBuilder()
            try {
                val isFirstTurnInSession = !chatSessions.containsKey(role)
                val session = chatSessions.getOrPut(role) {
                    val contextPrimer = buildRiderContextPrompt(dashboardData)
                    if (contextPrimer.isNotBlank()) {
                        aiService.createChatSession(
                            role = role,
                            priorHistory = listOf(
                                content("user") { text(contextPrimer) },
                                content("model") { text("Understood. I have your live delivery rider metrics and will tailor every response accordingly.") }
                            )
                        )
                    } else {
                        aiService.createChatSession(role = role)
                    }
                }

                withTimeout(AI_TIMEOUT_MS) {
                    session.sendMessageStream(trimmed).collect { chunk ->
                        val partText = chunk.text.orEmpty()
                        if (partText.isNotEmpty()) {
                            accumulated.append(partText)
                            _chatState.update {
                                it.copy(turnState = ChatTurnState.Streaming(accumulated.toString()))
                            }
                        }
                    }
                }

                val finalReply = accumulated.toString().trim()
                if (finalReply.isEmpty()) {
                    if (isFirstTurnInSession) chatSessions.remove(role)
                    _chatState.update {
                        it.copy(turnState = ChatTurnState.Error("Model returned an empty response."))
                    }
                } else {
                    val modelMsg = ChatMessageUi(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = finalReply,
                        role = role
                    )
                    _chatState.update { state ->
                        val updatedList = state.messagesByRole[role].orEmpty() + modelMsg
                        state.copy(
                            messagesByRole = state.messagesByRole + (role to updatedList),
                            turnState = ChatTurnState.Idle
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat generation timed out for ${role.modelId}", e)
                _chatState.update {
                    it.copy(turnState = ChatTurnState.Error("Request timed out after 60 seconds. Please retry."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat generation failed for ${role.modelId}", e)
                _chatState.update {
                    it.copy(turnState = ChatTurnState.Error(e.localizedMessage ?: "AI chat failed."))
                }
            }
        }
    }

    fun updateCoordinates(latitude: Double, longitude: Double) {
        _currentCoordinates.value = latitude to longitude
    }

    fun searchMapsPlaces(
        query: String,
        cityHint: String,
        languageCode: String
    ) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return

        viewModelScope.launch {
            _mapsState.value = MapsUiState.Loading
            try {
                val coords = _currentCoordinates.value
                val result = withTimeout(AI_TIMEOUT_MS) {
                    aiService.searchPlacesWithGoogleMaps(
                        query = trimmed,
                        latitude = coords?.first,
                        longitude = coords?.second,
                        cityHint = cityHint,
                        languageCode = languageCode
                    )
                }
                _mapsState.value = result
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Google Maps grounding timed out", e)
                _mapsState.value = MapsUiState.Error("Google Maps search timed out after 60 seconds. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Google Maps grounding failed", e)
                _mapsState.value = MapsUiState.Error(e.localizedMessage ?: "Google Maps lookup failed.")
            }
        }
    }

    fun selectMusicMode(mode: LyriaMode) {
        _musicState.update { it.copy(selectedMode = mode) }
    }

    fun generateMusic(prompt: String, title: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) return
        val mode = _musicState.value.selectedMode

        viewModelScope.launch {
            _musicState.update { it.copy(genState = MusicGenUiState.Loading) }
            try {
                val track = withTimeout(AI_TIMEOUT_MS) {
                    withContext(Dispatchers.IO) {
                        aiService.generateRideMusic(
                            prompt = trimmed,
                            title = title.ifBlank { "Ride Beat" },
                            mode = mode
                        )
                    }
                }
                _musicState.update { state ->
                    state.copy(
                        genState = MusicGenUiState.Success(track),
                        tracks = listOf(track) + state.tracks
                    )
                }
                playTrack(track)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Lyria music generation timed out", e)
                _musicState.update {
                    it.copy(genState = MusicGenUiState.Error("Music generation timed out after 60 seconds. Please retry."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Lyria music generation failed", e)
                _musicState.update {
                    it.copy(genState = MusicGenUiState.Error(e.localizedMessage ?: "Music generation failed."))
                }
            }
        }
    }

    fun togglePlayPause(track: GeneratedTrackUi) {
        val currentId = _musicState.value.playingTrackId
        val player = mediaPlayer
        if (currentId == track.id && player != null) {
            if (player.isPlaying) {
                player.pause()
                _musicState.update { it.copy(isPlaying = false) }
            } else {
                player.start()
                _musicState.update { it.copy(isPlaying = true) }
                startProgressLoop()
            }
        } else {
            playTrack(track)
        }
    }

    fun playTrack(track: GeneratedTrackUi) {
        stopPlayback()
        try {
            val player = MediaPlayer().apply {
                setDataSource(track.filePath)
                prepare()
                setOnCompletionListener {
                    _musicState.update {
                        it.copy(
                            isPlaying = false,
                            playbackProgress = 0f,
                            playbackPositionMs = 0
                        )
                    }
                    progressJob?.cancel()
                }
                start()
            }
            mediaPlayer = player
            _musicState.update {
                it.copy(
                    playingTrackId = track.id,
                    isPlaying = true,
                    playbackDurationMs = player.duration.coerceAtLeast(1),
                    playbackPositionMs = 0,
                    playbackProgress = 0f
                )
            }
            startProgressLoop()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to play generated audio track", e)
            _musicState.update {
                it.copy(genState = MusicGenUiState.Error(e.localizedMessage ?: "Audio playback failed."))
            }
        }
    }

    fun stopPlayback() {
        progressJob?.cancel()
        progressJob = null
        mediaPlayer?.run {
            try {
                if (isPlaying) stop()
            } catch (_: IllegalStateException) {
            }
            release()
        }
        mediaPlayer = null
        _musicState.update {
            it.copy(
                playingTrackId = null,
                isPlaying = false,
                playbackProgress = 0f,
                playbackPositionMs = 0
            )
        }
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = viewModelScope.launch {
            while (isActive) {
                val player = mediaPlayer ?: break
                val playing = try {
                    player.isPlaying
                } catch (_: IllegalStateException) {
                    false
                }
                if (!playing) break
                val duration = player.duration.coerceAtLeast(1)
                val pos = player.currentPosition.coerceIn(0, duration)
                _musicState.update {
                    it.copy(
                        playbackPositionMs = pos,
                        playbackDurationMs = duration,
                        playbackProgress = pos.toFloat() / duration.toFloat()
                    )
                }
                delay(250L)
            }
        }
    }

    private fun buildRiderContextPrompt(data: GigDashboardData?): String {
        if (data == null) return ""
        val p = data.profile
        val m = data.metrics
        return buildString {
            append("Current Rider Profile & Live Metrics: ")
            append("Name=${p.displayName}, City=${p.city.ifBlank { "India" }}, ")
            append("Vehicle=${data.vehicleType.label}, ")
            append("Platforms=${data.enabledPlatforms.joinToString(", ")}, ")
            append("TotalIncome=${formatInr(m.totalIncome)}, ")
            append("TotalExpenses=${formatInr(m.totalExpenses)}, ")
            append("NetProfit=${formatInr(m.netProfit)}, ")
            append("TodayEarnings=${formatInr(m.todayEarnings)}, ")
            append("WorkingHours=${formatHours(m.totalWorkingHours)}, ")
            append("PerHourEarnings=${formatInr(m.perHourEarnings)}/hr, ")
            append("Distance=${formatKm(m.totalKm)}, ")
            append("EarningsPerKm=${formatInr(m.earningsPerKm, showDecimals = true)}/km, ")
            if (data.vehicleType == com.example.data.model.VehicleType.PETROL) {
                append("PetrolCostPerKm=${formatInr(m.petrolCostPerKm, showDecimals = true)}/km, ")
                append("BikeMileage=${String.format(java.util.Locale.US, "%.1f", m.bikeMileageKmPerL)}km/L, ")
            }
            append("PendingPayout=${formatInr(m.pendingPayout)}, ")
            append("AvailableCash=${formatInr(m.actualAvailableMoney)}, ")
            append("DailyHoursTarget=${m.customDailyHoursGoal}h, ")
            append("PendingBills=${formatInr(m.pendingBillsTotal)}.")
        }
    }

    override fun onCleared() {
        stopPlayback()
        super.onCleared()
    }
}
