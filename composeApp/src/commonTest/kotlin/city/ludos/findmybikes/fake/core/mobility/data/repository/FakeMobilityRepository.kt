package city.ludos.findmybikes.fake.core.mobility.data.repository

import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetwork
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

internal class FakeFailureMobilityRepository(
    private val exception: Throwable,
) : MobilityRepositoryInterface {
    override fun getMontreal(): Flow<Result<MobilityNetwork>> = flowOf(Result.failure(exception))
}

internal class FakeSuccessMobilityRepository(
    private val network: MobilityNetwork,
) : MobilityRepositoryInterface {
    override fun getMontreal(): Flow<Result<MobilityNetwork>> = flowOf(Result.success(network))
}
