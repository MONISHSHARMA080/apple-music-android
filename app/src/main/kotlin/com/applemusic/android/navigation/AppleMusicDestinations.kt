package com.applemusic.android.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppleMusicDestination : NavKey

@Serializable
sealed interface AppleMusicTab : AppleMusicDestination {
    @Serializable data object Home : AppleMusicTab
    @Serializable data object New : AppleMusicTab
    @Serializable data object Radio : AppleMusicTab
    @Serializable data object Library : AppleMusicTab
    @Serializable data object Search : AppleMusicTab
}

@Serializable
data class MediaDetailRoute(
    val id: String,
    val title: String,
    val subtitle: String,
    val metadata: String,
) : AppleMusicDestination

@Serializable
data class ArtistDetailRoute(
    val artistName: String,
) : AppleMusicDestination

@Serializable
data object ArtistsDirectoryRoute : AppleMusicDestination

data class TopLevelDestination(
    val route: AppleMusicTab,
    val label: String,
    val icon: ImageVector,
)

val AppleMusicPrimaryDestinations = listOf(
    TopLevelDestination(AppleMusicTab.Home, "Home", Icons.Rounded.Home),
    TopLevelDestination(AppleMusicTab.New, "New", Icons.Rounded.GridView),
    TopLevelDestination(AppleMusicTab.Radio, "Radio", Icons.Rounded.Radio),
    TopLevelDestination(AppleMusicTab.Library, "Library", Icons.Rounded.LibraryMusic),
)

val AppleMusicSearchDestination = TopLevelDestination(
    route = AppleMusicTab.Search,
    label = "Search",
    icon = Icons.Rounded.Search,
)
