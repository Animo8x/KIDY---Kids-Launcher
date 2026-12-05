package com.example.ui.apps

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.LocalStrings
import com.example.ui.components.KidyAppTopBar
import com.example.ui.components.KidyMascot
import com.example.ui.theme.KidyInkDark
import com.example.ui.theme.KidyInkMuted
import com.example.ui.theme.KidyPeach
import com.example.ui.theme.KidyPureWhite
import com.example.ui.theme.KidySoftCloud
import kotlinx.coroutines.delay

private data class AudioTrack(
    val uriString: String,
    val title: String
)

@Composable
fun KidyMusicScreen(
    musicUris: List<String>,
    onAddMusicUris: (List<String>) -> Unit,
    onRemoveMusicUri: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalStrings.current

    val tracks = remember(musicUris) {
        musicUris.map { uriStr ->
            val uri = Uri.parse(uriStr)
            val name = resolveDisplayName(context, uri) ?: uri.lastPathSegment ?: "Audio"
            AudioTrack(uriString = uriStr, title = name)
        }
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var positionMs by remember { mutableIntStateOf(0) }
    var durationMs by remember { mutableIntStateOf(0) }

    val mediaPlayer = remember { MediaPlayer() }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val persisted = uris.mapNotNull { uri ->
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                uri.toString()
            }
            onAddMusicUris(persisted)
        }
    }

    fun playTrackAt(index: Int) {
        if (tracks.isEmpty()) return
        val safeIdx = index.coerceIn(0, tracks.lastIndex)
        currentIndex = safeIdx
        val uri = Uri.parse(tracks[safeIdx].uriString)
        runCatching {
            mediaPlayer.reset()
            mediaPlayer.setDataSource(context, uri)
            mediaPlayer.prepare()
            durationMs = mediaPlayer.duration.coerceAtLeast(1)
            positionMs = 0
            mediaPlayer.start()
            isPlaying = true
            mediaPlayer.setOnCompletionListener {
                if (tracks.size > 1) {
                    playTrackAt((currentIndex + 1) % tracks.size)
                } else {
                    isPlaying = false
                    positionMs = 0
                }
            }
        }.onFailure {
            isPlaying = false
        }
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            runCatching {
                if (mediaPlayer.isPlaying) {
                    positionMs = mediaPlayer.currentPosition
                    durationMs = mediaPlayer.duration.coerceAtLeast(1)
                }
            }
            delay(400L)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                if (mediaPlayer.isPlaying) mediaPlayer.stop()
                mediaPlayer.release()
            }
        }
    }

    Scaffold(
        containerColor = KidySoftCloud,
        topBar = {
            KidyAppTopBar(
                title = strings.musicTitle,
                accentColor = Color(0xFFEA580C),
                onBack = onBack,
                actions = {
                    Surface(
                        onClick = { audioPicker.launch(arrayOf("audio/*")) },
                        shape = CircleShape,
                        color = KidyPureWhite.copy(alpha = 0.92f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .testTag("music_add_files_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = strings.musicAddFiles,
                                tint = KidyInkDark
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (tracks.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                KidyMascot(size = 124.dp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.musicEmptyTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = KidyInkDark,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.musicEmptyBody,
                    style = MaterialTheme.typography.bodyLarge,
                    color = KidyInkMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { audioPicker.launch(arrayOf("audio/*")) },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("music_empty_pick_button")
                ) {
                    Text(
                        text = strings.musicAddFiles,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        } else {
            val activeTrack = tracks.getOrNull(currentIndex)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {
                // Now Playing Card
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = KidyPureWhite,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        KidyMascot(
                            size = 92.dp,
                            mood = if (isPlaying) com.example.ui.components.KidyMood.DANCING else com.example.ui.components.KidyMood.HAPPY
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = activeTrack?.title ?: strings.musicNoTrackSelected,
                            style = MaterialTheme.typography.titleLarge,
                            color = KidyInkDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isPlaying) strings.musicPlaying else strings.musicPaused,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFEA580C)
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Slider(
                            value = if (durationMs > 0) positionMs.toFloat() / durationMs.toFloat() else 0f,
                            onValueChange = { fraction ->
                                val target = (fraction * durationMs).toInt()
                                positionMs = target
                                runCatching { mediaPlayer.seekTo(target) }
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFEA580C),
                                activeTrackColor = Color(0xFFEA580C)
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(formatMillis(positionMs), style = MaterialTheme.typography.labelSmall, color = KidyInkMuted)
                            Text(formatMillis(durationMs), style = MaterialTheme.typography.labelSmall, color = KidyInkMuted)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = {
                                    val prev = if (currentIndex - 1 < 0) tracks.lastIndex else currentIndex - 1
                                    playTrackAt(prev)
                                },
                                shape = CircleShape,
                                color = Color(0xFFFFEDD5),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(56.dp)
                                    .testTag("music_prev_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.SkipPrevious, contentDescription = null, tint = Color(0xFFEA580C), modifier = Modifier.size(30.dp))
                                }
                            }

                            Surface(
                                onClick = {
                                    if (isPlaying) {
                                        runCatching { mediaPlayer.pause() }
                                        isPlaying = false
                                    } else if (durationMs > 0) {
                                        runCatching {
                                            mediaPlayer.start()
                                            isPlaying = true
                                        }.onFailure {
                                            playTrackAt(currentIndex)
                                        }
                                    } else {
                                        playTrackAt(currentIndex)
                                    }
                                },
                                shape = CircleShape,
                                color = Color(0xFFEA580C),
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(72.dp)
                                    .testTag("music_play_pause_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = KidyPureWhite,
                                        modifier = Modifier.size(38.dp)
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    val next = (currentIndex + 1) % tracks.size
                                    playTrackAt(next)
                                },
                                shape = CircleShape,
                                color = Color(0xFFFFEDD5),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(56.dp)
                                    .testTag("music_next_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = Color(0xFFEA580C), modifier = Modifier.size(30.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Track List
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    itemsIndexed(tracks, key = { _, t -> t.uriString }) { index, track ->
                        val isCurrent = index == currentIndex
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isCurrent) Color(0xFFFFEDD5) else KidyPureWhite,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { playTrackAt(index) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = Color(0xFFEA580C),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.size(12.dp))
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = KidyInkDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        if (isCurrent && isPlaying) {
                                            runCatching { mediaPlayer.stop() }
                                            isPlaying = false
                                        }
                                        onRemoveMusicUri(track.uriString)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = strings.remove,
                                        tint = KidyInkMuted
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

private fun resolveDisplayName(context: android.content.Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
    }.getOrNull()
}

private fun formatMillis(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val mins = totalSec / 60
    val secs = totalSec % 60
    return "%02d:%02d".format(mins, secs)
}
