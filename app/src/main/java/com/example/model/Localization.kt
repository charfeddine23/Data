package com.example.model

enum class AppLanguage(val code: String, val displayName: String) {
    ARABIC("AR", "العربية"),
    ENGLISH("EN", "English")
}

object AppStrings {
    // Navigation
    fun navPulse(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "النبض" else "Pulse"
    fun navUsage(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الاستهلاك" else "Usage"
    fun navSpeed(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "عداد السرعة" else "Speed Meter"
    fun navForecast(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "التحليل الذكي" else "Smart Forecast"
    fun navRank(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الرتبة" else "Rank"
    fun navSettings(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الإعدادات" else "Settings"

    // Rank / Competition
    fun rankTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الرتبة" else "Rank"
    fun rankPodiumTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "منصة أبطال الاستهلاك" else "Champions Podium"
    fun rankFirst(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الرتبة الأولى" else "1st Place"
    fun rankRemaining(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "باقي التطبيقات" else "Other Applications"
    fun rankTotalCombined(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "مجموع استهلاك البيانات والواي فاي" else "Combined Cellular & Wi-Fi Data"
    fun rankAllTimeBadge(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "على مر التاريخ" else "All-Time Record"

    // Connection
    fun wifiActive(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "واي فاي" else "Wi-Fi"
    fun cellular5g(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "شبكة 5G" else "5G Cellular"
    fun cellularGeneric(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "بيانات الجوال" else "Cellular"
    fun ethernet(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إيثرنت" else "Ethernet"
    fun disconnected(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "غير متصل" else "Disconnected"

    // Dashboard & Speed Metrics
    fun upload(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "رفع" else "Upload"
    fun peak(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الذروة" else "Peak"
    fun ms(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "مللي ثانية" else "ms"

    // Monthly Plan Quota
    fun monthlyPlanTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "باقة البيانات الشهرية" else "Monthly Data Plan"
    fun editCap(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تعديل الحد" else "Edit Cap"
    fun remaining(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "متبقي" else "Remaining"
    fun daysRemaining(days: Int, lang: AppLanguage) = if (lang == AppLanguage.ARABIC) {
        when (days) {
            0 -> "ينتهي اليوم"
            1 -> "يوم واحد متبقٍ في الدورة"
            2 -> "يومان متبقيان في الدورة"
            in 3..10 -> "$days أيام متبقية في الدورة"
            else -> "$days يوماً متبقياً في الدورة"
        }
    } else {
        if (days == 1) "1 day remaining in cycle" else "$days days remaining in cycle"
    }

    // Actions & Search
    fun refresh(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تحديث" else "Refresh"
    fun searchApps(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "البحث في التطبيقات المثبتة..." else "Search installed applications..."
    fun noMatchingApps(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "لم يتم العثور على تطبيقات مطابقة" else "No matching apps found"
    fun noAppTraffic(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "لا يوجد استهلاك شبكة مسجل لهذه الفترة" else "No app network traffic recorded for this period"

    // Time ranges
    fun timeToday(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "اليوم" else "Today"
    fun timeWeek(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "هذا الأسبوع" else "This Week"
    fun timeMonth(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "هذا الشهر" else "This Month"

    // Filters
    fun filterAll(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "جميع الشبكات" else "All Traffic"
    fun filterCellular(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "بيانات الجوال" else "Mobile Data"
    fun filterWifi(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "واي فاي" else "Wi-Fi"

    // Diagnostics & Speed Meter
    fun localIp(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "عنوان IP المحلي" else "Local IP Address"
    fun copiedShort(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تم النسخ ✓" else "Copied ✓"

    // Settings
    fun appLanguageSection(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "لغة التطبيق" else "APP LANGUAGE"
    fun themeSystem(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تلقائي (الهاتف)" else "Auto"
    fun planLimitSection(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "حد باقة البيانات الشهرية" else "MONTHLY DATA PLAN LIMIT"
    fun customLimitLabel(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الحد المخصص (غيغابايت)" else "Custom Limit (GB)"
    fun billingCycleSection(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "يوم تجديد باقة البيانات" else "Billing Cycle Reset Day"
    fun billingCycleDay(day: Int, lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "اليوم $day من كل شهر" else "Day $day of every month"

    fun alert80Title(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تنبيه تحذيري عند 80%" else "Warning Alert at 80%"
    fun alert80Desc(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إشعار عند استهلاك 80% من سعة باقة البيانات" else "Notifies when 80% of data plan is consumed"
    fun alert95Title(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تنبيه حرج عند 95%" else "Critical Alert at 95%"
    fun alert95Desc(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تحذير عاجل قبل نفاد باقة البيانات تماماً" else "Urgent alert before hitting plan cap"

    fun powerSavingTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "وضع توفير الطاقة" else "Power Saving Mode"
    fun powerSavingActive(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الوضع الاقتصادي نشط: تم تقليل فحص الشبكة إلى 3 ثوانٍ لتوفير شحن البطارية" else "Eco Mode Active: Network polling reduced to 3s to save battery"
    fun powerSavingInactive(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "دقة عالية: فحص استهلاك الشبكة في الوقت الفعلي كل ثانية واحدة" else "High Accuracy: Real-time 1s network polling active"

    fun usageAccess(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إذن الوصول للاستخدام" else "Usage Access"
    fun permGranted(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "ممنوح - التحليلات التاريخية الدقيقة مفعلة" else "Granted - Full historical analytics active"
    fun permNotGranted(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "غير ممنوح - يقتصر على جلسة الاستخدام الحالية" else "Not Granted - Real-time session only"
    fun grantPerm(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "منح الإذن" else "Grant"
    fun restrictedGuideQ(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "هل الإعداد مقيّد أو غير متاح في أندرويد 13+؟" else "Setting disabled or restricted on Android 13+?"
    fun viewGuide(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "عرض الدليل ←" else "View Guide →"

    // Usage Permission Card & Restricted Settings
    fun permCardTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "مطلوب إذن الوصول للاستخدام (محلياً فقط)" else "Usage Access Permission Required (Local Only)"
    fun privacySafe(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "آمن وخصوصية 100% - لا يتم جمع أو مشاركة أي بيانات إطلاقاً." else "100% Secure & Private - No personal data collected or shared."
    fun permCardDesc(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "يحتاج تطبيق HyperNet إلى إذن الوصول للاستخدام لحساب استهلاك التطبيقات وبيانات الجوال والواي فاي بدقة عبر نظام أندرويد. لا يتم رفع أو حفظ أي بيانات خاصة خارج جهازك." else "HyperNet requires Usage Access permission to calculate per-app cellular and Wi-Fi data accurately via Android NetworkStatsManager. No private data is ever collected or sent off device."
    fun restrictedSettingsHelp(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إعداد مقيّد؟" else "Restricted Setting?"
    fun restrictedDialogTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "حل مشكلة الإعدادات المقيدة" else "Resolve Restricted Settings (Android 13+)"
    fun restrictedDialogDesc(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إذا ظهرت لك رسالة أندرويد 13+: 'إعداد مقيّد - حفاظاً على أمانك، هذا الإعداد غير متاح حالياً'، اتبع الخطوات السهلة التالية:" else "If Android 13+ displays 'Restricted setting - For your security, this setting is currently unavailable', follow these quick steps:"
    fun step1Title(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "فتح معلومات التطبيق" else "Open App Info"
    fun step1Desc(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "اضغط على زر 'معلومات التطبيق' بالأسفل للانتقال لصفحة HyperNet بالنظام." else "Tap 'App Info' below to navigate to the system settings page for HyperNet."
    fun step2Title(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "السماح بالإعدادات المقيدة" else "Allow Restricted Settings"
    fun step2Desc(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "اضغط على القائمة (⋮) أعلى اليمين، واختر 'السماح بالإعدادات المقيدة' ثم قم بتأكيد بصمتك أو رمز القفل." else "Tap the top-right menu (⋮), choose 'Allow restricted settings', and verify your biometric or PIN."
    fun step3Title(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تفعيل إذن الوصول للاستخدام" else "Enable Usage Access"
    fun step3Desc(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "عد للتطبيق واضغط على 'إذن الاستخدام' لتفعيل مفتاح HyperNet بنجاح." else "Return here and tap 'Usage Access' to switch the HyperNet toggle on."
    fun btnAppInfo(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "1. معلومات التطبيق" else "1. App Info"
    fun btnUsagePerm(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "2. إذن الاستخدام" else "2. Usage Access"

    // Developer & About
    fun developedBy(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تطوير: Charfeddine Ka" else "Developed by Charfeddine Ka"
    fun appVersionInfo(lang: AppLanguage): String {
        val v = com.example.BuildConfig.VERSION_NAME
        return if (lang == AppLanguage.ARABIC) "الإصدار $v (v$v)" else "Version $v (v$v)"
    }

    // Per-App Customization
    fun perAppDailyLimit(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الحد اليومي المخصص" else "Daily Data Limit"
    fun perAppAlertToggle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تفعيل التنبيه اليومي لهذا التطبيق" else "Enable Daily Alert for this App"
    fun perAppCurrentUsage(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الاستهلاك المسجل:" else "Recorded Traffic:"
    fun perAppSaveBtn(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "حفظ التخصيص" else "Save Settings"

    // Smart Data Forecasting & Analytics
    fun forecastBurnRate(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "معدل الحرق اليومي" else "Daily Burn Rate"
    fun forecastDaysToDeplete(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "النفاد المتوقع" else "Depletion In"
    fun statusCritical(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "حرج: وشيك النفاد" else "Critical Risk"
    fun statusEarlyWarning(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تنبيه: نفاد مبكر" else "Early Depletion"
    fun statusSustainable(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "استهلاك متوازن" else "Sustainable Pace"
    fun statusExhausted(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تم استهلاك الباقة" else "Cap Exhausted"
    fun forecastDays(days: Int, lang: AppLanguage) = if (lang == AppLanguage.ARABIC) {
        when (days) {
            0 -> "أقل من يوم"
            1 -> "يوم واحد"
            2 -> "يومان"
            in 3..10 -> "$days أيام"
            else -> "$days يوماً"
        }
    } else {
        if (days == 1) "1 Day" else "$days Days"
    }
    fun exhaustedBanner(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "🚨 تم استهلاك كامل سعة الباقة المحددة! يرجى شحن الرصيد أو تجديد الباقة."
    else
        "🚨 Data cap has been fully exhausted! Please recharge or extend your monthly plan."

    fun smartAnalyticsTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "التحليل الذكي" else "Smart Analytics"
    fun safeRunwayBudget(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الميزانية اليومية الآمنة" else "Safe Daily Runway"
    fun safeRunwayDesc(days: Int, lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "لإنهاء الـ $days يوماً المتبقية بأمان" else "To safely complete remaining $days days"
    fun burnVelocityFast(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "أسرع من المخطط" else "Above safe pace"
    fun burnVelocityOptimal(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "ضمن الميزانية الآمنة" else "Optimal safe pace"
    fun cycleProgress(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "مسار دورة الفاتورة" else "Billing Cycle Timeline"
    fun cycleDaysElapsed(elapsed: Int, total: Int, lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "اليوم $elapsed من إجمالي $total يوماً" else "Day $elapsed of $total in cycle"
    fun recCritical(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "خطر النفاد وشيك: قلل دقة تشغيل الفيديو عبر بيانات الجوال وأوقف التحديثات التلقائية في الخلفية." else "Critical risk: Lower streaming video quality and pause background auto-updates on cellular."
    fun recWarning(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تنبيه: سرعة الحرق الحالية ستؤدي لنفاد الباقة مبكراً، قم بتنزيل الملفات الكبيرة عبر شبكات Wi-Fi." else "Warning: Your current burn rate will deplete your cap early. Offload large downloads to Wi-Fi."
    fun recSafe(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "ممتاز! استهلاكك منضبط وضمن المسار الآمن حتى موعد التجديد القادم." else "Optimal! Your mobile consumption is comfortably on track to finish with data to spare."
    fun backToPrevious(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "رجوع" else "Back"

    // Unified Plan Config & Dashboard
    fun planConfigSheetTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "ضبط الباقة والدورة الذكية" else "Plan & Cycle Config"
    fun planConfigLivePreview(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "معاينة فورية" else "LIVE PREVIEW"
    fun billingCycleDayShort(day: Int, lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "يوم التجديد: $day من الشهر" else "Resets day $day monthly"
    fun saveConfigBtn(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "حفظ الإعدادات" else "Save Plan Config"
    fun viewAll(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الكل" else "View All"

    // App Inspector Sheet
    fun unitMB(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "م.ب MB" else "MB"
    fun unitGB(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "غ.ب GB" else "GB"
    fun removeCustomLimit(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إزالة الحد المخصص" else "Remove Custom Limit"

    // Forecast What-If Simulator
    fun whatIfTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "محاكي السيناريو (ماذا لو؟)" else "What-If Runway Simulator"
    fun whatIfSubtitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "حرّك المؤشر لاختبار عمر الباقة بمعدل استهلاك مختلف" else "Adjust daily budget to simulate remaining runway"
    fun whatIfTargetBudget(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "المعدل اليومي المفترض" else "Hypothetical Daily Pace"
    fun closeLabel(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إغلاق" else "Close"

    // LiquidGlass Settings
    fun liquidGlassSettingsTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إعدادات الزجاج السائل" else "LiquidGlass Settings"
    fun liquidGlassMainTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تفعيل الزجاج السائل" else "Liquid Glass"
    fun liquidGlassMainDesc(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "التفعيل الرئيسي لتأثير الزجاج والانكسار للشريط السفلي" else "Enable live refractive Liquid Glass on the bottom bar"
    fun glassPerformanceTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "وضع الأداء للزجاج" else "Glass Performance Mode"
    fun glassPerformanceDesc(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "استبدال العدسة بتضبيب صقيعي مضاعف لتوفير الموارد" else "Replace lens refraction with frosted blur (0.25x)"
    fun progressiveBlurTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الضبابية المتدرجة العلوية" else "Progressive Top Blur"
    fun progressiveBlurDesc(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "ضبابية متدرجة ناعمة للشريط العلوي أثناء التمرير" else "Smooth EaseInOut progressive blur fade for the top bar"
    fun reduceDynamicBlurTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تقليل الضبابية الديناميكية" else "Reduce Dynamic Blur"
    fun reduceDynamicBlurDesc(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تعطيل الضبابية الديناميكية والاعتماد على لون صلب" else "Disable dynamic blur and fall back to solid surface"
    fun reduceAnimationTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تقليل الحركة والفيزياء" else "Reduce Animation"
    fun reduceAnimationDesc(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تعطيل فيزياء النابض والتحول الفوري للكبسولة" else "Disable spring physics & squash/stretch for instant transitions"
}
