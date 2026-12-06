package com.applemusic.android.feature.nowplaying

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applemusic.android.core.auth.MusicAuthState
import com.applemusic.android.core.designsystem.components.artworkBrushFor
import com.applemusic.android.core.designsystem.liquid.LiquidGlassCapsuleButton
import com.applemusic.android.core.designsystem.liquid.LiquidGlassSlider
import com.applemusic.android.core.designsystem.liquid.LiquidGlassSurface
import com.applemusic.android.core.model.AudioQuality
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

@Composable
fun AccountSheet(
    onDismiss: () -> Unit,
    onLaunchSignIn: () -> Unit,
    viewModel: AccountViewModel = hiltViewModel(),
) {
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val preferredQuality by viewModel.preferredAudioQuality.collectAsStateWithLifecycle()
    val glassConfig by viewModel.liquidGlassConfig.collectAsStateWithLifecycle()
    val soundCheckEnabled by viewModel.soundCheckEnabled.collectAsStateWithLifecycle()
    val animatedArtEnabled by viewModel.animatedArtworkEnabled.collectAsStateWithLifecycle()
    val backdrop = rememberLayerBackdrop()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 76.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            item {
                val statusLabel = when (val state = authState) {
                    is MusicAuthState.Authorized -> "Apple Music Connected"
                    MusicAuthState.Authorizing -> "Authorizing…"
                    MusicAuthState.SignedOut -> "Not Signed In"
                    is MusicAuthState.Error -> "Error: ${state.message}"
                }
                SettingsCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(artworkBrushFor("profile-avatar")),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Apple Music Account",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (authState is MusicAuthState.Authorized) {
                        LiquidGlassCapsuleButton(
                            backdrop = backdrop,
                            label = "Sign Out",
                            contentColor = MaterialTheme.colorScheme.primary,
                            onClick = viewModel::signOut,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        LiquidGlassCapsuleButton(
                            backdrop = backdrop,
                            label = "Sign In with Apple Music",
                            contentColor = Color.White,
                            tintOverride = MaterialTheme.colorScheme.primary.copy(alpha = 0.88f),
                            onClick = onLaunchSignIn,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // iOS 27 Liquid Glass Continuous Transparency Slider (Ultra Clear -> Default -> Tinted)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsSectionTitle("LIQUID GLASS · iOS 27")
                    SettingsCard {
                        // Live refracting preview pill over vibrant artwork gradient
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(artworkBrushFor("glass-preview")),
                            contentAlignment = Alignment.Center,
                        ) {
                            LiquidGlassSurface(
                                backdrop = backdrop,
                                shape = CircleShape,
                                contentColor = Color.White,
                            ) {
                                Text(
                                    text = when {
                                        glassConfig.reduceTransparency -> "Reduced Transparency"
                                        glassConfig.tintLevel < 0.3f -> "Ultra Clear"
                                        glassConfig.tintLevel > 0.7f -> "Tinted"
                                        else -> "Default Liquid Glass"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        LiquidGlassSlider(
                            value = glassConfig.tintLevel,
                            onValueChange = viewModel::setLiquidGlassTintLevel,
                            activeColor = MaterialTheme.colorScheme.primary,
                            inactiveColor = MaterialTheme.colorScheme.surfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Ultra Clear",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "Default",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "Tinted",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))

                        SettingsToggleRow(
                            title = "Reduce Transparency",
                            subtitle = "Replaces translucent glass with high-legibility surfaces",
                            checked = glassConfig.reduceTransparency,
                            onCheckedChange = viewModel::setReduceTransparencyEnabled,
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        SettingsToggleRow(
                            title = "Increase Contrast",
                            subtitle = "Stronger specular rim & edge separation over bright art",
                            checked = glassConfig.increaseContrast,
                            onCheckedChange = viewModel::setIncreaseContrastEnabled,
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsSectionTitle("AUDIO QUALITY")
                    SettingsCard {
                        AudioQuality.entries.forEachIndexed { index, quality ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.selectAudioQuality(quality) }
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = quality.displayTitle(),
                                        style = MaterialTheme.typography.bodyLarge,
                                    )
                                    Text(
                                        text = quality.displaySubtitle(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (preferredQuality == quality) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            if (index < AudioQuality.entries.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsSectionTitle("PLAYBACK & ACCESSIBILITY")
                    SettingsCard {
                        SettingsToggleRow(
                            title = "Sound Check",
                            subtitle = "Keep playback volume consistent across tracks",
                            checked = soundCheckEnabled,
                            onCheckedChange = viewModel::setSoundCheckEnabled,
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        SettingsToggleRow(
                            title = "Animated Album Art",
                            subtitle = "Full-bleed motion art on Album & Now Playing pages",
                            checked = animatedArtEnabled,
                            onCheckedChange = viewModel::setAnimatedArtworkEnabled,
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        SettingsToggleRow(
                            title = "Reduce Motion",
                            subtitle = "Minimizes spring & refraction animations",
                            checked = glassConfig.reduceMotion,
                            onCheckedChange = viewModel::setReduceMotionEnabled,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Account",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            LiquidGlassSurface(
                backdrop = backdrop,
                shape = CircleShape,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onDismiss),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Done",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 6.dp),
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
            ),
        )
    }
}

private fun AudioQuality.displayTitle(): String = when (this) {
    AudioQuality.HighEfficiency -> "High Efficiency"
    AudioQuality.HighQuality256 -> "High Quality"
    AudioQuality.Lossless -> "Lossless"
    AudioQuality.HiResLossless -> "Hi-Res Lossless"
    AudioQuality.DolbyAtmos -> "Dolby Atmos"
}

private fun AudioQuality.displaySubtitle(): String = when (this) {
    AudioQuality.HighEfficiency -> "HE-AAC · Low data usage"
    AudioQuality.HighQuality256 -> "AAC 256 kbps"
    AudioQuality.Lossless -> "ALAC up to 24-bit / 48 kHz"
    AudioQuality.HiResLossless -> "ALAC up to 24-bit / 192 kHz"
    AudioQuality.DolbyAtmos -> "Spatial Audio when available"
}
