package com.example.data.repository

import com.example.data.model.CurrencyOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Currency
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Supports ALL available ISO-4217 currencies via java.util.Currency, paired with live FX sync
 * from the public no-key Open Exchange Rates endpoint (open.er-api.com) and offline fallback rates.
 */
object CurrencyRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    // Fallback INR -> target rates for immediate offline responsiveness
    private val baseRatesFromInr: Map<String, Double> = mapOf(
        "INR" to 1.0,
        "USD" to 0.01195,
        "EUR" to 0.01105,
        "GBP" to 0.00942,
        "AED" to 0.0439,
        "SGD" to 0.0160,
        "JPY" to 1.85,
        "AUD" to 0.0182,
        "CAD" to 0.0164,
        "CHF" to 0.0106,
        "CNY" to 0.0865,
        "HKD" to 0.0933,
        "MYR" to 0.0562,
        "THB" to 0.435,
        "QAR" to 0.0435,
        "SAR" to 0.0448,
        "KWD" to 0.00367,
        "OMR" to 0.00460,
        "BHD" to 0.00450,
        "LKR" to 3.59,
        "BDT" to 1.40,
        "NPR" to 1.60,
        "PKR" to 3.33,
        "KRW" to 16.45,
        "IDR" to 192.0,
        "PHP" to 0.695,
        "VND" to 304.0,
        "NZD" to 0.0197,
        "ZAR" to 0.219,
        "TRY" to 0.388,
        "EGP" to 0.568,
        "BRL" to 0.0642,
        "MXN" to 0.215,
        "RUB" to 1.08,
        "SEK" to 0.125,
        "NOK" to 0.128,
        "DKK" to 0.0824,
        "PLN" to 0.0472,
        "CZK" to 0.273,
        "HUF" to 4.35,
        "ILS" to 0.0445,
        "NGN" to 17.8,
        "KES" to 1.56,
        "MAD" to 0.119,
        "CLP" to 11.2,
        "COP" to 47.2,
        "PEN" to 0.0447,
        "ARS" to 10.9,
        "TWD" to 0.386,
        "UAH" to 0.482,
        "RON" to 0.055,
        "BGN" to 0.0216,
        "ISK" to 1.65,
        "MVR" to 0.184,
        "MUR" to 0.555,
        "JOD" to 0.00847,
        "GHS" to 0.182,
        "TZS" to 31.2,
        "UGX" to 44.5,
        "ETB" to 0.688,
        "DZD" to 1.61,
        "TND" to 0.0375,
        "KZT" to 5.38,
        "GEL" to 0.0335,
        "UZS" to 151.0,
        "AZN" to 0.0203,
        "BND" to 0.0160,
        "KHR" to 49.0,
        "LAK" to 258.0,
        "MMK" to 25.1,
        "FJD" to 0.0271,
        "CRC" to 6.12,
        "DOP" to 0.706,
        "GTQ" to 0.0928,
        "UYU" to 0.468,
    )

    private val priorityOrder = listOf(
        "INR", "USD", "EUR", "GBP", "AED", "SGD", "AUD", "CAD", "JPY",
        "CHF", "QAR", "SAR", "MYR", "THB", "LKR", "CNY", "HKD", "KRW",
        "NZD", "TRY", "KWD", "OMR", "BHD", "EGP", "ZAR", "IDR", "PHP",
    )

    private val customSymbols = mapOf(
        "INR" to "₹", "USD" to "$", "EUR" to "€", "GBP" to "£", "JPY" to "¥",
        "CNY" to "¥", "KRW" to "₩", "TRY" to "₺", "RUB" to "₽", "ILS" to "₪",
        "THB" to "฿", "VND" to "₫", "PHP" to "₱", "NGN" to "₦", "UAH" to "₴",
        "PLN" to "zł", "CHF" to "CHF", "SEK" to "kr", "NOK" to "kr", "DKK" to "kr",
        "AED" to "د.إ", "SAR" to "﷼", "QAR" to "QR", "SGD" to "S$", "AUD" to "A$",
        "CAD" to "C$", "HKD" to "HK$", "NZD" to "NZ$", "MYR" to "RM", "LKR" to "Rs",
        "BDT" to "৳", "NPR" to "रू", "PKR" to "₨", "IDR" to "Rp", "BRL" to "R$",
        "MXN" to "MX$", "ZAR" to "R", "TWD" to "NT$",
    )

    fun buildCurrencyList(liveRates: Map<String, Double> = emptyMap()): List<CurrencyOption> {
        val merged = baseRatesFromInr.toMutableMap().apply { putAll(liveRates) }
        val systemCurrencies = runCatching { Currency.getAvailableCurrencies() }.getOrDefault(emptySet())
        val byCode = linkedMapOf<String, CurrencyOption>()

        // Include all system ISO-4217 currencies that have a real exchange rate (or fallback approximation disabled for non-currency codes like XTS/XXX)
        val excluded = setOf("XXX", "XTS", "XAU", "XAG", "XPD", "XPT", "XDR", "XBA", "XBB", "XBC", "XBD", "XSU", "XUA")

        for (c in systemCurrencies) {
            val code = c.currencyCode
            if (code in excluded || code.length != 3) continue
            val rate = merged[code] ?: continue
            val sym = customSymbols[code] ?: runCatching { c.getSymbol(Locale.US) }.getOrDefault(code)
            val name = runCatching { c.getDisplayName(Locale.US) }.getOrDefault(code)
            byCode[code] = CurrencyOption(
                code = code,
                name = name,
                symbol = sym,
                rateFromInr = rate,
            )
        }

        // Ensure every key from merged rates (including live API currencies) appears even if JVM lacks metadata
        for ((code, rate) in merged) {
            if (code in excluded || byCode.containsKey(code)) continue
            val sym = customSymbols[code] ?: code
            byCode[code] = CurrencyOption(
                code = code,
                name = code,
                symbol = sym,
                rateFromInr = rate,
            )
        }

        val prioritized = priorityOrder.mapNotNull { byCode[it] }
        val remaining = byCode.values
            .filter { it.code !in priorityOrder }
            .sortedBy { it.code }
        return prioritized + remaining
    }

    /**
     * Fetches live exchange rates relative to INR from open.er-api.com (no API key required).
     * Returns emptyMap() cleanly on offline/timeout so fallback rates stay active.
     */
    suspend fun fetchLiveRatesFromInr(): Map<String, Double> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url("https://open.er-api.com/v6/latest/INR")
                .header("Accept", "application/json")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext emptyMap()
                val body = resp.body?.string() ?: return@withContext emptyMap()
                val json = JSONObject(body)
                if (json.optString("result") != "success") return@withContext emptyMap()
                val ratesObj = json.optJSONObject("rates") ?: return@withContext emptyMap()
                val out = HashMap<String, Double>(ratesObj.length())
                val keys = ratesObj.keys()
                while (keys.hasNext()) {
                    val code = keys.next()
                    val v = ratesObj.optDouble(code, Double.NaN)
                    if (!v.isNaN() && v > 0.0) {
                        out[code] = v
                    }
                }
                out
            }
        }.getOrDefault(emptyMap())
    }
}
