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

/**
 * Mirrors Apple Music on iOS 26 (5 primary tabs: Home, New, Radio, Library, Search).
 */
@Serializable
sealed interface AppleMusicTab : NavKey {
    @Serializable data object Home : AppleMusicTab
    @Serializable data object New : AppleMusicTab
    @Serializable data object Radio : AppleMusicTab
    @Serializable data object Library : AppleMusicTab
    @Serializable data object Search : AppleMusicTab
}

data class TopLevelDestination(
    val route: AppleMusicTab,
    val label: String,
    val icon: ImageVector,
)

val AppleMusicTopLevelDestinations = listOf(
    TopLevelDestination(AppleMusicTab.Home, "Home", Icons.Rounded.Home),
    TopLevelDestination(AppleMusicTab.New, "New", Icons.Rounded.GridView),
    TopLevelDestination(AppleMusicTab.Radio, "Radio", Icons.Rounded.Radio),
    TopLevelDestination(AppleMusicTab.Library, "Library", Icons.Rounded.LibraryMusic),
    TopLevelDestination(AppleMusicTab.Search, "Search", Icons.Rounded.Search),
)
