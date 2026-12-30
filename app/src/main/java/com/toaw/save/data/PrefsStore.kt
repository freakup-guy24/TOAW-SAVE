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
        watchAllApps = sp.getBoolean("watch_all_apps", false),
        ignoreGroupSummaries = sp.getBoolean("ignore_group_summaries", true),
        skipOngoing = sp.getBoolean("skip_ongoing", true),
        alertOnDelete = sp.getBoolean("alert_on_delete", true),
        treatRetractedAsDeleted = sp.getBoolean("treat_retracted_as_deleted", true)
    )

    fun isFirstLaunchSeedDone(): Boolean = sp.getBoolean("seed_done_v1", false)

    fun markFirstLaunchSeedDone() {
        sp.edit().putBoolean("seed_done_v1", true).apply()
    }

    fun update(transform: (AppSettings) -> AppSettings) {
        val next = transform(_settings.value)
        sp.edit()
            .putString("theme", next.theme.id)
            .putBoolean("watch_all_apps", next.watchAllApps)
            .putBoolean("ignore_group_summaries", next.ignoreGroupSummaries)
            .putBoolean("skip_ongoing", next.skipOngoing)
            .putBoolean("alert_on_delete", next.alertOnDelete)
            .putBoolean("treat_retracted_as_deleted", next.treatRetractedAsDeleted)
            .apply()
        _settings.value = next
    }
}
