/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.vehiclelist.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.annotation.KoverExclude
import kotlinx.coroutines.flow.StateFlow
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun VehicleListView(
    modifier: Modifier = Modifier,
    uiStateFlow: StateFlow<VehicleListUiState>? = null,
) {
    val flow =
        uiStateFlow
            ?: koinViewModel<VehicleListViewModel>().uiState

    val uiState by flow.collectAsState()

    VehicleListScreen(
        soon = uiState.soon,
        dataSoon = uiState.dataSoon,
        modifier =
            modifier
                .fillMaxSize(),
    )
}

@Composable
fun VehicleListScreen(
    soon: String,
    dataSoon: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Center,
    ) {
        Column(
            horizontalAlignment = CenterHorizontally,
        ) {
            Text(text = soon)
            Text(text = dataSoon)
        }
    }
}

@KoverExclude
@Preview
@Composable
fun VehicleListScreenPreview() {
    MaterialTheme {
        VehicleListScreen(
            soon = "Vehicle list coming soon",
            dataSoon = "Data coming soon",
        )
    }
}
