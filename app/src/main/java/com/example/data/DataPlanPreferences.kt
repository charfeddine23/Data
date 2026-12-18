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

    fun getBillingCycleStartDay(slotIndex: Int): Int {
        val key = if (slotIndex == 0) KEY_BILLING_CYCLE_DAY else "${KEY_BILLING_CYCLE_DAY}_sim$slotIndex"
        return prefs.getInt(key, billingCycleStartDay).coerceIn(1, 31)
    }

    fun setBillingCycleStartDay(slotIndex: Int, day: Int) {
        val clamped = day.coerceIn(1, 31)
        val key = if (slotIndex == 0) KEY_BILLING_CYCLE_DAY else "${KEY_BILLING_CYCLE_DAY}_sim$slotIndex"
        prefs.edit().putInt(key, clamped).apply()
        if (slotIndex == 0) {
            billingCycleStartDay = clamped
        }
    }

    fun getSimMobileTodayBytes(slotIndex: Int, defaultFallback: Long): Long {
        val key = "sim_${slotIndex}_mobile_today_bytes"
        if (!prefs.contains(key)) {
            return if (slotIndex == 0) defaultFallback else 0L
        }
        return prefs.getLong(key, defaultFallback)
    }

    fun setSimMobileTodayBytes(slotIndex: Int, bytes: Long) {
        prefs.edit().putLong("sim_${slotIndex}_mobile_today_bytes", bytes).apply()
    }

    fun getSimMobileMonthBytes(slotIndex: Int, defaultFallback: Long): Long {
        val key = "sim_${slotIndex}_mobile_month_bytes"
        if (!prefs.contains(key)) {
            return if (slotIndex == 0) defaultFallback else 0L
        }
        return prefs.getLong(key, defaultFallback)
    }

    fun setSimMobileMonthBytes(slotIndex: Int, bytes: Long) {
        prefs.edit().putLong("sim_${slotIndex}_mobile_month_bytes", bytes).apply()
    }

    fun getLastNotifiedThreshold(slotIndex: Int): Int {
        val key = if (slotIndex == 0) KEY_LAST_NOTIFIED_THRESHOLD else "${KEY_LAST_NOTIFIED_THRESHOLD}_sim$slotIndex"
        return prefs.getInt(key, 0)
    }

    fun setLastNotifiedThreshold(slotIndex: Int, value: Int) {
        val key = if (slotIndex == 0) KEY_LAST_NOTIFIED_THRESHOLD else "${KEY_LAST_NOTIFIED_THRESHOLD}_sim$slotIndex"
        prefs.edit().putInt(key, value).apply()
    }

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

    var appSettings: com.example.model.AppSettings
        get() = com.example.model.AppSettings(
            liquidGlass = prefs.getBoolean(KEY_LIQUID_GLASS, false),
            glassPerformance = prefs.getBoolean(KEY_GLASS_PERFORMANCE, false),
            progressiveBlur = prefs.getBoolean(KEY_PROGRESSIVE_BLUR, false),
            reduceDynamicBlur = prefs.getBoolean(KEY_REDUCE_DYNAMIC_BLUR, false),
            reduceAnimation = prefs.getBoolean(KEY_REDUCE_ANIMATION, false)
        )
        set(value) {
            prefs.edit()
                .putBoolean(KEY_LIQUID_GLASS, value.liquidGlass)
                .putBoolean(KEY_GLASS_PERFORMANCE, value.glassPerformance)
                .putBoolean(KEY_PROGRESSIVE_BLUR, value.progressiveBlur)
                .putBoolean(KEY_REDUCE_DYNAMIC_BLUR, value.reduceDynamicBlur)
                .putBoolean(KEY_REDUCE_ANIMATION, value.reduceAnimation)
                .apply()
        }

    companion object {
        private const val KEY_PLAN_LIMIT_GB = "plan_limit_gb"
        private const val KEY_BILLING_CYCLE_DAY = "billing_cycle_day"
        private const val KEY_ALERT_80 = "alert_80_enabled"
        private const val KEY_ALERT_95 = "alert_95_enabled"
        private const val KEY_SELECTED_SIM_INDEX = "selected_sim_index"
        private const val KEY_LAST_NOTIFIED_THRESHOLD = "last_notified_threshold"
        private const val KEY_THEME_MODE = "theme_mode_preference"
        private const val KEY_POWER_SAVING = "power_saving_mode"
        private const val KEY_APP_LANGUAGE = "app_language_preference"
        private const val KEY_DAILY_APP_QUOTA_GB = "daily_app_quota_gb"
        private const val KEY_DAILY_APP_ALERT_ENABLED = "daily_app_alert_enabled"
        private const val KEY_SAVED_TIME_RANGE = "saved_time_range_filter"
        private const val KEY_LIQUID_GLASS = "liquid_glass_enabled"
        private const val KEY_GLASS_PERFORMANCE = "liquid_glass_performance"
        private const val KEY_PROGRESSIVE_BLUR = "liquid_glass_progressive_blur"
        private const val KEY_REDUCE_DYNAMIC_BLUR = "liquid_glass_reduce_dynamic_blur"
        private const val KEY_REDUCE_ANIMATION = "liquid_glass_reduce_animation"
    }
}
