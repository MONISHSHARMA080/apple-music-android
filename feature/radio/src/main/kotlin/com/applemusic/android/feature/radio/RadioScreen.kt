package com.applemusic.android.feature.radio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applemusic.android.core.designsystem.components.LiveRadioCard
import com.applemusic.android.core.designsystem.components.LiveRadioHeroCard
import com.applemusic.android.core.designsystem.components.SectionHeader

@Composable
fun RadioScreen(
    viewModel: RadioViewModel = hiltViewModel(),
) {
    val stations by viewModel.stations.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 190.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Text(
                text = "Radio",
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        item {
            SectionHeader(
                title = "On Air Now",
                showChevron = false,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(stations.take(3), key = { it.id }) { station ->
                    LiveRadioHeroCard(
                        id = station.id,
                        name = station.name,
                        subtitle = station.subtitle.orEmpty(),
                        isLive = station.isLive,
                        artwork = station.artwork,
                        onClick = { viewModel.playStation(station) },
                    )
                }
            }
        }

        item {
            SectionHeader(
                title = "All Live Stations",
                showChevron = false,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        items(stations, key = { "list-${it.id}" }) { station ->
            LiveRadioCard(
                id = station.id,
                name = station.name,
                subtitle = station.subtitle.orEmpty(),
                isLive = station.isLive,
                artwork = station.artwork,
                onClick = { viewModel.playStation(station) },
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
    }
}
