/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.feature.vehiclelist.ui

import com.mohamedrejeb.calf.permissions.ExperimentalPermissionsApi
import com.mohamedrejeb.calf.permissions.Permission
import com.mohamedrejeb.calf.permissions.Permission.FineLocation
import com.mohamedrejeb.calf.permissions.PermissionState
import com.mohamedrejeb.calf.permissions.PermissionStatus
import com.mohamedrejeb.calf.permissions.PermissionStatus.Denied

@OptIn(ExperimentalPermissionsApi::class)
class FakePermissionState(
    private val fakePermission: Permission,
    private val fakePermissionStatus: PermissionStatus,
    private val fakeLaunchPermissionRequest: () -> Unit,
    private val fakeOpenAppSettings: () -> Unit,
) : PermissionState {
    override val permission: Permission
        get() = fakePermission
    override var status: PermissionStatus
        get() = fakePermissionStatus
        set(value) {}

    override fun launchPermissionRequest() = fakeLaunchPermissionRequest()

    override fun openAppSettings() = fakeOpenAppSettings()
}

@OptIn(ExperimentalPermissionsApi::class)
val grantedPermState =
    FakePermissionState(
        fakePermission = FineLocation,
        fakePermissionStatus = PermissionStatus.Granted,
        fakeLaunchPermissionRequest = { /* no-op */ },
        fakeOpenAppSettings = { /* no-op */ },
    )

@OptIn(ExperimentalPermissionsApi::class)
fun deniedPermState(onRequest: () -> Unit) =
    FakePermissionState(
        fakePermission = FineLocation,
        fakePermissionStatus = Denied(shouldShowRationale = false),
        fakeLaunchPermissionRequest = onRequest,
        fakeOpenAppSettings = { /* no-op */ },
    )
