package com.example.ui.home

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.AllowedAppEntity
import com.example.data.preferences.KidyIconShape
import com.example.data.preferences.KidyWallpaper
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.KidyUiState
import com.example.ui.components.KidyMascot
import com.example.ui.components.KidyMood
import com.example.ui.components.KidySoundEffects
import com.example.ui.theme.KidyDeepPurple
import com.example.ui.theme.KidyDeepSky
import com.example.ui.theme.KidyInkDark
import com.example.ui.theme.KidyLavender
import com.example.ui.theme.KidyPureWhite
import com.example.ui.theme.KidySkyBlue
import com.example.ui.theme.KidySunnyYellow
import com.example.ui.theme.LocalKidyCharacter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface LauncherGridItem {
    val key: String
    val label: String

    data class BuiltInApp(
        override val key: String,
        override val label: String,
        val route: String,
        val icon: ImageVector,
        val gradientColors: List<Color>,
        val testTag: String
    ) : LauncherGridItem

    data class ExternalApp(
        val entity: AllowedAppEntity
    ) : LauncherGridItem {
        override val key: String = "ext_${entity.packageName}"
        override val label: String = entity.appName
    }
}

object KidyRoutes {
    const val HOME = "home"
    const val CAMERA = "kidy_camera"
    const val GALLERY = "kidy_gallery"
    const val DRAWING = "kidy_drawing"
    const val GAMES = "kidy_games"
    const val BROWSER = "kidy_browser"
    const val MUSIC = "kidy_music"
    const val CALCULATOR = "kidy_calculator"
    const val CUSTOMIZE_KIDY = "kidy_customizer"
    const val KIDY_HOUSE = "kidy_house"
    const val PARENT = "parent_dashboard"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LauncherHomeScreen(
    uiState: KidyUiState,
    onOpenBuiltInApp: (String) -> Unit,
    onOpenExternalApp: (AllowedAppEntity) -> Unit,
    onOpenParentControls: () -> Unit,
    onSelectWallpaper: (KidyWallpaper) -> Unit,
    loadAppIcon: (String) -> Drawable?
) {
    val strings = LocalStrings.current
    val character = LocalKidyCharacter.current
    val scope = rememberCoroutineScope()
    var showWallpaperSheet by remember { mutableStateOf(false) }
    var speechIndex by remember { mutableIntStateOf(0) }
    var mascotMood by remember { mutableStateOf(KidyMood.HAPPY) }

    val outfitGreeting = remember(strings, character.outfit, uiState.settings.childName) {
        val childDisplay = uiState.settings.childName.ifBlank { strings.defaultChildName }
        strings.outfitWelcomeGreetings[character.outfit]?.invoke(childDisplay)
            ?: strings.welcomeGreeting(childDisplay)
    }
    val bannerSaysList = remember(strings, character.outfit) {
        (strings.outfitPeekMessages[character.outfit].orEmpty() + strings.kidySaysList).distinct()
    }

    val accentPrimary = Color(uiState.settings.accentTheme.primaryHex)
    val accentSoft = Color(uiState.settings.accentTheme.softHex)
    val iconShape: Shape = when (uiState.settings.iconShape) {
        KidyIconShape.SQUIRCLE -> RoundedCornerShape(28.dp)
        KidyIconShape.CIRCLE -> CircleShape
        KidyIconShape.ROUNDED -> RoundedCornerShape(16.dp)
    }

    var currentTimeMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    // Return mascot mood back to happy after playful dance
    LaunchedEffect(mascotMood) {
        if (mascotMood != KidyMood.HAPPY) {
            delay(2600L)
            mascotMood = KidyMood.HAPPY
        }
    }

    val locale = if (strings.language == AppLanguage.ARABIC) Locale("ar") else Locale.ENGLISH
    val timeText = remember(currentTimeMillis, locale) {
        SimpleDateFormat("HH:mm", locale).format(Date(currentTimeMillis))
    }
    val dateText = remember(currentTimeMillis, locale) {
        SimpleDateFormat("EEEE, d MMMM", locale).format(Date(currentTimeMillis))
    }

    val builtInApps = remember(strings) {
        listOf(
            LauncherGridItem.BuiltInApp(
                key = "camera",
                label = strings.appCamera,
                route = KidyRoutes.CAMERA,
                icon = Icons.Rounded.CameraAlt,
                gradientColors = listOf(Color(0xFF38BDF8), Color(0xFF0284C7)),
                testTag = "app_kidy_camera"
            ),
            LauncherGridItem.BuiltInApp(
                key = "gallery",
                label = strings.appGallery,
                route = KidyRoutes.GALLERY,
                icon = Icons.Rounded.PhotoLibrary,
                gradientColors = listOf(Color(0xFFFFD54F), Color(0xFFF59E0B)),
                testTag = "app_kidy_gallery"
            ),
            LauncherGridItem.BuiltInApp(
                key = "drawing",
                label = strings.appDrawing,
                route = KidyRoutes.DRAWING,
                icon = Icons.Rounded.Brush,
                gradientColors = listOf(Color(0xFFA78BFA), Color(0xFF7C3AED)),
                testTag = "app_kidy_drawing"
            ),
            LauncherGridItem.BuiltInApp(
                key = "games",
                label = strings.appGames,
                route = KidyRoutes.GAMES,
                icon = Icons.Rounded.SportsEsports,
                gradientColors = listOf(Color(0xFFFF6B8B), Color(0xFFE11D48)),
                testTag = "app_kidy_games"
            ),
            LauncherGridItem.BuiltInApp(
                key = "browser",
                label = strings.appBrowser,
                route = KidyRoutes.BROWSER,
                icon = Icons.Rounded.Public,
                gradientColors = listOf(Color(0xFF34D399), Color(0xFF059669)),
                testTag = "app_kidy_browser"
            ),
            LauncherGridItem.BuiltInApp(
                key = "music",
                label = strings.appMusic,
                route = KidyRoutes.MUSIC,
                icon = Icons.Rounded.MusicNote,
                gradientColors = listOf(Color(0xFFFF9F68), Color(0xFFEA580C)),
                testTag = "app_kidy_music"
            ),
            LauncherGridItem.BuiltInApp(
                key = "calculator",
                label = strings.appCalculator,
                route = KidyRoutes.CALCULATOR,
                icon = Icons.Rounded.Calculate,
                gradientColors = listOf(Color(0xFF60A5FA), Color(0xFF2563EB)),
                testTag = "app_kidy_calculator"
            ),
            LauncherGridItem.BuiltInApp(
                key = "customize_kidy",
                label = strings.appCustomizeKidy,
                route = KidyRoutes.CUSTOMIZE_KIDY,
                icon = Icons.Rounded.Face,
                gradientColors = listOf(Color(0xFFF472B6), Color(0xFFDB2777)),
                testTag = "app_kidy_customizer"
            )
        )
    }

    val allHomeItems = remember(builtInApps, uiState.allowedHomeApps) {
        builtInApps + uiState.allowedHomeApps.map { LauncherGridItem.ExternalApp(it) }
    }

    val childDisplayName = uiState.settings.childName.ifBlank { strings.defaultChildName }
    val customWallpaperFile = remember(uiState.settings.customWallpaperPath) {
        uiState.settings.customWallpaperPath
            .takeIf { it.isNotBlank() }
            ?.let(::File)
            ?.takeIf { it.exists() }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val baseColumns = uiState.settings.gridColumns.coerceIn(3, 4)
        val columns = if (maxWidth >= 600.dp) baseColumns + 1 else baseColumns
        val rowsPerPage = if (maxHeight >= 760.dp) 3 else 2
        val itemsPerPage = columns * rowsPerPage
        val pages = remember(allHomeItems, itemsPerPage) {
            allHomeItems.chunked(itemsPerPage).ifEmpty { listOf(emptyList()) }
        }
        val pagerState = rememberPagerState(pageCount = { pages.size })

        BackHandler(enabled = true) {
            if (showWallpaperSheet) {
                showWallpaperSheet = false
            } else if (pagerState.currentPage != 0) {
                scope.launch { pagerState.animateScrollToPage(0) }
            }
        }

        // Custom Phone Gallery Wallpaper OR Built-in Fantasy Cartoon Wallpaper
        if (customWallpaperFile != null) {
            AsyncImage(
                model = customWallpaperFile,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painter = painterResource(id = uiState.settings.wallpaper.drawableRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x45FFFFFF),
                            Color(0x18FFFFFF),
                            Color(0x45E0F2FE)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top HUD Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (uiState.settings.showClockWidget) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = KidyPureWhite.copy(alpha = 0.90f),
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.5.dp, accentPrimary.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.headlineMedium,
                                color = accentPrimary
                            )
                            Text(
                                text = dateText,
                                style = MaterialTheme.typography.labelSmall,
                                color = KidyInkDark.copy(alpha = 0.75f)
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (uiState.settings.allowChildWallpaperChange) {
                        Surface(
                            onClick = { showWallpaperSheet = true },
                            shape = CircleShape,
                            color = KidySunnyYellow,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .testTag("wallpaper_picker_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Wallpaper,
                                    contentDescription = strings.changeWallpaper,
                                    tint = KidyInkDark,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = onOpenParentControls,
                        shape = RoundedCornerShape(24.dp),
                        color = KidyPureWhite.copy(alpha = 0.94f),
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.5.dp, KidyLavender),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("parent_settings_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = strings.parentControls,
                                tint = KidyDeepPurple,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.parentControls,
                                style = MaterialTheme.typography.labelLarge,
                                color = KidyDeepPurple
                            )
                        }
                    }
                }
            }

            if (uiState.settings.showKidyMascotBanner) {
                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = KidyPureWhite.copy(alpha = 0.90f),
                    shadowElevation = 6.dp,
                    border = BorderStroke(2.dp, accentPrimary.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        KidyMascot(
                            size = 86.dp,
                            mood = mascotMood,
                            onTap = {
                                speechIndex = (speechIndex + 1) % bannerSaysList.size
                                mascotMood = listOf(
                                    KidyMood.DANCING,
                                    KidyMood.WAVING_BIG,
                                    KidyMood.STARRY_EYED
                                ).random()
                                KidySoundEffects.playHappyChime(uiState.settings.playfulSoundsEnabled)
                            }
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = outfitGreeting,
                                style = MaterialTheme.typography.headlineMedium,
                                color = KidyInkDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(character.bodyColor.bellyHex).copy(alpha = 0.72f)
                            ) {
                                Text(
                                    text = bannerSaysList[speechIndex % bannerSaysList.size],
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(character.bodyColor.outlineHex),
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
            ) { pageIndex ->
                val pageItems = pages[pageIndex]
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(pageItems, key = { it.key }) { item ->
                        when (item) {
                            is LauncherGridItem.BuiltInApp -> {
                                KidyBuiltInAppTile(
                                    item = item,
                                    iconShape = iconShape,
                                    tileSize = if (columns >= 4) 74.dp else 84.dp,
                                    onClick = {
                                        KidySoundEffects.playPeekBoop(uiState.settings.playfulSoundsEnabled)
                                        onOpenBuiltInApp(item.route)
                                    }
                                )
                            }
                            is LauncherGridItem.ExternalApp -> {
                                KidyExternalAppTile(
                                    entity = item.entity,
                                    iconShape = iconShape,
                                    tileSize = if (columns >= 4) 74.dp else 84.dp,
                                    iconDrawable = remember(item.entity.packageName) {
                                        loadAppIcon(item.entity.packageName)
                                    },
                                    onClick = {
                                        KidySoundEffects.playPeekBoop(uiState.settings.playfulSoundsEnabled)
                                        onOpenExternalApp(item.entity)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (pages.size > 1) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    repeat(pages.size) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .height(10.dp)
                                .width(if (active) 26.dp else 10.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) accentPrimary else KidyPureWhite.copy(alpha = 0.75f)
                                )
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(6.dp))
            }
        }

        if (showWallpaperSheet) {
            ModalBottomSheet(
                onDismissRequest = { showWallpaperSheet = false },
                containerColor = KidyPureWhite,
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
            ) {
                WallpaperPickerSheetContent(
                    current = uiState.settings.wallpaper,
                    hasCustomWallpaper = customWallpaperFile != null,
                    onSelect = { wp ->
                        onSelectWallpaper(wp)
                        showWallpaperSheet = false
                    }
                )
            }
        }
    }
}

@Composable
private fun KidyBuiltInAppTile(
    item: LauncherGridItem.BuiltInApp,
    iconShape: Shape,
    tileSize: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.50f, stiffness = 450f),
        label = "tile_press"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(26.dp))
            .clickable { onClick() }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { onClick() }
                )
            }
            .padding(vertical = 6.dp, horizontal = 2.dp)
            .testTag(item.testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(tileSize)
                .shadow(8.dp, iconShape, ambientColor = item.gradientColors.first())
                .clip(iconShape)
                .background(Brush.linearGradient(item.gradientColors))
                .border(3.dp, Color.White.copy(alpha = 0.88f), iconShape)
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.label,
                tint = Color.White,
                modifier = Modifier.size(tileSize * 0.52f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = KidyPureWhite.copy(alpha = 0.88f)
        ) {
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelLarge,
                color = KidyInkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
fun KidyExternalAppTile(
    entity: AllowedAppEntity,
    iconDrawable: Drawable?,
    iconShape: Shape = RoundedCornerShape(28.dp),
    tileSize: androidx.compose.ui.unit.Dp = 84.dp,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.50f, stiffness = 450f),
        label = "ext_tile_press"
    )

    val bitmap = remember(iconDrawable) {
        iconDrawable?.let { drawableToBitmap(it) }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(26.dp))
            .clickable { onClick() }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { onClick() }
                )
            }
            .padding(vertical = 6.dp, horizontal = 2.dp)
            .testTag("ext_app_${entity.packageName}")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(tileSize)
                .shadow(6.dp, iconShape)
                .clip(iconShape)
                .background(KidyPureWhite)
                .border(3.dp, KidySkyBlue.copy(alpha = 0.7f), iconShape)
                .padding(12.dp)
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = entity.appName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.SportsEsports,
                    contentDescription = entity.appName,
                    tint = KidyDeepSky,
                    modifier = Modifier.size(38.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = KidyPureWhite.copy(alpha = 0.88f)
        ) {
            Text(
                text = entity.appName,
                style = MaterialTheme.typography.labelLarge,
                color = KidyInkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
fun WallpaperPickerSheetContent(
    current: KidyWallpaper,
    hasCustomWallpaper: Boolean = false,
    onSelect: (KidyWallpaper) -> Unit
) {
    val strings = LocalStrings.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = null,
                tint = KidyDeepSky,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = strings.chooseWallpaperTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = KidyInkDark
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KidyWallpaper.entries.forEach { wp ->
                val selected = !hasCustomWallpaper && wp == current
                val label = when (wp) {
                    KidyWallpaper.SKY_KINGDOM -> strings.wallpaperSkyKingdom
                    KidyWallpaper.SPACE_DREAM -> strings.wallpaperSpaceDream
                    KidyWallpaper.CANDY_MEADOW -> strings.wallpaperCandyMeadow
                    KidyWallpaper.OCEAN_COVE -> strings.wallpaperOceanCove
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onSelect(wp) }
                        .padding(4.dp)
                        .testTag("wallpaper_option_${wp.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .height(110.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) KidyDeepSky else Color.LightGray,
                                shape = RoundedCornerShape(18.dp)
                            )
                    ) {
                        Image(
                            painter = painterResource(id = wp.drawableRes),
                            contentDescription = label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = KidySunnyYellow,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(24.dp)
                                    .background(KidyInkDark.copy(alpha = 0.5f), CircleShape)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = KidyInkDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

fun drawableToBitmap(drawable: Drawable): Bitmap {
    val width = drawable.intrinsicWidth.coerceAtLeast(96).coerceAtMost(192)
    val height = drawable.intrinsicHeight.coerceAtLeast(96).coerceAtMost(192)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap
}
