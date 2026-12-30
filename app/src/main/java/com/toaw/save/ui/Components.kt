package com.toaw.save.ui

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

object IconCache {
    private val map = ConcurrentHashMap<String, ImageBitmap>()

    suspend fun load(context: Context, packageName: String): ImageBitmap? {
        map[packageName]?.let { return it }
        return withContext(Dispatchers.IO) {
            try {
                val drawable = context.packageManager.getApplicationIcon(packageName)
                val bmp = drawable.toBitmap(96, 96).asImageBitmap()
                map[packageName] = bmp
                bmp
            } catch (_: Throwable) {
                null
            }
        }
    }
}

@Composable
fun NotebookPaperBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalNotebookPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(p.paperBg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val spacing = 28.dp.toPx()
            var y = spacing
            while (y < size.height) {
                drawLine(
                    color = p.ruledLine,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
                y += spacing
            }
            val marginX = 22.dp.toPx()
            drawLine(
                color = p.marginLine.copy(alpha = 0.30f),
                start = Offset(marginX, 0f),
                end = Offset(marginX, size.height),
                strokeWidth = 1.2.dp.toPx()
            )
            drawLine(
                color = p.marginLine.copy(alpha = 0.18f),
                start = Offset(marginX + 3.dp.toPx(), 0f),
                end = Offset(marginX + 3.dp.toPx(), size.height),
                strokeWidth = 1.dp.toPx()
            )
        }
        content()
    }
}

@Composable
fun InkedCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color? = null,
    shadowOffset: Dp = 3.dp,
    cornerRadius: Dp = 6.dp,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalNotebookPalette.current
    val shape = RoundedCornerShape(cornerRadius)
    val bg = backgroundColor ?: p.cardSurface

    Box(modifier = modifier) {
        // Hard inked offset shadow block
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .background(p.shadow, shape)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(bg, shape)
                .border(2.dp, p.ink, shape)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun InkedBox(
    modifier: Modifier = Modifier,
    backgroundColor: Color? = null,
    shadowOffset: Dp = 3.dp,
    cornerRadius: Dp = 6.dp,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalNotebookPalette.current
    val shape = RoundedCornerShape(cornerRadius)
    val bg = backgroundColor ?: p.cardSurface

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .background(p.shadow, shape)
        )
        Box(
            modifier = Modifier
                .clip(shape)
                .background(bg, shape)
                .border(2.dp, p.ink, shape)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun InkedChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedBg: Color? = null
) {
    val p = LocalNotebookPalette.current
    val shape = RoundedCornerShape(4.dp)
    val bg = if (selected) (selectedBg ?: p.ink) else p.cardSurface
    val fg = if (selected) p.cardSurface else p.ink

    Box(
        modifier = modifier
            .clip(shape)
            .background(bg, shape)
            .border(1.5.dp, p.ink, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.4.sp
        )
    }
}

@Composable
fun DeletedStampBadge(
    label: String = "DELETED",
    modifier: Modifier = Modifier
) {
    val p = LocalNotebookPalette.current
    Box(
        modifier = modifier
            .rotate(-3.5f)
            .background(p.deletedSurface, RoundedCornerShape(3.dp))
            .border(1.8.dp, p.accentRed, RoundedCornerShape(3.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            color = p.accentRed,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.8.sp
        )
    }
}

@Composable
fun AppIconBox(
    packageName: String,
    appName: String,
    size: Dp = 40.dp
) {
    val p = LocalNotebookPalette.current
    val context = LocalContext.current
    val icon by produceState<ImageBitmap?>(initialValue = null, packageName) {
        value = IconCache.load(context, packageName)
    }
    val shape = RoundedCornerShape(6.dp)

    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(p.cardTint, shape)
            .border(1.8.dp, p.ink, shape),
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            Image(
                bitmap = icon!!,
                contentDescription = appName,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                contentScale = ContentScale.Fit
            )
        } else {
            Text(
                text = appName.take(1).uppercase(),
                color = p.ink,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
fun SavedMediaPreview(path: String, modifier: Modifier = Modifier) {
    val p = LocalNotebookPalette.current
    val bmp by produceState<ImageBitmap?>(initialValue = null, path) {
        value = withContext(Dispatchers.IO) {
            try {
                BitmapFactory.decodeFile(path)?.asImageBitmap()
            } catch (_: Throwable) {
                null
            }
        }
    }
    if (bmp != null) {
        Image(
            bitmap = bmp!!,
            contentDescription = "Captured attachment",
            modifier = modifier
                .clip(RoundedCornerShape(4.dp))
                .border(1.5.dp, p.ink, RoundedCornerShape(4.dp)),
            contentScale = ContentScale.Crop
        )
    }
}

fun formatTimeShort(ts: Long): String {
    if (ts <= 0L) return ""
    val now = System.currentTimeMillis()
    val diff = now - ts
    return when {
        diff < 24 * 60 * 60 * 1000L -> SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ts))
        else -> SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(ts))
    }
}
