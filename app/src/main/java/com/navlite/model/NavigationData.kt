package com.navlite.model

data class NavigationData(
    val instruction: String,
    val arrow: String,
    val distance: String?,
    val road: String?,
    val rawSummary: String,
    val isDestination: Boolean = false
) {
    fun notificationText(): String = buildList {
        add(if (distance.isNullOrBlank()) instruction else "$instruction • $distance")
        road?.takeIf { it.isNotBlank() }?.let(::add)
    }.joinToString("\n")
}
