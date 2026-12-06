package com.applemusic.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.applemusic.android.core.designsystem.theme.AppleMusicTheme
import com.applemusic.android.core.playback.PlaybackController
import com.applemusic.android.ui.AppleMusicAppShell
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var playbackController: PlaybackController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppleMusicTheme {
                AppleMusicAppShell(playbackController = playbackController)
            }
        }
    }
}
