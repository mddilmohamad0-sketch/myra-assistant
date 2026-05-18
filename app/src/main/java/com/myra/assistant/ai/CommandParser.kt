package com.myra.assistant.ai

data class AppCommand(val type: String, val params: Map<String, String> = emptyMap())

class CommandParser {
    fun parse(text: String): AppCommand? {
        val lower = text.lowercase()
        return when {
            lower.contains("youtube") && (lower.contains("kholo") || lower.contains("open")) -> AppCommand("OPEN_APP", mapOf("app_name" to "youtube"))
            lower.contains("whatsapp") && (lower.contains("kholo") || lower.contains("open")) -> AppCommand("OPEN_APP", mapOf("app_name" to "whatsapp"))
            lower.contains("band karo") || lower.contains("close") -> AppCommand("CLOSE_APP")
            lower.contains("volume") && (lower.contains("badhao") || lower.contains("up")) -> AppCommand("VOLUME_UP")
            lower.contains("volume") && (lower.contains("kam") || lower.contains("down")) -> AppCommand("VOLUME_DOWN")
            lower.contains("torch") && (lower.contains("on") || lower.contains("kholo")) -> AppCommand("FLASHLIGHT_ON")
            lower.contains("torch") && (lower.contains("off") || lower.contains("band")) -> AppCommand("FLASHLIGHT_OFF")
            else -> null
        }
    }
}