package com.lia.assistant.voice

object LanguageDetector {
    private val BANGLISH_MARKERS = setOf(
        "ami", "tumi", "apni", "kemon", "acho", "achen", "ki", "keno", "kivabe",
        "na", "hyan", "amake", "tomake", "amar", "tomar", "bondhu", "dada",
        "bhalo", "thik", "mane", "koro", "korcho", "chai", "bolo", "shono",
        "dekho", "ekhon", "abar", "kintu", "khub", "ektu", "kichu", "sob",
        "gan", "chalao", "bondho", "light", "bati", "jalao", "nivao", "valobashi", "janu", "boss"
    )

    private val HINGLISH_MARKERS = setOf(
        "hai", "hain", "ho", "kya", "kyun", "kaise", "nahi", "haan",
        "mujhe", "tumhe", "aap", "mera", "yaar", "bhai", "accha", "theek",
        "matlab", "karna", "karo", "raha", "chahiye", "batao", "suno",
        "dekho", "abhi", "phir", "lekin", "bahut", "thoda", "kuch", "sab"
    )

    fun detectLanguage(text: String): String {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return "UNKNOWN"

        for (ch in trimmed) {
            if (ch in '\u0980'..'\u09FF') return "BENGALI"
            if (ch in '\u0900'..'\u097F') return "HINDI"
        }

        val words = trimmed.lowercase()
            .split(Regex("[^a-zA-Z']+"))
            .filter { it.isNotEmpty() }

        if (words.isEmpty()) return "UNKNOWN"

        val bnHits = words.count { BANGLISH_MARKERS.contains(it) }
        val hiHits = words.count { HINGLISH_MARKERS.contains(it) }

        return when {
            bnHits > hiHits && bnHits >= 1 -> "BANGLISH"
            hiHits >= 1 -> "HINGLISH"
            else -> "ENGLISH"
        }
    }
}
