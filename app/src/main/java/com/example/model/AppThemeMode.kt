package com.example.model

/**
 * Clean luxury appearance modes aligned with the signature Periwinkle Cloud & Obsidian aesthetic.
 */
enum class AppThemeMode(
    val titleEn: String,
    val titleAr: String,
    val descEn: String,
    val descAr: String,
    val isDark: Boolean = false
) {
    SYSTEM(
        titleEn = "Follow System",
        titleAr = "اتبع النظام",
        descEn = "Automatic Day & Night",
        descAr = "تبديل تلقائي حسب الهاتف",
        isDark = false
    ),
    LIGHT_MODE(
        titleEn = "Cloud Luxury",
        titleAr = "سحابي فاخر",
        descEn = "Periwinkle Mist & Pure White",
        descAr = "سحابي ناعم وبطاقات بيضاء نقية",
        isDark = false
    ),
    DARK_MODE(
        titleEn = "Obsidian Night",
        titleAr = "أوبسيديان ليلي",
        descEn = "Deep Slate & Electric Blue",
        descAr = "داكن فخم وأزرق كهربائي",
        isDark = true
    );

    fun getDisplayName(lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC) titleAr else titleEn

    fun getDescription(lang: AppLanguage): String =
        if (lang == AppLanguage.ARABIC) descAr else descEn
}

typealias AppTheme = AppThemeMode
