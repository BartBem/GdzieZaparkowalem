package com.example.gdziezaparkowalem

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun ParkingFormScreen(
    viewModel: AppViewModel,
    isEditing: Boolean,
    parkingId: Int?,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()

    var name by rememberSaveable(parkingId) {
        mutableStateOf("")
    }

    var level by rememberSaveable(parkingId) {
        mutableStateOf("")
    }

    var place by rememberSaveable(parkingId) {
        mutableStateOf("")
    }

    var note by rememberSaveable(parkingId) {
        mutableStateOf("")
    }

    var latitude by rememberSaveable(parkingId) {
        mutableStateOf<Double?>(null)
    }

    var longitude by rememberSaveable(parkingId) {
        mutableStateOf<Double?>(null)
    }

    var accuracy by remember {
        mutableStateOf<Float?>(null)
    }

    var gpsError by remember {
        mutableStateOf<String?>(null)
    }

    var isGpsLoading by remember {
        mutableStateOf(false)
    }

    var isLoading by remember(parkingId) {
        mutableStateOf(isEditing)
    }

    var loadError by remember(parkingId) {
        mutableStateOf<String?>(null)
    }

    var isSaving by remember {
        mutableStateOf(false)
    }

    var saveError by remember {
        mutableStateOf<String?>(null)
    }

    // Odczyt danych podczas edycji parkingu
    LaunchedEffect(isEditing, parkingId) {

        if (!isEditing) return@LaunchedEffect

        isLoading = true
        loadError = null

        try {
            val parking = viewModel.getParking(
                parkingId ?: -1
            )

            if (parking == null) {
                loadError = "Nie znaleziono parkingu."
            } else {
                name = parking.name
                level = parking.level
                place = parking.place
                note = parking.note
                latitude = parking.latitude
                longitude = parking.longitude
            }

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            loadError = "Nie udało się wczytać parkingu."

        } finally {
            isLoading = false
        }
    }

    // Pobieranie aktualnej lokalizacji GPS
    fun loadGps() {

        scope.launch {

            isGpsLoading = true
            gpsError = null

            try {
                val location =
                    ParkingLocation.getCurrentLocation(context)

                if (location == null) {
                    gpsError =
                        "Nie udało się ustalić lokalizacji."
                } else {
                    latitude = location.latitude
                    longitude = location.longitude
                    accuracy = location.accuracy
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: SecurityException) {
                gpsError = "Brak uprawnień do lokalizacji."

            } catch (e: Exception) {
                gpsError = "Błąd pobierania lokalizacji."

            } finally {
                isGpsLoading = false
            }
        }
    }

    // Obsługa uprawnień GPS
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->

        if (
            permissions[Manifest.permission.ACCESS_FINE_LOCATION]
            == true
        ) {
            loadGps()
        } else {
            gpsError =
                "Zezwól na dokładną lokalizację w ustawieniach aplikacji."
        }
    }

    fun requestGps() {

        val permission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        if (permission == PackageManager.PERMISSION_GRANTED) {

            loadGps()

        } else {

            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        TextButton(
            onClick = onBack,
            enabled = !isSaving
        ) {
            Text("← Wróć", color = Green)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = if (isEditing) {
                "Edytuj parking"
            } else {
                "Dodaj parking"
            },
            fontSize = 29.sp,
            fontWeight = FontWeight.SemiBold,
            color = DarkGreen
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (isLoading) {

            CircularProgressIndicator(color = Green)

            Text(
                text = "Wczytywanie parkingu...",
                color = GrayText
            )

        } else if (loadError != null) {

            Text(
                text = loadError ?: "",
                color = MaterialTheme.colorScheme.error
            )

        } else {

            // Karta lokalizacji GPS
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = LightGreen,
                    contentColor =
                        MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    Text(
                        text = "Lokalizacja GPS",
                        color = Green,
                        fontWeight = FontWeight.SemiBold
                    )

                    val lat = latitude
                    val lon = longitude

                    if (lat != null && lon != null) {

                        Text(
                            "Szerokość: ${
                                String.format(Locale.US, "%.6f", lat)
                            }",
                            color = DarkGreen
                        )

                        Text(
                            "Długość: ${
                                String.format(Locale.US, "%.6f", lon)
                            }",
                            color = DarkGreen
                        )

                        accuracy?.let {
                            Text(
                                "Dokładność: ${it.toInt()} m",
                                color = GrayText
                            )
                        }

                    } else {

                        Text(
                            "Nie pobrano jeszcze lokalizacji.",
                            color = DarkGreen
                        )
                    }

                    if (!isEditing) {

                        OutlinedButton(
                            onClick = { requestGps() },
                            enabled = !isGpsLoading && !isSaving
                        ) {

                            Text(
                                text = if (isGpsLoading) {
                                    "Ustalanie lokalizacji..."
                                } else if (latitude != null) {
                                    "Odśwież lokalizację"
                                } else {
                                    "Pobierz moją lokalizację"
                                }
                            )
                        }
                    }

                    if (isGpsLoading) {

                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = Green
                        )
                    }

                    gpsError?.let {

                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nazwa parkingu *") },
                singleLine = true,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {

                OutlinedTextField(
                    value = level,
                    onValueChange = { level = it },
                    label = { Text("Poziom") },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = place,
                    onValueChange = { place = it },
                    label = { Text("Nr miejsca") },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Notatka") },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (!isEditing) {

                Text(
                    text = "Pogoda zostanie pobrana z Open-Meteo, " +
                            "jeżeli dostępne jest połączenie internetowe. " +
                            "Parkowanie można zapisać również bez niej.",
                    color = GrayText,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Zapisywanie parkingu w Room
            Button(
                onClick = {

                    val lat = latitude
                    val lon = longitude

                    if (!isEditing && (lat == null || lon == null)) {

                        gpsError =
                            "Najpierw pobierz lokalizację samochodu."

                    } else {

                        scope.launch {

                            isSaving = true
                            saveError = null

                            try {

                                if (isEditing) {

                                    // Aktualizacja istniejącego parkingu
                                    viewModel.editParking(
                                        parkingId = parkingId ?: -1,
                                        name = name.trim(),
                                        level = level.trim(),
                                        place = place.trim(),
                                        note = note.trim()
                                    )

                                } else {

                                    val selectedLat = requireNotNull(lat)
                                    val selectedLon = requireNotNull(lon)

                                    // Pobranie pogody jest opcjonalne
                                    val snapshot =
                                        withContext(Dispatchers.IO) {

                                            try {

                                                val weather =
                                                    WeatherApi.getWeather(
                                                        selectedLat,
                                                        selectedLon
                                                    )

                                                ParkingWeatherSnapshot(
                                                    temperature =
                                                        weather.temperature,
                                                    humidity =
                                                        weather.humidity,
                                                    windSpeed =
                                                        weather.windSpeed
                                                )

                                            } catch (
                                                e: CancellationException
                                            ) {
                                                throw e

                                            } catch (e: Exception) {
                                                null
                                            }
                                        }

                                    // Dodanie nowego parkingu
                                    viewModel.addParking(
                                        name = name.trim(),
                                        latitude = selectedLat,
                                        longitude = selectedLon,
                                        level = level.trim(),
                                        place = place.trim(),
                                        note = note.trim(),
                                        weather = snapshot
                                    )
                                }

                                onSaved()

                            } catch (e: CancellationException) {
                                throw e

                            } catch (e: Exception) {
                                saveError =
                                    "Nie udało się zapisać parkingu."

                            } finally {
                                isSaving = false
                            }
                        }
                    }
                },
                enabled = name.isNotBlank() &&
                        !isSaving &&
                        !isGpsLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Green,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {

                Text(
                    text = when {
                        isSaving -> "Zapisywanie..."
                        isEditing -> "Zapisz zmiany"
                        else -> "Zapisz parking"
                    }
                )
            }

            saveError?.let {

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}