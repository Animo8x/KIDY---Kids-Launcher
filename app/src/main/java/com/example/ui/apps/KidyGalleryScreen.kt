package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.i18n.LocalStrings
import com.example.ui.components.KidyAppTopBar
import com.example.ui.components.KidyMascot
import com.example.ui.theme.KidyErrorRed
import com.example.ui.theme.KidyInkDark
import com.example.ui.theme.KidyLavender
import com.example.ui.theme.KidyPureWhite
import com.example.ui.theme.KidySoftCloud
import com.example.ui.theme.KidySunnyYellow
import com.example.ui.theme.KidyWarmGold
import java.io.File

@Composable
fun KidyGalleryScreen(
    photos: List<File>,
    drawings: List<File>,
    onDeleteFile: (File) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Photos, 1 = Drawings
    var selectedFile by remember { mutableStateOf<File?>(null) }
    var filePendingDelete by remember { mutableStateOf<File?>(null) }

    val itemsToShow = if (selectedTab == 0) photos else drawings

    Scaffold(
        containerColor = KidySoftCloud,
        topBar = {
            KidyAppTopBar(
                title = strings.appGallery,
                accentColor = KidyWarmGold,
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            // Colorful Filter Pill Tabs (Photos vs Drawings)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = { selectedTab = 0 },
                    shape = RoundedCornerShape(20.dp),
                    color = if (selectedTab == 0) KidySunnyYellow else KidyPureWhite,
                    shadowElevation = if (selectedTab == 0) 4.dp else 1.dp,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("gallery_tab_photos")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoCamera,
                            contentDescription = null,
                            tint = KidyInkDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "${strings.galleryPhotosTab} (${photos.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = KidyInkDark
                        )
                    }
                }

                Surface(
                    onClick = { selectedTab = 1 },
                    shape = RoundedCornerShape(20.dp),
                    color = if (selectedTab == 1) KidyLavender else KidyPureWhite,
                    shadowElevation = if (selectedTab == 1) 4.dp else 1.dp,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("gallery_tab_drawings")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = if (selectedTab == 1) KidyPureWhite else KidyInkDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "${strings.galleryDrawingsTab} (${drawings.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selectedTab == 1) KidyPureWhite else KidyInkDark
                        )
                    }
                }
            }

            if (itemsToShow.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    KidyMascot(size = 120.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = strings.galleryEmptyTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = KidyInkDark,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.galleryEmptyBody,
                        style = MaterialTheme.typography.bodyLarge,
                        color = KidyInkDark.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 112.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(itemsToShow, key = { it.absolutePath }) { file ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            shadowElevation = 4.dp,
                            color = KidyPureWhite,
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { selectedFile = file }
                        ) {
                            AsyncImage(
                                model = file,
                                contentDescription = file.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }

    // Full-screen photo viewer dialog
    selectedFile?.let { file ->
        Dialog(
            onDismissRequest = { selectedFile = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xEE0F172A))
                    .padding(16.dp)
            ) {
                AsyncImage(
                    model = file,
                    contentDescription = file.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 64.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        onClick = { selectedFile = null },
                        shape = CircleShape,
                        color = KidyPureWhite,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.close,
                                tint = KidyInkDark
                            )
                        }
                    }

                    Surface(
                        onClick = { filePendingDelete = file },
                        shape = CircleShape,
                        color = KidyErrorRed,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("gallery_delete_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = strings.delete,
                                tint = KidyPureWhite
                            )
                        }
                    }
                }
            }
        }
    }

    // Delete confirmation dialog
    filePendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { filePendingDelete = null },
            title = { Text(strings.deletePhotoTitle) },
            text = { Text(strings.deletePhotoBody) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteFile(target)
                        filePendingDelete = null
                        selectedFile = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KidyErrorRed)
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { filePendingDelete = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
