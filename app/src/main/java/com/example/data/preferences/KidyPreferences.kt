package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.R
import com.example.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom

private val Context.kidyDataStore: DataStore<Preferences> by preferencesDataStore(name = "kidy_settings")

enum class KidyWallpaper(val id: String, val drawableRes: Int) {
    SKY_KINGDOM("sky_kingdom", R.drawable.img_wallpaper_sky_kingdom_1796466162022),
    SPACE_DREAM("space_dream", R.drawable.img_wallpaper_space_dream_1796466162927),
    CANDY_MEADOW("candy_meadow", R.drawable.img_wallpaper_candy_meadow_1796466162096),
    OCEAN_COVE("ocean_cove", R.drawable.img_wallpaper_ocean_cove_1796466163129);

    companion object {
        fun fromId(id: String): KidyWallpaper =
            entries.firstOrNull { it.id == id } ?: SKY_KINGDOM
    }
}

enum class KidyIconShape(val id: String) {
    SQUIRCLE("squircle"),
    CIRCLE("circle"),
    ROUNDED("rounded");

    companion object {
        fun fromId(id: String): KidyIconShape =
            entries.firstOrNull { it.id == id } ?: SQUIRCLE
    }
}

enum class KidyAccentTheme(val id: String, val primaryHex: Long, val softHex: Long) {
    SKY_BLUE("sky_blue", 0xFF0284C7, 0xFFE0F2FE),
    LAVENDER("lavender", 0xFF7C3AED, 0xFFEDE9FE),
    SUNNY_GOLD("sunny_gold", 0xFFF59E0B, 0xFFFEF3C7),
    MINT_FRESH("mint_fresh", 0xFF059669, 0xFFD1FAE5);

    companion object {
        fun fromId(id: String): KidyAccentTheme =
            entries.firstOrNull { it.id == id } ?: SKY_BLUE
    }
}

enum class KidyBodyColor(
    val id: String,
    val lightHex: Long,
    val mainHex: Long,
    val darkHex: Long,
    val outlineHex: Long,
    val bellyHex: Long
) {
    SKY_BLUE("sky_blue", 0xFF7DD3FC, 0xFF38BDF8, 0xFF0EA5E9, 0xFF0369A1, 0xFFE0F2FE),
    MINT_GREEN("mint_green", 0xFF6EE7B7, 0xFF34D399, 0xFF10B981, 0xFF047857, 0xFFD1FAE5),
    LAVENDER("lavender", 0xFFD8B4FE, 0xFFA78BFA, 0xFF8B5CF6, 0xFF6D28D9, 0xFFF3E8FF),
    CORAL_PINK("coral_pink", 0xFFFDA4AF, 0xFFFF6B8B, 0xFFF43F5E, 0xFFBE123C, 0xFFFFE4E6),
    SUNNY_YELLOW("sunny_yellow", 0xFFFEF08A, 0xFFFFD54F, 0xFFF59E0B, 0xFFB45309, 0xFFFEF9C3),
    PEACH_ORANGE("peach_orange", 0xFFFDBA74, 0xFFFF9F68, 0xFFF97316, 0xFFC2410C, 0xFFFFEDD5);

    companion object {
        fun fromId(id: String): KidyBodyColor =
            entries.firstOrNull { it.id == id } ?: SKY_BLUE
    }
}

enum class KidyEyeStyle(val id: String) {
    CLASSIC("classic"),
    WINK("wink"),
    STARRY("starry"),
    HAPPY_ARCS("happy_arcs"),
    COOL_SHADES("cool_shades");

    companion object {
        fun fromId(id: String): KidyEyeStyle =
            entries.firstOrNull { it.id == id } ?: CLASSIC
    }
}

enum class KidyOutfit(val id: String) {
    CLASSIC_STAR("classic_star"),
    SUPERHERO("superhero"),
    ASTRONAUT("astronaut"),
    ROYAL("royal"),
    DAPPER("dapper"),
    FLOWER_CHILD("flower_child");

    companion object {
        fun fromId(id: String): KidyOutfit =
            entries.firstOrNull { it.id == id } ?: CLASSIC_STAR
    }
}

data class KidyCharacterConfig(
    val bodyColor: KidyBodyColor = KidyBodyColor.SKY_BLUE,
    val eyeStyle: KidyEyeStyle = KidyEyeStyle.CLASSIC,
    val outfit: KidyOutfit = KidyOutfit.CLASSIC_STAR
)

