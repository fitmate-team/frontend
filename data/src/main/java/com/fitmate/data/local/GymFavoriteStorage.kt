package com.fitmate.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.gymFavoriteDataStore by preferencesDataStore(
    name = "gym_favorites"
)

@Singleton
class GymFavoriteStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {

    // 회원별 즐겨찾기 저장 키
    private fun favoriteKey(memberId: Long) =
        stringSetPreferencesKey("favorite_gyms_$memberId")

    // 즐겨찾기 목록 조회
    fun observeFavorites(memberId: Long): Flow<Set<Long>> {
        return context.gymFavoriteDataStore.data.map { preferences ->
            preferences[favoriteKey(memberId)]
                .orEmpty()
                .mapNotNull { it.toLongOrNull() }
                .toSet()
        }
    }

    // 즐겨찾기 등록 및 해제
    suspend fun toggleFavorite(
        memberId: Long,
        gymId: Long
    ) {
        context.gymFavoriteDataStore.edit { preferences ->

            val key = favoriteKey(memberId)

            val favorites = preferences[key]
                .orEmpty()
                .toMutableSet()

            val id = gymId.toString()

            if (id in favorites) {
                favorites.remove(id)
            } else {
                favorites.add(id)
            }

            preferences[key] = favorites
        }
    }

    // 회원별 즐겨찾기 삭제
    suspend fun clearFavorites(memberId: Long) {
        context.gymFavoriteDataStore.edit { preferences ->
            preferences.remove(favoriteKey(memberId))
        }
    }
}