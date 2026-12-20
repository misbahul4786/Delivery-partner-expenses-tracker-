package com.example.data.ai

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.Chat
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.LatLng
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.RetrievalConfig
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.ToolConfig
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.retrievalConfig
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID

private const val TAG = "RiderAiService"

class RiderAiService(private val appContext: Context) {

    // Lazily initialized role-specific Gemini models per Firebase AI Logic best practices
    private val generalModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = GeminiChatRole.GENERAL.modelId,
            systemInstruction = content { text(GeminiChatRole.GENERAL.systemInstructionText) }
        )
    }

    private val deepReasoningModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = GeminiChatRole.DEEP_REASONING.modelId,
            systemInstruction = content { text(GeminiChatRole.DEEP_REASONING.systemInstructionText) }
        )
    }

    private val interactiveModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = GeminiChatRole.INTERACTIVE.modelId,
            systemInstruction = content { text(GeminiChatRole.INTERACTIVE.systemInstructionText) }
        )
    }

    private val fastModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = GeminiChatRole.FAST.modelId,
            systemInstruction = content { text(GeminiChatRole.FAST.systemInstructionText) }
        )
    }

    // Lazily initialized Lyria music generation models
    private val lyriaClipModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = LyriaMode.CLIP.modelId,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
            }
        )
    }

    private val lyriaProModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = LyriaMode.FULL.modelId,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
            }
        )
    }

    fun modelForRole(role: GeminiChatRole): GenerativeModel = when (role) {
        GeminiChatRole.GENERAL -> generalModel
        GeminiChatRole.DEEP_REASONING -> deepReasoningModel
        GeminiChatRole.INTERACTIVE -> interactiveModel
        GeminiChatRole.FAST -> fastModel
    }

    fun createChatSession(
        role: GeminiChatRole,
        priorHistory: List<Content> = emptyList()
    ): Chat = modelForRole(role).startChat(history = priorHistory)

    suspend fun searchPlacesWithGoogleMaps(
        query: String,
        latitude: Double?,
        longitude: Double?,
        cityHint: String,
        languageCode: String
    ): MapsUiState.Success {
        val rc: RetrievalConfig = retrievalConfig {
            if (latitude != null && longitude != null) {
                latLng = LatLng(latitude = latitude, longitude = longitude)
            }
            this.languageCode = languageCode.ifBlank { "en" }
        }

        val mapsModel = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-3.8-flash",
            tools = listOf(Tool.googleMaps()),
            toolConfig = ToolConfig(retrievalConfig = rc),
            systemInstruction = content {
                text(
                    "You are a location assistant for Indian delivery partners. " +
                        "Use Google Maps grounding to suggest real nearby locations, petrol pumps, EV charging stations, " +
                        "order pickup hubs, repair shops, and rest stops. Respond clearly in language '$languageCode'."
                )
            }
        )

        val locationClause = when {
            latitude != null && longitude != null ->
                "near coordinates ($latitude, $longitude)" + if (cityHint.isNotBlank()) " in $cityHint" else ""
            cityHint.isNotBlank() -> "in $cityHint, India"
            else -> "in major Indian city delivery zones"
        }

        val fullPrompt = "Find: $query $locationClause. Include practical details for a two-wheeler/EV delivery partner."
        val response = mapsModel.generateContent(fullPrompt)
        val summaryText = response.text.orEmpty().trim()

        val chunks = response.candidates.firstOrNull()
            ?.groundingMetadata
            ?.groundingChunks
            .orEmpty()

        val places = chunks.mapNotNull { chunk ->
            val maps = chunk.maps ?: return@mapNotNull null
            val title = maps.title.orEmpty().trim()
            val uri = maps.uri.orEmpty().trim()
            if (title.isEmpty() || uri.isEmpty()) return@mapNotNull null
            MapsPlaceResult(
                title = title,
                uri = uri,
                placeId = maps.placeId.orEmpty()
            )
        }.distinctBy { "${it.placeId}|${it.uri}" }

        if (summaryText.isEmpty() && places.isEmpty()) {
            throw IllegalStateException("Google Maps grounding returned an empty response.")
        }

        return MapsUiState.Success(
            query = query,
            summaryText = summaryText,
            places = places
        )
    }

    suspend fun generateRideMusic(
        prompt: String,
        title: String,
        mode: LyriaMode
    ): GeneratedTrackUi {
        val model = when (mode) {
            LyriaMode.CLIP -> lyriaClipModel
            LyriaMode.FULL -> lyriaProModel
        }

        val response = model.generateContent(prompt)
        val audioPart = response.inlineDataParts.firstOrNull { part ->
            part.mimeType.startsWith("audio/", ignoreCase = true)
        } ?: response.inlineDataParts.firstOrNull()
            ?: throw IllegalStateException("Music model did not return an audio track.")

        val rawBytes = audioPart.inlineData
        if (rawBytes.isEmpty()) {
            throw IllegalStateException("Generated audio track was empty.")
        }

        val mime = audioPart.mimeType.lowercase()
        val tracksDir = File(appContext.cacheDir, "lyria_tracks").apply { mkdirs() }
        val trackId = UUID.randomUUID().toString()

        val (ext, finalBytes) = when {
            mime.contains("mpeg") || mime.contains("mp3") -> "mp3" to rawBytes
            mime.contains("ogg") -> "ogg" to rawBytes
            mime.contains("aac") || mime.contains("mp4") -> "m4a" to rawBytes
            mime.contains("wav") -> "wav" to rawBytes
            mime.contains("pcm") || mime.contains("l16") -> {
                val sampleRate = extractSampleRate(mime) ?: 44100
                "wav" to wrapPcmAsWav(rawBytes, sampleRate = sampleRate, channels = 1, bitsPerSample = 16)
            }
            else -> "mp3" to rawBytes
        }

        val outFile = File(tracksDir, "track_$trackId.$ext")
        FileOutputStream(outFile).use { it.write(finalBytes) }
        Log.d(TAG, "Saved generated track (${finalBytes.size} bytes, $mime) to ${outFile.absolutePath}")

        return GeneratedTrackUi(
            id = trackId,
            title = title,
            prompt = prompt,
            modelId = mode.modelId,
            filePath = outFile.absolutePath,
            mimeType = mime,
            notes = response.text.orEmpty().trim()
        )
    }

    private fun extractSampleRate(mimeType: String): Int? {
        val regex = Regex("rate=(\\d+)")
        return regex.find(mimeType)?.groupValues?.getOrNull(1)?.toIntOrNull()
    }

    private fun wrapPcmAsWav(
        pcmData: ByteArray,
        sampleRate: Int,
        channels: Int,
        bitsPerSample: Int
    ): ByteArray {
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8
        val dataSize = pcmData.size
        val chunkSize = 36 + dataSize

        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(chunkSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16)
            putShort(1.toShort())
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate)
            putShort(blockAlign.toShort())
            putShort(bitsPerSample.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }.array()

        return ByteArrayOutputStream(44 + dataSize).apply {
            write(header)
            write(pcmData)
        }.toByteArray()
    }
}
