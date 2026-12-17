
package com.example.gdziezaparkowalem

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object ParkingLocation {

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(
        context: Context
    ): Location? {

        return withTimeoutOrNull(20000L) {

            suspendCancellableCoroutine { continuation ->

                val cancellation = CancellationTokenSource()

                continuation.invokeOnCancellation {
                    cancellation.cancel()
                }

                val client =
                    LocationServices.getFusedLocationProviderClient(context)

                try {
                    client.getCurrentLocation(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        cancellation.token
                    )
                        .addOnSuccessListener { location ->
                            if (continuation.isActive) {
                                continuation.resume(location)
                            }
                        }
                        .addOnFailureListener { error ->
                            if (continuation.isActive) {
                                continuation.resumeWithException(error)
                            }
                        }

                } catch (e: Exception) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(e)
                    }
                }
            }
        }
    }
}
