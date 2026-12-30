package com.toaw.save.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PrefsStore(context: Context) {
    private val sp = context.getSharedPreferences("toaw_save_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun readSettings(): AppSettings = AppSettings(
        theme = NotebookTheme.fromId(sp.getString("theme", NotebookTheme.NOTEBOOK.id)),
        surfaceStyle = SurfaceStyle.fromId(sp.getString("surface_style", SurfaceStyle.NOTEBOOK_INK.id)),
        paperPattern = PaperPattern.fromId(sp.getString("paper_pattern", PaperPattern.RULED.id)),
        enableBlur = sp.getBoolean("enable_blur", true),
        watchAllApps = sp.getBoolean("watch_all_apps", false),
        ignoreGroupSummaries = sp.getBoolean("ignore_group_summaries", true),
        skipOngoing = sp.getBoolean("skip_ongoing", true),
        alertOnDelete = sp.getBoolean("alert_on_delete", true),
        treatRetractedAsDeleted = sp.getBoolean("treat_retracted_as_deleted_v2", false),
        showClearedBadge = sp.getBoolean("show_cleared_badge", false),
        captureMedia = sp.getBoolean("capture_media", true),
        dedupSeconds = sp.getInt("dedup_seconds", 10),
        autoCleanDays = sp.getInt("auto_clean_days", 0)
    )

    fun isFirstLaunchSeedDone(): Boolean = sp.getBoolean("seed_done_v1", false)

    fun markFirstLaunchSeedDone() {
        sp.edit().putBoolean("seed_done_v1", true).apply()
    }

    fun update(transform: (AppSettings) -> AppSettings) {
        val next = transform(_settings.value)
        sp.edit()
            .putString("theme", next.theme.id)
            .putString("surface_style", next.surfaceStyle.id)
            .putString("paper_pattern", next.paperPattern.id)
            .putBoolean("enable_blur", next.enableBlur)
            .putBoolean("watch_all_apps", next.watchAllApps)
            .putBoolean("ignore_group_summaries", next.ignoreGroupSummaries)
            .putBoolean("skip_ongoing", next.skipOngoing)
            .putBoolean("alert_on_delete", next.alertOnDelete)
            .putBoolean("treat_retracted_as_deleted_v2", next.treatRetractedAsDeleted)
            .putBoolean("show_cleared_badge", next.showClearedBadge)
            .putBoolean("capture_media", next.captureMedia)
            .putInt("dedup_seconds", next.dedupSeconds)
            .putInt("auto_clean_days", next.autoCleanDays)
            .apply()
        _settings.value = next
    }
}
