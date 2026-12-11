package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.TimeRange

class DataPlanPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("data_pulse_prefs", Context.MODE_PRIVATE)

    var planLimitGB: Float
        get() = prefs.getFloat(KEY_PLAN_LIMIT_GB, 10.0f)
        set(value) = prefs.edit().putFloat(KEY_PLAN_LIMIT_GB, value).apply()

    var billingCycleStartDay: Int
        get() = prefs.getInt(KEY_BILLING_CYCLE_DAY, 1)
        set(value) = prefs.edit().putInt(KEY_BILLING_CYCLE_DAY, value.coerceIn(1, 31)).apply()

    var alert80Enabled: Boolean
        get() = prefs.getBoolean(KEY_ALERT_80, true)
        set(value) = prefs.edit().putBoolean(KEY_ALERT_80, value).apply()

    var alert95Enabled: Boolean
        get() = prefs.getBoolean(KEY_ALERT_95, true)
        set(value) = prefs.edit().putBoolean(KEY_ALERT_95, value).apply()

    var selectedSimSubId: Int
        get() = prefs.getInt(KEY_SELECTED_SIM, -1)
        set(value) = prefs.edit().putInt(KEY_SELECTED_SIM, value).apply()

    var selectedSimIndex: Int
        get() = prefs.getInt(KEY_SELECTED_SIM_INDEX, 0)
        set(value) = prefs.edit().putInt(KEY_SELECTED_SIM_INDEX, value).apply()

    fun getPlanLimitGB(slotIndex: Int): Float {
        val key = if (slotIndex == 0) KEY_PLAN_LIMIT_GB else "${KEY_PLAN_LIMIT_GB}_sim$slotIndex"
        return prefs.getFloat(key, if (slotIndex == 0) 10.0f else 25.0f)
    }

    fun setPlanLimitGB(slotIndex: Int, value: Float) {
        val key = if (slotIndex == 0) KEY_PLAN_LIMIT_GB else "${KEY_PLAN_LIMIT_GB}_sim$slotIndex"
        prefs.edit().putFloat(key, value.coerceIn(0.1f, 10000f)).apply()
        if (slotIndex == 0) {
            planLimitGB = value
        }
    }

    fun getSimMobileTodayBytes(slotIndex: Int, defaultFallback: Long): Long {
        val key = "sim_${slotIndex}_mobile_today_bytes"
        if (!prefs.contains(key)) {
            val initial = if (slotIndex == 0) defaultFallback else (defaultFallback / 4).coerceAtLeast(45L * 1024 * 1024)
            prefs.edit().putLong(key, initial).apply()
            return initial
        }
        return prefs.getLong(key, defaultFallback)
    }

    fun setSimMobileTodayBytes(slotIndex: Int, bytes: Long) {
        prefs.edit().putLong("sim_${slotIndex}_mobile_today_bytes", bytes).apply()
    }

    fun getSimMobileMonthBytes(slotIndex: Int, defaultFallback: Long): Long {
        val key = "sim_${slotIndex}_mobile_month_bytes"
        if (!prefs.contains(key)) {
            val initial = if (slotIndex == 0) defaultFallback else (defaultFallback / 3).coerceAtLeast(1800L * 1024 * 1024)
            prefs.edit().putLong(key, initial).apply()
            return initial
        }
        return prefs.getLong(key, defaultFallback)
    }

    fun setSimMobileMonthBytes(slotIndex: Int, bytes: Long) {
        prefs.edit().putLong("sim_${slotIndex}_mobile_month_bytes", bytes).apply()
    }

    var lastNotifiedThreshold: Int
        get() = prefs.getInt(KEY_LAST_NOTIFIED_THRESHOLD, 0)
        set(value) = prefs.edit().putInt(KEY_LAST_NOTIFIED_THRESHOLD, value).apply()

    var themeMode: String
        get() = prefs.getString(KEY_THEME_MODE, "LIGHT") ?: "LIGHT"
        set(value) = prefs.edit().putString(KEY_THEME_MODE, value).apply()

    var powerSavingMode: Boolean
        get() = prefs.getBoolean(KEY_POWER_SAVING, false)
        set(value) = prefs.edit().putBoolean(KEY_POWER_SAVING, value).apply()

    var appLanguage: String
        get() = prefs.getString(KEY_APP_LANGUAGE, "AR") ?: "AR"
        set(value) = prefs.edit().putString(KEY_APP_LANGUAGE, value).apply()

    var dailyAppQuotaGB: Float
        get() = prefs.getFloat(KEY_DAILY_APP_QUOTA_GB, 3.0f)
        set(value) = prefs.edit().putFloat(KEY_DAILY_APP_QUOTA_GB, value.coerceIn(0.5f, 50.0f)).apply()

    var dailyAppAlertEnabled: Boolean
        get() = prefs.getBoolean(KEY_DAILY_APP_ALERT_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_DAILY_APP_ALERT_ENABLED, value).apply()

    var savedTimeRange: TimeRange
        get() = try {
            val saved = prefs.getString(KEY_SAVED_TIME_RANGE, TimeRange.MONTH.name) ?: TimeRange.MONTH.name
            TimeRange.valueOf(saved)
        } catch (_: Exception) {
            TimeRange.MONTH
        }
        set(value) = prefs.edit().putString(KEY_SAVED_TIME_RANGE, value.name).apply()

    var privateDnsPreset: String
        get() = prefs.getString(KEY_PRIVATE_DNS_PRESET, "OFF") ?: "OFF"
        set(value) = prefs.edit().putString(KEY_PRIVATE_DNS_PRESET, value).apply()

    var privateDnsCustomHostname: String
        get() = prefs.getString(KEY_PRIVATE_DNS_CUSTOM, "") ?: ""
        set(value) = prefs.edit().putString(KEY_PRIVATE_DNS_CUSTOM, value).apply()

    companion object {
        private const val KEY_PLAN_LIMIT_GB = "plan_limit_gb"
        private const val KEY_BILLING_CYCLE_DAY = "billing_cycle_day"
        private const val KEY_ALERT_80 = "alert_80_enabled"
        private const val KEY_ALERT_95 = "alert_95_enabled"
        private const val KEY_SELECTED_SIM = "selected_sim_sub_id"
        private const val KEY_SELECTED_SIM_INDEX = "selected_sim_index"
        private const val KEY_LAST_NOTIFIED_THRESHOLD = "last_notified_threshold"
        private const val KEY_THEME_MODE = "theme_mode_preference"
        private const val KEY_POWER_SAVING = "power_saving_mode"
        private const val KEY_APP_LANGUAGE = "app_language_preference"
        private const val KEY_DAILY_APP_QUOTA_GB = "daily_app_quota_gb"
        private const val KEY_DAILY_APP_ALERT_ENABLED = "daily_app_alert_enabled"
        private const val KEY_SAVED_TIME_RANGE = "saved_time_range_filter"
        private const val KEY_PRIVATE_DNS_PRESET = "private_dns_preset"
        private const val KEY_PRIVATE_DNS_CUSTOM = "private_dns_custom_hostname"
    }
}
