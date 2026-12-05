package com.example.ui.apps

import android.Manifest
import android.content.pm.PackageManager
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.i18n.LocalStrings
import com.example.ui.components.KidyAppTopBar
import com.example.ui.components.KidyMascot
import com.example.ui.components.KidySoundEffects
import com.example.ui.theme.KidyDeepSky
import com.example.ui.theme.KidyInkDark
import com.example.ui.theme.KidyPureWhite
import com.example.ui.theme.KidySoftCloud
import com.example.ui.theme.KidySunnyYellow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun KidyCameraScreen(
    photosDir: File,
    latestPhoto: File?,
    soundsEnabled: Boolean,
    onPhotoSaved: (File) -> Unit,
    onOpenGallery: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_FRONT) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var cameraError by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf(KidCameraFilter.CAT) }
    var showShutterFlash by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = KidySoftCloud,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            KidyAppTopBar(
                title = strings.appCamera,
                accentColor = KidyDeepSky,
                onBack = onBack
            )
        }
    ) { innerPadding ->
        if (!hasCameraPermission) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                KidyMascot(size = 130.dp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.cameraPermissionTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = KidyInkDark,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.cameraPermissionBody,
                    style = MaterialTheme.typography.bodyLarge,
                    color = KidyInkDark.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KidyDeepSky),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("grant_camera_permission_button")
                ) {
                    Text(
                        text = strings.grantPermission,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Camera Preview + Live Kids Filter Overlay
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(32.dp))
                        .background(Color.Black)
                        .border(4.dp, KidyPureWhite, RoundedCornerShape(32.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    val previewView = remember {
                        PreviewView(context).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                        }
                    }

                    LaunchedEffect(lensFacing) {
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                        cameraProviderFuture.addListener({
                            runCatching {
                                val provider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }
                                val capture = ImageCapture.Builder()
                                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                    .build()
                                val selector = CameraSelector.Builder()
                                    .requireLensFacing(lensFacing)
                                    .build()
                                provider.unbindAll()
                                if (provider.hasCamera(selector)) {
                                    provider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
                                    imageCapture = capture
                                    cameraError = false
                                } else {
                                    val fallback = if (lensFacing == CameraSelector.LENS_FACING_FRONT) {
                                        CameraSelector.DEFAULT_BACK_CAMERA
                                    } else {
                                        CameraSelector.DEFAULT_FRONT_CAMERA
                                    }
                                    if (provider.hasCamera(fallback)) {
                                        provider.bindToLifecycle(lifecycleOwner, fallback, preview, capture)
                                        imageCapture = capture
                                        cameraError = false
                                    } else {
                                        cameraError = true
                                    }
                                }
                            }.onFailure {
                                cameraError = true
                            }
                        }, ContextCompat.getMainExecutor(context))
                    }

                    DisposableEffect(Unit) {
                        onDispose {
                            runCatching {
                                ProcessCameraProvider.getInstance(context).get().unbindAll()
                            }
                        }
                    }

                    AndroidView(
                        factory = { previewView },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Live Kid AR-style Filter Canvas Overlay
                    if (selectedFilter != KidCameraFilter.NONE) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Subtle dashed oval face alignment guide
                            val faceW = minOf(size.width, size.height) * 0.54f
                            val faceH = faceW * 1.24f
                            drawOval(
                                color = Color.White.copy(alpha = 0.35f),
                                topLeft = Offset((size.width - faceW) / 2f, size.height * 0.48f - faceH / 2f),
                                size = Size(faceW, faceH),
                                style = Stroke(
                                    width = 3f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 14f), 0f)
                                )
                            )
                            drawIntoCanvas { canvas ->
                                drawKidFilterOnCanvas(
                                    canvas.nativeCanvas,
                                    size.width,
                                    size.height,
                                    selectedFilter
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0x880F172A),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 12.dp)
                        ) {
                            Text(
                                text = strings.cameraFaceHint,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Shutter Flash Feedback
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showShutterFlash,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.White.copy(alpha = 0.75f))
                        )
                    }

                    androidx.compose.animation.AnimatedVisibility(visible = cameraError) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = KidyPureWhite.copy(alpha = 0.92f)
                        ) {
                            Text(
                                text = strings.cameraUnavailable,
                                style = MaterialTheme.typography.titleMedium,
                                color = KidyInkDark,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Playful Kids Filter Carousel
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    KidCameraFilter.entries.forEach { filter ->
                        val label = when (filter) {
                            KidCameraFilter.NONE -> strings.filterNone
                            KidCameraFilter.CAT -> strings.filterCat
                            KidCameraFilter.PUPPY -> strings.filterPuppy
                            KidCameraFilter.BUNNY -> strings.filterBunny
                            KidCameraFilter.FLOWERS -> strings.filterFlowers
                            KidCameraFilter.STAR_CROWN -> strings.filterStarCrown
                            KidCameraFilter.FUN_GLASSES -> strings.filterGlasses
                        }
                        val selected = selectedFilter == filter
                        Surface(
                            onClick = {
                                selectedFilter = filter
                                KidySoundEffects.playPeekBoop(soundsEnabled)
                            },
                            shape = RoundedCornerShape(20.dp),
                            color = if (selected) KidySunnyYellow else KidyPureWhite,
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) KidyDeepSky else Color(0xFFE2E8F0)
                            ),
                            shadowElevation = if (selected) 4.dp else 1.dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("camera_filter_${filter.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(filter.emoji, fontSize = 18.sp)
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = KidyInkDark
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom Camera Controls: Gallery - Shutter - Switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onOpenGallery,
                        shape = RoundedCornerShape(20.dp),
                        color = KidyPureWhite,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .size(58.dp)
                            .testTag("camera_gallery_shortcut")
                    ) {
                        if (latestPhoto != null && latestPhoto.exists()) {
                            AsyncImage(
                                model = latestPhoto,
                                contentDescription = strings.appGallery,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoLibrary,
                                    contentDescription = strings.appGallery,
                                    tint = KidyDeepSky,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = {
                            val capture = imageCapture ?: return@Surface
                            if (!photosDir.exists()) photosDir.mkdirs()
                            val photoFile = File(photosDir, "kidy_photo_${System.currentTimeMillis()}.jpg")
                            val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()
                            val activeFilter = selectedFilter
                            val isFront = lensFacing == CameraSelector.LENS_FACING_FRONT

                            scope.launch {
                                showShutterFlash = true
                                delay(120)
                                showShutterFlash = false
                            }
                            KidySoundEffects.playHappyChime(soundsEnabled)

                            capture.takePicture(
                                outputOptions,
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageSavedCallback {
                                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                        scope.launch {
                                            withContext(Dispatchers.IO) {
                                                bakeFilterIntoPhotoFile(photoFile, activeFilter, isFront)
                                            }
                                            onPhotoSaved(photoFile)
                                            snackbarHostState.showSnackbar(strings.photoSaved)
                                        }
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar(strings.cameraUnavailable)
                                        }
                                    }
                                }
                            )
                        },
                        shape = CircleShape,
                        color = KidySunnyYellow,
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .size(80.dp)
                            .border(5.dp, KidyPureWhite, CircleShape)
                            .testTag("camera_shutter_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = strings.takePhoto,
                                tint = KidyInkDark,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                CameraSelector.LENS_FACING_FRONT
                            } else {
                                CameraSelector.LENS_FACING_BACK
                            }
                        },
                        shape = CircleShape,
                        color = KidyPureWhite,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(58.dp)
                            .testTag("camera_switch_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Cameraswitch,
                                contentDescription = strings.switchCamera,
                                tint = KidyDeepSky,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
