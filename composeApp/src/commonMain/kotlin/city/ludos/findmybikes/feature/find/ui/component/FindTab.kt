/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 18, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.layout.Padding
import city.ludos.findmybikes.core.design.layout.Size
import city.ludos.findmybikes.core.design.theme.FindMyBikesTheme
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.icon_pin_a
import findmybikes.composeapp.generated.resources.tab_origin_icon_content_description
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FindTab(
    pagerState: PagerState,
    index: Int,
    iconResource: DrawableResource,
    contentDescriptionResource: StringResource,
    modifier: Modifier = Modifier,
) {
    FindTabContent(
        pagerState = pagerState,
        index = index,
        painter = painterResource(resource = iconResource),
        contentDescription = stringResource(resource = contentDescriptionResource),
        modifier =
            modifier
                .testTag(tag = TAB_TAG)
                .background(color = MaterialTheme.colorScheme.inverseSurface),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FindTabContent(
    pagerState: PagerState,
    index: Int,
    painter: Painter,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val coroutineScope = rememberCoroutineScope()

    Tab(
        selected = pagerState.currentPage == index,
        onClick = {
            coroutineScope.launch {
                pagerState.animateScrollToPage(page = index)
            }
        },
        modifier =
            modifier
                .testTag(tag = TAB_TAG),
        content = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.testTag(tag = CONTENT_COLUMN_TAG),
            ) {
                Spacer(
                    Modifier
                        .testTag(tag = TOP_SPACER_TAG)
                        .height(Padding.Small.Xs),
                )
                Image(
                    painter = painter,
                    contentDescription = contentDescription,
                    modifier =
                        Modifier
                            .testTag(tag = IMAGE_TAG)
                            .size(Size.Medium.M),
                )
                Spacer(
                    Modifier
                        .testTag(tag = BOTTOM_SPACER_TAG)
                        .height(Padding.Small.Xs),
                )
            }
        },
    )
}

internal const val TAB_TAG = "FindTab:tab"
internal const val CONTENT_COLUMN_TAG = "FindTab:contentColumn"
internal const val TOP_SPACER_TAG = "FindTab:topSpacerTab"
internal const val IMAGE_TAG = "FindTab:imageTab"
internal const val BOTTOM_SPACER_TAG = "FindTab:bottomSpacerTab"

@Preview
@Composable
private fun FindTabPreview() {
    FindMyBikesTheme {
        FindTab(
            pagerState = rememberPagerState(pageCount = { 1 }),
            index = 0,
            iconResource = Res.drawable.icon_pin_a,
            contentDescriptionResource = Res.string.tab_origin_icon_content_description,
        )
    }
}
