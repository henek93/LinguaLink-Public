package com.lingualink.app.domain.entity

data class RequestLimit(
    val requestCount: Int,
    val lastResetTimestamp: Long,
    val isAdWatched: Boolean
) {

    companion object {
        const val DAILY_REQUEST_LIMIT = 20
    }
}