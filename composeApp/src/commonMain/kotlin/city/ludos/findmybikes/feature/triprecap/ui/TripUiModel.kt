/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 01, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.triprecap.ui

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.location.domain.entity.Trip
import city.ludos.findmybikes.core.location.domain.entity.TripLeg
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.feature.originlist.view.toDisplayString
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.trip_recap_first_leg_end_destination
import findmybikes.composeapp.generated.resources.trip_recap_first_leg_end_origin_station
import findmybikes.composeapp.generated.resources.trip_recap_first_leg_start
import findmybikes.composeapp.generated.resources.trip_recap_second_leg_end
import findmybikes.composeapp.generated.resources.trip_recap_second_leg_start
import findmybikes.composeapp.generated.resources.trip_recap_third_leg_end
import findmybikes.composeapp.generated.resources.trip_recap_third_leg_start
import org.jetbrains.compose.resources.StringResource
import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.toDuration

@KoverExclude
data class TripUiModel(
    val firstLegStartIconContentDescriptionResource: StringResource? = null,
    val firstLegWalkDuration: String? = null,
    val isDestinationFirstLegEnd: Boolean? = null,
    val firstLegEndIconContentDescriptionResource: StringResource? = null,
    val secondLegStartIconContentDescriptionResource: StringResource? = null,
    val secondLegBikeDuration: String? = null,
    val secondLegEndIconContentDescriptionResource: StringResource? = null,
    val thirdLegStartIconContentDescriptionResource: StringResource? = null,
    val thirdLegWalkDuration: String? = null,
    val thirdLegEndIconContentDescriptionResource: StringResource? = null,
    val totalDuration: String? = null,
)

fun Trip.toUiModel(): TripUiModel {
    val firstLegDuration = firstLeg.durationOrNull
    val secondLegDuration = secondLeg.durationOrNull
    val thirdLegDuration = thirdLeg.durationOrNull

    val isDestinationFirstLegEnd = (firstLeg as? TripLeg.Defined)?.arrival is TripStep.Destination

    val firstLegEndIconContentDescription =
        if (isDestinationFirstLegEnd) {
            Res.string.trip_recap_first_leg_end_destination
        } else {
            Res.string.trip_recap_first_leg_end_origin_station
        }

    val totalDuration =
        listOfNotNull(
            firstLegDuration?.inWholeMinutes,
            secondLegDuration?.inWholeMinutes,
            thirdLegDuration?.inWholeMinutes,
        ).reduceOrNull { summedDuration, nextDuration -> summedDuration + nextDuration }
            ?.toDuration(unit = DurationUnit.MINUTES)
            ?.toDisplayString()

    return TripUiModel(
        firstLegStartIconContentDescriptionResource = Res.string.trip_recap_first_leg_start,
        firstLegWalkDuration = firstLegDuration?.toDisplayString(),
        firstLegEndIconContentDescriptionResource = firstLegEndIconContentDescription,
        isDestinationFirstLegEnd = isDestinationFirstLegEnd,
        secondLegStartIconContentDescriptionResource = Res.string.trip_recap_second_leg_start,
        secondLegBikeDuration = secondLegDuration?.toDisplayString(),
        secondLegEndIconContentDescriptionResource = Res.string.trip_recap_second_leg_end,
        thirdLegStartIconContentDescriptionResource = Res.string.trip_recap_third_leg_start,
        thirdLegWalkDuration = thirdLegDuration?.toDisplayString(),
        thirdLegEndIconContentDescriptionResource = Res.string.trip_recap_third_leg_end,
        totalDuration = totalDuration,
    )
}

private val TripLeg.durationOrNull: Duration?
    get() = (this as? TripLeg.Defined)?.duration
