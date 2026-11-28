package uk.ac.tees.mad.f5485349

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

enum class LocationStatus { NOT_ASKED, FINDING, OK, DENIED, UNAVAILABLE }

/**
 * Reads the approximate location once. The caller must already have the
 * ACCESS_COARSE_LOCATION permission. The result is only kept in memory.
 */
@SuppressLint("MissingPermission")
fun fetchLocation(context: Context, onResult: (Double, Double) -> Unit, onFail: () -> Unit) {
    val client = LocationServices.getFusedLocationProviderClient(context)
    client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, CancellationTokenSource().token)
        .addOnSuccessListener { loc ->
            if (loc != null) onResult(loc.latitude, loc.longitude) else onFail()
        }
        .addOnFailureListener { onFail() }
}