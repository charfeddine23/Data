package com.example.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.TrafficStats
import android.telephony.TelephonyManager
import com.example.model.FormatUtils
import com.example.model.LiveSpeedSample
import com.example.model.NetworkType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket

class LiveSpeedMonitor(private val context: Context, private val scope: CoroutineScope) {

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _speedSample = MutableStateFlow(LiveSpeedSample(pingMs = -1L))
    val speedSample: StateFlow<LiveSpeedSample> = _speedSample.asStateFlow()

    private val _speedHistory = MutableStateFlow<List<Float>>(List(16) { 0f })
    val speedHistory: StateFlow<List<Float>> = _speedHistory.asStateFlow()

    private val _uploadSpeedHistory = MutableStateFlow<List<Float>>(List(16) { 0f })
    val uploadSpeedHistory: StateFlow<List<Float>> = _uploadSpeedHistory.asStateFlow()

    private var monitoringJob: Job? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    private var lastRxBytes = TrafficStats.getTotalRxBytes()
    private var lastTxBytes = TrafficStats.getTotalTxBytes()
    private var lastTimestamp = System.currentTimeMillis()

    @Volatile
    private var peakDownloadBps = 0.0
    @Volatile
    private var peakUploadBps = 0.0

    @Volatile
    private var currentNetworkType = NetworkType.OFFLINE
    @Volatile
    private var currentConnectionName = "Disconnected"
    @Volatile
    private var measuredPingMs = -1L
    @Volatile
    private var lastPingProbeMs = 0L
    @Volatile
    private var isProbingPing = false
    @Volatile
    private var isForegroundActive = true

    init {
        registerNetworkCallback()
        startMonitoring()
    }

    private fun registerNetworkCallback() {
        if (networkCallback != null) return

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                updateNetworkInfo(network)
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                updateNetworkInfo(network)
            }