data class KidyPetState(
    val hunger: Float = 74f,
    val funScore: Float = 70f,
    val sleepScore: Float = 76f,
    val hygiene: Float = 72f,
    val isSleeping: Boolean = false,
    val currentRoomId: String = "KITCHEN",
    val lastUpdatedMillis: Long = 0L
) {
    val isTired: Boolean get() = sleepScore < 20f

    fun withElapsedTime(nowMillis: Long): KidyPetState {
        if (lastUpdatedMillis <= 0L || nowMillis <= lastUpdatedMillis) {
            return copy(lastUpdatedMillis = nowMillis)
        }
        val elapsedSec = ((nowMillis - lastUpdatedMillis).coerceAtMost(48L * 3600L * 1000L)) / 1000f
        if (elapsedSec < 1f) return this

        val sleepRatePerSec = 100f / 900f // 15 minutes (900 seconds) from 0 to 100

        return if (isSleeping) {
            val secToFull = ((100f - sleepScore).coerceAtLeast(0f)) / sleepRatePerSec
            if (elapsedSec <= secToFull) {
                copy(
                    hunger = (hunger - elapsedSec * 0.008f).coerceIn(0f, 100f),
                    funScore = (funScore - elapsedSec * 0.005f).coerceIn(0f, 100f),
                    sleepScore = (sleepScore + elapsedSec * sleepRatePerSec).coerceIn(0f, 100f),
                    hygiene = (hygiene - elapsedSec * 0.005f).coerceIn(0f, 100f),
                    isSleeping = true,
                    lastUpdatedMillis = nowMillis
                )
            } else {
                // Finished 15-min sleep cycle, then stayed awake & away for remainingSec
                val remainingSec = elapsedSec - secToFull
                val afterWakeHunger = (hunger - secToFull * 0.008f).coerceIn(0f, 100f)
                val afterWakeFun = (funScore - secToFull * 0.005f).coerceIn(0f, 100f)
                val afterWakeHygiene = (hygiene - secToFull * 0.005f).coerceIn(0f, 100f)
                copy(
                    hunger = (afterWakeHunger - remainingSec * 0.022f).coerceIn(0f, 100f),
                    funScore = (afterWakeFun - remainingSec * 0.020f).coerceIn(0f, 100f),
                    sleepScore = (100f - remainingSec * 0.016f).coerceIn(0f, 100f),
                    hygiene = (afterWakeHygiene - remainingSec * 0.015f).coerceIn(0f, 100f),
                    isSleeping = false,
                    lastUpdatedMillis = nowMillis
                )
            }
        } else {
            // Gradual realistic decay across all 4 health stats when awake or away from the game
            copy(
                hunger = (hunger - elapsedSec * 0.022f).coerceIn(0f, 100f),
                funScore = (funScore - elapsedSec * 0.020f).coerceIn(0f, 100f),
                sleepScore = (sleepScore - elapsedSec * 0.016f).coerceIn(0f, 100f),
                hygiene = (hygiene - elapsedSec * 0.015f).coerceIn(0f, 100f),
                lastUpdatedMillis = nowMillis
            )
        }
    }
}

data class KidySettings(
    val childName: String = "",
    val language: AppLanguage = AppLanguage.ARABIC,
    val wallpaper: KidyWallpaper = KidyWallpaper.SKY_KINGDOM,
    val customWallpaperPath: String = "",
    val gridColumns: Int = 3,
    val iconShape: KidyIconShape = KidyIconShape.SQUIRCLE,
    val accentTheme: KidyAccentTheme = KidyAccentTheme.SKY_BLUE,
    val showClockWidget: Boolean = true,
    val showKidyMascotBanner: Boolean = true,
    val allowChildWallpaperChange: Boolean = true,
    val playfulSoundsEnabled: Boolean = true,
    val characterConfig: KidyCharacterConfig = KidyCharacterConfig(),
    val hasPinSet: Boolean = false,
    val pinHash: String = "",
    val pinSalt: String = "",
    val dailyLimitEnabled: Boolean = false,
    val dailyLimitMinutes: Int = 60,
    val musicUris: List<String> = emptyList()
)

class KidyPreferences(private val context: Context) {

