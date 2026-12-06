package com.applemusic.android.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.applemusic.android.core.model.AudioQuality
import com.applemusic.android.core.model.LiquidGlassAppearance
import com.applemusic.android.core.model.UiThemeStyle
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "apple_music_preferences",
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

    val preferredAudioQuality: Flow<AudioQuality> = context.userPrefsDataStore.data.map { prefs ->
        val raw = prefs[KEY_AUDIO_QUALITY]
        runCatching { raw?.let(AudioQuality::valueOf) }.getOrNull() ?: AudioQuality.Lossless
    }

    suspend fun setUiThemeStyle(style: UiThemeStyle) {
        context.userPrefsDataStore.edit { it[KEY_THEME_STYLE] = style.name }
    }

    suspend fun setLiquidGlassAppearance(appearance: LiquidGlassAppearance) {
        context.userPrefsDataStore.edit { it[KEY_GLASS_APPEARANCE] = appearance.name }
    }

    suspend fun setPreferredAudioQuality(quality: AudioQuality) {
        context.userPrefsDataStore.edit { it[KEY_AUDIO_QUALITY] = quality.name }
    }

    private companion object {
        val KEY_THEME_STYLE = stringPreferencesKey("ui_theme_style")
        val KEY_GLASS_APPEARANCE = stringPreferencesKey("liquid_glass_appearance")
        val KEY_AUDIO_QUALITY = stringPreferencesKey("audio_quality")
    }
}
