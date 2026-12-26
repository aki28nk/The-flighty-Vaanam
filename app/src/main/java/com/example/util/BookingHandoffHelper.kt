package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.model.CabinClass
import com.example.data.model.CurrencyOption
import com.example.data.model.FlightOffer
import com.example.data.model.SearchQuery
import com.example.data.model.TripType
import com.example.data.repository.AirportCatalog
import java.net.URLEncoder
import java.util.Calendar
import java.util.Locale

data class BookingPartner(
    val id: String,
    val name: String,
    val subtitle: String,
    val url: String,
)

/**
 * Generates pre-filled deep links to trusted flight booking platforms using the user's selected
 * route, dates, trip type, passenger count, cabin class, and carrier. Uses standard HTTPS
 * `Intent.ACTION_VIEW` so Android automatically opens the installed app (App Links) or browser.
 */
object BookingHandoffHelper {

    private fun epochDayToCalendar(epochDay: Long): Calendar {
        val cal = Calendar.getInstance(Locale.US)
        cal.timeInMillis = epochDay * 86_400_000L
        return cal
    }

    private fun formatYyyyMmDd(epochDay: Long): String {
        val cal = epochDayToCalendar(epochDay)
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    private fun formatYyMmDd(epochDay: Long): String {
        val cal = epochDayToCalendar(epochDay)
        return String.format(
            Locale.US,
            "%02d%02d%02d",
            cal.get(Calendar.YEAR) % 100,
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    private fun formatDdMmYyyy(epochDay: Long): String {
        val cal = epochDayToCalendar(epochDay)
        return String.format(
            Locale.US,
            "%02d/%02d/%04d",
            cal.get(Calendar.DAY_OF_MONTH),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.YEAR),
        )
    }

    private fun fallbackDepartEpochDay(): Long {
        return (System.currentTimeMillis() / 86_400_000L) + 14L
    }

    private fun airlineHomepage(airlineCode: String, airlineName: String): String {
        return when (airlineCode.uppercase(Locale.US)) {
            "AI", "IX", "UK" -> "https://www.airindia.com"
            "6E" -> "https://www.goindigo.in"
            "EK" -> "https://www.emirates.com"
            "BA" -> "https://www.britishairways.com"
            "QR" -> "https://www.qatarairways.com"
            "SQ" -> "https://www.singaporeair.com"
            "EY" -> "https://www.etihad.com"
            "LH" -> "https://www.lufthansa.com"
            "AF" -> "https://www.airfrance.com"
            "KL" -> "https://www.klm.com"
            "TK" -> "https://www.turkishairlines.com"
            "VS" -> "https://www.virginatlantic.com"
            "QF" -> "https://www.qantas.com"
            "JL" -> "https://www.jal.co.jp"
            "CX" -> "https://www.cathaypacific.com"
            "LX" -> "https://www.swiss.com"
            "AA" -> "https://www.aa.com"
            "UA" -> "https://www.united.com"
            "DL" -> "https://www.delta.com"
            else -> "https://www.google.com/search?q=" + URLEncoder.encode("$airlineName official flight booking", "UTF-8")
        }
    }

    fun buildBookingPartners(offer: FlightOffer, query: SearchQuery): List<BookingPartner> {
        val rawOrigin = offer.originIata.uppercase(Locale.US)
        val rawDest = offer.destinationIata.uppercase(Locale.US)
        val mm = offer.multiModalInfo
        val gatewayIata = mm?.gatewayIata?.uppercase(Locale.US)
            ?: if (offer.stopPathLabel.contains("PUQ")) "PUQ" else "USH"
        val isSpecialOrigin = AirportCatalog.isMultiModalIata(rawOrigin)
        val isSpecialDest = AirportCatalog.isMultiModalIata(rawDest)
        val origin = if (isSpecialOrigin) gatewayIata else rawOrigin
        val dest = if (isSpecialDest) gatewayIata else rawDest
        val gatewayNote = if (mm != null) {
            "Books commercial flight leg via ${mm.gatewayCity} ($gatewayIata)"
        } else if (isSpecialDest || isSpecialOrigin) {
            "Books commercial leg via $gatewayIata gateway"
        } else null
        val departDay = query.departEpochDay ?: fallbackDepartEpochDay()
        val isRoundTrip = query.tripType == TripType.ROUND_TRIP
        val returnDay = if (isRoundTrip) (query.returnEpochDay ?: (departDay + 7L)) else null
        val pax = query.passengers.coerceIn(1, 9)
        val cabin = query.cabinClass

        val depIso = formatYyyyMmDd(departDay)
        val retIso = returnDay?.let { formatYyyyMmDd(it) }
        val depSky = formatYyMmDd(departDay)
        val retSky = returnDay?.let { formatYyMmDd(it) }
        val depMmt = formatDdMmYyyy(departDay)
        val retMmt = returnDay?.let { formatDdMmYyyy(it) }

        val cabinWord = when (cabin) {
            CabinClass.ECONOMY -> "economy"
            CabinClass.BUSINESS -> "business"
            CabinClass.FIRST -> "first"
        }
        val mmtCabin = when (cabin) {
            CabinClass.ECONOMY -> "E"
            CabinClass.BUSINESS -> "B"
            CabinClass.FIRST -> "F"
        }

        // Google Flights natural-language query pre-fills origin, dest, dates, pax, cabin & trip type
        val googleQuery = buildString {
            append("Flights from $origin to $dest on $depIso")
            if (retIso != null) append(" through $retIso") else append(" one way")
            append(" $pax adult${if (pax > 1) "s" else ""} $cabinWord")
        }
        val googleUrl = "https://www.google.com/travel/flights?q=" + URLEncoder.encode(googleQuery, "UTF-8")

        // Skyscanner direct route prefill
        val skyPath = if (retSky != null) "$depSky/$retSky" else depSky
        val skyUrl = "https://www.skyscanner.co.in/transport/flights/${origin.lowercase(Locale.US)}/${dest.lowercase(Locale.US)}/$skyPath/?adults=$pax&cabinclass=$cabinWord"

        // MakeMyTrip direct itinerary prefill
        val mmtItinerary = if (retMmt != null) {
            "$origin-$dest-${depMmt}_$dest-$origin-$retMmt"
        } else {
            "$origin-$dest-$depMmt"
        }
        val mmtTripType = if (retMmt != null) "R" else "O"
        val mmtUrl = "https://www.makemytrip.com/flight/search?itinerary=$mmtItinerary&tripType=$mmtTripType&paxType=A-${pax}_C-0_I-0&intl=true&cabinClass=$mmtCabin"

        // Kayak direct route prefill
        val kayakDates = if (retIso != null) "$depIso/$retIso" else depIso
        val kayakUrl = "https://www.kayak.co.in/flights/$origin-$dest/$kayakDates/${pax}adults/$cabinWord"

        val officialUrl = airlineHomepage(offer.airlineCode, offer.airlineName)

        val gatewaySuffix = gatewayNote?.let { " • $it" } ?: ""

        return listOf(
            BookingPartner(
                id = "google_flights",
                name = "Google Flights",
                subtitle = "Pre-filled route, dates & cabin$gatewaySuffix",
                url = googleUrl,
            ),
            BookingPartner(
                id = "skyscanner",
                name = "Skyscanner",
                subtitle = "Compare fares across airlines$gatewaySuffix",
                url = skyUrl,
            ),
            BookingPartner(
                id = "makemytrip",
                name = "MakeMyTrip",
                subtitle = "Pre-filled itinerary & passengers$gatewaySuffix",
                url = mmtUrl,
            ),
            BookingPartner(
                id = "kayak",
                name = "Kayak",
                subtitle = "Global multi-airline search$gatewaySuffix",
                url = kayakUrl,
            ),
            BookingPartner(
                id = "airline_direct",
                name = "${offer.airlineName} Direct",
                subtitle = if (gatewayNote != null) "Commercial leg via $gatewayIata on official site" else "Book directly on official site",
                url = officialUrl,
            ),
        )
    }

    fun openBookingUrl(context: Context, url: String): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun copyFlightSummary(
        context: Context,
        offer: FlightOffer,
        query: SearchQuery,
        currency: CurrencyOption,
    ) {
        val depText = query.departFullLabel ?: query.departDateLabel ?: "Flexible date"
        val retText = if (query.tripType == TripType.ROUND_TRIP) {
            query.returnFullLabel ?: query.returnDateLabel
        } else null
        val mm = offer.multiModalInfo
        val gatewayIata = mm?.gatewayIata ?: if (offer.stopPathLabel.contains("PUQ")) "PUQ" else "USH"
        val summary = buildString {
            append("${offer.airlineName} ${offer.flightNumber} • ${offer.originIata} → ${offer.destinationIata}\n")
            if (offer.stopPathLabel.isNotBlank()) {
                append("Trip Plan: ${offer.stopPathLabel}\n")
            }
            if (mm != null) {
                append("Multi-modal: Flights via ${mm.gatewayCity} ($gatewayIata) + ${mm.modeSummary}.\n")
            }
            append("Depart: $depText (${offer.departTime}) • Arrive: ${offer.arrivalTime} • ${offer.durationText} (${offer.stopsText})\n")
            if (retText != null) append("Return: $retText\n")
            append("Travelers: ${query.passengers} Adult${if (query.passengers > 1) "s" else ""} • ${query.cabinClass.label}\n")
            append("Est. Fare: ${CurrencyFormat.formatAmount(offer.priceInr, currency)} / adult")
        }
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("VaanamGo Flight", summary))
    }
}
