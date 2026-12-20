package com.example.core.system

import android.app.ActivityManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Environment
import android.os.StatFs

data class DeviceTelemetry(
    val deviceLabel: String,
    val androidVersion: String,
    val primaryAbi: String,
    val availableRamMb: Long,
    val totalRamMb: Long,
    val freeStorageGb: Double,
    val isOnline: Boolean,
    val engineCore: String,
)

object SystemTelemetry {
    fun read(context: Context): DeviceTelemetry {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)

        val totalRamMb = memInfo.totalMem / (1024L * 1024L)
        val availRamMb = memInfo.availMem / (1024L * 1024L)

        val freeStorageGb = try {
            val stat = StatFs(Environment.getDataDirectory().path)
            (stat.availableBytes.toDouble() / (1024.0 * 1024.0 * 1024.0))
        } catch (_: Exception) {
            0.0
        }

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val isOnline = try {
            val network = cm?.activeNetwork
            val caps = if (network != null) cm.getNetworkCapabilities(network) else null
            caps != null && (
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
                )
        } catch (_: Exception) {
            false
        }

        val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown"
        val device = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}"

        return DeviceTelemetry(
            deviceLabel = device,
            androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            primaryAbi = abi,
            availableRamMb = availRamMb,
            totalRamMb = totalRamMb,
            freeStorageGb = freeStorageGb,
            isOnline = isOnline,
            engineCore = "Kotlin/JVM Safe Core",
        )
    }
}
