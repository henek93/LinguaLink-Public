package com.lingualink.app.domain.entity

import com.google.firebase.Timestamp

data class UserData(
    val uid: String,
    val name: String,
    val email: String,
    val lastActionTimestamp: String?
) {
    companion object {
        fun fromFirebaseTimestamp(timestamp: Timestamp?): String? =
            timestamp?.toDate()?.toString()
    }
}