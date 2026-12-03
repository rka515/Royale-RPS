package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AnimationIntensity
import com.example.model.AvatarOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.royaleDataStore: DataStore<Preferences> by preferencesDataStore(name = "royale_prefs")

data class UserSettings(
    val nickname: String = "Challenger",
    val avatar: AvatarOption = AvatarOption.CROWN_ACE,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val sfxVolume: Float = 0.85f,
    val musicVolume: Float = 0.45f,
    val hapticsEnabled: Boolean = true,
    val animationIntensity: AnimationIntensity = AnimationIntensity.NORMAL,
    val darkTheme: Boolean = true
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val NICKNAME = stringPreferencesKey("nickname")
        val AVATAR_ID = stringPreferencesKey("avatar_id")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val ANIMATION_INTENSITY = stringPreferencesKey("animation_intensity")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
    }

    val settingsFlow: Flow<UserSettings> = context.royaleDataStore.data.map { prefs ->
        val intensityName = prefs[Keys.ANIMATION_INTENSITY] ?: AnimationIntensity.NORMAL.name
        val intensity = AnimationIntensity.entries.firstOrNull { it.name == intensityName }
            ?: AnimationIntensity.NORMAL
        UserSettings(
            nickname = prefs[Keys.NICKNAME]?.takeIf { it.isNotBlank() } ?: "Challenger",
            avatar = AvatarOption.fromId(prefs[Keys.AVATAR_ID] ?: AvatarOption.CROWN_ACE.id),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            sfxVolume = (prefs[Keys.SFX_VOLUME] ?: 0.85f).coerceIn(0f, 1f),
            musicVolume = (prefs[Keys.MUSIC_VOLUME] ?: 0.45f).coerceIn(0f, 1f),
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            animationIntensity = intensity,
            darkTheme = prefs[Keys.DARK_THEME] ?: true
        )
    }

    suspend fun updateNickname(nickname: String) {
        val cleaned = nickname.trim().take(18).ifBlank { "Challenger" }
        context.royaleDataStore.edit { it[Keys.NICKNAME] = cleaned }
    }

    suspend fun updateAvatar(avatar: AvatarOption) {
        context.royaleDataStore.edit { it[Keys.AVATAR_ID] = avatar.id }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.royaleDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.royaleDataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun setSfxVolume(volume: Float) {
        context.royaleDataStore.edit { it[Keys.SFX_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setMusicVolume(volume: Float) {
        context.royaleDataStore.edit { it[Keys.MUSIC_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.royaleDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setAnimationIntensity(intensity: AnimationIntensity) {
        context.royaleDataStore.edit { it[Keys.ANIMATION_INTENSITY] = intensity.name }
    }

    suspend fun setDarkTheme(dark: Boolean) {
        context.royaleDataStore.edit { it[Keys.DARK_THEME] = dark }
    }
}
