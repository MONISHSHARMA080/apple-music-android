package com.applemusic.android.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.applemusic.android.core.model.AudioQuality
import com.applemusic.android.core.model.LiquidGlassAppearance
import com.applemusic.android.core.model.LiquidGlassConfig
import com.applemusic.android.core.model.UiThemeStyle
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "apple_music_user_prefs",
)

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val uiThemeStyle: Flow<UiThemeStyle> = context.userPrefsDataStore.data.map { prefs ->
        val raw = prefs[KEY_THEME_STYLE]
        runCatching { raw?.let(UiThemeStyle::valueOf) }.getOrNull() ?: UiThemeStyle.LiquidGlass
    }

    val liquidGlassAppearance: Flow<LiquidGlassAppearance> = context.userPrefsDataStore.data.map { prefs ->
        val raw = prefs[KEY_GLASS_APPEARANCE]
        runCatching { raw?.let(LiquidGlassAppearance::valueOf) }.getOrNull() ?: LiquidGlassAppearance.Clear
    }

    /** iOS 27 continuous Liquid Glass transparency level: 0f = Ultra Clear, 0.5f = Default, 1f = Tinted. */
    val liquidGlassTintLevel: Flow<Float> = context.userPrefsDataStore.data.map { prefs ->
        prefs[KEY_GLASS_TINT_LEVEL] ?: when (prefs[KEY_GLASS_APPEARANCE]) {
            LiquidGlassAppearance.Tinted.name -> 0.85f
            else -> 0.5f
        }
    }

    val reduceTransparencyEnabled: Flow<Boolean> = context.userPrefsDataStore.data.map { prefs ->
        prefs[KEY_REDUCE_TRANSPARENCY] ?: false
    }

    val increaseContrastEnabled: Flow<Boolean> = context.userPrefsDataStore.data.map { prefs ->
        prefs[KEY_INCREASE_CONTRAST] ?: false
    }

    val liquidGlassConfig: Flow<LiquidGlassConfig> = context.userPrefsDataStore.data.map { prefs ->
        val tint = prefs[KEY_GLASS_TINT_LEVEL] ?: when (prefs[KEY_GLASS_APPEARANCE]) {
            LiquidGlassAppearance.Tinted.name -> 0.85f
            else -> 0.5f
        }
        LiquidGlassConfig(
            tintLevel = tint.coerceIn(0f, 1f),
            reduceTransparency = prefs[KEY_REDUCE_TRANSPARENCY] ?: false,
            increaseContrast = prefs[KEY_INCREASE_CONTRAST] ?: false,
            reduceMotion = prefs[KEY_REDUCE_MOTION] ?: false,
        )
    }

    val preferredAudioQuality: Flow<AudioQuality> = context.userPrefsDataStore.data.map { prefs ->
        val raw = prefs[KEY_AUDIO_QUALITY]
        runCatching { raw?.let(AudioQuality::valueOf) }.getOrNull() ?: AudioQuality.Lossless
    }

    val soundCheckEnabled: Flow<Boolean> = context.userPrefsDataStore.data.map { prefs ->
        prefs[KEY_SOUND_CHECK] ?: true
    }

    val animatedArtworkEnabled: Flow<Boolean> = context.userPrefsDataStore.data.map { prefs ->
        prefs[KEY_ANIMATED_ART] ?: true
    }

    val reduceMotionEnabled: Flow<Boolean> = context.userPrefsDataStore.data.map { prefs ->
        prefs[KEY_REDUCE_MOTION] ?: false
    }

    val pinnedIds: Flow<Set<String>> = context.userPrefsDataStore.data.map { prefs ->
        prefs[KEY_PINNED_IDS] ?: DEFAULT_PINNED_IDS
    }

    val favoriteIds: Flow<Set<String>> = context.userPrefsDataStore.data.map { prefs ->
        prefs[KEY_FAVORITE_IDS] ?: emptySet()
    }

    suspend fun setUiThemeStyle(style: UiThemeStyle) {
        context.userPrefsDataStore.edit { it[KEY_THEME_STYLE] = style.name }
    }

    suspend fun setLiquidGlassAppearance(appearance: LiquidGlassAppearance) {
        context.userPrefsDataStore.edit {
            it[KEY_GLASS_APPEARANCE] = appearance.name
            it[KEY_GLASS_TINT_LEVEL] = if (appearance == LiquidGlassAppearance.Tinted) 0.85f else 0.2f
        }
    }

    suspend fun setLiquidGlassTintLevel(level: Float) {
        val clamped = level.coerceIn(0f, 1f)
        context.userPrefsDataStore.edit {
            it[KEY_GLASS_TINT_LEVEL] = clamped
            it[KEY_GLASS_APPEARANCE] = if (clamped >= 0.65f) {
                LiquidGlassAppearance.Tinted.name
            } else {
                LiquidGlassAppearance.Clear.name
            }
        }
    }

    suspend fun setReduceTransparencyEnabled(enabled: Boolean) {
        context.userPrefsDataStore.edit { it[KEY_REDUCE_TRANSPARENCY] = enabled }
    }

    suspend fun setIncreaseContrastEnabled(enabled: Boolean) {
        context.userPrefsDataStore.edit { it[KEY_INCREASE_CONTRAST] = enabled }
    }

    suspend fun setPreferredAudioQuality(quality: AudioQuality) {
        context.userPrefsDataStore.edit { it[KEY_AUDIO_QUALITY] = quality.name }
    }

    suspend fun setSoundCheckEnabled(enabled: Boolean) {
        context.userPrefsDataStore.edit { it[KEY_SOUND_CHECK] = enabled }
    }

    suspend fun setAnimatedArtworkEnabled(enabled: Boolean) {
        context.userPrefsDataStore.edit { it[KEY_ANIMATED_ART] = enabled }
    }

    suspend fun setReduceMotionEnabled(enabled: Boolean) {
        context.userPrefsDataStore.edit { it[KEY_REDUCE_MOTION] = enabled }
    }

    suspend fun togglePin(itemId: String) {
        context.userPrefsDataStore.edit { prefs ->
            val current = prefs[KEY_PINNED_IDS] ?: DEFAULT_PINNED_IDS
            prefs[KEY_PINNED_IDS] = if (itemId in current) current - itemId else current + itemId
        }
    }

    suspend fun toggleFavorite(itemId: String) {
        context.userPrefsDataStore.edit { prefs ->
            val current = prefs[KEY_FAVORITE_IDS] ?: emptySet()
            prefs[KEY_FAVORITE_IDS] = if (itemId in current) current - itemId else current + itemId
        }
    }

    private companion object {
        val KEY_THEME_STYLE = stringPreferencesKey("ui_theme_style")
        val KEY_GLASS_APPEARANCE = stringPreferencesKey("liquid_glass_appearance")
        val KEY_GLASS_TINT_LEVEL = floatPreferencesKey("liquid_glass_tint_level")
        val KEY_REDUCE_TRANSPARENCY = booleanPreferencesKey("reduce_transparency_enabled")
        val KEY_INCREASE_CONTRAST = booleanPreferencesKey("increase_contrast_enabled")
        val KEY_AUDIO_QUALITY = stringPreferencesKey("audio_quality")
        val KEY_SOUND_CHECK = booleanPreferencesKey("sound_check_enabled")
        val KEY_ANIMATED_ART = booleanPreferencesKey("animated_artwork_enabled")
        val KEY_REDUCE_MOTION = booleanPreferencesKey("reduce_motion_enabled")
        val KEY_PINNED_IDS = stringSetPreferencesKey("pinned_library_ids")
        val KEY_FAVORITE_IDS = stringSetPreferencesKey("favorite_item_ids")
        val DEFAULT_PINNED_IDS = setOf("m0", "m1", "m2")
    }
}
