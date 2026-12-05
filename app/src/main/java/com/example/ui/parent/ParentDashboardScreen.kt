package com.example.ui.parent

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.preferences.KidyAccentTheme
import com.example.data.preferences.KidyIconShape
import com.example.data.preferences.KidyWallpaper
import com.example.data.repository.InstalledAppInfo
import com.example.data.repository.LauncherChoiceInfo
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.KidyUiState
import com.example.ui.components.KidyAppTopBar
import com.example.ui.home.drawableToBitmap
import com.example.ui.theme.KidyCoral
import com.example.ui.theme.KidyDeepPurple
import com.example.ui.theme.KidyDeepSky
import com.example.ui.theme.KidyErrorRed
import com.example.ui.theme.KidyInkDark
import com.example.ui.theme.KidyInkMuted
import com.example.ui.theme.KidyMint
import com.example.ui.theme.KidyPureWhite
import com.example.ui.theme.KidySoftCloud
import com.example.ui.theme.KidySoftMint
import com.example.ui.theme.KidySoftPurple
import kotlinx.coroutines.launch
import java.io.File

private enum class ParentTab {
    SECURITY, APPS, CUSTOMIZE, CHILD, TIME
}

@Composable
fun ParentDashboardScreen(
    uiState: KidyUiState,
    onLoadInstalledApps: () -> Unit,
    onRefreshLauncherStatus: () -> Unit,
    onAllowExternalApp: (String, String, Boolean) -> Unit,
    onRemoveExternalApp: (String) -> Unit,
    onSetChildName: (String) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetWallpaper: (KidyWallpaper) -> Unit,
    onPickCustomWallpaperUri: (Uri, (Boolean) -> Unit) -> Unit,
    onSetGridColumns: (Int) -> Unit,
    onSetIconShape: (KidyIconShape) -> Unit,
    onSetAccentTheme: (KidyAccentTheme) -> Unit,
    onSetShowClockWidget: (Boolean) -> Unit,
    onSetShowKidyMascotBanner: (Boolean) -> Unit,
    onSetAllowChildWallpaperChange: (Boolean) -> Unit,
    onSetPlayfulSoundsEnabled: (Boolean) -> Unit,
    onAddWebsite: (String, String, (Boolean) -> Unit) -> Unit,
    onRemoveWebsite: (Int) -> Unit,
    onSetDailyLimit: (Boolean, Int) -> Unit,
    onResetTodayUsage: () -> Unit,
    onVerifyPin: (String) -> Boolean,
    onSavePin: (String) -> Unit,
    onRequestSetDefaultLauncher: () -> Unit,
    onOpenSystemHomeSettings: () -> Unit,
    onExitToLauncher: (LauncherChoiceInfo?) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableStateOf(ParentTab.CUSTOMIZE) }

    LaunchedEffect(Unit) {
        onLoadInstalledApps()
        onRefreshLauncherStatus()
    }

    val tabs = listOf(
        Triple(ParentTab.SECURITY, strings.tabSecurity, Icons.Rounded.Security),
        Triple(ParentTab.APPS, strings.tabApps, Icons.Rounded.Apps),
        Triple(ParentTab.CUSTOMIZE, strings.tabCustomize, Icons.Rounded.Palette),
        Triple(ParentTab.CHILD, strings.tabChild, Icons.Rounded.ChildCare),
        Triple(ParentTab.TIME, strings.tabTime, Icons.Rounded.Schedule)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = KidySoftCloud,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                KidyAppTopBar(
                    title = strings.parentDashboardTitle,
                    accentColor = KidyDeepPurple,
                    onBack = onBack
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = KidyPureWhite) {
                        tabs.forEach { (tab, label, icon) ->
                            NavigationBarItem(
                                selected = selectedTab == tab,
                                onClick = { selectedTab = tab },
                                icon = { Icon(icon, contentDescription = label) },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("parent_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = KidyPureWhite,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        tabs.forEach { (tab, label, icon) ->
                            NavigationRailItem(
                                selected = selectedTab == tab,
                                onClick = { selectedTab = tab },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (selectedTab) {
                        ParentTab.SECURITY -> SecurityTabContent(
                            uiState = uiState,
                            onVerifyPin = onVerifyPin,
                            onSavePin = onSavePin,
                            onRequestSetDefaultLauncher = onRequestSetDefaultLauncher,
                            onOpenSystemHomeSettings = onOpenSystemHomeSettings,
                            onExitToLauncher = onExitToLauncher,
                            showMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                        )
                        ParentTab.APPS -> AppsManagementTabContent(
                            uiState = uiState,
                            onAllowExternalApp = onAllowExternalApp,
                            onRemoveExternalApp = onRemoveExternalApp
                        )
                        ParentTab.CUSTOMIZE -> CustomizeLauncherTabContent(
                            uiState = uiState,
                            onSetWallpaper = onSetWallpaper,
                            onPickCustomWallpaperUri = onPickCustomWallpaperUri,
                            onSetGridColumns = onSetGridColumns,
                            onSetIconShape = onSetIconShape,
                            onSetAccentTheme = onSetAccentTheme,
                            onSetShowClockWidget = onSetShowClockWidget,
                            onSetShowKidyMascotBanner = onSetShowKidyMascotBanner,
                            onSetAllowChildWallpaperChange = onSetAllowChildWallpaperChange,
                            onSetPlayfulSoundsEnabled = onSetPlayfulSoundsEnabled,
                            showMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                        )
                        ParentTab.CHILD -> ChildSettingsTabContent(
                            uiState = uiState,
                            onSetChildName = onSetChildName,
                            onSetLanguage = onSetLanguage,
                            onAddWebsite = onAddWebsite,
                            onRemoveWebsite = onRemoveWebsite,
                            showMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                        )
                        ParentTab.TIME -> TimeManagementTabContent(
                            uiState = uiState,
                            onSetDailyLimit = onSetDailyLimit,
                            onResetTodayUsage = onResetTodayUsage
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomizeLauncherTabContent(
    uiState: KidyUiState,
    onSetWallpaper: (KidyWallpaper) -> Unit,
    onPickCustomWallpaperUri: (Uri, (Boolean) -> Unit) -> Unit,
    onSetGridColumns: (Int) -> Unit,
    onSetIconShape: (KidyIconShape) -> Unit,
    onSetAccentTheme: (KidyAccentTheme) -> Unit,
    onSetShowClockWidget: (Boolean) -> Unit,
    onSetShowKidyMascotBanner: (Boolean) -> Unit,
    onSetAllowChildWallpaperChange: (Boolean) -> Unit,
    onSetPlayfulSoundsEnabled: (Boolean) -> Unit,
    showMessage: (String) -> Unit
) {
    val strings = LocalStrings.current
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickCustomWallpaperUri(uri) { ok ->
                if (ok) showMessage(strings.savedSuccess)
            }
        }
    }

    val customFile = remember(uiState.settings.customWallpaperPath) {
        uiState.settings.customWallpaperPath
            .takeIf { it.isNotBlank() }
            ?.let(::File)
            ?.takeIf { it.exists() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Wallpaper & Phone Gallery Picker Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = KidyPureWhite,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(strings.chooseWallpaperTitle, style = MaterialTheme.typography.titleLarge, color = KidyInkDark)
                Spacer(modifier = Modifier.height(12.dp))

                // Phone Gallery Picker Button (Zero-permission Photo Picker)
                Button(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KidyDeepSky),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("pick_gallery_wallpaper_button")
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.pickFromPhoneGallery)
                }

                if (customFile != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = KidySoftMint,
                        border = BorderStroke(1.5.dp, KidyMint)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AsyncImage(
                                model = customFile,
                                contentDescription = strings.customWallpaperActive,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Text(
                                text = strings.customWallpaperActive,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF047857),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Built-in Fantasy Worlds
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KidyWallpaper.entries.forEach { wp ->
                        val selected = customFile == null && uiState.settings.wallpaper == wp
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(86.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(
                                    width = if (selected) 3.dp else 0.dp,
                                    color = if (selected) KidyDeepSky else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { onSetWallpaper(wp) }
                        ) {
                            Image(
                                painter = painterResource(id = wp.drawableRes),
                                contentDescription = wp.id,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .size(28.dp)
                                        .background(KidyDeepSky, CircleShape)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Layout & Icon Customization Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = KidyPureWhite,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(strings.customizeLauncherTitle, style = MaterialTheme.typography.titleLarge, color = KidyInkDark)

                // Grid Columns
                Text(strings.gridColumnsLabel, style = MaterialTheme.typography.titleMedium, color = KidyInkDark)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(3 to strings.columns3Label, 4 to strings.columns4Label).forEach { (cols, label) ->
                        val selected = uiState.settings.gridColumns == cols
                        FilterChip(
                            selected = selected,
                            onClick = { onSetGridColumns(cols) },
                            label = { Text(label) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Icon Shape
                Text(strings.iconShapeLabel, style = MaterialTheme.typography.titleMedium, color = KidyInkDark)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        KidyIconShape.SQUIRCLE to strings.shapeSquircle,
                        KidyIconShape.CIRCLE to strings.shapeCircle,
                        KidyIconShape.ROUNDED to strings.shapeRounded
                    ).forEach { (shape, label) ->
                        FilterChip(
                            selected = uiState.settings.iconShape == shape,
                            onClick = { onSetIconShape(shape) },
                            label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Accent Theme Color
                Text(strings.accentThemeLabel, style = MaterialTheme.typography.titleMedium, color = KidyInkDark)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    KidyAccentTheme.entries.forEach { theme ->
                        val selected = uiState.settings.accentTheme == theme
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(theme.primaryHex))
                                .border(
                                    width = if (selected) 4.dp else 2.dp,
                                    color = if (selected) KidyInkDark else Color.White,
                                    shape = CircleShape
                                )
                                .clickable { onSetAccentTheme(theme) }
                        ) {
                            if (selected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                }
            }
        }

        // Widget & Interaction Toggles Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = KidyPureWhite,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ToggleRow(
                    label = strings.showClockLabel,
                    checked = uiState.settings.showClockWidget,
                    onCheckedChange = onSetShowClockWidget
                )
                ToggleRow(
                    label = strings.showMascotLabel,
                    checked = uiState.settings.showKidyMascotBanner,
                    onCheckedChange = onSetShowKidyMascotBanner
                )
                ToggleRow(
                    label = strings.allowKidWallpaperLabel,
                    checked = uiState.settings.allowChildWallpaperChange,
                    onCheckedChange = onSetAllowChildWallpaperChange
                )
                ToggleRow(
                    label = strings.playfulSoundsLabel,
                    checked = uiState.settings.playfulSoundsEnabled,
                    onCheckedChange = onSetPlayfulSoundsEnabled
                )
            }
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = KidyInkDark,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SecurityTabContent(
    uiState: KidyUiState,
    onVerifyPin: (String) -> Boolean,
    onSavePin: (String) -> Unit,
    onRequestSetDefaultLauncher: () -> Unit,
    onOpenSystemHomeSettings: () -> Unit,
    onExitToLauncher: (LauncherChoiceInfo?) -> Unit,
    showMessage: (String) -> Unit
) {
    val strings = LocalStrings.current
    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Default Launcher Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = KidyPureWhite,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = null,
                        tint = if (uiState.isDefaultLauncher) KidyMint else KidyDeepSky
                    )
                    Text(
                        text = strings.launcherStatusTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = KidyInkDark
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (uiState.isDefaultLauncher) strings.launcherIsDefault else strings.launcherNotDefault,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (uiState.isDefaultLauncher) Color(0xFF059669) else KidyInkMuted
                )
                if (!uiState.isDefaultLauncher) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onRequestSetDefaultLauncher,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KidyDeepSky),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("set_default_launcher_button")
                    ) {
                        Text(strings.setDefaultLauncher)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onOpenSystemHomeSettings,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                    ) {
                        Text(strings.openHomeSettings)
                    }
                }
            }
        }

        // Safe Exit Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = KidyPureWhite,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ExitToApp,
                        contentDescription = null,
                        tint = KidyCoral
                    )
                    Text(
                        text = strings.exitKidyTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = KidyInkDark
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.exitKidySubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = KidyInkMuted
                )
                Spacer(modifier = Modifier.height(14.dp))

                if (uiState.otherLaunchers.isNotEmpty()) {
                    uiState.otherLaunchers.forEach { launcher ->
                        Button(
                            onClick = { onExitToLauncher(launcher) },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = KidyCoral),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("exit_to_launcher_${launcher.packageName}")
                        ) {
                            Text("${strings.exitToOriginalLauncher} (${launcher.label})")
                        }
                    }
                } else {
                    Button(
                        onClick = { onExitToLauncher(null) },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KidyCoral),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .minimumInteractiveComponentSize()
                    ) {
                        Text(strings.exitToOriginalLauncher)
                    }
                }

                OutlinedButton(
                    onClick = onOpenSystemHomeSettings,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("open_home_settings_button")
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.openHomeSettings)
                }
            }
        }

        // Change PIN Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = KidyPureWhite,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.changePinTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = KidyInkDark
                )
                OutlinedTextField(
                    value = currentPin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) currentPin = it },
                    label = { Text(strings.currentPinLabel) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) newPin = it },
                    label = { Text(strings.newPinLabel) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) confirmPin = it },
                    label = { Text(strings.confirmNewPinLabel) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        when {
                            uiState.settings.hasPinSet && !onVerifyPin(currentPin) ->
                                showMessage(strings.wrongPin)
                            newPin.length != 4 ->
                                showMessage(strings.pinMustBe4Digits)
                            newPin != confirmPin ->
                                showMessage(strings.pinMismatch)
                            else -> {
                                onSavePin(newPin)
                                currentPin = ""
                                newPin = ""
                                confirmPin = ""
                                showMessage(strings.pinUpdated)
                            }
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KidyDeepPurple),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                ) {
                    Text(strings.updatePinButton)
                }
            }
        }
    }
}

