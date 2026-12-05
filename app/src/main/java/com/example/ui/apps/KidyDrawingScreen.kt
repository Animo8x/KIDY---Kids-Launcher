package com.example.ui.apps

import android.graphics.Bitmap
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LocalStrings
import com.example.ui.components.KidyAppTopBar
import com.example.ui.components.KidySoundEffects
import com.example.ui.theme.KidyCoral
import com.example.ui.theme.KidyDeepPurple
import com.example.ui.theme.KidyInkDark
import com.example.ui.theme.KidyLavender
import com.example.ui.theme.KidyPureWhite
import com.example.ui.theme.KidySoftCloud
import com.example.ui.theme.KidySunnyYellow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private sealed interface CanvasAction {
    data class StrokeAction(
        val points: List<Offset>,
        val color: Color,
        val widthPx: Float
    ) : CanvasAction

    data class StampAction(
        val position: Offset,
        val emoji: String,
        val sizePx: Float
    ) : CanvasAction
}

@Composable
fun KidyDrawingScreen(
    soundsEnabled: Boolean,
    onSaveDrawing: suspend (Bitmap) -> Boolean,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val palette = remember {
        listOf(
            Color(0xFF0EA5E9),
            Color(0xFFEF4444),
            Color(0xFFFFB300),
            Color(0xFF10B981),
            Color(0xFF8B5CF6),
            Color(0xFFFF6B8B),
            Color(0xFFF97316),
            Color(0xFF78350F),
            Color(0xFF1E293B),
        )
    }
    val stamps = remember { listOf("⭐", "❤️", "🌈", "🌸", "🚀", "😊", "🦋", "👑") }
    val brushSizes = remember { listOf(8f, 16f, 28f, 44f) }

    val actions = remember { mutableStateListOf<CanvasAction>() }
    var activeStrokePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var selectedColor by remember { mutableStateOf(palette.first()) }
    var selectedBrushWidth by remember { mutableFloatStateOf(16f) }
    var isEraser by remember { mutableStateOf(false) }
    var activeStamp by remember { mutableStateOf<String?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize(800, 1000)) }
    var cheerMessage by remember { mutableStateOf<String?>(null) }
    var actionCount by remember { mutableIntStateOf(0) }

    val activeColor = if (isEraser) Color.White else selectedColor

    LaunchedEffect(cheerMessage) {
        if (cheerMessage != null) {
            delay(2500L)
            cheerMessage = null
        }
    }

    fun triggerCheerIfMilestone() {
        actionCount += 1
        if (actionCount % 6 == 0 && strings.drawingFunnyMessages.isNotEmpty()) {
            cheerMessage = strings.drawingFunnyMessages[(actionCount / 6) % strings.drawingFunnyMessages.size]
            KidySoundEffects.playPeekBoop(soundsEnabled)
        }
    }

    Scaffold(
        containerColor = KidySoftCloud,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            KidyAppTopBar(
                title = strings.appDrawing,
                accentColor = KidyLavender,
                onBack = onBack,
                actions = {
                    Surface(
                        onClick = {
                            if (actions.isNotEmpty()) actions.removeAt(actions.lastIndex)
                        },
                        shape = CircleShape,
                        color = KidyPureWhite.copy(alpha = 0.92f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .testTag("drawing_undo_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = strings.undo, tint = KidyInkDark)
                        }
                    }

                    Surface(
                        onClick = { actions.clear() },
                        shape = CircleShape,
                        color = KidyPureWhite.copy(alpha = 0.92f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .testTag("drawing_clear_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = strings.clearCanvas, tint = KidyCoral)
                        }
                    }

                    Surface(
                        onClick = {
                            val w = canvasSize.width.coerceAtLeast(300)
                            val h = canvasSize.height.coerceAtLeast(300)
                            val bmp = renderActionsToBitmap(w, h, actions.toList())
                            scope.launch {
                                val ok = onSaveDrawing(bmp)
                                if (ok) {
                                    KidySoundEffects.playHappyChime(soundsEnabled)
                                    snackbarHostState.showSnackbar(strings.drawingSaved)
                                }
                            }
                        },
                        shape = CircleShape,
                        color = KidySunnyYellow,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .testTag("drawing_save_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Save, contentDescription = strings.save, tint = KidyInkDark)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(28.dp))
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White)
                    .border(3.dp, KidyLavender.copy(alpha = 0.4f), RoundedCornerShape(28.dp))
                    .onSizeChanged { canvasSize = it }
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(activeColor, selectedBrushWidth, activeStamp) {
                            detectTapGestures { tap ->
                                val stamp = activeStamp
                                if (stamp != null) {
                                    actions.add(
                                        CanvasAction.StampAction(
                                            position = tap,
                                            emoji = stamp,
                                            sizePx = (selectedBrushWidth * 3.5f).coerceIn(64f, 150f)
                                        )
                                    )
                                    KidySoundEffects.playPeekBoop(soundsEnabled)
                                } else {
                                    actions.add(
                                        CanvasAction.StrokeAction(
                                            points = listOf(tap, tap + Offset(0.5f, 0.5f)),
                                            color = activeColor,
                                            widthPx = selectedBrushWidth
                                        )
                                    )
                                }
                                triggerCheerIfMilestone()
                            }
                        }
                        .pointerInput(activeColor, selectedBrushWidth, activeStamp) {
                            detectDragGestures(
                                onDragStart = { start ->
                                    if (activeStamp == null) {
                                        activeStrokePoints = listOf(start)
                                    }
                                },
                                onDrag = { change, _ ->
                                    if (activeStamp == null) {
                                        change.consume()
                                        activeStrokePoints = activeStrokePoints + change.position
                                    }
                                },
                                onDragEnd = {
                                    if (activeStamp == null && activeStrokePoints.isNotEmpty()) {
                                        actions.add(
                                            CanvasAction.StrokeAction(
                                                points = activeStrokePoints,
                                                color = activeColor,
                                                widthPx = selectedBrushWidth
                                            )
                                        )
                                        activeStrokePoints = emptyList()
                                        triggerCheerIfMilestone()
                                    }
                                },
                                onDragCancel = {
                                    activeStrokePoints = emptyList()
                                }
                            )
                        }
                ) {
                    val emojiPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                        textAlign = AndroidPaint.Align.CENTER
                    }
                    actions.forEach { act ->
                        when (act) {
                            is CanvasAction.StrokeAction ->
                                drawSmoothStroke(act.points, act.color, act.widthPx)
                            is CanvasAction.StampAction -> {
                                drawIntoCanvas { canvas ->
                                    emojiPaint.textSize = act.sizePx
                                    canvas.nativeCanvas.drawText(
                                        act.emoji,
                                        act.position.x,
                                        act.position.y + act.sizePx * 0.35f,
                                        emojiPaint
                                    )
                                }
                            }
                        }
                    }
                    if (activeStrokePoints.isNotEmpty()) {
                        drawSmoothStroke(activeStrokePoints, activeColor, selectedBrushWidth)
                    }
                }

                // Funny encouraging popup bubble
                androidx.compose.animation.AnimatedVisibility(
                    visible = cheerMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = KidySunnyYellow,
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = cheerMessage.orEmpty(),
                            style = MaterialTheme.typography.titleMedium,
                            color = KidyInkDark,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(26.dp),
                color = KidyPureWhite,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Colors + Eraser
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        palette.forEach { color ->
                            val selected = activeStamp == null && !isEraser && selectedColor == color
                            Box(
                                modifier = Modifier
                                    .size(if (selected) 42.dp else 36.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (selected) 4.dp else 2.dp,
                                        color = if (selected) KidyInkDark else Color.White,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        activeStamp = null
                                        isEraser = false
                                        selectedColor = color
                                    }
                            )
                        }

                        Surface(
                            onClick = {
                                activeStamp = null
                                isEraser = !isEraser
                            },
                            shape = RoundedCornerShape(18.dp),
                            color = if (activeStamp == null && isEraser) KidyCoral else Color(0xFFF1F5F9),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("drawing_eraser_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoFixHigh,
                                    contentDescription = strings.eraser,
                                    tint = if (activeStamp == null && isEraser) KidyPureWhite else KidyInkDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = strings.eraser,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (activeStamp == null && isEraser) KidyPureWhite else KidyInkDark
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Playful Stamps Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.stampsLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = KidyDeepPurple,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                        stamps.forEach { stamp ->
                            val selected = activeStamp == stamp
                            Surface(
                                onClick = {
                                    activeStamp = if (selected) null else stamp
                                    isEraser = false
                                },
                                shape = CircleShape,
                                color = if (selected) KidySunnyYellow else Color(0xFFF5F3FF),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(stamp, fontSize = 20.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Brush Size Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.brushSize,
                            style = MaterialTheme.typography.labelLarge,
                            color = KidyInkDark
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            brushSizes.forEach { sizePx ->
                                val selected = selectedBrushWidth == sizePx
                                val dotDp = (sizePx * 0.60f).coerceIn(10f, 28f).dp
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) Color(0xFFEDE9FE) else Color.Transparent)
                                        .border(
                                            width = if (selected) 2.dp else 0.dp,
                                            color = if (selected) KidyDeepPurple else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { selectedBrushWidth = sizePx }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(dotDp)
                                            .clip(CircleShape)
                                            .background(if (isEraser) KidyCoral else selectedColor)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSmoothStroke(
    points: List<Offset>,
    color: Color,
    widthPx: Float
) {
    if (points.isEmpty()) return
    if (points.size == 1) {
        drawCircle(color = color, radius = widthPx / 2f, center = points.first())
        return
    }
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) {
            val prev = points[i - 1]
            val curr = points[i]
            val mid = Offset((prev.x + curr.x) / 2f, (prev.y + curr.y) / 2f)
            quadraticTo(prev.x, prev.y, mid.x, mid.y)
        }
        lineTo(points.last().x, points.last().y)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = widthPx,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}

private fun renderActionsToBitmap(width: Int, height: Int, actions: List<CanvasAction>): Bitmap {
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    canvas.drawColor(android.graphics.Color.WHITE)

    val strokePaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        style = AndroidPaint.Style.STROKE
        strokeCap = AndroidPaint.Cap.ROUND
        strokeJoin = AndroidPaint.Join.ROUND
    }
    val emojiPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        textAlign = AndroidPaint.Align.CENTER
    }

    for (act in actions) {
        when (act) {
            is CanvasAction.StrokeAction -> {
                if (act.points.isEmpty()) continue
                strokePaint.color = act.color.toArgb()
                strokePaint.strokeWidth = act.widthPx
                val path = AndroidPath()
                path.moveTo(act.points.first().x, act.points.first().y)
                for (i in 1 until act.points.size) {
                    val prev = act.points[i - 1]
                    val curr = act.points[i]
                    path.quadTo(prev.x, prev.y, (prev.x + curr.x) / 2f, (prev.y + curr.y) / 2f)
                }
                path.lineTo(act.points.last().x, act.points.last().y)
                canvas.drawPath(path, strokePaint)
            }
            is CanvasAction.StampAction -> {
                emojiPaint.textSize = act.sizePx
                canvas.drawText(
                    act.emoji,
                    act.position.x,
                    act.position.y + act.sizePx * 0.35f,
                    emojiPaint
                )
            }
        }
    }
    return bitmap
}