    private object Keys {
        val CHILD_NAME = stringPreferencesKey("child_name")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val WALLPAPER_ID = stringPreferencesKey("wallpaper_id")
        val CUSTOM_WALLPAPER_PATH = stringPreferencesKey("custom_wallpaper_path")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val ACCENT_THEME = stringPreferencesKey("accent_theme")
        val SHOW_CLOCK = booleanPreferencesKey("show_clock")
        val SHOW_MASCOT_BANNER = booleanPreferencesKey("show_mascot_banner")
        val ALLOW_CHILD_WALLPAPER = booleanPreferencesKey("allow_child_wallpaper")
        val PLAYFUL_SOUNDS = booleanPreferencesKey("playful_sounds")
        val CHAR_BODY_COLOR = stringPreferencesKey("char_body_color")
        val CHAR_EYE_STYLE = stringPreferencesKey("char_eye_style")
        val CHAR_OUTFIT = stringPreferencesKey("char_outfit")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val DAILY_LIMIT_ENABLED = booleanPreferencesKey("daily_limit_enabled")
        val DAILY_LIMIT_MINUTES = intPreferencesKey("daily_limit_minutes")
        val MUSIC_URIS = stringSetPreferencesKey("music_uris")
        val PET_HUNGER = floatPreferencesKey("pet_hunger")
        val PET_FUN = floatPreferencesKey("pet_fun")
        val PET_SLEEP = floatPreferencesKey("pet_sleep")
        val PET_HYGIENE = floatPreferencesKey("pet_hygiene")
        val PET_SLEEPING = booleanPreferencesKey("pet_sleeping")
        val PET_ROOM = stringPreferencesKey("pet_room")
        val PET_LAST_UPDATED = longPreferencesKey("pet_last_updated")
    }

    val petStateFlow: Flow<KidyPetState> = context.kidyDataStore.data.map { prefs ->
        val raw = KidyPetState(
            hunger = (prefs[Keys.PET_HUNGER] ?: 74f).coerceIn(0f, 100f),
            funScore = (prefs[Keys.PET_FUN] ?: 70f).coerceIn(0f, 100f),
            sleepScore = (prefs[Keys.PET_SLEEP] ?: 76f).coerceIn(0f, 100f),
            hygiene = (prefs[Keys.PET_HYGIENE] ?: 72f).coerceIn(0f, 100f),
            isSleeping = prefs[Keys.PET_SLEEPING] ?: false,
            currentRoomId = prefs[Keys.PET_ROOM] ?: "KITCHEN",
            lastUpdatedMillis = prefs[Keys.PET_LAST_UPDATED] ?: 0L
        )
        raw.withElapsedTime(System.currentTimeMillis())
    }

