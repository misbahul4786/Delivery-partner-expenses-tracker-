package com.example

import com.example.data.ai.GeminiChatRole
import com.example.data.ai.LyriaMode
import com.example.ui.i18n.SupportedLanguages
import com.example.ui.i18n.aiStringsForLanguage
import com.example.ui.i18n.stringsForLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RiderAiRoutingTest {

    @Test
    fun `gemini chat roles map to expected models`() {
        assertEquals("gemini-4-hydrogen", GeminiChatRole.GENERAL.modelId)
        assertEquals("gemini-4-carbon", GeminiChatRole.DEEP_REASONING.modelId)
        assertEquals("gemini-4-neon", GeminiChatRole.INTERACTIVE.modelId)
        assertEquals("gemini-3.1-flash-lite", GeminiChatRole.FAST.modelId)
    }

    @Test
    fun `lyria modes map to expected models`() {
        assertEquals("lyria-3-clip-preview", LyriaMode.CLIP.modelId)
        assertEquals("lyria-3-pro-preview", LyriaMode.FULL.modelId)
    }

    @Test
    fun `all 23 languages have non-blank app name and ai feature strings`() {
        assertEquals(23, SupportedLanguages.ALL.size)
        SupportedLanguages.ALL.forEach { lang ->
            val appStrings = stringsForLanguage(lang.code)
            val aiStrings = aiStringsForLanguage(lang.code)
            assertTrue("appName blank for ${lang.code}", appStrings.appName.isNotBlank())
            assertTrue("navAiCoach blank for ${lang.code}", aiStrings.navAiCoach.isNotBlank())
            assertTrue("navMapsHub blank for ${lang.code}", aiStrings.navMapsHub.isNotBlank())
            assertTrue("navMusicStudio blank for ${lang.code}", aiStrings.navMusicStudio.isNotBlank())
        }
    }
}
