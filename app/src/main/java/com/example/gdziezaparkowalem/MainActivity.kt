
package com.example.gdziezaparkowalem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.gdziezaparkowalem.ui.theme.GdzieZaparkowalemTheme
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class MainActivity : ComponentActivity() {

    private lateinit var lightSensor: LightSensor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Utworzenie czujnika światła
        lightSensor = LightSensor(applicationContext)

        setContent {

            val darkMode = lightSensor.isDarkMode

            // Dopasowanie kolorów pasków systemowych
            SideEffect {
                val controller = WindowCompat.getInsetsController(
                    window,
                    window.decorView
                )

                controller.isAppearanceLightStatusBars = !darkMode
                controller.isAppearanceLightNavigationBars = !darkMode
            }

            GdzieZaparkowalemTheme {

                ParkingTheme(darkMode = darkMode) {

                    CompositionLocalProvider(
                        LocalLightLux provides lightSensor.lux
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            AppNavigation()
                        }
                    }
                }
            }
        }
    }

    // Włączenie czujnika podczas korzystania z aplikacji
    override fun onResume() {
        super.onResume()
        lightSensor.start()
    }

    // Wyłączenie czujnika po opuszczeniu aplikacji
    override fun onPause() {
        lightSensor.stop()
        super.onPause()
    }
}

@Composable
fun ParkingScreen(
    viewModel: AppViewModel,
    onAddParking: () -> Unit,
    onDetails: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val parkings by viewModel.parkings.collectAsStateWithLifecycle()

    // Ostatnio zapisany parking
    val lastParking = parkings.firstOrNull()

    // Aktualny odczyt czujnika światła
    val lightLux = LocalLightLux.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Text(
            text = "TWÓJ PARKING",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
            color = Green
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Gdzie zaparkowałem?",
            fontSize = 28.sp,
            fontWeight = FontWeight.SemiBold,
            color = DarkGreen
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Zapisz lokalizację i łatwo wróć do samochodu.",
            fontSize = 14.sp,
            color = GrayText
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Informacja o odczycie czujnika światła
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = LightGreen
            )
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    text = "Czujnik światła",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = Green
                )

                Text(
                    text = if (lightLux != null) {
                        "Natężenie światła: ${lightLux.toInt()} lx"
                    } else {
                        "Brak odczytu czujnika światła"
                    },
                    fontSize = 12.sp,
                    color = DarkGreen
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Mapa ostatniego parkowania",
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = DarkGreen
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Mapa ostatniego parkingu
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = LightGreen
            )
        ) {
            if (lastParking != null) {

                ParkingMap(
                    latitude = lastParking.latitude,
                    longitude = lastParking.longitude,
                    modifier = Modifier.fillMaxSize()
                )

            } else {

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Text(
                        text = "P",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = Green
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Brak zapisanej lokalizacji",
                        color = DarkGreen
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Dodawanie nowego parkingu
        Button(
            onClick = onAddParking,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Green,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(
                text = "Zapisz miejsce parkowania",
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Informacje o ostatnim parkingu
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Ostatnie parkowanie",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkGreen
                )

                HorizontalDivider()

                val parking = lastParking

                if (parking == null) {

                    Text(
                        text = "Nie zapisano jeszcze parkingu.",
                        color = GrayText
                    )

                } else {

                    Text(
                        text = parking.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkGreen
                    )

                    Text(
                        text = formatHomeDate(parking.parkedAt),
                        fontSize = 13.sp,
                        color = GrayText
                    )

                    if (parking.level.isNotBlank()) {
                        Text(
                            text = "Poziom: ${parking.level}",
                            color = DarkGreen
                        )
                    }

                    if (parking.place.isNotBlank()) {
                        Text(
                            text = "Miejsce: ${parking.place}",
                            color = DarkGreen
                        )
                    }

                    TextButton(
                        onClick = { onDetails(parking.id) }
                    ) {
                        Text(
                            text = "Zobacz szczegóły",
                            color = Green
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Wylogowanie użytkownika
        TextButton(
            onClick = onLogout,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(
                text = "Wyloguj się",
                color = Green
            )
        }
    }
}

// Formatowanie daty parkowania
private fun formatHomeDate(value: String): String =
    runCatching {
        OffsetDateTime.parse(value).format(
            DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm")
        )
    }.getOrDefault(value)
