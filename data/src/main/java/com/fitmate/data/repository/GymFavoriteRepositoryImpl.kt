package com.fitmate.data.repository

import com.fitmate.data.local.GymFavoriteStorage
import com.fitmate.domain.repository.GymFavoriteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GymFavoriteRepositoryImpl @Inject constructor(
    private val storage: GymFavoriteStorage
) : GymFavoriteRepository {

    override fun observeFavorites(
        memberId: Long
    ): Flow<Set<Long>> {
        return storage.observeFavorites(memberId)
    }

    override suspend fun toggleFavorite(
        memberId: Long,
        gymId: Long
    ) {
        storage.toggleFavorite(
            memberId = memberId,
            gymId = gymId
        )
    }

    override suspend fun clearFavorites(memberId: Long) {
        storage.clearFavorites(memberId)
    }
}