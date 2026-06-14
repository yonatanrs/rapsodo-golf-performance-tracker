package com.yonatan.rapsodogolf.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket
import javax.inject.Inject

interface NetworkMonitor {
    val isOnline: Flow<Boolean>
}

class ConnectivityNetworkMonitor @Inject constructor(
    @ApplicationContext private val context: Context
) : NetworkMonitor {

    private val connectivityManager: ConnectivityManager? by lazy {
        context.getSystemService(ConnectivityManager::class.java)
    }

    override val isOnline: Flow<Boolean> = merge(
        networkCallbackEvents(),
        periodicReachabilityChecks()
    )
        .mapLatest {
            isReachableInternetAvailable()
        }
        .distinctUntilChanged()

    private fun networkCallbackEvents(): Flow<Unit> = callbackFlow {
        val manager = connectivityManager

        if (manager == null) {
            trySend(Unit)
            close()
            return@callbackFlow
        }

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(Unit)
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                trySend(Unit)
            }

            override fun onLost(network: Network) {
                trySend(Unit)
            }

            override fun onUnavailable() {
                trySend(Unit)
            }
        }

        trySend(Unit)

        runCatching {
            manager.registerDefaultNetworkCallback(callback)
        }.onFailure {
            trySend(Unit)
        }

        awaitClose {
            runCatching {
                manager.unregisterNetworkCallback(callback)
            }
        }
    }

    private fun periodicReachabilityChecks(): Flow<Unit> = flow {
        while (currentCoroutineContext().isActive) {
            emit(Unit)
            delay(REACHABILITY_CHECK_INTERVAL_MS)
        }
    }

    private suspend fun isReachableInternetAvailable(): Boolean = withContext(Dispatchers.IO) {
        val manager = connectivityManager ?: return@withContext false

        if (!manager.hasValidatedInternetNetwork()) {
            return@withContext false
        }

        canReachMockApiHost()
    }

    private fun ConnectivityManager.hasValidatedInternetNetwork(): Boolean {
        val activeNetwork = activeNetwork ?: return false
        val capabilities = getNetworkCapabilities(activeNetwork) ?: return false

        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    private fun canReachMockApiHost(): Boolean = runCatching {
        Socket().use { socket ->
            socket.connect(
                InetSocketAddress(MOCK_API_HOST, HTTPS_PORT),
                REACHABILITY_TIMEOUT_MS
            )
        }
        true
    }.getOrDefault(false)

    private companion object {
        const val MOCK_API_HOST = "6a2d62bd2edd4cb330d119ab.mockapi.io"
        const val HTTPS_PORT = 443
        const val REACHABILITY_TIMEOUT_MS = 1_200
        const val REACHABILITY_CHECK_INTERVAL_MS = 2_500L
    }
}