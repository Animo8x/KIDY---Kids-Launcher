package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AllowedAppEntity
import com.example.data.local.AllowedWebsiteEntity
import com.example.data.local.KidyDatabase
import com.example.data.local.UsageLogEntity
import com.example.data.preferences.KidyPetState
import com.example.data.preferences.KidyPreferences
import com.example.data.preferences.KidySettings
import com.example.data.preferences.KidyWallpaper
import com.example.data.repository.InstalledAppInfo
import com.example.data.repository.KidyRepository
import com.example.data.repository.LauncherChoiceInfo
import com.example.i18n.AppLanguage
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

data class KidyUiState(
    val settings: KidySettings = KidySettings(),
    val allowedHomeApps: List<AllowedAppEntity> = emptyList(),
    val allowedGames: List<AllowedAppEntity> = emptyList(),
    val allowedWebsites: List<AllowedWebsiteEntity> = emptyList(),
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val isLoadingInstalledApps: Boolean = false,
    val usageToday: List<UsageLogEntity> = emptyList(),
    val totalSecondsToday: Long = 0L,
    val isDefaultLauncher: Boolean = false,
    val otherLaunchers: List<LauncherChoiceInfo> = emptyList(),
    val photos: List<File> = emptyList(),
    val drawings: List<File> = emptyList(),
    val petState: KidyPetState = KidyPetState()
) {
    val isTimeUp: Boolean
        get() = settings.dailyLimitEnabled && totalSecondsToday >= settings.dailyLimitMinutes * 60L

    val remainingSecondsToday: Long
        get() = if (!settings.dailyLimitEnabled) Long.MAX_VALUE
        else (settings.dailyLimitMinutes * 60L - totalSecondsToday).coerceAtLeast(0L)
}

class KidyViewModel(application: Application) : AndroidViewModel(application) {

    private val database = KidyDatabase.getInstance(application)
    private val preferences = KidyPreferences(application)
    val repository = KidyRepository(application, database.kidyDao(), preferences)

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    private val _isLoadingApps = MutableStateFlow(false)
    private val _isDefaultLauncher = MutableStateFlow(repository.isDefaultLauncher())
    private val _otherLaunchers = MutableStateFlow(repository.getOtherHomeLaunchers())
    private val _photos = MutableStateFlow<List<File>>(emptyList())
    private val _drawings = MutableStateFlow<List<File>>(emptyList())
    private val _petState = MutableStateFlow(KidyPetState(lastUpdatedMillis = System.currentTimeMillis()))

    private val _currentAppKey = MutableStateFlow("kidy_home")
    private val _currentAppLabel = MutableStateFlow("KIDY Home")
    private var isForegroundActive = true

    private val mediaAndLauncherState = combine(
        _installedApps,
        _isLoadingApps,
        _isDefaultLauncher,
        _otherLaunchers,
        _photos,
        _drawings,
        _petState
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        MediaLauncherSnapshot(
            installedApps = values[0] as List<InstalledAppInfo>,
            isLoading = values[1] as Boolean,
            isDefault = values[2] as Boolean,
            others = values[3] as List<LauncherChoiceInfo>,
            photos = values[4] as List<File>,
            drawings = values[5] as List<File>,
            petState = values[6] as KidyPetState
        )
    }