@Composable
private fun AppsManagementTabContent(
    uiState: KidyUiState,
    onAllowExternalApp: (String, String, Boolean) -> Unit,
    onRemoveExternalApp: (String) -> Unit
) {
    val strings = LocalStrings.current
    var searchQuery by remember { mutableStateOf("") }

    val homePackages = remember(uiState.allowedHomeApps) {
        uiState.allowedHomeApps.map { it.packageName }.toSet()
    }
    val gamePackages = remember(uiState.allowedGames) {
        uiState.allowedGames.map { it.packageName }.toSet()
    }

    val filteredApps = remember(uiState.installedApps, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) uiState.installedApps
        else uiState.installedApps.filter {
            it.appName.contains(q, ignoreCase = true) ||
                it.packageName.contains(q, ignoreCase = true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = strings.appsTabHint,
                style = MaterialTheme.typography.bodyMedium,
                color = KidyInkMuted
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("parent_app_search")
            )
        }

        if (uiState.isLoadingInstalledApps) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = KidyDeepPurple)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(strings.loadingApps, color = KidyInkMuted)
                }
            }
        } else if (filteredApps.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(strings.noInstalledAppsMatch, color = KidyInkMuted)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredApps, key = { it.packageName }) { app ->
                    val inHome = app.packageName in homePackages
                    val inGames = app.packageName in gamePackages
                    InstalledAppRow(
                        app = app,
                        inHome = inHome,
                        inGames = inGames,
                        onAddToHome = { onAllowExternalApp(app.packageName, app.appName, false) },
                        onAddToGames = { onAllowExternalApp(app.packageName, app.appName, true) },
                        onRemove = { onRemoveExternalApp(app.packageName) }
                    )
                }
            }
        }
    }
}

