package com.saish.nirva.connectivity

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

class ConnectivityObserver(context: Context) {
    private val manager = context.applicationContext.getSystemService(ConnectivityManager::class.java)

    val online = callbackFlow {
        fun publish(caps: NetworkCapabilities?) {
            trySend(caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED))
        }

        fun refresh() = publish(manager.getNetworkCapabilities(manager.activeNetwork))

        // A queued callback may belong to the previous default during a handover.
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                if (network == manager.activeNetwork) publish(caps) else refresh()
            }
            override fun onLost(network: Network) = refresh()
        }
        manager.registerDefaultNetworkCallback(callback, Handler(Looper.getMainLooper()))
        refresh()
        awaitClose { manager.unregisterNetworkCallback(callback) }
    }.distinctUntilChanged()
}
