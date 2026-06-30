package com.hosseinmkarimi.practiceproject

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hosseinmkarimi.practiceproject.feature.googleSignIn.GoogleSingInManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainActivityViewModel(val connectivityManager: ConnectivityManager) : ViewModel() {

    companion object {
        const val TAG = "MAIN_ACTIVITY"
    }

    private val _state = MutableStateFlow(true)
    val state = _state.asStateFlow()

    val request: NetworkRequest = NetworkRequest.Builder()
        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        .addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        .build()
    val networkCallback: ConnectivityManager.NetworkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network : Network) {
            Log.e(TAG, "The network is now: $network")
        }

        override fun onLost(network : Network) {
            Log.e(TAG, "The application no longer has a network. The last network was $network")
            _state.update { true }
        }

        override fun onCapabilitiesChanged(network : Network, networkCapabilities : NetworkCapabilities) {
            Log.i(TAG, "The network changed capabilities: $networkCapabilities")
            _state.update { false }
        }

        override fun onLinkPropertiesChanged(network : Network, linkProperties : LinkProperties) {
            Log.i(TAG, "The network changed link properties: $linkProperties")
        }
    }

    init {
        connectivityManager.registerNetworkCallback(request, networkCallback)
    }

    fun signInByGoogle(context: Context) {
        viewModelScope.launch {
            GoogleSingInManager(context).signIn()
        }
    }

    override fun onCleared() {
        connectivityManager.unregisterNetworkCallback(networkCallback)
    }
}