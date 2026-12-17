package com.lia.assistant.data

enum class Personality(val displayName: String, val tagline: String) {
    GF_MODE("Girlfriend Mode", "Sweet, caring, playful & romantic partner"),
    BEST_FRIEND("Best Friend", "Warm, witty, supportive & chill"),
    EXECUTIVE("Executive", "Focused, crisp, action-first"),
    MENTOR("Mentor", "Patient, thoughtful & structured");

    companion object {
        fun fromString(value: String): Personality {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: GF_MODE
        }
    }
}
