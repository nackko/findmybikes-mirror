/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import city.ludos.findmybikes.core.design.layout.Size.Large
import city.ludos.findmybikes.feature.destinationsheet.ui.FavoriteUiModel
import sh.calvin.reorderable.ReorderableCollectionItemScope

@Composable
internal fun DestinationSheetFavoriteListItem(
    favorite: FavoriteUiModel,
    isFavoriteListInEditMode: Boolean,
    draggableScope: ReorderableCollectionItemScope,
    onFavoriteClick: (FavoriteId) -> Unit,
    onFavoriteDeleteClick: (FavoriteId) -> Unit,
    onFavoriteEditClick: (FavoriteId) -> Unit,
    onFavoriteDiscardClick: (FavoriteId) -> Unit,
    onFavoriteConfirmClick: () -> Unit,
    onFavoriteNameChange: (FavoriteId, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .testTag(tag = DESTINATION_FAVORITE_ITEM_ROW_TAG)
                .fillMaxWidth()
                .heightIn(min = Large.Xs)
                .clickable(enabled = !isFavoriteListInEditMode) { onFavoriteClick(favorite.id) },
        verticalAlignment = CenterVertically,
    ) {
        FavoriteListItemSideControl(
            modifier =
                Modifier
                    .testTag(tag = DESTINATION_FAVORITE_ITEM_START_CONTROLS_TAG),
            targetWidth = if (isFavoriteListInEditMode) START_SLOT_EXPANDED_WIDTH else 0.dp,
            visible = isFavoriteListInEditMode,
            enter = LEFT_ENTER,
            exit = LEFT_EXIT,
            label = "startSpacerWidth",
        ) {
            Row(verticalAlignment = CenterVertically) {
                Box {
                    DestinationSheetFavoriteListItemDeleteButton(
                        isVisible = favorite.isDeleteButtonVisible,
                        isEnable = favorite.isDeleteButtonEnable,
                        onClick = { onFavoriteDeleteClick(favorite.id) },
                    )
                    DestinationSheetFavoriteListItemConfirmButton(
                        isVisible = favorite.isConfirmButtonVisible,
                        onClick = onFavoriteConfirmClick,
                    )
                }

                Box {
                    DestinationSheetFavoriteListItemEditButton(
                        isVisible = favorite.isEditButtonVisible,
                        isEnable = favorite.isEditButtonEnable,
                        onClick = { onFavoriteEditClick(favorite.id) },
                    )

                    DestinationSheetFavoriteListItemDiscardButton(
                        isVisible = favorite.isDiscardButtonVisible,
                        isCountdownVisible = favorite.isDeleteButtonVisible,
                        countdownProgressPercents = favorite.deleteCountdownProgressPercents,
                        onClick = { onFavoriteDiscardClick(favorite.id) },
                    )
                }
            }
        }

        DestinationSheetFavoriteListItemName(
            text = favorite.name,
            isEditMode = favorite.isConfirmButtonVisible,
            onTextChange = { text ->
                onFavoriteNameChange(favorite.id, text)
            },
            onEditDone = onFavoriteConfirmClick,
            modifier =
                Modifier
                    .weight(1f)
                    .animateContentSize(animationSpec = CONTENT_SIZE_SPRING_SPEC),
            textAlign = TextAlign.Start,
            textAlpha = favorite.nameAlpha,
            staticTextAlpha = favorite.isDeleteCountdownVisible,
            maxLineCount = if (isFavoriteListInEditMode) Int.MAX_VALUE else 1,
        )

        FavoriteListItemSideControl(
            modifier =
                Modifier
                    .testTag(tag = DESTINATION_FAVORITE_ITEM_END_CONTROLS_TAG),
            targetWidth = if (isFavoriteListInEditMode) END_SLOT_EXPANDED_WIDTH else 0.dp,
            visible = isFavoriteListInEditMode,
            enter = RIGHT_ENTER,
            exit = RIGHT_EXIT,
            label = "endSpacerWidth",
        ) {
            DestinationSheetFavoriteListItemDragHandle(
                isVisible = favorite.isDragHandleVisible,
                draggableScope = draggableScope,
            )
        }
    }
}

// ------------------------------- Constants --------------------------------

// Sizing & timing
private val START_SLOT_EXPANDED_WIDTH = 96.dp
private val END_SLOT_EXPANDED_WIDTH = 48.dp
private const val FADE_IN_MS = 300
private const val FADE_OUT_MS = 150
private val RIGHT_TRANSFORM_ORIGIN = TransformOrigin(pivotFractionX = 1f, pivotFractionY = 0.5f)

// Specs
internal val WIDTH_SPRING_SPEC: FiniteAnimationSpec<Dp> =
    spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow)

private val CONTENT_SIZE_SPRING_SPEC: FiniteAnimationSpec<IntSize> =
    spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow)

private val SCALE_ENTER_BOUNCY: FiniteAnimationSpec<Float> =
    spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)

// Transitions
private val LEFT_ENTER: EnterTransition =
    scaleIn(animationSpec = SCALE_ENTER_BOUNCY) + fadeIn(animationSpec = tween(durationMillis = FADE_IN_MS))

private val LEFT_EXIT: ExitTransition =
    scaleOut(animationSpec = tween(durationMillis = FADE_OUT_MS)) + fadeOut(animationSpec = tween(durationMillis = FADE_OUT_MS))

private val RIGHT_ENTER: EnterTransition =
    scaleIn(animationSpec = SCALE_ENTER_BOUNCY, transformOrigin = RIGHT_TRANSFORM_ORIGIN) +
        fadeIn(animationSpec = tween(durationMillis = FADE_IN_MS))

private val RIGHT_EXIT: ExitTransition =
    scaleOut(transformOrigin = RIGHT_TRANSFORM_ORIGIN, animationSpec = tween(durationMillis = FADE_OUT_MS)) +
        fadeOut(animationSpec = tween(durationMillis = FADE_OUT_MS))

internal const val DESTINATION_FAVORITE_ITEM_ROW_TAG = "DestinationSheetFavoriteListItem:Row"
internal const val DESTINATION_FAVORITE_ITEM_START_CONTROLS_TAG = "DestinationSheetFavoriteListItem:StartControls"
internal const val DESTINATION_FAVORITE_ITEM_END_CONTROLS_TAG = "DestinationSheetFavoriteListItem:EnControls"
