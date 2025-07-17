/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 17, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import city.ludos.findmybikes.core.mobility.domain.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import city.ludos.findmybikes.core.mobility.domain.usecase.GetLocationFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusUseCase
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkSingleStation
import city.ludos.findmybikes.feature.originlist.data.DefaultRowStylingStrategy
import city.ludos.findmybikes.feature.originlist.domain.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.feature.originlist.domain.usecase.RowStylingStrategy
import city.ludos.findmybikes.feature.originlist.view.OriginListViewModel
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.koin.test.KoinTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class FindUiTest : KoinTest {
    private val testViewModelStoreOwner =
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }

    private fun createKoinApp(): KoinApplication =
        koinApplication {
            modules(
                module {
                    single<MobilityRepositoryInterface> { FakeSuccessMobilityRepository(network = dummyMobilityNetworkSingleStation()) }
                    single<LocationRepositoryInterface> { FakeSuccessLocationRepository() }
                    single<RowStylingStrategy> { DefaultRowStylingStrategy() }
                    single { GetMobilityNetworkStatusUseCase(repository = get()) }
                    single { GetLocationFlowUseCase(repository = get()) }
                    single { GetRowStylingUseCase(stylingStrategy = get()) }
                    single {
                        OriginListViewModel(
                            getMobilityNetworkStatusUseCase = get(),
                            getLocationFlowUseCase = get(),
                            getRowStylingUseCase = get(),
                        )
                    }
                },
            )
        }

    @BeforeTest
    fun setUp() {
        startKoin(createKoinApp())
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `Find ui test`() =
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(
                    LocalViewModelStoreOwner provides testViewModelStoreOwner,
                ) {
                    FindUi()
                }
            }
        }
}
