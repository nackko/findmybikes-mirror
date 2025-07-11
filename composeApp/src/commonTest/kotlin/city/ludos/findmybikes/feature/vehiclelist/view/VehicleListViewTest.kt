/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.vehiclelist.view

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import kotlinx.coroutines.flow.MutableStateFlow
import org.koin.compose.KoinContext
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class VehicleListViewTest {
    @Test
    fun `renders initial state from injected uiStateFlow`() =
        runComposeUiTest {
            // 1) Create a flow seeded with our “initial” UI texts
            val initialFlow =
                MutableStateFlow(
                    VehicleListUiState(
                        soon = "Initial Soon",
                        dataSoon = "Initial Data Soon",
                    ),
                )

            // 2) Render the View, supplying only our flow (so koinViewModel() is never called)
            setContent {
                VehicleListView(
                    uiStateFlow = initialFlow,
                )
            }

            // 3) Assert both texts are displayed
            onNodeWithText("Initial Soon").assertIsDisplayed()
            onNodeWithText("Initial Data Soon").assertIsDisplayed()
        }

    @Test
    fun `reacts to uiStateFlow updates`() =
        runComposeUiTest {
            // 1) Start with a flow that has “first” values
            val stateFlow =
                MutableStateFlow(
                    VehicleListUiState(
                        soon = "First Soon",
                        dataSoon = "First DataSoon",
                    ),
                )

            setContent {
                VehicleListView(
                    uiStateFlow = stateFlow,
                )
            }

            // 2) Verify the initial texts
            onNodeWithText("First Soon").assertIsDisplayed()
            onNodeWithText("First DataSoon").assertIsDisplayed()

            // 3) Update the flow’s value
            stateFlow.value =
                VehicleListUiState(
                    soon = "Updated Soon",
                    dataSoon = "Updated DataSoon",
                )

            // 4) Wait for recomposition and assert the new texts appear
            waitForIdle()
            onNodeWithText("Updated Soon").assertIsDisplayed()
            onNodeWithText("Updated DataSoon").assertIsDisplayed()
        }

    @Test
    fun `fallback to koinViewModel branch shows default texts`() =
        runComposeUiTest {
            // inline a dummy ViewModelStoreOwner
            val storeOwner =
                object : ViewModelStoreOwner {
                    override val viewModelStore = ViewModelStore()
                }

            // inline a minimal KoinApplication that provides our real VM
            val koinApp: KoinApplication =
                koinApplication {
                    modules(
                        module {
                            single { VehicleListViewModel() }
                        },
                    )
                }

            // render the composable under test
            setContent {
                KoinContext(context = koinApp.koin) {
                    CompositionLocalProvider(
                        LocalViewModelStoreOwner provides storeOwner,
                    ) {
                        VehicleListView()
                    }
                }
            }

            // wait for Compose to settle
            waitForIdle()

            // assert the defaults from VehicleListUiState via koinViewModel()
            onNodeWithText("Vehicle list coming soon").assertIsDisplayed()
            onNodeWithText("Data coming soon").assertIsDisplayed()
        }
}
