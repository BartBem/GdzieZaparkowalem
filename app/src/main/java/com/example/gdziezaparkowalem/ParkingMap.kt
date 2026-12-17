
package com.example.gdziezaparkowalem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView

@Composable
fun ParkingMap(
    latitude: Double,
    longitude: Double,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var mapError by remember(latitude, longitude) {
        mutableStateOf(false)
    }

    // Jedna instancja mapy dla danej lokalizacji
    val mapView = remember(context, latitude, longitude) {

        // Inicjalizacja MapLibre
        MapLibre.getInstance(context.applicationContext)

        MapView(context).apply {

            onCreate(null)

            // Obsługa błędów ładowania mapy
            addOnDidFailLoadingMapListener {
                mapError = true
            }

            addOnDidFinishLoadingMapListener {
                mapError = false
            }

            // Konfiguracja mapy
            getMapAsync { map ->

                map.setStyle(
                    "https://tiles.openfreemap.org/styles/liberty"
                ) {

                    val position = LatLng(
                        latitude,
                        longitude
                    )

                    // Ustawienie widoku na samochód
                    map.cameraPosition =
                        CameraPosition.Builder()
                            .target(position)
                            .zoom(16.0)
                            .build()

                    // Znacznik miejsca parkowania
                    @Suppress("DEPRECATION")
                    map.addMarker(
                        MarkerOptions()
                            .position(position)
                            .title("Zaparkowany samochód")
                    )
                }
            }
        }
    }

    // Obsługa cyklu życia mapy
    DisposableEffect(mapView, lifecycleOwner) {

        var started = false
        var resumed = false
        var destroyed = false

        fun startMap() {
            if (!started && !destroyed) {
                mapView.onStart()
                started = true
            }
        }

        fun resumeMap() {
            startMap()

            if (!resumed && !destroyed) {
                mapView.onResume()
                resumed = true
            }
        }

        fun pauseMap() {
            if (resumed) {
                mapView.onPause()
                resumed = false
            }
        }

        fun stopMap() {
            pauseMap()

            if (started) {
                mapView.onStop()
                started = false
            }
        }

        fun destroyMap() {
            if (!destroyed) {
                stopMap()
                mapView.onDestroy()
                destroyed = true
            }
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {

                Lifecycle.Event.ON_START -> startMap()

                Lifecycle.Event.ON_RESUME -> resumeMap()

                Lifecycle.Event.ON_PAUSE -> pauseMap()

                Lifecycle.Event.ON_STOP -> stopMap()

                Lifecycle.Event.ON_DESTROY -> destroyMap()

                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        // Ekran może już być aktywny
        when {
            lifecycleOwner.lifecycle.currentState
                .isAtLeast(Lifecycle.State.RESUMED) -> {
                resumeMap()
            }

            lifecycleOwner.lifecycle.currentState
                .isAtLeast(Lifecycle.State.STARTED) -> {
                startMap()
            }
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            destroyMap()
        }
    }

    Box(modifier = modifier) {

        // Natywna mapa
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize()
        )

        if (mapError) {
            Text(
                text = "Nie udało się wczytać mapy.",
                color = Color(0xFFB42318),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(12.dp)
            )
        }
    }
}
