package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.app.AppOpsManager
import android.app.usage.NetworkStats
import android.app.usage.NetworkStatsManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.TrafficStats
import android.os.Build
import android.os.Process
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import com.example.model.AppUsageItem
import com.example.model.NetworkUsageSummary
import com.example.model.SimCardInfo
import com.example.model.TimeRange
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

class NetworkStatsRepository(private val context: Context) {

    private val networkStatsManager =
        context.getSystemService(Context.NETWORK_STATS_SERVICE) as NetworkStatsManager
    private val packageManager = context.packageManager
    private val preferences = DataPlanPreferences(context)

    fun hasUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun getSimCards(): List<SimCardInfo> {
        val list = mutableListOf<SimCardInfo>()
        val hasPhonePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPhonePermission) {
            try {
                val subscriptionManager =
                    context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager
                val subs: List<SubscriptionInfo>? = subscriptionManager?.activeSubscriptionInfoList
                subs?.forEach { sub ->
                    list.add(
                        SimCardInfo(
                            subId = sub.subscriptionId,
                            slotIndex = sub.simSlotIndex,
                            carrierName = sub.carrierName?.toString() ?: "Cellular",
                            displayName = sub.displayName?.toString() ?: "SIM ${sub.simSlotIndex + 1}",
                            isDefaultData = (SubscriptionManager.getDefaultDataSubscriptionId() == sub.subscriptionId)
                        )
                    )
                }
            } catch (_: SecurityException) {
                // Ignore if restricted
            }
        }

