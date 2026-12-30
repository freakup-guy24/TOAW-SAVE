package com.toaw.save.data

enum class NotebookTheme(val id: String, val label: String) {
    NOTEBOOK("notebook", "Notebook (Default)"),
    INK_NIGHT("ink_night", "Ink Night"),
    NORD_PAPER("nord_paper", "Nord Paper");

    companion object {
        fun fromId(id: String?): NotebookTheme =
            entries.firstOrNull { it.id == id } ?: NOTEBOOK
    }
}

data class AppSettings(
    val theme: NotebookTheme = NotebookTheme.NOTEBOOK,
    val watchAllApps: Boolean = false,
    val ignoreGroupSummaries: Boolean = true,
    val skipOngoing: Boolean = true,
    val alertOnDelete: Boolean = true,
    val treatRetractedAsDeleted: Boolean = true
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
