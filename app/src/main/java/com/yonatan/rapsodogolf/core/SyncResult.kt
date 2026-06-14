package com.yonatan.rapsodogolf.core

sealed interface SyncResult {
    data object Success : SyncResult
    data class Failure(val message: String, val cause: Throwable? = null) : SyncResult
}
