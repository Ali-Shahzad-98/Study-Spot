package uk.ac.tees.mad.f5485349

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

// HTTPS only. The repo must be public for this address to work.
const val SPOTS_URL =
    "https://raw.githubusercontent.com/Ali-Shahzad-98/Study-Spot/main/spots.json"

/** Turns the JSON text into a list of spots. Throws if the JSON is broken. */
fun parseSpots(json: String): List<Spot> {
    val arr = JSONArray(json)
    return List(arr.length()) { i ->
        val o = arr.getJSONObject(i)
        Spot(
            id = o.getInt("id"),
            name = o.getString("name"),
            location = o.getString("location"),
            noiseLevel = o.getString("noiseLevel"),
            description = o.getString("description"),
            latitude = if (o.has("latitude")) o.getDouble("latitude") else null,
            longitude = if (o.has("longitude")) o.getDouble("longitude") else null
        )
    }
}

/** Downloads spots.json as text (with timeouts so the app never hangs). */
suspend fun fetchSpotsJson(): String = withContext(Dispatchers.IO) {
    val conn = URL(SPOTS_URL).openConnection() as HttpURLConnection
    conn.connectTimeout = 5000
    conn.readTimeout = 5000
    try {
        if (conn.responseCode != HttpURLConnection.HTTP_OK) {
            throw IOException("Server returned ${conn.responseCode}")
        }
        conn.inputStream.bufferedReader().use { it.readText() }
    } finally {
        conn.disconnect()
    }
}

/** Downloads and parses spots.json. */
suspend fun fetchSpotsFromWeb(): List<Spot> = parseSpots(fetchSpotsJson())