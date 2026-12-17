package app.lunogram.feature.chatlist.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

private val RainCodes = setOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99)

/** Идёт ли сейчас дождь в городе пользователя. Без геолокации смотрит город по сети. */
internal suspend fun skyIsRaining(context: Context): Boolean = withContext(Dispatchers.IO) {
    val (lat, lon) = coords(context) ?: return@withContext false
    val url = String.format(
        Locale.US,
        "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=weather_code",
        lat,
        lon,
    )
    val code = httpJson(url)?.optJSONObject("current")?.optInt("weather_code", -1) ?: return@withContext false
    code in RainCodes
}

private fun coords(context: Context): Pair<Double, Double>? {
    lastKnown(context)?.let { return it.latitude to it.longitude }
    val ip = httpJson("https://ipwho.is/") ?: return null
    if (ip.has("success") && !ip.optBoolean("success")) return null
    val lat = ip.optDouble("latitude", Double.NaN)
    val lon = ip.optDouble("longitude", Double.NaN)
    if (lat.isNaN() || lon.isNaN()) return null
    return lat to lon
}

@SuppressLint("MissingPermission")
private fun lastKnown(context: Context): android.location.Location? {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
    if (fine != PackageManager.PERMISSION_GRANTED && coarse != PackageManager.PERMISSION_GRANTED) return null
    val lm = context.getSystemService(LocationManager::class.java) ?: return null
    return runCatching {
        lm.getProviders(true).mapNotNull { lm.getLastKnownLocation(it) }.maxByOrNull { it.time }
    }.getOrNull()
}

private fun httpJson(url: String): JSONObject? = runCatching {
    val conn = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 4000
        readTimeout = 4000
        setRequestProperty("Accept", "application/json")
        setRequestProperty("User-Agent", "Lunogram")
    }
    conn.inputStream.bufferedReader().use { JSONObject(it.readText()) }
}.getOrNull()
