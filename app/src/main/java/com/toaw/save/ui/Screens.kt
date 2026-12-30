package com.toaw.save.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.text.format.Formatter
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewStream
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.toaw.save.ToawApp
import com.toaw.save.data.AppWatchInfo
import com.toaw.save.data.NotebookTheme
import com.toaw.save.data.PaperPattern
import com.toaw.save.data.SavedMessage
import com.toaw.save.data.SurfaceStyle
import com.toaw.save.data.ThreadSummary
import com.toaw.save.service.ToawNotificationListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class MainTab { PAGE_ONE, APPS, VAULT }

@Composable
fun ToawRootScreen(app: ToawApp) {
    val settings by app.prefs.settings.collectAsState()
    var activeTab by remember { mutableStateOf(MainTab.PAGE_ONE) }
    var selectedThread by remember { mutableStateOf<Pair<String, String>?>(null) }

    ToawNotebookTheme(
        theme = settings.theme,
        surfaceStyle = settings.surfaceStyle,
        paperPattern = settings.paperPattern,
        enableBlur = settings.enableBlur
    ) {
        val p = LocalNotebookPalette.current

        NotebookPaperBackground {
            if (selectedThread != null) {
                ThreadDetailScreen(
                    app = app,
                    packageName = selectedThread!!.first,
                    title = selectedThread!!.second,
                    onBack = { selectedThread = null }
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        when (activeTab) {
                            MainTab.PAGE_ONE -> PageOneScreen(
                                app = app,
                                onOpenThread = { pkg, title -> selectedThread = pkg to title },
                                onGoApps = { activeTab = MainTab.APPS }
                            )
                            MainTab.APPS -> AppsWatchlistScreen(app = app)
                            MainTab.VAULT -> VaultSettingsScreen(app = app)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(p.cardSurface.copy(alpha = if (settings.surfaceStyle == SurfaceStyle.ACRYLIC_GLASS) 0.85f else 1f))
                            .border(width = 2.dp, color = p.ink)
                            .navigationBarsPadding()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        BottomNavItem(
                            icon = Icons.Rounded.Book,
                            label = "PAGE 01",
                            selected = activeTab == MainTab.PAGE_ONE,
                            onClick = { activeTab = MainTab.PAGE_ONE },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        BottomNavItem(
                            icon = Icons.Rounded.Apps,
                            label = "APPS",
                            selected = activeTab == MainTab.APPS,
                            onClick = { activeTab = MainTab.APPS },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        BottomNavItem(
                            icon = Icons.Rounded.Settings,
                            label = "VAULT",
                            selected = activeTab == MainTab.VAULT,
                            onClick = { activeTab = MainTab.VAULT },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalNotebookPalette.current
    val shape = RoundedCornerShape(4.dp)
    val bg = if (selected) p.ink else p.cardSurface
    val fg = if (selected) p.paperBg else p.ink

    Row(
        modifier = modifier
            .clip(shape)
            .background(bg, shape)
            .border(1.8.dp, p.ink, shape)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = fg, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            color = fg,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.6.sp
        )
    }
}

@Composable
private fun InkedSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val p = LocalNotebookPalette.current
    InkedBox(
        modifier = modifier.fillMaxWidth(),
        shadowOffset = 2.dp,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = p.mutedInk,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(placeholder, color = p.mutedInk, fontSize = 14.sp)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = p.ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = SolidColor(p.accentRed),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun PageOneScreen(
    app: ToawApp,
    onOpenThread: (String, String) -> Unit,
    onGoApps: () -> Unit
) {
    val p = LocalNotebookPalette.current
    val context = LocalContext.current
    val updates by app.database.updates.collectAsState()
    val settings by app.prefs.settings.collectAsState()

    var listenerActive by remember { mutableStateOf(ToawNotificationListener.isEnabled(context)) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                listenerActive = ToawNotificationListener.isEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var searchQuery by remember { mutableStateOf("") }
    var deletedOnly by remember { mutableStateOf(false) }
    var streamMode by remember { mutableStateOf(false) }
    var selectedPkgFilter by remember { mutableStateOf<String?>(null) }

    var threads by remember { mutableStateOf<List<ThreadSummary>>(emptyList()) }
    var streamMessages by remember { mutableStateOf<List<SavedMessage>>(emptyList()) }
    var appFilters by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }

    LaunchedEffect(updates, searchQuery, deletedOnly, streamMode, selectedPkgFilter) {
        withContext(Dispatchers.IO) {
            appFilters = app.database.getCapturedAppFilters()
            if (streamMode) {
                streamMessages = app.database.getStreamMessages(searchQuery, deletedOnly, selectedPkgFilter)
            } else {
                threads = app.database.getThreadSummaries(searchQuery, deletedOnly, selectedPkgFilter)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "TOAW-SAVE",
                    color = p.ink,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "PAGE 01 · ${settings.theme.label.uppercase()} · ${settings.surfaceStyle.label.uppercase()}",
                    color = p.accentRed,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.6.sp
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InkedBox(
                    shadowOffset = 2.dp,
                    contentPadding = PaddingValues(8.dp),
                    onClick = { streamMode = !streamMode }
                ) {
                    Icon(
                        imageVector = if (streamMode) Icons.Rounded.ViewAgenda else Icons.Rounded.ViewStream,
                        contentDescription = "Toggle Index / Stream",
                        tint = p.ink,
                        modifier = Modifier.size(20.dp)
                    )
                }
                InkedBox(
                    shadowOffset = 2.dp,
                    contentPadding = PaddingValues(8.dp),
                    onClick = {
                        val all = NotebookTheme.entries
                        val next = all[(all.indexOf(settings.theme) + 1) % all.size]
                        val autoSurface = when (next) {
                            NotebookTheme.ACRYLIC_GLASS, NotebookTheme.FROSTED_DARK -> SurfaceStyle.ACRYLIC_GLASS
                            else -> settings.surfaceStyle
                        }
                        app.prefs.update { it.copy(theme = next, surfaceStyle = autoSurface) }
                        Toast.makeText(context, "Theme: ${next.label}", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = "Cycle Theme",
                        tint = p.ink,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!listenerActive) {
                item {
                    InkedBox(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = p.highlightYellow.copy(alpha = if (p.isDark) 0.35f else 0.75f),
                        onClick = {
                            context.startActivity(
                                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK
                                )
                            )
                        }
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = p.accentRed
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "ENABLE NOTIFICATION ACCESS",
                                    color = p.ink,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Tap here to allow TOAW-SAVE to record notifications & deleted messages.\n" +
                                    "Android 13–17 tip: if greyed out, open App Info -> 3 dots -> Allow restricted settings.",
                                color = p.ink,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            }

            item {
                InkedSearchBar(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Search messages, senders, or apps..."
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InkedChip(
                        label = "ALL",
                        selected = !deletedOnly,
                        onClick = { deletedOnly = false }
                    )
                    InkedChip(
                        label = "DELETED ONLY",
                        selected = deletedOnly,
                        onClick = { deletedOnly = !deletedOnly },
                        selectedBg = p.accentRed
                    )
                    InkedChip(
                        label = if (streamMode) "VIEW: STREAM" else "VIEW: INDEX",
                        selected = false,
                        onClick = { streamMode = !streamMode }
                    )
                }
            }

            if (appFilters.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            InkedChip(
                                label = "All Apps",
                                selected = selectedPkgFilter == null,
                                onClick = { selectedPkgFilter = null }
                            )
                        }
                        items(appFilters) { (pkg, name) ->
                            InkedChip(
                                label = name,
                                selected = selectedPkgFilter == pkg,
                                onClick = {
                                    selectedPkgFilter = if (selectedPkgFilter == pkg) null else pkg
                                }
                            )
                        }
                    }
                }
            }

            if ((!streamMode && threads.isEmpty()) || (streamMode && streamMessages.isEmpty())) {
                item {
                    InkedBox(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (deletedOnly) "NO DELETED MESSAGES YET" else "NOTEBOOK PAGE IS CLEAN",
                                color = p.ink,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "New incoming or deleted notifications from watched apps will be inked right here.",
                                color = p.mutedInk,
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.height(12.dp))
                            InkedChip(
                                label = "+ PICK APPS TO WATCH",
                                selected = true,
                                onClick = onGoApps,
                                selectedBg = p.accentBlue
                            )
                        }
                    }
                }
            } else if (!streamMode) {
                items(threads, key = { "${it.packageName}::${it.title}" }) { t ->
                    ThreadRowCard(
                        thread = t,
                        onClick = { onOpenThread(t.packageName, t.title) }
                    )
                }
            } else {
                items(streamMessages, key = { it.id }) { m ->
                    StreamMessageCard(
                        msg = m,
                        showClearedBadge = settings.showClearedBadge,
                        onCopy = { copyText(context, m.content) },
                        onOpenThread = { onOpenThread(m.packageName, m.title) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ThreadRowCard(
    thread: ThreadSummary,
    onClick: () -> Unit
) {
    val p = LocalNotebookPalette.current
    InkedBox(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = if (thread.deletedCount > 0) p.deletedSurface else p.cardSurface,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            AppIconBox(packageName = thread.packageName, appName = thread.appName, size = 44.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = thread.title,
                        color = p.ink,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = formatTimeShort(thread.lastTimestamp),
                        color = p.mutedInk,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = thread.appName.uppercase(),
                        color = p.accentBlue,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "• ${thread.totalCount} saved",
                        color = p.mutedInk,
                        fontSize = 11.sp
                    )
                    if (thread.deletedCount > 0) {
                        DeletedStampBadge(label = "${thread.deletedCount} DELETED")
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = thread.lastContent,
                    color = p.ink,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
private fun StreamMessageCard(
    msg: SavedMessage,
    showClearedBadge: Boolean,
    onCopy: () -> Unit,
    onOpenThread: () -> Unit
) {
    val p = LocalNotebookPalette.current
    InkedBox(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = if (msg.isDeleted) p.deletedSurface else p.cardSurface,
        onClick = onOpenThread
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    AppIconBox(packageName = msg.packageName, appName = msg.appName, size = 30.dp)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = msg.title,
                            color = p.ink,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${msg.appName} · ${formatTimeShort(msg.timestamp)}",
                            color = p.mutedInk,
                            fontSize = 11.sp
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (msg.isDeleted) {
                        DeletedStampBadge(label = "DELETED")
                        Spacer(Modifier.width(6.dp))
                    } else if (showClearedBadge && msg.isRetracted) {
                        ClearedStampBadge()
                        Spacer(Modifier.width(6.dp))
                    }
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy",
                        tint = p.ink,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable(onClick = onCopy)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            if (msg.sender.isNotBlank() && msg.sender != msg.title) {
                Text(
                    text = "${msg.sender}:",
                    color = p.accentBlue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = msg.content,
                color = p.ink,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
            if (!msg.mediaPath.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                SavedMediaPreview(
                    path = msg.mediaPath,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                )
            }
        }
    }
}

@Composable
fun ThreadDetailScreen(
    app: ToawApp,
    packageName: String,
    title: String,
    onBack: () -> Unit
) {
    val p = LocalNotebookPalette.current
    val context = LocalContext.current
    val settings by app.prefs.settings.collectAsState()
    val updates by app.database.updates.collectAsState()
    var messages by remember { mutableStateOf<List<SavedMessage>>(emptyList()) }
    var askDeleteThread by remember { mutableStateOf(false) }

    LaunchedEffect(updates, packageName, title) {
        withContext(Dispatchers.IO) {
            messages = app.database.getMessagesForThread(packageName, title)
        }
    }

    if (askDeleteThread) {
        AlertDialog(
            onDismissRequest = { askDeleteThread = false },
            title = { Text("Delete this thread?", fontWeight = FontWeight.Black) },
            text = { Text("Removes all saved entries for \"$title\" from TOAW-SAVE storage.") },
            confirmButton = {
                TextButton(onClick = {
                    app.database.deleteThread(packageName, title)
                    askDeleteThread = false
                    onBack()
                }) {
                    Text("DELETE", color = p.accentRed, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { askDeleteThread = false }) { Text("Cancel") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(p.cardSurface)
                .border(2.dp, p.ink)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InkedBox(
                shadowOffset = 2.dp,
                contentPadding = PaddingValues(6.dp),
                onClick = onBack
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = p.ink)
            }
            Spacer(Modifier.width(12.dp))
            AppIconBox(
                packageName = packageName,
                appName = messages.firstOrNull()?.appName ?: packageName,
                size = 36.dp
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = p.ink,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${messages.firstOrNull()?.appName ?: packageName} · ${messages.size} entries",
                    color = p.mutedInk,
                    fontSize = 11.sp
                )
            }
            InkedBox(
                shadowOffset = 2.dp,
                contentPadding = PaddingValues(6.dp),
                onClick = { askDeleteThread = true }
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear thread", tint = p.accentRed)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { m ->
                InkedBox(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = if (m.isDeleted) p.deletedSurface else p.cardSurface,
                    onClick = { copyText(context, m.content) }
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = m.sender.ifBlank { m.title },
                                color = p.accentBlue,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (m.isDeleted) {
                                    DeletedStampBadge(
                                        label = if (m.deletedAt > 0L) {
                                            "DELETED ${formatTimeShort(m.deletedAt)}"
                                        } else {
                                            "DELETED"
                                        }
                                    )
                                    Spacer(Modifier.width(8.dp))
                                } else if (settings.showClearedBadge && m.isRetracted) {
                                    ClearedStampBadge()
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text(
                                    text = formatTimeShort(m.timestamp),
                                    color = p.mutedInk,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = m.content,
                            color = p.ink,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                        if (!m.mediaPath.isNullOrBlank()) {
                            Spacer(Modifier.height(8.dp))
                            SavedMediaPreview(
                                path = m.mediaPath,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppsWatchlistScreen(app: ToawApp) {
    val p = LocalNotebookPalette.current
    val context = LocalContext.current
    val settings by app.prefs.settings.collectAsState()
    val updates by app.database.updates.collectAsState()
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var showSystemApps by remember { mutableStateOf(false) }
    var allApps by remember { mutableStateOf<List<AppWatchInfo>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    val messagingHintPackages = remember {
        setOf(
            "com.whatsapp", "com.whatsapp.w4b", "org.telegram.messenger",
            "org.telegram.plus", "org.thoughtcrime.securesms", "com.discord",
            "com.instagram.android", "com.facebook.orca", "com.snapchat.android",
            "com.viber.voip", "jp.naver.line.android", "com.Slack",
            "com.google.android.apps.messaging", "com.android.messaging"
        )
    }

    LaunchedEffect(updates) {
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val installed = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            val counts = app.database.getPerAppCounts()

            if (!app.prefs.isFirstLaunchSeedDone()) {
                for (ai in installed) {
                    if (messagingHintPackages.contains(ai.packageName)) {
                        val label = pm.getApplicationLabel(ai).toString()
                        app.database.setAppWatched(ai.packageName, label, true)
                    }
                }
                app.prefs.markFirstLaunchSeedDone()
            }

            val refreshedWatched = app.database.getWatchedPackages()
            allApps = installed
                .filter { it.packageName != context.packageName }
                .map { ai ->
                    val label = try {
                        pm.getApplicationLabel(ai).toString()
                    } catch (_: Exception) {
                        ai.packageName
                    }
                    val isSys = (ai.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                        (ai.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
                    val pair = counts[ai.packageName] ?: (0 to 0)
                    AppWatchInfo(
                        packageName = ai.packageName,
                        appName = label,
                        isWatched = refreshedWatched.contains(ai.packageName),
                        isSystemApp = isSys,
                        isMessagingHint = messagingHintPackages.contains(ai.packageName),
                        totalSaved = pair.first,
                        totalDeleted = pair.second
                    )
                }
                .sortedWith(
                    compareByDescending<AppWatchInfo> { it.isWatched }
                        .thenByDescending { it.isMessagingHint }
                        .thenBy { it.appName.lowercase() }
                )
            loading = false
        }
    }

    val filtered = remember(allApps, searchQuery, showSystemApps) {
        allApps.filter { item ->
            val sysOk = showSystemApps || !item.isSystemApp || item.isWatched || item.isMessagingHint
            val qOk = searchQuery.isBlank() ||
                item.appName.contains(searchQuery, ignoreCase = true) ||
                item.packageName.contains(searchQuery, ignoreCase = true)
            sysOk && qOk
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = "WATCHED APPS",
                color = p.ink,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp
            )
            Text(
                text = "ADD ANY APP ON YOUR DEVICE",
                color = p.accentBlue,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                InkedBox(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "WATCH ALL APPS",
                                color = p.ink,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                            Text(
                                "Record notifications from every app automatically",
                                color = p.mutedInk,
                                fontSize = 12.sp
                            )
                        }
                        Switch(
                            checked = settings.watchAllApps,
                            onCheckedChange = { on -> app.prefs.update { it.copy(watchAllApps = on) } },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = p.paperBg,
                                checkedTrackColor = p.accentRed
                            )
                        )
                    }
                }
            }

            item {
                InkedSearchBar(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Find any app (WhatsApp, Telegram, Discord, SMS...)"
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InkedChip(
                        label = if (showSystemApps) "SYSTEM APPS: SHOWN" else "SHOW SYSTEM APPS",
                        selected = showSystemApps,
                        onClick = { showSystemApps = !showSystemApps }
                    )
                    InkedChip(
                        label = "${allApps.count { it.isWatched }} SELECTED",
                        selected = false,
                        onClick = {}
                    )
                }
            }

            if (loading) {
                item {
                    InkedBox(modifier = Modifier.fillMaxWidth()) {
                        Text("Loading installed apps...", color = p.mutedInk, fontSize = 13.sp)
                    }
                }
            } else {
                items(filtered, key = { it.packageName }) { item ->
                    InkedBox(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = if (item.isWatched) p.cardSurface else p.cardTint.copy(alpha = 0.7f),
                        onClick = {
                            scope.launch(Dispatchers.IO) {
                                app.database.setAppWatched(item.packageName, item.appName, !item.isWatched)
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppIconBox(
                                packageName = item.packageName,
                                appName = item.appName,
                                size = 40.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.appName,
                                    color = p.ink,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${item.packageName} · ${item.totalSaved} saved",
                                    color = p.mutedInk,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Switch(
                                checked = settings.watchAllApps || item.isWatched,
                                enabled = !settings.watchAllApps,
                                onCheckedChange = { checked ->
                                    scope.launch(Dispatchers.IO) {
                                        app.database.setAppWatched(item.packageName, item.appName, checked)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = p.paperBg,
                                    checkedTrackColor = p.accentBlue
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VaultSettingsScreen(app: ToawApp) {
    val p = LocalNotebookPalette.current
    val context = LocalContext.current
    val settings by app.prefs.settings.collectAsState()
    val updates by app.database.updates.collectAsState()
    val stats = remember(updates) { app.database.getVaultStats() }
    val scope = rememberCoroutineScope()
    var confirmClear by remember { mutableStateOf(false) }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear entire vault?", fontWeight = FontWeight.Black) },
            text = { Text("Deletes all saved notifications and cached media from local app storage.") },
            confirmButton = {
                TextButton(onClick = {
                    app.database.clearAllMessages()
                    confirmClear = false
                    Toast.makeText(context, "Vault cleared", Toast.LENGTH_SHORT).show()
                }) {
                    Text("CLEAR ALL", color = p.accentRed, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = "STORAGE & VAULT",
                color = p.ink,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp
            )
            Text(
                text = "ANDROID ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) · LOCAL VAULT · BY ASTRIX",
                color = p.accentRed,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                InkedBox(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatCell("SAVED", stats.totalMessages.toString(), p.ink)
                        StatCell("DELETED", stats.totalDeleted.toString(), p.accentRed)
                        StatCell("APPS", stats.totalAppsWatched.toString(), p.accentBlue)
                        StatCell("MEDIA", Formatter.formatShortFileSize(context, stats.mediaBytes), p.ink)
                    }
                }
            }

            item {
                InkedBox(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("SURFACE & GLASS STYLE", color = p.ink, fontWeight = FontWeight.Black, fontSize = 14.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SurfaceStyle.entries.forEach { st ->
                                InkedChip(
                                    label = st.label,
                                    selected = settings.surfaceStyle == st,
                                    onClick = { app.prefs.update { it.copy(surfaceStyle = st) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("PAPER PATTERN", color = p.ink, fontWeight = FontWeight.Black, fontSize = 12.sp)
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PaperPattern.entries.forEach { pat ->
                                InkedChip(
                                    label = pat.label,
                                    selected = settings.paperPattern == pat,
                                    onClick = { app.prefs.update { it.copy(paperPattern = pat) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Spacer(Modifier.height(8.dp))
                            SettingToggleRow(
                                title = "Hardware RenderEffect Blur",
                                subtitle = "Android 12–17 GPU frosted blur behind Acrylic Glass cards",
                                checked = settings.enableBlur,
                                onCheckedChange = { v -> app.prefs.update { it.copy(enableBlur = v) } }
                            )
                        }
                    }
                }
            }

            item {
                InkedBox(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("THEME SKINS (8)", color = p.ink, fontWeight = FontWeight.Black, fontSize = 14.sp)
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NotebookTheme.entries.forEach { t ->
                                val pal = paletteFor(t)
                                val selected = settings.theme == t
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selected) p.ink else p.cardTint)
                                        .border(1.6.dp, p.ink, RoundedCornerShape(6.dp))
                                        .clickable {
                                            val autoSurf = when (t) {
                                                NotebookTheme.ACRYLIC_GLASS, NotebookTheme.FROSTED_DARK -> SurfaceStyle.ACRYLIC_GLASS
                                                else -> settings.surfaceStyle
                                            }
                                            app.prefs.update { it.copy(theme = t, surfaceStyle = autoSurf) }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(pal.paperBg)
                                            .border(1.2.dp, pal.accentRed, CircleShape)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = t.label,
                                        color = if (selected) p.paperBg else p.ink,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                InkedBox(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("CAPTURE & DELETION ENGINE", color = p.ink, fontWeight = FontWeight.Black, fontSize = 14.sp)
                        SettingToggleRow(
                            title = "Alert on Deleted Message",
                            subtitle = "Post a local notification when a real deleted message is caught",
                            checked = settings.alertOnDelete,
                            onCheckedChange = { v -> app.prefs.update { it.copy(alertOnDelete = v) } }
                        )
                        SettingToggleRow(
                            title = "Show 'CLEARED' Tag on Read",
                            subtitle = "Show subtle tag when an app clears a notification after you read it",
                            checked = settings.showClearedBadge,
                            onCheckedChange = { v -> app.prefs.update { it.copy(showClearedBadge = v) } }
                        )
                        SettingToggleRow(
                            title = "Treat App-Cleared as Deleted",
                            subtitle = "Aggressive mode: marks read/cleared notifications as DELETED (keep OFF for accuracy)",
                            checked = settings.treatRetractedAsDeleted,
                            onCheckedChange = { v -> app.prefs.update { it.copy(treatRetractedAsDeleted = v) } }
                        )
                        SettingToggleRow(
                            title = "Capture Preview Media",
                            subtitle = "Save notification photos & sender avatars into app storage",
                            checked = settings.captureMedia,
                            onCheckedChange = { v -> app.prefs.update { it.copy(captureMedia = v) } }
                        )
                        SettingToggleRow(
                            title = "Ignore Group Summaries",
                            subtitle = "Skip noisy '3 new messages' summary banners",
                            checked = settings.ignoreGroupSummaries,
                            onCheckedChange = { v -> app.prefs.update { it.copy(ignoreGroupSummaries = v) } }
                        )
                        SettingToggleRow(
                            title = "Skip Ongoing Notifications",
                            subtitle = "Ignore foreground services, timers, and downloads",
                            checked = settings.skipOngoing,
                            onCheckedChange = { v -> app.prefs.update { it.copy(skipOngoing = v) } }
                        )
                    }
                }
            }

            item {
                InkedBox(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("RETENTION & DEDUPLICATION", color = p.ink, fontWeight = FontWeight.Black, fontSize = 14.sp)
                        Text("Auto-clean messages older than:", color = p.mutedInk, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0 to "Never", 7 to "7 Days", 30 to "30 Days", 90 to "90 Days").forEach { (days, lbl) ->
                                InkedChip(
                                    label = lbl,
                                    selected = settings.autoCleanDays == days,
                                    onClick = {
                                        app.prefs.update { it.copy(autoCleanDays = days) }
                                        if (days > 0) {
                                            scope.launch(Dispatchers.IO) { app.database.pruneOlderThanDays(days) }
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Duplicate skip window:", color = p.mutedInk, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(5, 10, 30).forEach { sec ->
                                InkedChip(
                                    label = "${sec}s",
                                    selected = settings.dedupSeconds == sec,
                                    onClick = { app.prefs.update { it.copy(dedupSeconds = sec) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        InkedBox(
                            modifier = Modifier.weight(1f),
                            backgroundColor = p.accentBlue,
                            onClick = {
                                scope.launch(Dispatchers.IO) {
                                    val file = app.database.exportAllAsJson()
                                    shareExportFile(context, file, "application/json", "Export TOAW-SAVE JSON")
                                }
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("EXPORT JSON", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
                            }
                        }

                        InkedBox(
                            modifier = Modifier.weight(1f),
                            backgroundColor = p.ink,
                            onClick = {
                                scope.launch(Dispatchers.IO) {
                                    val file = app.database.exportAllAsNotebookText()
                                    shareExportFile(context, file, "text/plain", "Export TOAW-SAVE Notebook")
                                }
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Description, contentDescription = null, tint = p.paperBg, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("EXPORT .TXT", color = p.paperBg, fontWeight = FontWeight.Black, fontSize = 12.sp)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        InkedBox(
                            modifier = Modifier.weight(1f),
                            backgroundColor = p.cardTint,
                            onClick = {
                                scope.launch(Dispatchers.IO) {
                                    app.database.clearMediaOnly()
                                    withContext(Dispatchers.Main) {
                                        Toast.makeText(context, "Media cache cleared", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("CLEAR MEDIA", color = p.ink, fontWeight = FontWeight.Black, fontSize = 12.sp)
                            }
                        }

                        InkedBox(
                            modifier = Modifier.weight(1f),
                            backgroundColor = p.accentRed,
                            onClick = { confirmClear = true }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("CLEAR VAULT", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

private suspend fun shareExportFile(
    context: Context,
    file: java.io.File,
    mime: String,
    title: String
) {
    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
    val share = Intent(Intent.ACTION_SEND).apply {
        type = mime
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    withContext(Dispatchers.Main) {
        context.startActivity(
            Intent.createChooser(share, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

@Composable
private fun StatCell(label: String, value: String, color: Color) {
    val p = LocalNotebookPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontWeight = FontWeight.Black, fontSize = 18.sp)
        Text(label, color = p.mutedInk, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val p = LocalNotebookPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, color = p.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(subtitle, color = p.mutedInk, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = p.paperBg,
                checkedTrackColor = p.accentRed
            )
        )
    }
}

private fun copyText(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("TOAW-SAVE", text))
    Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
}
