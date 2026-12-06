package com.applemusic.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import com.applemusic.android.core.auth.MusicAuthRepository
import com.applemusic.android.core.data.MusicCatalogRepository
import com.applemusic.android.core.designsystem.theme.AppleMusicTheme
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
            AppleMusicTheme {
                AppleMusicAppShell(
                    playbackController = playbackController,
                    catalogRepository = catalogRepository,
                    onLaunchSignIn = {
                        authRepository.createSignInIntent()?.let(signInLauncher::launch)
                    },
                )
            }
        }
    }
}
