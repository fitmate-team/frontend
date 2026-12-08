package com.fitmate.data.remote

import com.fitmate.data.local.TokenStorage
import com.fitmate.data.remote.api.TokenApi
import com.fitmate.data.remote.dto.TokenReissueRequestDto
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject

// 401을 받으면 Refresh 토큰으로 Access 토큰을 재발급받아 한 번만 다시 요청한다
// 서버가 Refresh 토큰을 거절하면(401 / 403) 저장된 토큰을 지운다 (다시 로그인 필요)
// 네트워크 오류 / 서버 오류로 재발급하지 못했을 때는 토큰을 지우지 않는다 (다음 요청에서 다시 재발급을 시도한다)
class TokenAuthenticator @Inject constructor(
    private val tokenStorage: TokenStorage,
    private val tokenApi: TokenApi
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.url.encodedPath in AuthInterceptor.PublicPaths) return null
        // 이미 재발급한 토큰으로 다시 보낸 요청이 또 401이면 포기한다
        if (response.priorResponse != null) return null

        val failedToken = response.request.header("Authorization")?.removePrefix("Bearer ")

        synchronized(this) {
            val newToken = runBlocking {
                val current = tokenStorage.accessToken()
                // 다른 요청이 먼저 재발급을 끝냈다면 그 토큰을 쓴다
                if (current != null && current != failedToken) return@runBlocking current

                val refreshToken = tokenStorage.refreshToken() ?: return@runBlocking null
                // 네트워크 오류(오프라인 / 타임아웃)는 재발급 실패가 아니다. 토큰을 남겨두고 이번 요청만 실패시킨다
                val reissueResponse = runCatching {
                    tokenApi.reissue(TokenReissueRequestDto(refreshToken)).execute()
                }.getOrNull() ?: return@runBlocking null

                val reissued = reissueResponse.takeIf { it.isSuccessful }?.body()?.accessToken
                when {
                    reissued != null -> tokenStorage.saveAccessToken(reissued)
                    // 서버가 Refresh 토큰을 거절했을 때만 로그아웃한다 (만료 / 다른 기기 로그인 / 로그아웃)
                    reissueResponse.code() in RefreshRejectedCodes -> tokenStorage.clear()
                    // 서버 오류(5xx) 등은 일시적일 수 있으니 토큰을 남겨둔다
                }
                reissued
            } ?: return null

            return response.request.newBuilder()
                .header("Authorization", "Bearer $newToken")
                .build()
        }
    }
}

// 재발급 API가 Refresh 토큰을 받아주지 않았다는 응답
private val RefreshRejectedCodes = setOf(401, 403)
