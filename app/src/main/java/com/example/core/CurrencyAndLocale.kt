package com.example.core

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

enum class SupportedCurrency(
    val code: String,
    val symbol: String,
    val displayName: String,
    val ratePerUsd: Double
) {
    USD("USD", "$", "US Dollar", 1.0),
    PKR("PKR", "Rs", "Pakistani Rupee", 278.50),
    GBP("GBP", "£", "British Pound", 0.79),
    AED("AED", "AED", "UAE Dirham", 3.67),
    SAR("SAR", "SAR", "Saudi Riyal", 3.75);

    fun convertFromUsd(amountUsd: Double): Double = amountUsd * ratePerUsd

    fun formatFromUsd(amountUsd: Double): String {
        val converted = convertFromUsd(amountUsd)
        val nf = NumberFormat.getNumberInstance(Locale.US)
        return when (this) {
            PKR -> "$symbol ${nf.format(converted.roundToLong())}"
            else -> {
                nf.minimumFractionDigits = 2
                nf.maximumFractionDigits = 2
                "$symbol${nf.format(converted)}"
            }
        }
    }

    fun formatRaw(amount: Double): String {
        val nf = NumberFormat.getNumberInstance(Locale.US)
        return when (this) {
            PKR -> "$symbol ${nf.format(amount.roundToLong())}"
            else -> {
                nf.minimumFractionDigits = 2
                nf.maximumFractionDigits = 2
                "$symbol${nf.format(amount)}"
            }
        }
    }

    companion object {
        fun fromCode(code: String): SupportedCurrency =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: USD
    }
}

val GlobalMarkets = listOf(
    "Pakistan",
    "United States",
    "United Kingdom",
    "United Arab Emirates",
    "Saudi Arabia",
    "International"
)

data class AppStrings(
    val code: String,
    val home: String,
    val market: String,
    val wholesale: String,
    val services: String,
    val aiAssistant: String,
    val dashboard: String,
    val cart: String,
    val checkout: String,
    val orders: String,
    val messages: String,
    val profile: String,
    val settings: String,
    val admin: String,
    val support: String,
    val welcomeBack: String,
    val searchPlaceholder: String,
    val totalSales: String,
    val revenue: String,
    val customers: String,
    val askAiHint: String,
    val signOut: String,
    val testModeNotice: String
)

fun stringsFor(language: String): AppStrings = if (language == "ur") {
    AppStrings(
        code = "ur",
        home = "ہوم",
        market = "مارکیٹ",
        wholesale = "ہول سیل",
        services = "سروسز",
        aiAssistant = "اے آئی اسسٹنٹ",
        dashboard = "ڈیش بورڈ",
        cart = "کارٹ",
        checkout = "چیک آؤٹ",
        orders = "آرڈرز",
        messages = "پیغامات",
        profile = "پروفائل",
        settings = "سیٹنگز",
        admin = "ایڈمن پینل",
        support = "مدد اور سپورٹ",
        welcomeBack = "خوش آمدید",
        searchPlaceholder = "مصنوعات یا خدمات تلاش کریں...",
        totalSales = "کل فروخت",
        revenue = "کل آمدنی",
        customers = "صارفین",
        askAiHint = "اپنے کاروبار کے بارے میں اے آئی سے پوچھیں...",
        signOut = "سائن آؤٹ",
        testModeNotice = "ٹیسٹ موڈ — کوئی حقیقی ادائیگی نہیں کاٹی جائے گی"
    )
} else {
    AppStrings(
        code = "en",
        home = "Home",
        market = "Market",
        wholesale = "Wholesale",
        services = "Services",
        aiAssistant = "Nexora AI",
        dashboard = "Dashboard",
        cart = "Cart",
        checkout = "Checkout",
        orders = "Orders",
        messages = "Messages",
        profile = "Profile",
        settings = "Settings",
        admin = "Admin Panel",
        support = "Help & Support",
        welcomeBack = "Welcome back",
        searchPlaceholder = "Search products, wholesale, services...",
        totalSales = "Total Sales",
        revenue = "Revenue",
        customers = "Customers",
        askAiHint = "Ask Nexora AI about your business...",
        signOut = "Sign Out",
        testModeNotice = "TEST MODE — No real charges are processed until live merchant keys are configured"
    )
}
