package com.toaw.save.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import com.toaw.save.MainActivity
import com.toaw.save.R
import com.toaw.save.ToawApp
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.Executors

class ToawNotificationListener : NotificationListenerService() {

    private val executor = Executors.newSingleThreadExecutor()

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val pkg = sbn.packageName ?: return
        if (pkg == packageName) return

        val app = applicationContext as ToawApp
        val settings = app.prefs.settings.value
        val notification = sbn.notification ?: return

        if (settings.skipOngoing && (notification.flags and Notification.FLAG_ONGOING_EVENT) != 0) {
            return
        }
        if (settings.ignoreGroupSummaries && (notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) {
            return
        }

        executor.execute {
            try {
                if (!settings.watchAllApps && !app.database.isPackageWatched(pkg)) {
                    return@execute
                }

                val pm = packageManager
                val appLabel = try {
                    val info = pm.getApplicationInfo(pkg, 0)
                    pm.getApplicationLabel(info).toString()
                } catch (_: Exception) {
                    pkg
                }

                val extras = notification.extras ?: return@execute
                val baseTitle = (
                    extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)
                        ?: extras.getCharSequence(Notification.EXTRA_TITLE)
                        ?: appLabel
                    ).toString().trim()

                val mediaPath = if (settings.captureMedia) savePreviewMediaIfAny(notification) else null
                val dedupMs = settings.dedupSeconds * 1000L

                val messagingStyle = try {
                    NotificationCompat.MessagingStyle.extractMessagingStyleFromNotification(notification)
                } catch (_: Exception) {
                    null
                }

                if (messagingStyle != null && messagingStyle.messages.isNotEmpty()) {
                    val convTitle = messagingStyle.conversationTitle?.toString()?.takeIf { it.isNotBlank() } ?: baseTitle
                    for (msg in messagingStyle.messages) {
                        val body = msg.text?.toString()?.trim().orEmpty()
                        if (body.isBlank()) continue
                        val sender = msg.person?.name?.toString()?.trim().orEmpty().ifBlank { convTitle }
                        val ts = if (msg.timestamp > 0L) msg.timestamp else sbn.postTime
                        val outcome = app.database.insertOrHandleMessage(
                            sbnKey = sbn.key,
                            packageName = pkg,
                            appName = appLabel,
                            title = convTitle,
                            sender = sender,
                            content = body,
                            timestamp = ts,
                            mediaPath = mediaPath,
                            dedupWindowMs = dedupMs
                        )
                        if (outcome.newlyMarkedDeleted && settings.alertOnDelete) {
                            postDeletedAlert(appLabel, convTitle, outcome.preservedContent)
                        }
                    }
                    return@execute
                }

                val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim()
                val shortText = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim()
                val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim()
                val content = when {
                    !bigText.isNullOrBlank() -> bigText
                    !shortText.isNullOrBlank() -> shortText
                    !subText.isNullOrBlank() -> subText
                    else -> ""
                }

                if (content.isBlank() || isNoiseText(content)) return@execute

                val outcome = app.database.insertOrHandleMessage(
                    sbnKey = sbn.key,
                    packageName = pkg,
                    appName = appLabel,
                    title = baseTitle.ifBlank { appLabel },
                    sender = baseTitle.ifBlank { appLabel },
                    content = content,
                    timestamp = sbn.postTime,
                    mediaPath = mediaPath,
                    dedupWindowMs = dedupMs
                )

                if (outcome.newlyMarkedDeleted && settings.alertOnDelete) {
                    postDeletedAlert(appLabel, baseTitle, outcome.preservedContent)
                }
            } catch (_: Throwable) {
            }
        }
    }

    override fun onNotificationRemoved(
        sbn: StatusBarNotification?,
        rankingMap: RankingMap?,
        reason: Int
    ) {
        if (sbn == null) return
        val pkg = sbn.packageName ?: return
        if (pkg == packageName) return

        val isAppRetract = reason == REASON_APP_CANCEL || reason == REASON_APP_CANCEL_ALL
        if (!isAppRetract) return

        val app = applicationContext as ToawApp
        val settings = app.prefs.settings.value
        executor.execute {
            app.database.markRetractedBySbnKey(
                sbnKey = sbn.key,
                markAsDeletedToo = settings.treatRetractedAsDeleted
            )
        }
    }

    private fun isNoiseText(text: String): Boolean {
        val t = text.trim().lowercase()
        return t == "checking for new messages" ||
            t == "checking for messages" ||
            t == "backup in progress" ||
            t == "looking for new messages"
    }

    private fun savePreviewMediaIfAny(notification: Notification): String? {
        return try {
            val extras = notification.extras ?: return null
            @Suppress("DEPRECATION")
            val pic = extras.get(Notification.EXTRA_PICTURE) as? Bitmap
            if (pic != null && pic.width > 32 && pic.height > 32) {
                val dir = File(filesDir, "media").apply { mkdirs() }
                val outFile = File(dir, "${UUID.randomUUID()}.jpg")
                FileOutputStream(outFile).use { fos ->
                    pic.compress(Bitmap.CompressFormat.JPEG, 82, fos)
                }
                return outFile.absolutePath
            }
            val largeIcon = notification.getLargeIcon()
            if (largeIcon != null) {
                val drawable = largeIcon.loadDrawable(this)
                if (drawable is BitmapDrawable && drawable.bitmap.width >= 96) {
                    val dir = File(filesDir, "media").apply { mkdirs() }
                    val outFile = File(dir, "${UUID.randomUUID()}.jpg")
                    FileOutputStream(outFile).use { fos ->
                        drawable.bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos)
                    }
                    return outFile.absolutePath
                }
            }
            null
        } catch (_: Throwable) {
            null
        }
    }

    private fun postDeletedAlert(appName: String, title: String, original: String?) {
        try {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channelId = "toaw_deleted_alerts"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val ch = NotificationChannel(
                    channelId,
                    "Deleted Message Alerts",
                    NotificationManager.IMPORTANCE_DEFAULT
                )
                nm.createNotificationChannel(ch)
            }
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val preview = original?.take(120) ?: "Tap to view in TOAW-SAVE"
            val notif = NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Deleted in $appName ($title)")
                .setContentText(preview)
                .setStyle(NotificationCompat.BigTextStyle().bigText(preview))
                .setAutoCancel(true)
                .setContentIntent(pi)
                .build()
            nm.notify((System.currentTimeMillis() % 100000).toInt(), notif)
        } catch (_: Throwable) {
        }
    }

    companion object {
        fun isEnabled(context: Context): Boolean {
            val flat = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ) ?: return false
            val cn = ComponentName(context, ToawNotificationListener::class.java)
            return flat.split(":").any {
                it.equals(cn.flattenToString(), ignoreCase = true) ||
                    it.equals(cn.flattenToShortString(), ignoreCase = true)
            }
        }
    }
}
