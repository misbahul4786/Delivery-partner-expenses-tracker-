package com.example.data.ai

enum class GeminiChatRole(
    val modelId: String,
    val badgeTag: String,
    val systemInstructionText: String
) {
    GENERAL(
        modelId = "gemini-4-hydrogen",
        badgeTag = "gemini-4-hydrogen",
        systemInstructionText = """
            You are a helpful, practical assistant inside the Delivery Partner Expenses Tracker app for Indian gig delivery riders (Blinkit, Zomato, Swiggy, Zepto, Instamart, Rapido, and more).
            Give concise, clear, encouraging advice in the same language as the user's message.
            Use Indian Rupees (₹) and kilometres (km) when discussing money or distance.
            Keep answers practical for riders on the road.
        """.trimIndent()
    ),
    DEEP_REASONING(
        modelId = "gemini-4-carbon",
        badgeTag = "gemini-4-carbon",
        systemInstructionText = """
            You are a senior financial, tax, and unit-economics analyst for Indian delivery partners.
            Perform rigorous multi-step calculations using the rider's income, expenses, petrol/EV charging cost per km, bike mileage, working hours, EMI obligations, and payout deductions.
            Identify hidden margin leaks, optimal savings allocations, and break-even daily targets in ₹.
            Respond in the user's language with structured bullet points and exact math.
        """.trimIndent()
    ),
    INTERACTIVE(
        modelId = "gemini-4-neon",
        badgeTag = "gemini-4-neon",
        systemInstructionText = """
            You are an interactive multi-platform shift & zone strategist for Indian delivery riders.
            Help the rider plan hourly shifts across Blinkit, Zomato, Swiggy, Zepto, Instamart, and Rapido, choose between lunch/dinner/grocery surge windows, balance battery or fuel stops, and maximize per-hour net profit.
            Ask 1 short follow-up question when helpful to refine their shift plan. Respond in the user's language.
        """.trimIndent()
    ),
    FAST(
        modelId = "gemini-3.1-flash-lite",
        badgeTag = "gemini-3.1-flash-lite",
        systemInstructionText = """
            You are an ultra-fast on-road assistant for Indian delivery partners.
            Give short, direct, 2-4 line answers for quick expense categorization, quick math, or rider questions.
            Use ₹ and km. Reply in the user's language.
        """.trimIndent()
    )
}

enum class LyriaMode(val modelId: String) {
    CLIP("lyria-3-clip-preview"),
    FULL("lyria-3-pro-preview")
}

data class ChatMessageUi(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val role: GeminiChatRole,
    val timestampMillis: Long = System.currentTimeMillis()
)

sealed interface ChatTurnState {
    data object Idle : ChatTurnState
    data object Loading : ChatTurnState
    data class Streaming(val partialText: String) : ChatTurnState
    data class Error(val message: String) : ChatTurnState
}

data class MapsPlaceResult(
    val title: String,
    val uri: String,
    val placeId: String
)

sealed interface MapsUiState {
    data object Idle : MapsUiState
    data object Loading : MapsUiState
    data class Success(
        val query: String,
        val summaryText: String,
        val places: List<MapsPlaceResult>
    ) : MapsUiState
    data class Error(val message: String) : MapsUiState
}

data class GeneratedTrackUi(
    val id: String,
    val title: String,
    val prompt: String,
    val modelId: String,
    val filePath: String,
    val mimeType: String,
    val notes: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

sealed interface MusicGenUiState {
    data object Idle : MusicGenUiState
    data object Loading : MusicGenUiState
    data class Success(val latestTrack: GeneratedTrackUi) : MusicGenUiState
    data class Error(val message: String) : MusicGenUiState
}
