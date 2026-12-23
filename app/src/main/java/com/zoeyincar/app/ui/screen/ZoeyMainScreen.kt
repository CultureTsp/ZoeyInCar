package com.zoeyincar.app.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.zoeyincar.app.data.local.PlaylistItemEntity
import com.zoeyincar.app.ui.components.AddVideoDialog
import com.zoeyincar.app.ui.components.ChildTouchLockOverlay
import com.zoeyincar.app.ui.components.KeepScreenOnEffect
import com.zoeyincar.app.ui.components.MissingStreamingAppDialog
import com.zoeyincar.app.ui.components.PassengerSafetyDialog
import com.zoeyincar.app.ui.components.StreamingAppsBar
import com.zoeyincar.app.ui.components.YouTubeIFramePlayer
import com.zoeyincar.app.ui.viewmodel.ZoeyViewModel
import com.zoeyincar.app.util.ExternalAppLauncher
import com.zoeyincar.app.util.LaunchResult

@Composable
fun ZoeyMainScreen(viewModel: ZoeyViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Pertahankan layar tetap menyala selama video diputar
    KeepScreenOnEffect(enabled = state.isPlaying)

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            floatingActionButton = {
                if (!state.isTouchLocked && state.isPassengerConfirmed) {
                    ExtendedFloatingActionButton(
                        onClick = { viewModel.setTouchLock(true) },
                        icon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                        text = { Text("Kunci Layar", fontWeight = FontWeight.Bold) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Zoey in Car",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Pusat Hiburan Penumpang · Sinkronisasi Media Android Auto",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        TextButton(onClick = { viewModel.setAddVideoDialogVisible(true) }) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tambah Video")
                        }
                    }
                }

                // Pemutar YouTube IFrame Terintegrasi
                item {
                    val activeVideo = state.activeVideo
                    if (activeVideo != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            YouTubeIFramePlayer(
                                videoId = activeVideo.videoId,
                                requestedPlayState = state.requestedPlayState,
                                commandNonce = state.playCommandNonce,
                                onPlaybackStateChanged = viewModel::onWebViewPlaybackChanged,
                                onVideoEnded = viewModel::selectNextVideo
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = activeVideo.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${activeVideo.channelName} · ${activeVideo.category}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilledTonalIconButton(onClick = viewModel::selectPreviousVideo) {
                                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Sebelumnya")
                                    }
                                    FilledTonalIconButton(
                                        onClick = { viewModel.requestPlaybackToggle(!state.isPlaying) }
                                    ) {
                                        Icon(
                                            imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = if (state.isPlaying) "Jeda" else "Putar"
                                        )
                                    }
                                    FilledTonalIconButton(onClick = viewModel::selectNextVideo) {
                                        Icon(Icons.Rounded.SkipNext, contentDescription = "Berikutnya")
                                    }
                                }
                            }
                        }
                    }
                }

                // Playlist Favorit dengan Kartu Thumbnail Besar
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Daftar Putar Favorit Penumpang",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            items(state.playlist, key = { it.id }) { item ->
                                PlaylistThumbnailCard(
                                    item = item,
                                    isActive = item.videoId == state.activeVideo?.videoId,
                                    onSelect = { viewModel.selectVideo(item) },
                                    onDelete = { viewModel.removeVideo(item) }
                                )
                            }
                        }
                    }
                }

                // Bilah Peluncur Cepat Streaming Resmi & Audio Bluetooth Mobil
                item {
                    StreamingAppsBar(
                        onLaunchApp = { app ->
                            val result = ExternalAppLauncher.launchStreamingApp(context, app.packageName)
                            if (result is LaunchResult.NotInstalled) {
                                viewModel.showMissingAppPrompt(app)
                            }
                        },
                        onOpenBluetoothAudio = {
                            ExternalAppLauncher.openBluetoothOrCarAudioSettings(context)
                        }
                    )
                }

                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }

        // Dialog Wajib Konfirmasi Penumpang Saat Pertama Dibuka
        if (!state.isPassengerConfirmed) {
            PassengerSafetyDialog(onConfirmPassenger = viewModel::confirmPassenger)
        }

        // Dialog Tambah URL / Video ID YouTube
        if (state.showAddVideoDialog) {
            AddVideoDialog(
                errorText = state.inputError,
                onDismiss = { viewModel.setAddVideoDialogVisible(false) },
                onSave = viewModel::addVideoFromUrlOrId
            )
        }

        // Dialog Ramah Jika Netflix / Disney+ / Vidio Belum Terpasang
        state.missingStreamingApp?.let { missingApp ->
            MissingStreamingAppDialog(
                app = missingApp,
                onDismiss = { viewModel.showMissingAppPrompt(null) },
                onOpenPlayStore = {
                    ExternalAppLauncher.openPlayStore(context, missingApp.packageName)
                    viewModel.showMissingAppPrompt(null)
                }
            )
        }

        // Overlay Child Touch Lock Penuh Layar (Tahan 3 Detik untuk Buka Kunci)
        if (state.isTouchLocked) {
            ChildTouchLockOverlay(onUnlock = { viewModel.setTouchLock(false) })
        }
    }
}

@Composable
private fun PlaylistThumbnailCard(
    item: PlaylistItemEntity,
    isActive: Boolean,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        onClick = onSelect,
        modifier = Modifier.width(240.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            AsyncImage(
                model = item.thumbnailUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.channelName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Hapus video",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
