package uk.ac.tees.mad.f5485349

import java.io.File
import java.io.IOException

/**
 * Keeps the last downloaded spots.json on the phone (app-private storage)
 * so the list still works offline. Only public spot data is stored.
 */
class SpotCache(private val file: File) {

    fun save(json: String) {
        try {
            file.writeText(json)
        } catch (e: IOException) {
            // Not being able to cache is not a problem for the user.
        }
    }

    /** Returns the cached spots, or null if there is no usable cache. */
    fun load(): List<Spot>? =
        try {
            if (file.exists()) parseSpots(file.readText()).takeIf { it.isNotEmpty() } else null
        } catch (e: Exception) {
            null // broken or unreadable cache file
        }
}