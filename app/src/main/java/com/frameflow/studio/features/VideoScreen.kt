package com.frameflow.studio.features

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.transformer.*
import androidx.media3.transformer.Composition
import androidx.media3.transformer.Composition
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.*
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("video", Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    val player = remember { ExoPlayer.Builder(context).build() }
    var uri by remember { mutableStateOf(prefs.getString("uri", null)?.let(Uri::parse)) }
    var duration by remember { mutableLongStateOf(0L) }
    var range by remember { mutableStateOf(0f..0f) }
    var status by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var selectionPlaying by remember { mutableStateOf(false) }
    var transformer by remember { mutableStateOf<Transformer?>(null) }
    var progress by remember { mutableIntStateOf(0) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { picked ->
        if (picked != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(picked, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            prefs.edit().clear().putString("uri", picked.toString()).apply()
            duration = 0
            status = ""
            uri = picked
        }
    }

    DisposableEffect(Unit) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY && duration == 0L) {
                    duration = player.duration.coerceAtLeast(0)
                    val start = prefs.getFloat("start", 0f)
                    val end = prefs.getFloat("end", duration.toFloat())
                    range = start..end.coerceAtMost(duration.toFloat())
                }
            }
            override fun onPlayerError(error: PlaybackException) {
                status = "Cannot open this video. Choose it again. (${error.errorCodeName})"
            }
        }
        player.addListener(listener)
        onDispose {
            transformer?.cancel()
            player.release()
        }
    }
    LaunchedEffect(uri) {
        uri?.let {
            player.setMediaItem(MediaItem.fromUri(it))
            player.prepare()
        }
    }
    LaunchedEffect(Unit) {
        while (isActive) {
            if (selectionPlaying && player.currentPosition >= range.endInclusive.toLong()) {
                player.pause()
                selectionPlaying = false
            }
            transformer?.let {
                val holder = ProgressHolder()
                if (it.getProgress(holder) == Transformer.PROGRESS_STATE_AVAILABLE) progress = holder.progress
            }
            delay(100)
        }
    }

    fun export(source: Uri) {
        val output = File(context.cacheDir, "export.mp4").apply { delete() }
        val item = MediaItem.Builder().setUri(source).setClippingConfiguration(
            MediaItem.ClippingConfiguration.Builder()
                .setStartPositionMs(range.start.toLong())
                .setEndPositionMs(range.endInclusive.toLong())
                .build()
        ).build()
        val job = Transformer.Builder(context).addListener(object : Transformer.Listener {
            override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                transformer = null
                scope.launch {
                    status = "Saving..."
                    val saved = withContext(Dispatchers.IO) { runCatching { saveToGallery(context, output) } }
                    status = if (saved.isSuccess) "Saved in Movies/FrameFlow" else "Save failed: ${saved.exceptionOrNull()?.message}"
                    busy = false
                }
            }
            override fun onError(composition: Composition, exportResult: ExportResult, exportException: ExportException) {
                transformer = null
                busy = false
                status = "Export failed: ${exportException.errorCodeName}"
            }
        }).build()
        player.pause()
        progress = 0
        busy = true
        status = ""
        transformer = job
        job.start(item, output.absolutePath)
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(onClick = { picker.launch(arrayOf("video/*")) }, enabled = !busy) { Text("Choose video") }
        uri?.let { source ->
            AndroidView(
                factory = { PlayerView(it).apply { this.player = player } },
                modifier = Modifier.fillMaxWidth().height(240.dp)
            )
            if (duration > 0) {
                Text("Trim: ${time(range.start)} to ${time(range.endInclusive)}")
                RangeSlider(
                    value = range,
                    onValueChange = { range = it; selectionPlaying = false },
                    valueRange = 0f..duration.toFloat(),
                    enabled = !busy,
                    onValueChangeFinished = {
                        player.seekTo(range.start.toLong())
                        prefs.edit().putFloat("start", range.start).putFloat("end", range.endInclusive).apply()
                    }
                )
                OutlinedButton(onClick = {
                    player.seekTo(range.start.toLong())
                    player.play()
                    selectionPlaying = true
                }, enabled = !busy) { Text("Play selection") }
                Button(
                    onClick = { export(source) },
                    enabled = !busy && range.endInclusive - range.start >= 500f
                ) { Text("Export MP4") }
            }
        }
        if (transformer != null) {
            LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth())
            TextButton(onClick = {
                transformer?.cancel()
                transformer = null
                busy = false
                status = "Export cancelled"
            }) { Text("Cancel") }
        }
        Text(status)
    }
}

private fun time(ms: Float): String {
    val t = (ms / 100).toLong()
    return "%d:%02d.%d".format(t / 600, t / 10 % 60, t % 10)
}

private fun saveToGallery(context: Context, file: File) {
    val resolver = context.contentResolver
    val values = ContentValues().apply {
        put(MediaStore.Video.Media.DISPLAY_NAME, "FrameFlow_${System.currentTimeMillis()}.mp4")
        put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
        put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/FrameFlow")
    }
    val target = checkNotNull(resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values))
    try {
        checkNotNull(resolver.openOutputStream(target)).use { out -> file.inputStream().use { it.copyTo(out) } }
    } catch (e: Exception) {
        resolver.delete(target, null, null)
        throw e
    } finally {
        file.delete()
    }
}