        if (list.size == 1) {
            val primary = list[0]
            val carrier = primary.carrierName.takeIf { it.isNotBlank() && it != "Cellular" }
                ?: "SIM 1"
            list[0] = primary.copy(
                slotIndex = 0,
                displayName = primary.displayName.ifBlank { "SIM 1" },
                carrierName = carrier
            )
        } else if (list.isEmpty()) {
            list.add(
                SimCardInfo(
                    subId = 1,
                    slotIndex = 0,
                    carrierName = "SIM 1",
                    displayName = "SIM 1",
                    isDefaultData = true
                )
            )
        } else {
            val sorted = list.sortedBy { it.slotIndex }.toMutableList()
            if (sorted.none { it.isDefaultData }) {
                sorted[0] = sorted[0].copy(isDefaultData = true)
            }
            return sorted
        }
        return list
    }

    suspend fun fetchUsageSummary(
        billingStartDay: Int,
        slotIndex: Int = 0,
        subId: Int? = null,
        isDefaultDataSim: Boolean = (slotIndex == 0)
    ): NetworkUsageSummary = withContext(Dispatchers.IO) {
        val hasPerm = hasUsageStatsPermission()
        if (!hasPerm) {
            // Fallback to TrafficStats for immediate real-time session telemetry
            val mobRx = TrafficStats.getMobileRxBytes().coerceAtLeast(0L)
            val mobTx = TrafficStats.getMobileTxBytes().coerceAtLeast(0L)
            val totRx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
            val totTx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)

            val mobileTotal = mobRx + mobTx
            val wifiTotal = ((totRx + totTx) - mobileTotal).coerceAtLeast(0L)

            val simMobileToday = if (isDefaultDataSim) mobileTotal else preferences.getSimMobileTodayBytes(slotIndex, 0L)
            val simMobileMonth = if (isDefaultDataSim) mobileTotal else preferences.getSimMobileMonthBytes(slotIndex, 0L)

            return@withContext NetworkUsageSummary(
                mobileTodayBytes = simMobileToday,
                mobileMonthBytes = simMobileMonth,
                wifiTodayBytes = wifiTotal,
                wifiMonthBytes = wifiTotal,
                mobileTotalBytes = simMobileMonth,
                wifiTotalBytes = wifiTotal,
                hasUsagePermission = false
            )
        }

        val now = System.currentTimeMillis()
        val startOfToday = getStartOfToday()
        val startOfMonth = getStartOfBillingCycle(billingStartDay)
        val thirtyDaysAgo = now - (30L * 24 * 60 * 60 * 1000)

        val subscriberId = resolveSubscriberIdSafely(subId)
        val wifiToday = queryBytes(ConnectivityManager.TYPE_WIFI, startOfToday, now)
        val wifiMonth = queryBytes(ConnectivityManager.TYPE_WIFI, startOfMonth, now)
        val wifiTotal = queryBytes(ConnectivityManager.TYPE_WIFI, thirtyDaysAgo, now)

        val (simMobileToday, simMobileMonth, simMobileTotal) = if (subscriberId != null) {
            val todayBytes = queryBytes(ConnectivityManager.TYPE_MOBILE, startOfToday, now, subscriberId)
            val monthBytes = queryBytes(ConnectivityManager.TYPE_MOBILE, startOfMonth, now, subscriberId)
            val totalBytes = queryBytes(ConnectivityManager.TYPE_MOBILE, thirtyDaysAgo, now, subscriberId)
            preferences.setSimMobileTodayBytes(slotIndex, todayBytes)
            preferences.setSimMobileMonthBytes(slotIndex, monthBytes)
            Triple(todayBytes, monthBytes, totalBytes)
        } else if (isDefaultDataSim) {
            val rawMobileToday = queryBytes(ConnectivityManager.TYPE_MOBILE, startOfToday, now)
            val rawMobileMonth = queryBytes(ConnectivityManager.TYPE_MOBILE, startOfMonth, now)
            val rawMobileTotal = queryBytes(ConnectivityManager.TYPE_MOBILE, thirtyDaysAgo, now)
            preferences.setSimMobileTodayBytes(slotIndex, rawMobileToday)
            preferences.setSimMobileMonthBytes(slotIndex, rawMobileMonth)
            Triple(rawMobileToday, rawMobileMonth, rawMobileTotal)
        } else {
            val storedToday = preferences.getSimMobileTodayBytes(slotIndex, 0L)
            val storedMonth = preferences.getSimMobileMonthBytes(slotIndex, 0L)
            Triple(storedToday, storedMonth, storedMonth)
        }

        NetworkUsageSummary(
            mobileTodayBytes = simMobileToday,
            mobileMonthBytes = simMobileMonth,
            wifiTodayBytes = wifiToday,
            wifiMonthBytes = wifiMonth,
            mobileTotalBytes = simMobileTotal,
            wifiTotalBytes = wifiTotal,
            hasUsagePermission = true
        )
    }

    @SuppressLint("MissingPermission", "HardwareIds")
    @Suppress("DEPRECATION", "HardwareIds")
    private fun resolveSubscriberIdSafely(subId: Int?): String? {
        if (subId == null || Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) return null
        val hasPhonePerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasPhonePerm) return null
        return try {
            val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
            val subTm = tm?.createForSubscriptionId(subId)
            subTm?.subscriberId?.takeIf { it.isNotBlank() }
        } catch (_: SecurityException) {
            null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchAppUsage(timeRange: TimeRange, billingStartDay: Int): List<AppUsageItem> = withContext(Dispatchers.IO) {
        if (!hasUsageStatsPermission()) {
            return@withContext emptyList()
        }

        val now = System.currentTimeMillis()
        val startTime = when (timeRange) {
            TimeRange.TODAY -> getStartOfToday()
            TimeRange.WEEK -> now - (7L * 24 * 60 * 60 * 1000)
            TimeRange.MONTH -> getStartOfBillingCycle(billingStartDay)
        }

        val installedApps = try {
            packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
        } catch (_: Exception) {
            emptyList<ApplicationInfo>()
        }

        val rawItems = mutableListOf<RawUidUsage>()
        var grandTotalBytes = 0L

        // Group apps by UID, including all installed packages to ensure exact synchronization
        val uidToApps = installedApps.groupBy { it.uid }

        // Query device-level summaries over the requested range to match system telemetry
        val deviceMobileTotal = queryBytes(ConnectivityManager.TYPE_MOBILE, startTime, now)
        val deviceWifiTotal = queryBytes(ConnectivityManager.TYPE_WIFI, startTime, now)

        for ((uid, apps) in uidToApps) {
            val primaryApp = apps.firstOrNull { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 } ?: apps.first()

            val mobileBytes = queryAppBytes(ConnectivityManager.TYPE_MOBILE, uid, startTime, now)
            val wifiBytes = queryAppBytes(ConnectivityManager.TYPE_WIFI, uid, startTime, now)
            val total = mobileBytes + wifiBytes

            if (total > 0L) {
                val name = try {
                    packageManager.getApplicationLabel(primaryApp).toString()
                } catch (_: Exception) {
                    primaryApp.packageName
                }

                grandTotalBytes += total
                rawItems.add(
                    RawUidUsage(
                        appInfo = primaryApp,
                        appName = name,
                        mobileBytes = mobileBytes,
                        wifiBytes = wifiBytes,
                        totalBytes = total
                    )
                )
            }
        }

        // Sort descending first, then load icons only for top entries
        val sorted = rawItems.sortedByDescending { it.totalBytes }
        val finalTotal = if (grandTotalBytes > 0L) grandTotalBytes else (deviceMobileTotal + deviceWifiTotal).coerceAtLeast(1L)

        sorted.mapIndexed { index, raw ->
            val icon = if (index < MAX_EAGER_ICONS) {
                try {
                    packageManager.getApplicationIcon(raw.appInfo)
                } catch (_: Exception) {
                    null
                }
            } else {
                null
            }
            AppUsageItem(
                packageName = raw.appInfo.packageName,
                appName = raw.appName,
                icon = icon,
                mobileBytes = raw.mobileBytes,
                wifiBytes = raw.wifiBytes,
                totalBytes = raw.totalBytes,
                percentageOfTotal = (raw.totalBytes.toFloat() / finalTotal.toFloat()).coerceIn(0f, 1f)
            )
        }
    }

    /**
     * Queries all-time historical network consumption combining Cellular and Wi-Fi data
     * for the all-time ranking competition.
     */
    suspend fun fetchAllTimeRankedAppUsage(): List<AppUsageItem> = withContext(Dispatchers.IO) {
        if (!hasUsageStatsPermission()) {
            return@withContext emptyList()
        }

        val now = System.currentTimeMillis()
        // Query from epoch (0L) to capture all historical recorded usage on the device
        val startTime = 0L

        val installedApps = try {
            packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
        } catch (_: Exception) {
            emptyList<ApplicationInfo>()
        }

        val rawItems = mutableListOf<RawUidUsage>()
        var grandTotalBytes = 0L
        val uidToApps = installedApps.groupBy { it.uid }

        for ((uid, apps) in uidToApps) {
            val primaryApp = apps.firstOrNull { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 } ?: apps.first()

            val mobileBytes = queryAppBytes(ConnectivityManager.TYPE_MOBILE, uid, startTime, now)
            val wifiBytes = queryAppBytes(ConnectivityManager.TYPE_WIFI, uid, startTime, now)
            val totalCombined = mobileBytes + wifiBytes

            if (totalCombined > 0L) {
                val name = try {
                    packageManager.getApplicationLabel(primaryApp).toString()
                } catch (_: Exception) {
                    primaryApp.packageName
                }

                grandTotalBytes += totalCombined
                rawItems.add(
                    RawUidUsage(
                        appInfo = primaryApp,
                        appName = name,
                        mobileBytes = mobileBytes,
                        wifiBytes = wifiBytes,
                        totalBytes = totalCombined
                    )
                )
            }
        }

        // Strict descending sort by total combined (Cellular + Wi-Fi), then load icons for top entries
        val sorted = rawItems.sortedByDescending { it.totalBytes }
        val finalTotal = if (grandTotalBytes > 0L) grandTotalBytes else 1L

        sorted.mapIndexed { index, raw ->
            val icon = if (index < MAX_EAGER_ICONS) {
                try {
                    packageManager.getApplicationIcon(raw.appInfo)
                } catch (_: Exception) {
                    null
                }
            } else {
                null
            }
            AppUsageItem(
                packageName = raw.appInfo.packageName,
                appName = raw.appName,
                icon = icon,
                mobileBytes = raw.mobileBytes,
                wifiBytes = raw.wifiBytes,
                totalBytes = raw.totalBytes,
                percentageOfTotal = (raw.totalBytes.toFloat() / finalTotal.toFloat()).coerceIn(0f, 1f)
            )
        }
    }

    private data class RawUidUsage(
        val appInfo: ApplicationInfo,
        val appName: String,
        val mobileBytes: Long,
        val wifiBytes: Long,
        val totalBytes: Long
    )

    private fun queryBytes(networkType: Int, startTime: Long, endTime: Long, subscriberId: String? = null): Long {
        return try {
            val bucket = networkStatsManager.querySummaryForDevice(networkType, subscriberId, startTime, endTime)
            bucket.rxBytes + bucket.txBytes
        } catch (_: Exception) {
            0L
        }
    }

    private fun queryAppBytes(networkType: Int, uid: Int, startTime: Long, endTime: Long): Long {
        var stats: NetworkStats? = null
        return try {
            var total = 0L
            stats = networkStatsManager.queryDetailsForUid(networkType, null, startTime, endTime, uid)
            val bucket = NetworkStats.Bucket()
            while (stats.hasNextBucket()) {
                stats.getNextBucket(bucket)
                if (bucket.state == NetworkStats.Bucket.STATE_ALL ||
                    bucket.state == NetworkStats.Bucket.STATE_FOREGROUND ||
                    bucket.state == NetworkStats.Bucket.STATE_DEFAULT
                ) {
                    total += (bucket.rxBytes + bucket.txBytes)
                }
            }
            total
        } catch (_: Exception) {
            0L
        } finally {
            try {
                stats?.close()
            } catch (_: Exception) {
            }
        }
    }

    private fun getStartOfToday(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun getStartOfBillingCycle(cycleStartDay: Int): Long {
        return calculateStartOfBillingCycle(cycleStartDay)
    }

    fun getDaysRemainingInCycle(cycleStartDay: Int): Int {
        return calculateDaysRemainingInCycle(cycleStartDay)
    }

    companion object {
        private const val MAX_EAGER_ICONS = 60

        fun calculateStartOfBillingCycle(
            cycleStartDay: Int,
            referenceCal: Calendar = Calendar.getInstance()
        ): Long {
            val cal = referenceCal.clone() as Calendar
            val currentDay = cal.get(Calendar.DAY_OF_MONTH)
            val maxDaysThisMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            val resetDayThisMonth = cycleStartDay.coerceIn(1, maxDaysThisMonth)
            if (currentDay < resetDayThisMonth) {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.add(Calendar.MONTH, -1)
            }
            val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            val validDay = cycleStartDay.coerceIn(1, maxDays)
            cal.set(Calendar.DAY_OF_MONTH, validDay)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        }

        fun calculateDaysRemainingInCycle(
            cycleStartDay: Int,
            referenceCal: Calendar = Calendar.getInstance()
        ): Int {
            val maxDaysThisMonth = referenceCal.getActualMaximum(Calendar.DAY_OF_MONTH)
            val currentDay = referenceCal.get(Calendar.DAY_OF_MONTH)
            val resetDayThisMonth = cycleStartDay.coerceIn(1, maxDaysThisMonth)
            return if (currentDay < resetDayThisMonth) {
                resetDayThisMonth - currentDay
            } else {
                val nextCal = (referenceCal.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, 1)
                    add(Calendar.MONTH, 1)
                }
                val maxDaysNextMonth = nextCal.getActualMaximum(Calendar.DAY_OF_MONTH)
                val resetDayNextMonth = cycleStartDay.coerceIn(1, maxDaysNextMonth)
                (maxDaysThisMonth - currentDay) + resetDayNextMonth
            }
        }

        fun calculateDaysElapsedInCycle(
            cycleStartDay: Int,
            nowMs: Long = System.currentTimeMillis()
        ): Int {
            val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
            val cycleStartMs = calculateStartOfBillingCycle(cycleStartDay, cal)
            val elapsedMs = (nowMs - cycleStartMs).coerceAtLeast(0L)
            return ((elapsedMs / (1000L * 60 * 60 * 24)).toInt() + 1).coerceIn(1, 31)
        }
    }
}