    val uiState: StateFlow<KidyUiState> = combine(
        repository.settingsFlow,
        repository.allowedAppsFlow,
        repository.allowedWebsitesFlow,
        repository.observeUsageToday(),
        repository.observeTotalSecondsToday(),
        mediaAndLauncherState
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val settings = values[0] as KidySettings
        @Suppress("UNCHECKED_CAST")
        val allowed = values[1] as List<AllowedAppEntity>
        @Suppress("UNCHECKED_CAST")
        val websites = values[2] as List<AllowedWebsiteEntity>
        @Suppress("UNCHECKED_CAST")
        val usage = values[3] as List<UsageLogEntity>
        val totalSeconds = values[4] as Long
        val extra = values[5] as MediaLauncherSnapshot

        KidyUiState(
            settings = settings,
            allowedHomeApps = allowed.filter { !it.isGame },
            allowedGames = allowed.filter { it.isGame },
            allowedWebsites = websites,
            installedApps = extra.installedApps,
            isLoadingInstalledApps = extra.isLoading,
            usageToday = usage,
            totalSecondsToday = totalSeconds,
            isDefaultLauncher = extra.isDefault,
            otherLaunchers = extra.others,
            photos = extra.photos,
            drawings = extra.drawings,
            petState = extra.petState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = KidyUiState()
    )

    init {
        refreshGalleryMedia()
        refreshLauncherStatusAndPrune()
        initPetStateSync()
        startUsageTicker()
    }

    private fun initPetStateSync() {
        viewModelScope.launch {
            var initialized = false
            repository.petStateFlow.collect { stored ->
                if (!initialized) {
                    _petState.value = stored
                    repository.savePetState(stored)
                    initialized = true
                }
            }
        }
        viewModelScope.launch {
            var saveCounter = 0
            while (isActive) {
                delay(2000L)
                val updated = _petState.value.withElapsedTime(System.currentTimeMillis())
                _petState.value = updated
                saveCounter++
                if (saveCounter >= 3) {
                    saveCounter = 0
                    repository.savePetState(updated)
                }
            }
        }
    }

    fun flushPetState() {
        val updated = _petState.value.withElapsedTime(System.currentTimeMillis())
        _petState.value = updated
        viewModelScope.launch { repository.savePetState(updated) }
    }

    fun updatePetState(transform: (KidyPetState) -> KidyPetState) {
        val now = System.currentTimeMillis()
        val current = _petState.value.withElapsedTime(now)
        val next = transform(current).copy(lastUpdatedMillis = now).let {
            it.copy(
                hunger = it.hunger.coerceIn(0f, 100f),
                funScore = it.funScore.coerceIn(0f, 100f),
                sleepScore = it.sleepScore.coerceIn(0f, 100f),
                hygiene = it.hygiene.coerceIn(0f, 100f)
            )
        }
        _petState.value = next
        viewModelScope.launch { repository.savePetState(next) }
    }

    private fun startUsageTicker() {
        viewModelScope.launch {
            while (isActive) {
                delay(5000L)
                if (isForegroundActive && !uiState.value.isTimeUp && _currentAppKey.value != "parent_controls") {
                    repository.recordUsageSeconds(
                        appKey = _currentAppKey.value,
                        appLabel = _currentAppLabel.value,
                        seconds = 5L
                    )
                }
            }
        }
    }

    fun setActiveScreen(appKey: String, appLabel: String) {
        _currentAppKey.value = appKey
        _currentAppLabel.value = appLabel
    }

    fun onAppForegroundChanged(inForeground: Boolean) {
        isForegroundActive = inForeground
        flushPetState()
        if (inForeground) {
            refreshLauncherStatusAndPrune()
        }
    }

    fun refreshLauncherStatusAndPrune() {
        viewModelScope.launch {
            _isDefaultLauncher.value = repository.isDefaultLauncher()
            _otherLaunchers.value = repository.getOtherHomeLaunchers()
            repository.pruneUninstalledAllowedApps()
        }
    }

    fun loadInstalledApps() {
        viewModelScope.launch {
            _isLoadingApps.value = true
            _installedApps.value = repository.loadInstalledAppsAndPrune()
            _isLoadingApps.value = false
        }
    }

    fun refreshGalleryMedia() {
        viewModelScope.launch {
            _photos.value = repository.listPhotos()
            _drawings.value = repository.listDrawings()
        }
    }

    fun onPhotoCaptured(file: File) {
        viewModelScope.launch {
            repository.copyPhotoToMediaStoreIfSupported(file)
            _photos.value = repository.listPhotos()
        }
    }

    fun deleteMediaFile(file: File) {
        viewModelScope.launch {
            runCatching { file.delete() }
            refreshGalleryMedia()
        }
    }

    fun setChildName(name: String) {
        viewModelScope.launch { repository.setChildName(name) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun setWallpaper(wallpaper: KidyWallpaper) {
        viewModelScope.launch { repository.setWallpaper(wallpaper) }
    }

    fun setCustomWallpaperFromUri(uri: android.net.Uri, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val ok = repository.saveCustomWallpaperFromUri(uri)
            onDone(ok)
        }
    }

    fun setGridColumns(columns: Int) {
        viewModelScope.launch { repository.setGridColumns(columns) }
    }

    fun setIconShape(shape: com.example.data.preferences.KidyIconShape) {
        viewModelScope.launch { repository.setIconShape(shape) }
    }

    fun setAccentTheme(theme: com.example.data.preferences.KidyAccentTheme) {
        viewModelScope.launch { repository.setAccentTheme(theme) }
    }

    fun setShowClockWidget(show: Boolean) {
        viewModelScope.launch { repository.setShowClockWidget(show) }
    }

    fun setShowKidyMascotBanner(show: Boolean) {
        viewModelScope.launch { repository.setShowKidyMascotBanner(show) }
    }

    fun setAllowChildWallpaperChange(allow: Boolean) {
        viewModelScope.launch { repository.setAllowChildWallpaperChange(allow) }
    }

    fun setPlayfulSoundsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setPlayfulSoundsEnabled(enabled) }
    }

