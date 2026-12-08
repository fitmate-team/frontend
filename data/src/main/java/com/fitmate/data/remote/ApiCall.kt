package com.fitmate.data.remote

import com.fitmate.data.remote.dto.ErrorResponseDto
import com.fitmate.domain.model.FitMateException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

internal val FitMateJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}

private const val NETWORK_ERROR_MESSAGE = "네트워크 연결을 확인해주세요."
private const val UNKNOWN_ERROR_MESSAGE = "잠시 후 다시 시도해주세요."
private const val SESSION_EXPIRED_MESSAGE = "로그인이 만료되었어요. 다시 로그인해주세요."

// API 호출 결과를 Result로 감싼다. 실패는 사용자에게 보여줄 문구를 담은 FitMateException으로 바꾼다
internal suspend fun <T> apiCall(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val error = e.response()?.errorBody()?.string()?.let {
            runCatching { FitMateJson.decodeFromString<ErrorResponseDto>(it) }.getOrNull()
        }
        // 로그인 토큰을 실어 보낸 요청이 401이면 재발급까지 실패해 로그아웃된 것이다.
        // 서버 문구("액세스 토큰이 만료..." 등) 대신 다시 로그인하라는 안내를 보여준다.
        // 로그인 API처럼 토큰 없이 보낸 요청의 401(아이디 / 비밀번호 오류)은 서버 문구를 그대로 쓴다
        val sessionExpired = e.code() == 401 &&
            e.response()?.raw()?.request?.header("Authorization") != null
        val message = if (sessionExpired) SESSION_EXPIRED_MESSAGE else error?.message ?: UNKNOWN_ERROR_MESSAGE
        Result.failure(FitMateException(error?.code, message, e))
    } catch (e: IOException) {
        Result.failure(FitMateException(null, NETWORK_ERROR_MESSAGE, e))
    } catch (e: Exception) {
        Result.failure(FitMateException(null, UNKNOWN_ERROR_MESSAGE, e))
    }

// 서버가 "데이터 없음"을 에러 코드(404)로 알려주는 조회. 그 코드면 실패 대신 null로 바꾼다
internal fun <T> Result<T>.nullIfErrorCode(vararg codes: String): Result<T?> =
    fold(
        onSuccess = { Result.success(it) },
        onFailure = { e -> if (e is FitMateException && e.code in codes) Result.success(null) else Result.failure(e) }
    )

// 앱이 모르는 enum 값이면 null
internal inline fun <reified T : Enum<T>> String.toEnumOrNull(): T? =
    enumValues<T>().firstOrNull { it.name == this }