    val settingsFlow: Flow<KidySettings> = context.kidyDataStore.data.map { prefs ->
        val pinHash = prefs[Keys.PIN_HASH].orEmpty()
        val pinSalt = prefs[Keys.PIN_SALT].orEmpty()
        KidySettings(
            childName = prefs[Keys.CHILD_NAME].orEmpty(),
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE] ?: AppLanguage.ARABIC.code),
            wallpaper = KidyWallpaper.fromId(prefs[Keys.WALLPAPER_ID] ?: KidyWallpaper.SKY_KINGDOM.id),
            customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER_PATH].orEmpty(),
            gridColumns = (prefs[Keys.GRID_COLUMNS] ?: 3).coerceIn(3, 4),
            iconShape = KidyIconShape.fromId(prefs[Keys.ICON_SHAPE] ?: KidyIconShape.SQUIRCLE.id),
            accentTheme = KidyAccentTheme.fromId(prefs[Keys.ACCENT_THEME] ?: KidyAccentTheme.SKY_BLUE.id),
            showClockWidget = prefs[Keys.SHOW_CLOCK] ?: true,
            showKidyMascotBanner = prefs[Keys.SHOW_MASCOT_BANNER] ?: true,
            allowChildWallpaperChange = prefs[Keys.ALLOW_CHILD_WALLPAPER] ?: true,
            playfulSoundsEnabled = prefs[Keys.PLAYFUL_SOUNDS] ?: true,
            characterConfig = KidyCharacterConfig(
                bodyColor = KidyBodyColor.fromId(prefs[Keys.CHAR_BODY_COLOR] ?: KidyBodyColor.SKY_BLUE.id),
                eyeStyle = KidyEyeStyle.fromId(prefs[Keys.CHAR_EYE_STYLE] ?: KidyEyeStyle.CLASSIC.id),
                outfit = KidyOutfit.fromId(prefs[Keys.CHAR_OUTFIT] ?: KidyOutfit.CLASSIC_STAR.id)
            ),
            hasPinSet = pinHash.isNotBlank() && pinSalt.isNotBlank(),
            pinHash = pinHash,
            pinSalt = pinSalt,
            dailyLimitEnabled = prefs[Keys.DAILY_LIMIT_ENABLED] ?: false,
            dailyLimitMinutes = prefs[Keys.DAILY_LIMIT_MINUTES] ?: 60,
            musicUris = prefs[Keys.MUSIC_URIS]?.toList()?.sorted() ?: emptyList()
        )
    }

    suspend fun savePetState(state: KidyPetState) {
        context.kidyDataStore.edit { prefs ->
            prefs[Keys.PET_HUNGER] = state.hunger.coerceIn(0f, 100f)
            prefs[Keys.PET_FUN] = state.funScore.coerceIn(0f, 100f)
            prefs[Keys.PET_SLEEP] = state.sleepScore.coerceIn(0f, 100f)
            prefs[Keys.PET_HYGIENE] = state.hygiene.coerceIn(0f, 100f)
            prefs[Keys.PET_SLEEPING] = state.isSleeping
            prefs[Keys.PET_ROOM] = state.currentRoomId
            prefs[Keys.PET_LAST_UPDATED] = if (state.lastUpdatedMillis > 0L) state.lastUpdatedMillis else System.currentTimeMillis()
        }
    }

    suspend fun setChildName(name: String) {
        context.kidyDataStore.edit { it[Keys.CHILD_NAME] = name.trim() }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.kidyDataStore.edit { it[Keys.LANGUAGE_CODE] = language.code }
    }

    suspend fun setWallpaper(wallpaper: KidyWallpaper) {
        context.kidyDataStore.edit {
            it[Keys.WALLPAPER_ID] = wallpaper.id
            it[Keys.CUSTOM_WALLPAPER_PATH] = ""
        }
    }

    suspend fun setCustomWallpaperPath(path: String) {
        context.kidyDataStore.edit {
            it[Keys.CUSTOM_WALLPAPER_PATH] = path
        }
    }

    suspend fun setGridColumns(columns: Int) {
        context.kidyDataStore.edit { it[Keys.GRID_COLUMNS] = columns.coerceIn(3, 4) }
    }

    suspend fun setIconShape(shape: KidyIconShape) {
        context.kidyDataStore.edit { it[Keys.ICON_SHAPE] = shape.id }
    }

    suspend fun setAccentTheme(theme: KidyAccentTheme) {
        context.kidyDataStore.edit { it[Keys.ACCENT_THEME] = theme.id }
    }

    suspend fun setShowClockWidget(show: Boolean) {
        context.kidyDataStore.edit { it[Keys.SHOW_CLOCK] = show }
    }

    suspend fun setShowKidyMascotBanner(show: Boolean) {
        context.kidyDataStore.edit { it[Keys.SHOW_MASCOT_BANNER] = show }
    }

    suspend fun setAllowChildWallpaperChange(allow: Boolean) {
        context.kidyDataStore.edit { it[Keys.ALLOW_CHILD_WALLPAPER] = allow }
    }

    suspend fun setPlayfulSoundsEnabled(enabled: Boolean) {
        context.kidyDataStore.edit { it[Keys.PLAYFUL_SOUNDS] = enabled }
    }

    suspend fun setCharacterConfig(config: KidyCharacterConfig) {
        context.kidyDataStore.edit {
            it[Keys.CHAR_BODY_COLOR] = config.bodyColor.id
            it[Keys.CHAR_EYE_STYLE] = config.eyeStyle.id
            it[Keys.CHAR_OUTFIT] = config.outfit.id
        }
    }

    suspend fun setDailyLimit(enabled: Boolean, minutes: Int) {
        context.kidyDataStore.edit {
            it[Keys.DAILY_LIMIT_ENABLED] = enabled
            it[Keys.DAILY_LIMIT_MINUTES] = minutes.coerceIn(5, 360)
        }
    }

    suspend fun addMusicUris(newUris: List<String>) {
        context.kidyDataStore.edit { prefs ->
            val current = prefs[Keys.MUSIC_URIS]?.toMutableSet() ?: mutableSetOf()
            current.addAll(newUris)
            prefs[Keys.MUSIC_URIS] = current
        }
    }

    suspend fun removeMusicUri(uri: String) {
        context.kidyDataStore.edit { prefs ->
            val current = prefs[Keys.MUSIC_URIS]?.toMutableSet() ?: mutableSetOf()
            current.remove(uri)
            prefs[Keys.MUSIC_URIS] = current
        }
    }

    suspend fun savePin(pin: String) {
        val saltBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltHex = saltBytes.joinToString("") { "%02x".format(it) }
        val hash = hashPin(pin, saltHex)
        context.kidyDataStore.edit {
            it[Keys.PIN_SALT] = saltHex
            it[Keys.PIN_HASH] = hash
        }
    }

    fun verifyPin(pin: String, settings: KidySettings): Boolean {
        if (!settings.hasPinSet) return false
        return hashPin(pin, settings.pinSalt) == settings.pinHash
    }

    private fun hashPin(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$salt:$pin".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
