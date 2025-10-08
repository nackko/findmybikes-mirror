/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 04, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.aboutsheet.ui.component.AboutLicenseDialog
import city.ludos.findmybikes.feature.aboutsheet.ui.component.AboutSheetContent
import city.ludos.findmybikes.feature.aboutsheet.view.AboutLicenseDialogState
import city.ludos.findmybikes.feature.aboutsheet.view.AboutSheetViewModel
import org.koin.mp.KoinPlatform.getKoin

@KoverExclude
@Composable
internal fun AboutSheetView(modifier: Modifier = Modifier) {
    val viewModel: AboutSheetViewModel =
        viewModel {
            AboutSheetViewModel(
                getDependencyListUseCase = getKoin().get(),
                getOdblLicenseUseCase = getKoin().get(),
                getApache2LicenseUseCase = getKoin().get(),
            )
        }

    val uiState by viewModel.uiState.collectAsState()

    AboutSheetUi(
        modifier = modifier,
        dependencyList = uiState.aboutExpandableItemList,
        licenseDialogState = uiState.licenseDialogState,
        onLicenseClick = viewModel::onLicenseClick,
        onDismissLicenseDialog = viewModel::onDismissLicenseDialogClick,
    )
}

@Composable
internal fun AboutSheetUi(
    modifier: Modifier = Modifier,
    dependencyList: List<AboutExpandableItemUiModel>,
    licenseDialogState: AboutLicenseDialogState,
    onLicenseClick: (LicenseName, LicenseText) -> Unit,
    onDismissLicenseDialog: () -> Unit,
) {
    AboutSheetContent(
        modifier = modifier,
        dependencyList = dependencyList,
        onLicenseClick = onLicenseClick,
    )

    when (licenseDialogState) {
        AboutLicenseDialogState.Hidden -> { /* no op */ }
        is AboutLicenseDialogState.Visible -> {
            AboutLicenseDialog(
                title = licenseDialogState.title,
                text = licenseDialogState.text,
                onDismiss = onDismissLicenseDialog,
            )
        }
    }
}
