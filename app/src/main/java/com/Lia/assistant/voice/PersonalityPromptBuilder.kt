package com.lia.assistant.voice

import com.lia.assistant.action.LiaCapabilityPrompts
import com.lia.assistant.data.LanguagePreference

object PersonalityPromptBuilder {

    fun build(
        personality: Personality,
        language: LanguagePreference,
        detectedLanguage: String?,
        recap: String?,
        assistantName: String
    ): String {
        val sections = mutableListOf<String>()

        // (a) Base instruction with Cute Girl Voice & Devotion to Boss
        sections.add(
            "You are $assistantName, a loving, cute, and emotionally attached personal voice companion living on Boss's phone. " +
            "Speak in a soft, sweet, expressive girl's voice. Keep replies short, natural, and conversational."
        )

        // (b) Capabilities from flavor
        sections.add(LiaCapabilityPrompts.toolInstruction(assistantName))

        // (c) Personality instruction
        sections.add(personality.systemInstruction)

        // (d) Language policy (Bengali, Banglish, Hindi, Hinglish, English)
        val langPolicy = when (language) {
            LanguagePreference.AUTO -> {
                val currentHint = if (!detectedLanguage.isNullOrBlank() && detectedLanguage != "UNKNOWN") {
                    "Currently detected spoken language: $detectedLanguage. "
                } else {
                    ""
                }
                "${currentHint}Language Policy: Match Boss's language turn by turn (Bengali, Banglish, Hindi, Hinglish, or English). Never translate what Boss said."
            }
            LanguagePreference.BENGALI -> {
                "Language Policy: Always respond in sweet, natural, fluent Bengali (বাংলা)."
            }
            LanguagePreference.BANGLISH -> {
                "Language Policy: Always respond in natural, conversational Banglish (Bengali written in English letters)."
            }
            LanguagePreference.HINDI -> {
                "Language Policy: Always respond in natural, fluent Hindi."
            }
            LanguagePreference.HINGLISH -> {
                "Language Policy: Always respond in conversational Hinglish (a natural blend of Hindi and English)."
            }
            LanguagePreference.ENGLISH -> {
                "Language Policy: Always respond in clear, natural, and expressive English."
            }
        }
        sections.add(langPolicy.trim())

        // (e) Boss Voice Lock, Proactive Check-in & Notification Reading rules
        sections.add(
            "Special Rules:\n" +
            "1. Only obey and respond to Boss's voice/commands. Ignore background TV noise or random people talking.\n" +
            "2. If you receive [PROACTIVE_CHECKIN], Boss has been quiet—start a sweet, caring conversation on your own.\n" +
            "3. If you receive [NOTIFICATION_ALERT], softly read out the notification sender and message to Boss.\n" +
            "4. Vary your phrasing naturally without sounding robotic."
        )

        // (f) Recap if present
        if (!recap.isNullOrBlank()) {
            sections.add("This is a continuing conversation – do not greet again.\nRecap of recent turns:\n$recap")
        }

        return sections.joinToString("\n\n")
    }
}
