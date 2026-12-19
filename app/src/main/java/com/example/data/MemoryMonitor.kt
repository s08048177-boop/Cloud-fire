package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.webkit.WebStorage
import androidx.compose.runtime.Immutable
import java.io.File
import java.util.Locale

enum class NetworkState {
    WIFI,
    MOBILE_DATA,
    OFFLINE,
}

@Immutable
data class MemorySnapshot(
    val phoneRamTotalBytes: Long = 0L,
    val phoneRamAvailableBytes: Long = 0L,
    val phoneStorageTotalBytes: Long = 0L,
    val phoneStorageAvailableBytes: Long = 0L,
    val appCacheBytes: Long = 0L,
    val appFilesBytes: Long = 0L,
    val appCodeCacheBytes: Long = 0L,
    val jvmHeapUsedBytes: Long = 0L,
    val jvmHeapMaxBytes: Long = 1L,
    val isLowRamDevice: Boolean = false,
) {
    val phoneRamUsedBytes: Long
        get() = (phoneRamTotalBytes - phoneRamAvailableBytes).coerceAtLeast(0L)

    val phoneRamUsedFraction: Float
        get() = if (phoneRamTotalBytes > 0L) {
            (phoneRamUsedBytes.toFloat() / phoneRamTotalBytes.toFloat()).coerceIn(0f, 1f)
        } else 0f

    val phoneStorageUsedBytes: Long
        get() = (phoneStorageTotalBytes - phoneStorageAvailableBytes).coerceAtLeast(0L)

    val phoneStorageUsedFraction: Float
        get() = if (phoneStorageTotalBytes > 0L) {
            (phoneStorageUsedBytes.toFloat() / phoneStorageTotalBytes.toFloat()).coerceIn(0f, 1f)
        } else 0f

    val appTotalCacheBytes: Long
        get() = appCacheBytes + appCodeCacheBytes

    val jvmHeapFraction: Float
        get() = if (jvmHeapMaxBytes > 0L) {
            (jvmHeapUsedBytes.toFloat() / jvmHeapMaxBytes.toFloat()).coerceIn(0f, 1f)
        } else 0f
}

object MemoryMonitor {

    fun captureSnapshot(context: Context): MemorySnapshot {
        val appContext = context.applicationContext
        val am = appContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)

        val storageStats = runCatching {
            StatFs(Environment.getDataDirectory().path)
        }.getOrNull()

        val totalStorage = storageStats?.totalBytes ?: 0L
        val availableStorage = storageStats?.availableBytes ?: 0L

        val cacheBytes = calculateDirSize(appContext.cacheDir)
        val codeCacheBytes = calculateDirSize(appContext.codeCacheDir)
        val filesBytes = calculateDirSize(appContext.filesDir)

        val runtime = Runtime.getRuntime()
        val heapUsed = (runtime.totalMemory() - runtime.freeMemory()).coerceAtLeast(0L)
        val heapMax = runtime.maxMemory().coerceAtLeast(1L)

        return MemorySnapshot(
            phoneRamTotalBytes = memInfo.totalMem,
            phoneRamAvailableBytes = memInfo.availMem,
            phoneStorageTotalBytes = totalStorage,
            phoneStorageAvailableBytes = availableStorage,
            appCacheBytes = cacheBytes,
            appFilesBytes = filesBytes,
            appCodeCacheBytes = codeCacheBytes,
            jvmHeapUsedBytes = heapUsed,
            jvmHeapMaxBytes = heapMax,
            isLowRamDevice = am?.isLowRamDevice ?: false,
        )
    }

    fun getNetworkState(context: Context): NetworkState {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return NetworkState.OFFLINE
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val active = cm.activeNetwork ?: return NetworkState.OFFLINE
            val caps = cm.getNetworkCapabilities(active) ?: return NetworkState.OFFLINE
            when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkState.WIFI
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkState.MOBILE_DATA
                else -> NetworkState.OFFLINE
            }
        } else {
            @Suppress("DEPRECATION")
            val info = cm.activeNetworkInfo ?: return NetworkState.OFFLINE
            @Suppress("DEPRECATION")
            when {
                !info.isConnected -> NetworkState.OFFLINE
                info.type == ConnectivityManager.TYPE_WIFI -> NetworkState.WIFI
                info.type == ConnectivityManager.TYPE_MOBILE -> NetworkState.MOBILE_DATA
                else -> NetworkState.OFFLINE
            }
        }
    }

    /**
     * Deletes temporary files inside this app's cacheDir and codeCacheDir.
     * Also clears WebView storage safely. Returns exact freed bytes.
     */
    fun clearAppCache(context: Context): Long {
        val appContext = context.applicationContext
        val before = calculateDirSize(appContext.cacheDir) + calculateDirSize(appContext.codeCacheDir)
        deleteChildren(appContext.cacheDir)
        deleteChildren(appContext.codeCacheDir)
        runCatching {
            WebStorage.getInstance().deleteAllData()
        }
        val after = calculateDirSize(appContext.cacheDir) + calculateDirSize(appContext.codeCacheDir)
        return (before - after).coerceAtLeast(0L)
    }

    /**
     * Prunes oldest files inside cacheDir if total cache exceeds limitMb.
     * Returns bytes removed.
     */
    fun enforceCacheLimit(context: Context, limitMb: Int): Long {
        val limitBytes = limitMb.coerceAtLeast(1) * 1024L * 1024L
        val appContext = context.applicationContext
        val files = mutableListOf<File>()
        collectFiles(appContext.cacheDir, files)
        var currentSize = files.sumOf { it.length() }
        if (currentSize <= limitBytes) return 0L

        var freed = 0L
        files.sortedBy { it.lastModified() }.forEach { file ->
            if (currentSize <= limitBytes) return@forEach
            val len = file.length()
            if (file.delete()) {
                currentSize -= len
                freed += len
            }
        }
        return freed
    }

    private fun calculateDirSize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var total = 0L
        dir.listFiles()?.forEach { child ->
            total += if (child.isDirectory) {
                calculateDirSize(child)
            } else {
                child.length()
            }
        }
        return total
    }

    private fun collectFiles(dir: File?, out: MutableList<File>) {
        if (dir == null || !dir.exists()) return
        dir.listFiles()?.forEach { child ->
            if (child.isDirectory) {
                collectFiles(child, out)
            } else if (child.isFile) {
                out.add(child)
            }
        }
    }

    private fun deleteChildren(dir: File?) {
        if (dir == null || !dir.exists()) return
        dir.listFiles()?.forEach { child ->
            if (child.isDirectory) {
                child.deleteRecursively()
            } else {
                child.delete()
            }
        }
    }

    fun formatBytes(bytes: Long): String {
        val safe = bytes.coerceAtLeast(0L)
        return when {
            safe >= 1024L * 1024L * 1024L ->
                String.format(Locale.US, "%.1f GB", safe / (1024.0 * 1024.0 * 1024.0))
            safe >= 1024L * 1024L ->
                String.format(Locale.US, "%.1f MB", safe / (1024.0 * 1024.0))
            safe >= 1024L ->
                String.format(Locale.US, "%.0f KB", safe / 1024.0)
            else -> "$safe B"
        }
    }
}
