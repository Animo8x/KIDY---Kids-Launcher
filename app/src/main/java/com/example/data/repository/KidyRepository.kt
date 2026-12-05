package com.example.data.repository

import android.app.role.RoleManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import com.example.data.local.AllowedAppEntity
import com.example.data.local.AllowedWebsiteEntity
import com.example.data.local.KidyDao
import com.example.data.local.UsageLogEntity
import com.example.data.preferences.KidyPreferences
import com.example.data.preferences.KidySettings
import com.example.data.preferences.KidyWallpaper
import com.example.i18n.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class InstalledAppInfo(
    val packageName: String,
    val appName: String,
    val icon: Drawable?
)

data class LauncherChoiceInfo(
    val packageName: String,
    val activityName: String,
    val label: String
)

class KidyRepository(
    private val context: Context,
    private val dao: KidyDao,
    val preferences: KidyPreferences
) {
    val settingsFlow: Flow<KidySettings> = preferences.settingsFlow
    val petStateFlow: Flow<com.example.data.preferences.KidyPetState> = preferences.petStateFlow
    val allowedAppsFlow: Flow<List<AllowedAppEntity>> = dao.observeAllowedApps()
    val allowedWebsitesFlow: Flow<List<AllowedWebsiteEntity>> = dao.observeAllowedWebsites()

    suspend fun savePetState(state: com.example.data.preferences.KidyPetState) =
        preferences.savePetState(state)

    fun todayDateKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun observeUsageToday(): Flow<List<UsageLogEntity>> =
        dao.observeUsageForDate(todayDateKey())

    fun observeTotalSecondsToday(): Flow<Long> =
        dao.observeTotalSecondsForDate(todayDateKey())

    suspend fun recordUsageSeconds(appKey: String, appLabel: String, seconds: Long) {
        if (seconds <= 0L) return
        val dateKey = todayDateKey()
        val existing = dao.getUsageEntry(dateKey, appKey)
        val updated = UsageLogEntity(
            dateKey = dateKey,
            appKey = appKey,
            appLabel = appLabel,
            durationSeconds = (existing?.durationSeconds ?: 0L) + seconds
        )
        dao.upsertUsage(updated)
    }

    suspend fun resetTodayUsage() {
        dao.clearUsageForDate(todayDateKey())
    }

    suspend fun setChildName(name: String) = preferences.setChildName(name)
    suspend fun setLanguage(language: AppLanguage) = preferences.setLanguage(language)
    suspend fun setWallpaper(wallpaper: KidyWallpaper) = preferences.setWallpaper(wallpaper)
    suspend fun setGridColumns(columns: Int) = preferences.setGridColumns(columns)
    suspend fun setIconShape(shape: com.example.data.preferences.KidyIconShape) =
        preferences.setIconShape(shape)
    suspend fun setAccentTheme(theme: com.example.data.preferences.KidyAccentTheme) =
        preferences.setAccentTheme(theme)
    suspend fun setShowClockWidget(show: Boolean) = preferences.setShowClockWidget(show)
    suspend fun setShowKidyMascotBanner(show: Boolean) = preferences.setShowKidyMascotBanner(show)
    suspend fun setAllowChildWallpaperChange(allow: Boolean) =
        preferences.setAllowChildWallpaperChange(allow)
    suspend fun setPlayfulSoundsEnabled(enabled: Boolean) =
        preferences.setPlayfulSoundsEnabled(enabled)
    suspend fun setCharacterConfig(config: com.example.data.preferences.KidyCharacterConfig) =
        preferences.setCharacterConfig(config)

    suspend fun saveCustomWallpaperFromUri(uri: android.net.Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "kidy_wallpapers").apply { if (!exists()) mkdirs() }
            val outFile = File(dir, "custom_wallpaper_${System.currentTimeMillis()}.jpg")
            // Clean up older custom wallpaper files
            dir.listFiles()?.forEach { old -> if (old.isFile) old.delete() }

            val options = android.graphics.BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            context.contentResolver.openInputStream(uri)?.use {
                android.graphics.BitmapFactory.decodeStream(it, null, options)
            }
            val maxDim = maxOf(options.outWidth, options.outHeight).coerceAtLeast(1)
            val sampleSize = (maxDim / 1920).coerceAtLeast(1)
            val decodeOptions = android.graphics.BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }
            val bitmap = context.contentResolver.openInputStream(uri)?.use {
                android.graphics.BitmapFactory.decodeStream(it, null, decodeOptions)
            } ?: return@withContext false

            FileOutputStream(outFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            bitmap.recycle()
            preferences.setCustomWallpaperPath(outFile.absolutePath)
            true
        }.getOrDefault(false)
    }

    suspend fun setDailyLimit(enabled: Boolean, minutes: Int) =
        preferences.setDailyLimit(enabled, minutes)

    suspend fun savePin(pin: String) = preferences.savePin(pin)
    fun verifyPin(pin: String, settings: KidySettings): Boolean = preferences.verifyPin(pin, settings)

    suspend fun addMusicUris(uris: List<String>) = preferences.addMusicUris(uris)
    suspend fun removeMusicUri(uri: String) = preferences.removeMusicUri(uri)

    suspend fun addOrUpdateAllowedApp(packageName: String, appName: String, isGame: Boolean) {
        dao.upsertAllowedApp(
            AllowedAppEntity(
                packageName = packageName,
                appName = appName,
                isGame = isGame
            )
        )
    }

    suspend fun removeAllowedApp(packageName: String) {
        dao.deleteAllowedApp(packageName)
    }

    suspend fun addAllowedWebsite(title: String, rawUrl: String): Boolean {
        val normalized = normalizeUrl(rawUrl) ?: return false
        val cleanTitle = title.trim().ifBlank {
            android.net.Uri.parse(normalized).host ?: normalized
        }
        dao.insertWebsite(AllowedWebsiteEntity(title = cleanTitle, url = normalized))
        return true
    }

    suspend fun removeAllowedWebsite(id: Int) {
        dao.deleteWebsite(id)
    }

    fun normalizeUrl(input: String): String? {
        val trimmed = input.trim()
        if (trimmed.isBlank()) return null
        val withScheme = if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            trimmed
        } else {
            "https://$trimmed"
        }
        val uri = android.net.Uri.parse(withScheme)
        val scheme = uri.scheme?.lowercase(Locale.US)
        val host = uri.host
        if ((scheme != "https" && scheme != "http") || host.isNullOrBlank() || !host.contains('.')) {
            return null
        }
        return uri.toString()
    }

    /**
     * Queries all real installed launchable apps (excluding KIDY itself) and automatically
     * prunes any previously allowed app that was uninstalled from the device.
     */
    suspend fun loadInstalledAppsAndPrune(): List<InstalledAppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(mainIntent, 0)
        }

        val uniqueByPackage = linkedMapOf<String, InstalledAppInfo>()
        for (ri in resolved) {
            val pkg = ri.activityInfo?.packageName ?: continue
            if (pkg == context.packageName) continue
            if (!uniqueByPackage.containsKey(pkg)) {
                val label = ri.loadLabel(pm)?.toString()?.ifBlank { pkg } ?: pkg
                val icon = runCatching { ri.loadIcon(pm) }.getOrNull()
                uniqueByPackage[pkg] = InstalledAppInfo(
                    packageName = pkg,
                    appName = label,
                    icon = icon
                )
            }
        }

        // Prune uninstalled apps from Room allowed_apps automatically
        val installedSet = uniqueByPackage.keys
        val savedAllowed = dao.getAllAllowedAppsSync()
        for (saved in savedAllowed) {
            if (saved.packageName !in installedSet && !isPackageInstalled(saved.packageName)) {
                dao.deleteAllowedApp(saved.packageName)
            }
        }

        uniqueByPackage.values.sortedBy { it.appName.lowercase(Locale.getDefault()) }
    }

    suspend fun pruneUninstalledAllowedApps() = withContext(Dispatchers.IO) {
        val savedAllowed = dao.getAllAllowedAppsSync()
        for (saved in savedAllowed) {
            if (!isPackageInstalled(saved.packageName)) {
                dao.deleteAllowedApp(saved.packageName)
            }
        }
    }

    fun isPackageInstalled(packageName: String): Boolean {
        return runCatching {
            val pm = context.packageManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, 0)
            }
            pm.getLaunchIntentForPackage(packageName) != null
        }.getOrDefault(false)
    }

    fun loadAppIcon(packageName: String): Drawable? {
        return runCatching {
            context.packageManager.getApplicationIcon(packageName)
        }.getOrNull()
    }

    fun launchExternalApp(packageName: String): Boolean {
        return runCatching {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName)
                ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun isDefaultLauncher(): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val res = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.resolveActivity(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return res?.activityInfo?.packageName == context.packageName
    }

    fun getOtherHomeLaunchers(): List<LauncherChoiceInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val list = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }
        return list.mapNotNull { ri ->
            val ai = ri.activityInfo ?: return@mapNotNull null
            if (ai.packageName == context.packageName) return@mapNotNull null
            LauncherChoiceInfo(
                packageName = ai.packageName,
                activityName = ai.name,
                label = ri.loadLabel(pm)?.toString() ?: ai.packageName
            )
        }
    }

    fun buildRequestDefaultHomeIntent(): Intent {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            }
        }
        return Intent(Settings.ACTION_HOME_SETTINGS)
    }

    fun buildOpenHomeSettingsIntent(): Intent {
        return Intent(Settings.ACTION_HOME_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    // --- Kid Media Storage (Zero broad storage permissions needed) ---

    fun getPhotosDir(): File {
        return File(context.filesDir, "kidy_photos").apply { if (!exists()) mkdirs() }
    }

    fun getDrawingsDir(): File {
        return File(context.filesDir, "kidy_drawings").apply { if (!exists()) mkdirs() }
    }

    suspend fun listPhotos(): List<File> = withContext(Dispatchers.IO) {
        getPhotosDir().listFiles()
            ?.filter { it.isFile && (it.name.endsWith(".jpg", true) || it.name.endsWith(".png", true)) }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    suspend fun listDrawings(): List<File> = withContext(Dispatchers.IO) {
        getDrawingsDir().listFiles()
            ?.filter { it.isFile && it.name.endsWith(".png", true) }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    suspend fun saveDrawingBitmap(bitmap: Bitmap): File? = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(getDrawingsDir(), "kidy_art_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            // Also save a copy to Pictures/KIDY via MediaStore on API 29+ (no permissions required!)
            exportBitmapToMediaStore(bitmap, "KIDY_Drawing_${System.currentTimeMillis()}.png", "image/png")
            file
        }.getOrNull()
    }

    suspend fun copyPhotoToMediaStoreIfSupported(file: File) = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return@withContext
        runCatching {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, file.name)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/KIDY")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return@runCatching
            resolver.openOutputStream(uri)?.use { out ->
                file.inputStream().use { input -> input.copyTo(out) }
            }
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
    }

    private fun exportBitmapToMediaStore(bitmap: Bitmap, displayName: String, mimeType: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        runCatching {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                put(MediaStore.Images.Media.MIME_TYPE, mimeType)
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/KIDY")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
    }
}
