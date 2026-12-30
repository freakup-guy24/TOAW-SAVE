package com.toaw.save.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ToawDatabase(private val context: Context) :
    SQLiteOpenHelper(context, "toaw_save.db", null, 1) {

    private val _updates = MutableStateFlow(0L)
    val updates: StateFlow<Long> = _updates.asStateFlow()

    private fun notifyChanged() {
        _updates.value = _updates.value + 1L
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE messages (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                sbn_key TEXT NOT NULL,
                package_name TEXT NOT NULL,
                app_name TEXT NOT NULL,
                title TEXT NOT NULL,
                sender TEXT NOT NULL,
                content TEXT NOT NULL,
                timestamp INTEGER NOT NULL,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                deleted_at INTEGER NOT NULL DEFAULT 0,
                is_retracted INTEGER NOT NULL DEFAULT 0,
                media_path TEXT
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_msg_thread ON messages(package_name, title, timestamp DESC)")
        db.execSQL("CREATE INDEX idx_msg_sbn ON messages(sbn_key)")
        db.execSQL("CREATE INDEX idx_msg_ts ON messages(timestamp DESC)")

        db.execSQL(
            """
            CREATE TABLE watched_apps (
                package_name TEXT PRIMARY KEY,
                app_name TEXT NOT NULL,
                is_watched INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    data class InsertOutcome(
        val id: Long,
        val newlyMarkedDeleted: Boolean,
        val duplicateSkipped: Boolean,
        val preservedContent: String?
    )

    fun isDeletionPlaceholder(text: String): Boolean {
        val norm = text.trim().lowercase()
        if (norm.isEmpty()) return false
        val patterns = listOf(
            "this message was deleted",
            "you deleted this message",
            "deleted this message",
            "message was deleted",
            "this message has been deleted",
            "message deleted",
            "this photo was deleted",
            "this video was deleted",
            "this audio was deleted",
            "this sticker was deleted",
            "unsent a message",
            "recalled a message",
            "retracted a message",
            "removed a message"
        )
        return patterns.any { norm.contains(it) }
    }

    fun insertOrHandleMessage(
        sbnKey: String,
        packageName: String,
        appName: String,
        title: String,
        sender: String,
        content: String,
        timestamp: Long,
        mediaPath: String?,
        dedupWindowMs: Long = 10_000L
    ): InsertOutcome {
        val db = writableDatabase
        val now = System.currentTimeMillis()

        if (isDeletionPlaceholder(content)) {
            val cursor = db.rawQuery(
                """
                SELECT id, content FROM messages
                WHERE package_name = ? AND title = ? AND is_deleted = 0
                ORDER BY timestamp DESC, id DESC LIMIT 1
                """.trimIndent(),
                arrayOf(packageName, title)
            )
            cursor.use {
                if (it.moveToFirst()) {
                    val targetId = it.getLong(0)
                    val originalText = it.getString(1)
                    val cv = ContentValues().apply {
                        put("is_deleted", 1)
                        put("deleted_at", now)
                    }
                    db.update("messages", cv, "id = ?", arrayOf(targetId.toString()))
                    notifyChanged()
                    return InsertOutcome(targetId, true, false, originalText)
                }
            }
            return InsertOutcome(-1L, false, true, null)
        }

        val dupCursor = db.rawQuery(
            """
            SELECT id FROM messages
            WHERE package_name = ? AND title = ? AND sender = ? AND content = ?
              AND ABS(timestamp - ?) < ?
            LIMIT 1
            """.trimIndent(),
            arrayOf(packageName, title, sender, content, timestamp.toString(), dedupWindowMs.toString())
        )
        dupCursor.use {
            if (it.moveToFirst()) {
                val existingId = it.getLong(0)
                return InsertOutcome(existingId, false, true, null)
            }
        }

        val cv = ContentValues().apply {
            put("sbn_key", sbnKey)
            put("package_name", packageName)
            put("app_name", appName)
            put("title", title)
            put("sender", sender)
            put("content", content)
            put("timestamp", timestamp)
            put("is_deleted", 0)
            put("deleted_at", 0L)
            put("is_retracted", 0)
            if (mediaPath != null) put("media_path", mediaPath) else putNull("media_path")
        }
        val rowId = db.insert("messages", null, cv)
        notifyChanged()
        return InsertOutcome(rowId, false, false, content)
    }

    fun markRetractedBySbnKey(sbnKey: String, markAsDeletedToo: Boolean) {
        val db = writableDatabase
        val now = System.currentTimeMillis()
        val cv = ContentValues().apply {
            put("is_retracted", 1)
            if (markAsDeletedToo) {
                put("is_deleted", 1)
                put("deleted_at", now)
            }
        }
        val updated = db.update("messages", cv, "sbn_key = ? AND is_retracted = 0", arrayOf(sbnKey))
        if (updated > 0) {
            notifyChanged()
        }
    }

    fun getThreadSummaries(
        searchQuery: String,
        deletedOnly: Boolean,
        packageFilter: String?
    ): List<ThreadSummary> {
        val db = readableDatabase
        val whereParts = mutableListOf<String>()
        val args = mutableListOf<String>()

        if (!packageFilter.isNullOrBlank()) {
            whereParts.add("package_name = ?")
            args.add(packageFilter)
        }
        if (searchQuery.isNotBlank()) {
            whereParts.add("(title LIKE ? OR content LIKE ? OR app_name LIKE ? OR sender LIKE ?)")
            val q = "%${searchQuery.trim()}%"
            args.add(q); args.add(q); args.add(q); args.add(q)
        }
        val whereClause = if (whereParts.isEmpty()) "" else "WHERE " + whereParts.joinToString(" AND ")
        val havingClause = if (deletedOnly) "HAVING SUM(is_deleted) > 0" else ""

        val sql = """
            SELECT
                m1.package_name,
                m1.app_name,
                m1.title,
                (SELECT m2.content FROM messages m2
                 WHERE m2.package_name = m1.package_name AND m2.title = m1.title
                 ORDER BY m2.timestamp DESC, m2.id DESC LIMIT 1) AS last_content,
                MAX(m1.timestamp) AS last_ts,
                COUNT(*) AS total_cnt,
                SUM(m1.is_deleted) AS del_cnt,
                (SELECT m3.is_deleted FROM messages m3
                 WHERE m3.package_name = m1.package_name AND m3.title = m1.title
                 ORDER BY m3.timestamp DESC, m3.id DESC LIMIT 1) AS last_del
            FROM messages m1
            $whereClause
            GROUP BY m1.package_name, m1.title
            $havingClause
            ORDER BY last_ts DESC
            LIMIT 250
        """.trimIndent()

        val list = mutableListOf<ThreadSummary>()
        db.rawQuery(sql, args.toTypedArray()).use { c ->
            while (c.moveToNext()) {
                list.add(
                    ThreadSummary(
                        packageName = c.getString(0),
                        appName = c.getString(1),
                        title = c.getString(2),
                        lastContent = c.getString(3) ?: "",
                        lastTimestamp = c.getLong(4),
                        totalCount = c.getInt(5),
                        deletedCount = c.getInt(6),
                        lastIsDeleted = c.getInt(7) == 1
                    )
                )
            }
        }
        return list
    }

    fun getStreamMessages(
        searchQuery: String,
        deletedOnly: Boolean,
        packageFilter: String?
    ): List<SavedMessage> {
        val db = readableDatabase
        val whereParts = mutableListOf<String>()
        val args = mutableListOf<String>()

        if (deletedOnly) whereParts.add("is_deleted = 1")
        if (!packageFilter.isNullOrBlank()) {
            whereParts.add("package_name = ?")
            args.add(packageFilter)
        }
        if (searchQuery.isNotBlank()) {
            whereParts.add("(title LIKE ? OR content LIKE ? OR app_name LIKE ? OR sender LIKE ?)")
            val q = "%${searchQuery.trim()}%"
            args.add(q); args.add(q); args.add(q); args.add(q)
        }

        val whereClause = if (whereParts.isEmpty()) "" else "WHERE " + whereParts.joinToString(" AND ")
        val sql = "SELECT id, sbn_key, package_name, app_name, title, sender, content, timestamp, is_deleted, deleted_at, is_retracted, media_path FROM messages $whereClause ORDER BY timestamp DESC, id DESC LIMIT 400"
        return queryMessages(db, sql, args.toTypedArray())
    }

    fun getMessagesForThread(packageName: String, title: String): List<SavedMessage> {
        val sql = """
            SELECT id, sbn_key, package_name, app_name, title, sender, content, timestamp, is_deleted, deleted_at, is_retracted, media_path
            FROM messages
            WHERE package_name = ? AND title = ?
            ORDER BY timestamp ASC, id ASC
        """.trimIndent()
        return queryMessages(readableDatabase, sql, arrayOf(packageName, title))
    }

    private fun queryMessages(db: SQLiteDatabase, sql: String, args: Array<String>): List<SavedMessage> {
        val out = mutableListOf<SavedMessage>()
        db.rawQuery(sql, args).use { c ->
            while (c.moveToNext()) {
                out.add(
                    SavedMessage(
                        id = c.getLong(0),
                        sbnKey = c.getString(1),
                        packageName = c.getString(2),
                        appName = c.getString(3),
                        title = c.getString(4),
                        sender = c.getString(5),
                        content = c.getString(6),
                        timestamp = c.getLong(7),
                        isDeleted = c.getInt(8) == 1,
                        deletedAt = c.getLong(9),
                        isRetracted = c.getInt(10) == 1,
                        mediaPath = c.getString(11)
                    )
                )
            }
        }
        return out
    }

    fun isPackageWatched(packageName: String): Boolean {
        readableDatabase.rawQuery(
            "SELECT is_watched FROM watched_apps WHERE package_name = ?",
            arrayOf(packageName)
        ).use { c ->
            return c.moveToFirst() && c.getInt(0) == 1
        }
    }

    fun setAppWatched(packageName: String, appName: String, watched: Boolean) {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("package_name", packageName)
            put("app_name", appName)
            put("is_watched", if (watched) 1 else 0)
        }
        db.insertWithOnConflict("watched_apps", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        notifyChanged()
    }

    fun getWatchedPackages(): Set<String> {
        val set = mutableSetOf<String>()
        readableDatabase.rawQuery(
            "SELECT package_name FROM watched_apps WHERE is_watched = 1",
            null
        ).use { c ->
            while (c.moveToNext()) set.add(c.getString(0))
        }
        return set
    }

    fun getPerAppCounts(): Map<String, Pair<Int, Int>> {
        val map = mutableMapOf<String, Pair<Int, Int>>()
        readableDatabase.rawQuery(
            "SELECT package_name, COUNT(*), SUM(is_deleted) FROM messages GROUP BY package_name",
            null
        ).use { c ->
            while (c.moveToNext()) {
                map[c.getString(0)] = c.getInt(1) to c.getInt(2)
            }
        }
        return map
    }

    fun getCapturedAppFilters(): List<Pair<String, String>> {
        val out = mutableListOf<Pair<String, String>>()
        readableDatabase.rawQuery(
            "SELECT package_name, MAX(app_name) FROM messages GROUP BY package_name ORDER BY MAX(timestamp) DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                out.add(c.getString(0) to c.getString(1))
            }
        }
        return out
    }

    fun getVaultStats(): VaultStats {
        val db = readableDatabase
        var total = 0
        var deleted = 0
        db.rawQuery("SELECT COUNT(*), COALESCE(SUM(is_deleted), 0) FROM messages", null).use { c ->
            if (c.moveToFirst()) {
                total = c.getInt(0)
                deleted = c.getInt(1)
            }
        }
        var watched = 0
        db.rawQuery("SELECT COUNT(*) FROM watched_apps WHERE is_watched = 1", null).use { c ->
            if (c.moveToFirst()) watched = c.getInt(0)
        }
        val mediaDir = File(context.filesDir, "media")
        val mediaBytes = if (mediaDir.exists()) {
            mediaDir.listFiles()?.sumOf { it.length() } ?: 0L
        } else 0L

        return VaultStats(total, deleted, watched, mediaBytes)
    }

    fun pruneOlderThanDays(days: Int) {
        if (days <= 0) return
        val cutoff = System.currentTimeMillis() - days * 24L * 60L * 60L * 1000L
        val deleted = writableDatabase.delete("messages", "timestamp < ?", arrayOf(cutoff.toString()))
        if (deleted > 0) notifyChanged()
    }

    fun clearMediaOnly() {
        val mediaDir = File(context.filesDir, "media")
        if (mediaDir.exists()) mediaDir.deleteRecursively()
        val cv = ContentValues().apply { putNull("media_path") }
        writableDatabase.update("messages", cv, null, null)
        notifyChanged()
    }

    fun clearAllMessages() {
        writableDatabase.delete("messages", null, null)
        val mediaDir = File(context.filesDir, "media")
        if (mediaDir.exists()) mediaDir.deleteRecursively()
        notifyChanged()
    }

    fun deleteThread(packageName: String, title: String) {
        writableDatabase.delete("messages", "package_name = ? AND title = ?", arrayOf(packageName, title))
        notifyChanged()
    }

    fun exportAllAsJson(): File {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "toaw_save_export.json")
        val arr = JSONArray()
        val all = getStreamMessages("", deletedOnly = false, packageFilter = null)
        for (m in all) {
            arr.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("packageName", m.packageName)
                    put("appName", m.appName)
                    put("title", m.title)
                    put("sender", m.sender)
                    put("content", m.content)
                    put("timestamp", m.timestamp)
                    put("isDeleted", m.isDeleted)
                    put("deletedAt", m.deletedAt)
                    put("isRetracted", m.isRetracted)
                }
            )
        }
        file.writeText(arr.toString(2))
        return file
    }

    fun exportAllAsNotebookText(): File {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "toaw_save_notebook.txt")
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val all = getStreamMessages("", deletedOnly = false, packageFilter = null).reversed()
        val sb = StringBuilder()
        sb.appendLine("====================================================")
        sb.appendLine("  TOAW-SAVE :: NOTIFICATION NOTEBOOK EXPORT")
        sb.appendLine("  Entries: ${all.size}")
        sb.appendLine("====================================================")
        sb.appendLine()
        for (m in all) {
            val tag = when {
                m.isDeleted -> " [DELETED]"
                m.isRetracted -> " [CLEARED]"
                else -> ""
            }
            sb.appendLine("[${fmt.format(Date(m.timestamp))}] ${m.appName} :: ${m.title}$tag")
            if (m.sender.isNotBlank() && m.sender != m.title) {
                sb.appendLine("  From: ${m.sender}")
            }
            sb.appendLine("  ${m.content}")
            sb.appendLine("----------------------------------------------------")
        }
        file.writeText(sb.toString())
        return file
    }
}
