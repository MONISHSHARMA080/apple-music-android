package com.applemusic.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.applemusic.android.core.auth.MusicAuthRepository
import com.applemusic.android.core.data.MusicCatalogRepository
import com.applemusic.android.core.data.UserPreferencesRepository
import com.applemusic.android.core.designsystem.theme.AppleMusicTheme
import com.applemusic.android.core.model.LiquidGlassAppearance
import com.applemusic.android.core.model.UiThemeStyle
import com.applemusic.android.core.playback.PlaybackController
import com.applemusic.android.ui.AppleMusicAppShell
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var playbackController: PlaybackController

    @Inject
    lateinit var authRepository: MusicAuthRepository

    @Inject
    lateinit var catalogRepository: MusicCatalogRepository

    @Inject
    lateinit var preferencesRepository: UserPreferencesRepository

    private val signInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        lifecycleScope.launch {
            authRepository.handleSignInResult(result.data)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeStyle by preferencesRepository.uiThemeStyle
                .collectAsStateWithLifecycle(initialValue = UiThemeStyle.LiquidGlass)
            val glassAppearance by preferencesRepository.liquidGlassAppearance
                .collectAsStateWithLifecycle(initialValue = LiquidGlassAppearance.Clear)
            val reduceMotion by preferencesRepository.reduceMotionEnabled
                .collectAsStateWithLifecycle(initialValue = false)

            AppleMusicTheme(
                themeStyle = themeStyle,
                glassAppearance = glassAppearance,
                reduceMotion = reduceMotion,
            ) {
                AppleMusicAppShell(
                    playbackController = playbackController,
                    catalogRepository = catalogRepository,
                    preferencesRepository = preferencesRepository,
                    onLaunchSignIn = {
                        authRepository.createSignInIntent()?.let(signInLauncher::launch)
                    },
                )
            }
        }
    }
}
