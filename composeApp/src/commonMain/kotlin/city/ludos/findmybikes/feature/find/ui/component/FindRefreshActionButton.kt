/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 02, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring.DampingRatioMediumBouncy
import androidx.compose.animation.core.Spring.StiffnessLow
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.graphic.Icons
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.refresh_button_content_description
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.ceil

@Composable
internal fun FindRefreshActionButton(
    modifier: Modifier = Modifier,
    isVisible: Boolean,
    isEnable: Boolean,
    isRefreshFabCircularAnimation: Boolean,
    onclick: () -> Unit,
) {
    val animatedContainerColor by animateColorAsState(
        targetValue =
            if (isEnable) {
                MaterialTheme.colorScheme.primary
            } else {
                Color.Gray
            },
        animationSpec =
            spring(
                dampingRatio = DampingRatioMediumBouncy,
                stiffness = StiffnessLow,
            ),
        label = "containerColorAnimation",
    )

    val rotation = remember { Animatable(0f) }

    LaunchedEffect(isRefreshFabCircularAnimation) {
        if (isRefreshFabCircularAnimation) {
            // Infinite rotation
            while (isRefreshFabCircularAnimation) {
                rotation.animateTo(
                    targetValue = rotation.value + FULL_CIRCLE_DEGREES,
                    animationSpec =
                        tween(
                            durationMillis = REFRESH_CIRCULAR_ANIMATION_DURATION_MILLIS,
                            easing = FastOutSlowInEasing,
                        ),
                )
            }
        } else {
            // Complete the current rotation smoothly
            val currentRotation = rotation.value
            val nextFullRotation = ceil(currentRotation / FULL_CIRCLE_DEGREES) * FULL_CIRCLE_DEGREES
            if (currentRotation < nextFullRotation) {
                rotation.animateTo(
                    targetValue = nextFullRotation,
                    animationSpec =
                        tween(
                            durationMillis =
                                (
                                    (nextFullRotation - currentRotation) /
                                        FULL_CIRCLE_DEGREES * REFRESH_CIRCULAR_ANIMATION_DURATION_MILLIS
                                ).toInt()
                                    .coerceAtLeast(
                                        minimumValue = REFRESH_CIRCULAR_ANIMATION_MIN_DURATION_MILLIS,
                                    ),
                            easing = FastOutSlowInEasing,
                        ),
                )
            }
        }
    }

    AnimatedVisibility(
        visible = isVisible,
        enter =
            scaleIn(
                animationSpec =
                    spring(
                        dampingRatio = DampingRatioMediumBouncy,
                        stiffness = StiffnessLow,
                    ),
            ) + fadeIn(),
        exit = scaleOut() + fadeOut(),
    ) {
        FloatingActionButton(
            containerColor = animatedContainerColor,
            onClick = {
                if (isEnable) {
                    onclick()
                }
            },
            content = {
                Icon(
                    modifier =
                        Modifier.graphicsLayer {
                            rotationZ = rotation.value
                        },
                    painter = painterResource(resource = Icons.Action.refresh),
                    contentDescription = stringResource(resource = Res.string.refresh_button_content_description),
                    tint = MaterialTheme.colorScheme.onPrimary,
                )
            },
            modifier =
                modifier
                    .testTag(REFRESH_BUTTON_TEST_TAG),
        )
    }
}

internal const val REFRESH_BUTTON_TEST_TAG = "RefreshActionButton:RefreshButtonTest"

private const val FULL_CIRCLE_DEGREES = 360f
private const val REFRESH_CIRCULAR_ANIMATION_DURATION_MILLIS = 1000
private const val REFRESH_CIRCULAR_ANIMATION_MIN_DURATION_MILLIS = 100
