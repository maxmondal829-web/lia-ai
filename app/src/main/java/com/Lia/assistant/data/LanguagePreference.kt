package com.Lia.assistant.data

enum class LanguagePreference(val displayName: String, val description: String) {
    AUTO("Auto-detect", "Follows Bengali, Banglish, Hindi, Hinglish or English"),
    BENGALI("Bengali (বাংলা)", "Always responds in sweet natural Bengali"),
    BANGLISH("Banglish", "Conversational blend of Bengali and English"),
    HINDI("Hindi", "Always responds in natural Hindi"),
    HINGLISH("Hinglish", "Conversational blend of Hindi and English"),
    ENGLISH("English", "Clear and natural English");

    companion object {
        fun fromString(value: String): LanguagePreference {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: AUTO
        }
    }
}
