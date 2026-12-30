package com.toaw.save.data

enum class NotebookTheme(val id: String, val label: String) {
    NOTEBOOK("notebook", "Notebook"),
    ACRYLIC_GLASS("acrylic_glass", "Acrylic Glass"),
    FROSTED_DARK("frosted_dark", "Frosted Dark"),
    INK_NIGHT("ink_night", "Ink Night"),
    NORD_PAPER("nord_paper", "Nord Paper"),
    BLUEPRINT("blueprint", "Blueprint"),
    MINT_JOURNAL("mint_journal", "Mint Journal"),
    CYBER_NEON("cyber_neon", "Cyber Neon");

    companion object {
        fun fromId(id: String?): NotebookTheme =
            entries.firstOrNull { it.id == id } ?: NOTEBOOK
    }
}

enum class SurfaceStyle(val id: String, val label: String) {
    NOTEBOOK_INK("notebook_ink", "Notebook Ink"),
    ACRYLIC_GLASS("acrylic_glass", "Acrylic Glass"),
    TACTILE_3D("tactile_3d", "3D Tactile");

    companion object {
        fun fromId(id: String?): SurfaceStyle =
            entries.firstOrNull { it.id == id } ?: NOTEBOOK_INK
    }
}

enum class PaperPattern(val id: String, val label: String) {
    RULED("ruled", "Ruled"),
    GRID("grid", "Graph Grid"),
    DOTS("dots", "Dot Grid"),
    PLAIN("plain", "Clean");

    companion object {
        fun fromId(id: String?): PaperPattern =
            entries.firstOrNull { it.id == id } ?: RULED
    }
}

data class AppSettings(
    val theme: NotebookTheme = NotebookTheme.NOTEBOOK,
    val surfaceStyle: SurfaceStyle = SurfaceStyle.NOTEBOOK_INK,
    val paperPattern: PaperPattern = PaperPattern.RULED,
    val enableBlur: Boolean = true,
    val watchAllApps: Boolean = false,
    val ignoreGroupSummaries: Boolean = true,
    val skipOngoing: Boolean = true,
    val alertOnDelete: Boolean = true,
    val treatRetractedAsDeleted: Boolean = false,
    val showClearedBadge: Boolean = false,
    val captureMedia: Boolean = true,
    val dedupSeconds: Int = 10,
    val autoCleanDays: Int = 0
)

data class SavedMessage(
    val id: Long,
    val sbnKey: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val sender: String,
    val content: String,
    val timestamp: Long,
    val isDeleted: Boolean,
    val deletedAt: Long,
    val isRetracted: Boolean,
    val mediaPath: String?
)

data class ThreadSummary(
    val packageName: String,
    val appName: String,
    val title: String,
    val lastContent: String,
    val lastTimestamp: Long,
    val totalCount: Int,
    val deletedCount: Int,
    val lastIsDeleted: Boolean
)

data class AppWatchInfo(
    val packageName: String,
    val appName: String,
    val isWatched: Boolean,
    val isSystemApp: Boolean,
    val isMessagingHint: Boolean,
    val totalSaved: Int,
    val totalDeleted: Int
)

data class VaultStats(
    val totalMessages: Int,
    val totalDeleted: Int,
    val totalAppsWatched: Int,
    val mediaBytes: Long
)