            override fun onLost(network: Network) {
                val active = try {
                    connectivityManager.activeNetwork
                } catch (_: Exception) {
                    null
                }
                if (active != null && active != network) {
                    updateNetworkInfo(active)
                } else {
                    currentNetworkType = NetworkType.OFFLINE
                    currentConnectionName = "Disconnected"
                    measuredPingMs = -1L
                }
            }
        }
        networkCallback = callback

        try {
            connectivityManager.registerDefaultNetworkCallback(callback)
        } catch (_: Exception) {
            try {
                val request = NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build()
                connectivityManager.registerNetworkCallback(request, callback)
            } catch (_: Exception) {
                networkCallback = null
            }
        }
        updateNetworkInfo(connectivityManager.activeNetwork)
    }

    private fun unregisterNetworkCallback() {
        val cb = networkCallback ?: return
        try {
            connectivityManager.unregisterNetworkCallback(cb)
        } catch (_: Exception) {
            // Already unregistered
        } finally {
            networkCallback = null
        }
    }

    private fun updateNetworkInfo(network: Network?) {
        if (network == null) {
            currentNetworkType = NetworkType.OFFLINE
            currentConnectionName = "Disconnected"
            measuredPingMs = -1L
            return
        }

        val caps = connectivityManager.getNetworkCapabilities(network)
        if (caps == null) {
            currentNetworkType = NetworkType.OFFLINE
            currentConnectionName = "Disconnected"
            measuredPingMs = -1L
            return
        }

        when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> {
                currentNetworkType = NetworkType.WIFI
                currentConnectionName = "Wi-Fi High Speed"
            }
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> {
                val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
                val carrier = telephonyManager?.networkOperatorName?.takeIf { it.isNotBlank() } ?: "Cellular"
                val (netType, radioLabel) = resolveCellularGeneration(telephonyManager)
                currentNetworkType = netType
                currentConnectionName = "$carrier $radioLabel"
            }
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> {
                currentNetworkType = NetworkType.ETHERNET
                currentConnectionName = "Ethernet Cable"
            }
            else -> {
                currentNetworkType = NetworkType.OFFLINE
                currentConnectionName = "Disconnected"
                measuredPingMs = -1L
            }
        }
    }

    private fun resolveCellularGeneration(telephonyManager: TelephonyManager?): Pair<NetworkType, String> {
        if (telephonyManager == null) return NetworkType.CELLULAR_GENERIC to "Cellular"
        val dataNetType = try {
            telephonyManager.dataNetworkType
        } catch (_: SecurityException) {
            TelephonyManager.NETWORK_TYPE_UNKNOWN
        }

        return when (dataNetType) {
            TelephonyManager.NETWORK_TYPE_NR -> NetworkType.CELLULAR_5G to "5G"
            TelephonyManager.NETWORK_TYPE_LTE -> NetworkType.CELLULAR_4G to "4G LTE"
            TelephonyManager.NETWORK_TYPE_UMTS,
            TelephonyManager.NETWORK_TYPE_HSDPA,
            TelephonyManager.NETWORK_TYPE_HSUPA,
            TelephonyManager.NETWORK_TYPE_HSPA,
            TelephonyManager.NETWORK_TYPE_HSPAP,
            TelephonyManager.NETWORK_TYPE_EVDO_0,
            TelephonyManager.NETWORK_TYPE_EVDO_A,
            TelephonyManager.NETWORK_TYPE_EVDO_B -> NetworkType.CELLULAR_3G to "3G"
            else -> NetworkType.CELLULAR_GENERIC to "Cellular"
        }
    }

    var isPowerSavingMode: Boolean = false
        private set

    val currentPollingIntervalMs: Long
        get() = if (isPowerSavingMode) 3000L else 1000L

    fun setForegroundActive(active: Boolean) {
        if (isForegroundActive == active) return
        isForegroundActive = active
        if (active) {
            startMonitoring()
        } else {
            stopMonitoring()
        }
    }

    fun setPowerSaving(enabled: Boolean) {
        if (isPowerSavingMode != enabled) {
            isPowerSavingMode = enabled
            monitoringJob?.cancel()
            monitoringJob = null
            if (isForegroundActive) {
                startMonitoring()
            }
        }
    }

    fun startMonitoring() {
        if (!isForegroundActive || monitoringJob != null) return
        registerNetworkCallback()
        lastRxBytes = TrafficStats.getTotalRxBytes()
        lastTxBytes = TrafficStats.getTotalTxBytes()
        lastTimestamp = System.currentTimeMillis()

        monitoringJob = scope.launch(Dispatchers.Default) {
            while (isActive) {
                delay(currentPollingIntervalMs)
                measureSpeed()
            }
        }
    }

    private fun maybeProbePingAsync(now: Long) {
        if (currentNetworkType == NetworkType.OFFLINE) {
            measuredPingMs = -1L
            return
        }
        val intervalMs = if (isPowerSavingMode) 6000L else 3000L
        if (isProbingPing || (now - lastPingProbeMs) < intervalMs) return

        isProbingPing = true
        lastPingProbeMs = now
        scope.launch(Dispatchers.IO) {
            val socket = Socket()
            try {
                val startNs = System.nanoTime()
                socket.connect(InetSocketAddress("1.1.1.1", 443), 1200)
                val rtt = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)
                measuredPingMs = rtt
            } catch (_: Exception) {
                if (currentNetworkType == NetworkType.OFFLINE) {
                    measuredPingMs = -1L
                }
            } finally {
                try {
                    socket.close()
                } catch (_: Exception) {
                }
                isProbingPing = false
            }
        }
    }

    private fun measureSpeed() {
        val now = System.currentTimeMillis()
        maybeProbePingAsync(now)

        val currentRx = TrafficStats.getTotalRxBytes()
        val currentTx = TrafficStats.getTotalTxBytes()

        val timeDeltaSec = ((now - lastTimestamp) / 1000.0).coerceAtLeast(0.5)

        val rxDiff = if (lastRxBytes > 0 && currentRx >= lastRxBytes) (currentRx - lastRxBytes) else 0L
        val txDiff = if (lastTxBytes > 0 && currentTx >= lastTxBytes) (currentTx - lastTxBytes) else 0L

        lastRxBytes = currentRx
        lastTxBytes = currentTx
        lastTimestamp = now

        // Bits per second = bytes * 8 / seconds
        val downloadBps = (rxDiff * 8.0) / timeDeltaSec
        val uploadBps = (txDiff * 8.0) / timeDeltaSec

        if (downloadBps > peakDownloadBps) peakDownloadBps = downloadBps
        if (uploadBps > peakUploadBps) peakUploadBps = uploadBps

        val activeType = currentNetworkType
        val ipStr = if (activeType == NetworkType.OFFLINE) "Unknown" else getLocalIpAddress()

        val sample = LiveSpeedSample(
            downloadBps = downloadBps,
            uploadBps = uploadBps,
            peakDownloadBps = peakDownloadBps,
            peakUploadBps = peakUploadBps,
            downloadFormatted = FormatUtils.formatSpeed(downloadBps),
            uploadFormatted = FormatUtils.formatSpeed(uploadBps),
            connectionType = activeType,
            connectionName = currentConnectionName,
            ipAddress = ipStr,
            pingMs = if (activeType == NetworkType.OFFLINE) -1L else measuredPingMs,
            timestamp = now
        )

        _speedSample.value = sample

        // Update history queues for dual waveform pulse (download & upload)
        val currentHistory = _speedHistory.value.toMutableList()
        if (currentHistory.size >= 16) {
            currentHistory.removeAt(0)
        }
        val speedMagnitudeMbps = (downloadBps / 1_000_000.0).toFloat().coerceIn(0f, 500f)
        currentHistory.add(speedMagnitudeMbps)
        _speedHistory.value = currentHistory

        val currentUpHistory = _uploadSpeedHistory.value.toMutableList()
        if (currentUpHistory.size >= 16) {
            currentUpHistory.removeAt(0)
        }
        val uploadMagnitudeMbps = (uploadBps / 1_000_000.0).toFloat().coerceIn(0f, 500f)
        currentUpHistory.add(uploadMagnitudeMbps)
        _uploadSpeedHistory.value = currentUpHistory
    }

    private fun getLocalIpAddress(): String {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val networkInterface = interfaces.nextElement()
                if (!networkInterface.isUp || networkInterface.isLoopback) continue
                val addresses = networkInterface.inetAddresses
                while (addresses.hasMoreElements()) {
                    val address = addresses.nextElement()
                    if (!address.isLoopbackAddress && address is Inet4Address) {
                        address.hostAddress?.takeIf { it.isNotBlank() }?.let { return it }
                    }
                }
            }
        } catch (_: Exception) {
            // ignore
        }
        return "Unknown"
    }

    fun stopMonitoring() {
        monitoringJob?.cancel()
        monitoringJob = null
        unregisterNetworkCallback()
    }
}
