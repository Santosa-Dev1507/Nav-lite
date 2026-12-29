package com.navlite.parser

import com.navlite.model.NavigationData
import java.util.Locale

/** Heuristic parser for the visible text fields exposed by Google Maps notifications. */
object NavigationParser {
    private val distanceRegex = Regex("(?i)(\\d+(?:[.,]\\d+)?\\s?(?:m|meter|meters|km|kilometer|kilometers))")

    fun parse(parts: List<String>): NavigationData? {
        val clean = parts.map { it.replace(Regex("\\s+"), " ").trim() }.filter { it.isNotBlank() }.distinct()
        if (clean.isEmpty()) return null
        val all = clean.joinToString(" | ")
        val lower = all.lowercase(Locale.ROOT)

        val destination = listOf("you have arrived", "arrived at", "destination", "tiba di tujuan", "sampai di tujuan", "tujuan anda").any(lower::contains)
        val rules = listOf(
            listOf("make a u-turn", "u-turn", "putar balik", "berputar balik") to ("Putar balik" to "↶"),
            listOf("turn sharp left", "sharp left", "belok tajam ke kiri") to ("Belok tajam kiri" to "↶"),
            listOf("turn sharp right", "sharp right", "belok tajam ke kanan") to ("Belok tajam kanan" to "↷"),
            listOf("turn left", "belok kiri", "belok ke kiri", "take the left") to ("Belok kiri" to "↰"),
            listOf("turn right", "belok kanan", "belok ke kanan", "take the right") to ("Belok kanan" to "↱"),
            listOf("slight left", "keep left", "stay left", "tetap di kiri", "ambil kiri") to ("Tetap kiri" to "↖"),
            listOf("slight right", "keep right", "stay right", "tetap di kanan", "ambil kanan") to ("Tetap kanan" to "↗"),
            listOf("continue straight", "go straight", "straight", "terus", "lurus") to ("Lurus" to "↑"),
            listOf("merge", "bergabung") to ("Bergabung" to "⇢"),
            listOf("roundabout", "bundaran") to ("Bundaran" to "⟳")
        )
        val match = rules.firstOrNull { (phrases, _) -> phrases.any(lower::contains) }
        val distance = distanceRegex.find(all)?.value
        val instruction = when {
            destination -> "Tiba di tujuan"
            match != null -> match.second.first
            distance != null -> "Lanjutkan perjalanan"
            else -> return null
        }
        val arrow = if (destination) "⚑" else match?.second?.second ?: "↑"
        val road = clean.firstOrNull { candidate ->
            candidate != instruction && !distanceRegex.containsMatchIn(candidate) &&
                !candidate.lowercase(Locale.ROOT).let { text -> rules.any { it.first.any(text::contains) } } &&
                candidate.length in 3..55
        }
        return NavigationData(instruction, arrow, distance, road, all, destination)
    }
}
