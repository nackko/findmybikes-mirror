// FakeEmptyAppStateRepository.kt
// (only the diff-y parts shown; full class below is drop-in)

package city.ludos.findmybikes.fake.core.appstate.data.repository

import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
internal class FakeEmptyAppStateRepository(
    initialTabSelection: TabSelection = TabSelection.DESTINATION,
    private val nowProvider: () -> Instant = { Instant.fromEpochMilliseconds(0) },
) : AppStateRepositoryInterface {
    // --- Tab selection ---
    private val _tabSelection = MutableStateFlow(initialTabSelection)
    override val tabSelection: StateFlow<TabSelection> = _tabSelection.asStateFlow()

    override fun setTabSelection(tabSelection: TabSelection) {
        _tabSelection.value = tabSelection
    }

    // --- Network busy (new) ---
    private val _isCityBikEsRequestInFlight = MutableStateFlow(false)
    override val isCityBikEsRequestInFlight: Flow<Boolean> = _isCityBikEsRequestInFlight.asStateFlow()

    /** Test helper to toggle busy state */
    fun setNetworkBusy(value: Boolean) {
        _isCityBikEsRequestInFlight.value = value
    }

    // --- “Last updated” values ---
    private var mobilityNetworkListLastUpdated: Instant? = null

    override suspend fun getMobilityNetworkListLastUpdated(): Instant? = mobilityNetworkListLastUpdated

    override suspend fun setMobilityNetworkListLastUpdatedAsNow() {
        mobilityNetworkListLastUpdated = nowProvider()
    }

    private val _mobilityNetworkStationListLastUpdated = MutableStateFlow<Instant?>(null)
    override val mobilityNetworkStationListLastUpdated: StateFlow<Instant?> =
        _mobilityNetworkStationListLastUpdated.asStateFlow()

    override suspend fun setMobilityNetworkStationListLastUpdatedAsNow() {
        _mobilityNetworkStationListLastUpdated.value = nowProvider()
    }
}