@Composable
private fun InstalledAppRow(
    app: InstalledAppInfo,
    inHome: Boolean,
    inGames: Boolean,
    onAddToHome: () -> Unit,
    onAddToGames: () -> Unit,
    onRemove: () -> Unit
) {
    val strings = LocalStrings.current
    val bitmap = remember(app.packageName) {
        app.icon?.let { drawableToBitmap(it) }
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = KidyPureWhite,
        shadowElevation = 2.dp,
        border = if (inHome || inGames) BorderStroke(1.5.dp, KidyMint) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(KidySoftCloud)
                        .padding(4.dp)
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = app.appName,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(Icons.Rounded.Apps, contentDescription = app.appName, tint = KidyDeepSky)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.appName,
                        style = MaterialTheme.typography.titleMedium,
                        color = KidyInkDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.labelSmall,
                        color = KidyInkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (inHome || inGames) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = KidySoftMint
                    ) {
                        Text(
                            text = if (inHome) strings.addedToHomeBadge else strings.addedToGamesBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF047857),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!inHome) {
                    Button(
                        onClick = onAddToHome,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KidyDeepSky),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.addToHome, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (!inGames) {
                    Button(
                        onClick = onAddToGames,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KidyDeepPurple),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.SportsEsports, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.addToGames, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (inHome || inGames) {
                    OutlinedButton(
                        onClick = onRemove,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, KidyErrorRed),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = strings.removeFromKidy,
                            color = KidyErrorRed,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChildSettingsTabContent(
    uiState: KidyUiState,
    onSetChildName: (String) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onAddWebsite: (String, String, (Boolean) -> Unit) -> Unit,
    onRemoveWebsite: (Int) -> Unit,
    showMessage: (String) -> Unit
) {
    val strings = LocalStrings.current
    var nameInput by remember(uiState.settings.childName) {
        mutableStateOf(uiState.settings.childName)
    }
    var siteTitle by remember { mutableStateOf("") }
    var siteUrl by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Child Name
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = KidyPureWhite,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(strings.childNameLabel, style = MaterialTheme.typography.titleLarge, color = KidyInkDark)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        placeholder = { Text(strings.defaultChildName) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            onSetChildName(nameInput)
                            showMessage(strings.savedSuccess)
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KidyDeepSky),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(strings.save)
                    }
                }
            }
        }

        // Language Selection
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = KidyPureWhite,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(strings.languageLabel, style = MaterialTheme.typography.titleLarge, color = KidyInkDark)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val isAr = uiState.settings.language == AppLanguage.ARABIC
                    Surface(
                        onClick = { onSetLanguage(AppLanguage.ARABIC) },
                        shape = RoundedCornerShape(18.dp),
                        color = if (isAr) KidySoftPurple else KidySoftCloud,
                        border = BorderStroke(2.dp, if (isAr) KidyDeepPurple else Color.Transparent),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("lang_arabic_button")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 14.dp)
                        ) {
                            Text(
                                text = strings.arabicLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isAr) KidyDeepPurple else KidyInkDark
                            )
                        }
                    }

                    Surface(
                        onClick = { onSetLanguage(AppLanguage.ENGLISH) },
                        shape = RoundedCornerShape(18.dp),
                        color = if (!isAr) KidySoftPurple else KidySoftCloud,
                        border = BorderStroke(2.dp, if (!isAr) KidyDeepPurple else Color.Transparent),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("lang_english_button")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 14.dp)
                        ) {
                            Text(
                                text = strings.englishLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (!isAr) KidyDeepPurple else KidyInkDark
                            )
                        }
                    }
                }
            }
        }

        // Allowed Websites for KIDY Browser
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = KidyPureWhite,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(strings.allowedWebsitesTitle, style = MaterialTheme.typography.titleLarge, color = KidyInkDark)
                OutlinedTextField(
                    value = siteTitle,
                    onValueChange = { siteTitle = it },
                    label = { Text(strings.websiteTitleHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = siteUrl,
                    onValueChange = { siteUrl = it },
                    label = { Text(strings.websiteUrlHint) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onAddWebsite(siteTitle, siteUrl) { ok ->
                            if (ok) {
                                siteTitle = ""
                                siteUrl = ""
                                showMessage(strings.savedSuccess)
                            } else {
                                showMessage(strings.invalidWebsiteMsg)
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("add_website_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.addWebsiteButton)
                }

                uiState.allowedWebsites.forEach { site ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = KidySoftCloud
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Public, contentDescription = null, tint = Color(0xFF059669))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(site.title, style = MaterialTheme.typography.titleMedium, color = KidyInkDark)
                                Text(site.url, style = MaterialTheme.typography.labelSmall, color = KidyInkMuted)
                            }
                            IconButton(onClick = { onRemoveWebsite(site.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = KidyErrorRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeManagementTabContent(
    uiState: KidyUiState,
    onSetDailyLimit: (Boolean, Int) -> Unit,
    onResetTodayUsage: () -> Unit
) {
    val strings = LocalStrings.current
    var sliderMinutes by remember(uiState.settings.dailyLimitMinutes) {
        mutableFloatStateOf(uiState.settings.dailyLimitMinutes.toFloat())
    }
    val usedMinutes = (uiState.totalSecondsToday / 60L).toInt()
    val remainingMinutes = (uiState.remainingSecondsToday / 60L).toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = KidyPureWhite,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.dailyLimitToggle,
                        style = MaterialTheme.typography.titleMedium,
                        color = KidyInkDark,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = uiState.settings.dailyLimitEnabled,
                        onCheckedChange = { enabled ->
                            onSetDailyLimit(enabled, sliderMinutes.toInt())
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = strings.dailyLimitMinutesLabel(sliderMinutes.toInt()),
                    style = MaterialTheme.typography.titleLarge,
                    color = KidyDeepPurple
                )
                Slider(
                    value = sliderMinutes,
                    onValueChange = { sliderMinutes = it },
                    onValueChangeFinished = {
                        onSetDailyLimit(uiState.settings.dailyLimitEnabled, sliderMinutes.toInt())
                    },
                    valueRange = 10f..180f,
                    steps = 16
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(15, 30, 60, 120).forEach { preset ->
                        FilterChip(
                            selected = uiState.settings.dailyLimitMinutes == preset,
                            onClick = {
                                sliderMinutes = preset.toFloat()
                                onSetDailyLimit(uiState.settings.dailyLimitEnabled, preset)
                            },
                            label = { Text("${preset}m") }
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = KidyPureWhite,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.todayUsageTitle, style = MaterialTheme.typography.titleLarge, color = KidyInkDark)
                    TextButton(onClick = onResetTodayUsage) {
                        Text(strings.resetTodayStats, color = KidyDeepSky)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.minutesUsedToday(usedMinutes),
                    style = MaterialTheme.typography.titleMedium,
                    color = KidyInkDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (uiState.settings.dailyLimitEnabled) {
                        strings.minutesRemaining(remainingMinutes)
                    } else {
                        strings.noLimitActive
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = KidyInkMuted
                )
                if (uiState.settings.dailyLimitEnabled) {
                    Spacer(modifier = Modifier.height(10.dp))
                    val progress = (uiState.totalSecondsToday.toFloat() /
                        (uiState.settings.dailyLimitMinutes * 60f).coerceAtLeast(1f)).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        color = if (progress >= 0.9f) KidyCoral else KidyDeepPurple,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = KidyPureWhite,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(strings.perAppStatsTitle, style = MaterialTheme.typography.titleLarge, color = KidyInkDark)
                if (uiState.usageToday.isEmpty()) {
                    Text(strings.noUsageYet, color = KidyInkMuted)
                } else {
                    uiState.usageToday.forEach { entry ->
                        val mins = (entry.durationSeconds / 60L).toInt()
                        val secs = (entry.durationSeconds % 60L).toInt()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = entry.appLabel,
                                style = MaterialTheme.typography.bodyLarge,
                                color = KidyInkDark,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (mins > 0) "${mins}m ${secs}s" else "${secs}s",
                                style = MaterialTheme.typography.labelLarge,
                                color = KidyDeepPurple
                            )
                        }
                    }
                }
            }
        }
    }
}