    fun setCharacterConfig(config: com.example.data.preferences.KidyCharacterConfig) {
        viewModelScope.launch { repository.setCharacterConfig(config) }
    }

    fun setDailyLimit(enabled: Boolean, minutes: Int) {
        viewModelScope.launch { repository.setDailyLimit(enabled, minutes) }
    }

    fun resetTodayUsage() {
        viewModelScope.launch { repository.resetTodayUsage() }
    }

    fun savePin(pin: String) {
        viewModelScope.launch { repository.savePin(pin) }
    }

    fun verifyPin(pin: String): Boolean = repository.verifyPin(pin, uiState.value.settings)

    fun allowExternalApp(packageName: String, appName: String, isGame: Boolean) {
        viewModelScope.launch {
            repository.addOrUpdateAllowedApp(packageName, appName, isGame)
        }
    }

    fun removeExternalApp(packageName: String) {
        viewModelScope.launch {
            repository.removeAllowedApp(packageName)
        }
    }

    fun addAllowedWebsite(title: String, rawUrl: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = repository.addAllowedWebsite(title, rawUrl)
            onResult(ok)
        }
    }

    fun removeAllowedWebsite(id: Int) {
        viewModelScope.launch {
            repository.removeAllowedWebsite(id)
        }
    }

    fun addMusicUris(uris: List<String>) {
        viewModelScope.launch { repository.addMusicUris(uris) }
    }

    fun removeMusicUri(uri: String) {
        viewModelScope.launch { repository.removeMusicUri(uri) }
    }

    fun launchExternalApp(app: AllowedAppEntity): Boolean {
        val launched = repository.launchExternalApp(app.packageName)
        if (launched) {
            viewModelScope.launch {
                // Record a small initial session entry so parents see launched external apps in stats
                repository.recordUsageSeconds(app.packageName, app.appName, 10L)
            }
        }
        return launched
    }

    fun buildRequestDefaultHomeIntent(): Intent = repository.buildRequestDefaultHomeIntent()
    fun buildOpenHomeSettingsIntent(): Intent = repository.buildOpenHomeSettingsIntent()

    private data class MediaLauncherSnapshot(
        val installedApps: List<InstalledAppInfo>,
        val isLoading: Boolean,
        val isDefault: Boolean,
        val others: List<LauncherChoiceInfo>,
        val photos: List<File>,
        val drawings: List<File>,
        val petState: KidyPetState
    )
}
