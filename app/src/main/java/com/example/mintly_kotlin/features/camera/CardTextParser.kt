package com.example.mintly_kotlin.features.camera

object CardTextParser {

    private val numberRegex = Regex("""(\d{1,3})\s*/\s*(\d{2,3})""")

    fun parse(text: String): ScanResult {
        val match = numberRegex.find(text) ?: return ScanResult.Unreadable
        val name = text.lines().firstOrNull { it.isNotBlank() }?.trim()
        return ScanResult.Read(
            number = match.groupValues[1],
            total = match.groupValues[2],
            name = name
        )
    }
}