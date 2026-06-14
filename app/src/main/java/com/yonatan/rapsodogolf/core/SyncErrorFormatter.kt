package com.yonatan.rapsodogolf.core

import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

fun Throwable.toSyncErrorMessage(): String = when (this) {
    is UnknownHostException -> {
        "You are offline or the remote service cannot be reached."
    }

    is SocketTimeoutException -> {
        "Connection timed out. Please try again."
    }

    is HttpException -> {
        "Remote service is temporarily unavailable. Please try again."
    }

    is IOException -> {
        "Network connection failed. Please check your internet connection."
    }

    else -> {
        "Unable to refresh golf data. Please try again."
    }
}