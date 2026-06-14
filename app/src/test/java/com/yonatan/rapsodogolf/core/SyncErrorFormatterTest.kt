package com.yonatan.rapsodogolf.core

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class SyncErrorFormatterTest {

    @Test
    fun `unknown host error returns offline friendly message`() {
        val message = UnknownHostException().toSyncErrorMessage()

        assertEquals(
            "You are offline or the remote service cannot be reached.",
            message
        )
    }

    @Test
    fun `socket timeout error returns timeout friendly message`() {
        val message = SocketTimeoutException().toSyncErrorMessage()

        assertEquals(
            "Connection timed out. Please try again.",
            message
        )
    }

    @Test
    fun `io exception returns network friendly message`() {
        val message = IOException().toSyncErrorMessage()

        assertEquals(
            "Network connection failed. Please check your internet connection.",
            message
        )
    }

    @Test
    fun `unknown exception returns generic refresh message`() {
        val message = IllegalStateException().toSyncErrorMessage()

        assertEquals(
            "Unable to refresh golf data. Please try again.",
            message
        )
    }
}