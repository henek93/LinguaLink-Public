// presentation/chatScreen/ErrorHandler.kt
package com.lingualink.app.presentation.chatScreen

import java.io.IOException
import java.net.SocketException
import java.net.SocketTimeoutException

object ErrorHandler {
    fun handleError(e: Exception, defaultMessage: String, isNetworkAvailable: Boolean): String {
        return when {
            !isNetworkAvailable -> "Нет подключения к интернету. Подключитесь к сети."
            e is SocketException -> "Соединение прервано. Проверьте интернет и попробуйте снова."
            e is IOException -> "Проблемы с сетью. Проверьте подключение."
            e is SocketTimeoutException -> "Сервер не отвечает. Попробуйте позже."
            else -> defaultMessage + if (e.message != null) ": ${e.message}" else ""
        }
    }
}