package com.example.gdziezaparkowalem

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ParkingDetailsScreen(
    viewModel: AppViewModel,
    parkingId: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDeleted: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val parkings by viewModel.parkings.collectAsStateWithLifecycle()

    var parking by remember(parkingId) {
        mutableStateOf<ParkingData?>(null)
    }

    var isLoading by remember(parkingId) {
        mutableStateOf(true)
    }

    var loadError by remember {
        mutableStateOf<String?>(null)
    }

    var weather by remember {
        mutableStateOf<WeatherData?>(null)
    }

    var isWeatherLoading by remember {
        mutableStateOf(false)
    }

    var weatherError by remember {
        mutableStateOf<String?>(null)
    }

    var retryKey by remember {
        mutableIntStateOf(0)
    }

    var showDeleteDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var isDeleting by remember {
        mutableStateOf(false)
    }

    var deleteError by remember {
        mutableStateOf<String?>(null)
    }

    var message by remember {
        mutableStateOf<String?>(null)
    }

    // Wczytanie wybranego parkingu z Room
    LaunchedEffect(parkingId) {

        isLoading = true
        loadError = null

        try {
            parking = viewModel.getParking(parkingId)

            if (parking == null) {
                loadError = "Nie znaleziono parkingu."
            }

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            loadError = "Nie udało się wczytać parkingu."

        } finally {
            isLoading = false
        }
    }

    // Automatyczna aktualizacja po edycji
    LaunchedEffect(parkings, parkingId) {

        parkings.firstOrNull {
            it.id == parkingId
        }?.let {
            parking = it
        }
    }

    // Pobieranie aktualnej pogody
    LaunchedEffect(parking?.id, retryKey) {

        val selected = parking ?: return@LaunchedEffect

        isWeatherLoading = true
        weatherError = null
        weather = null

        try {

            weather = withContext(Dispatchers.IO) {

                WeatherApi.getWeather(
                    latitude = selected.latitude,
                    longitude = selected.longitude
                )
            }

        } catch (e: UnknownHostException) {
            weatherError = "Brak połączenia z internetem."

        } catch (e: SocketTimeoutException) {
            weatherError = "Przekroczono czas oczekiwania."

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            weatherError = "Nie udało się pobrać pogody."

        } finally {
            isWeatherLoading = false
        }
    }

    // Stan ładowania parkingu
    if (isLoading) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Green)
        }

        return
    }

    val selected = parking

    // Obsługa braku parkingu
    if (selected == null) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .padding(20.dp)
        ) {

            TextButton(onClick = onBack) {
                Text("← Wróć", color = Green)
            }

            Text(
                text = loadError ?: "Brak danych parkingu.",
                color = MaterialTheme.colorScheme.error
            )
        }

        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        TextButton(onClick = onBack) {
            Text("← Wróć", color = Green)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "ZAPISANE MIEJSCE",
            color = Green,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = selected.name,
            color = DarkGreen,
            fontSize = 29.sp,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = formatDetailsDate(selected.parkedAt),
            color = GrayText
        )

        Spacer(modifier = Modifier.height(24.dp))

        // MAPA PARKINGU
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = LightGreen
            )
        ) {

            ParkingMap(
                latitude = selected.latitude,
                longitude = selected.longitude,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "GPS: ${selected.latitude}, ${selected.longitude}",
            fontSize = 12.sp,
            color = GrayText
        )

        Spacer(modifier = Modifier.height(20.dp))

        // INFORMACJE O PARKINGU
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Informacje o parkingu",
                    color = DarkGreen,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )

                HorizontalDivider()

                Text(
                    text = "Poziom: ${
                        selected.level.ifBlank { "Nie podano" }
                    }",
                    color = DarkGreen
                )

                Text(
                    text = "Numer miejsca: ${
                        selected.place.ifBlank { "Nie podano" }
                    }",
                    color = DarkGreen
                )

                if (selected.note.isNotBlank()) {

                    Text(
                        text = "Notatka: ${selected.note}",
                        color = DarkGreen
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // POGODA PODCZAS PARKOWANIA
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.secondaryContainer,
                contentColor =
                    MaterialTheme.colorScheme.onSecondaryContainer
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Text(
                    text = "Pogoda podczas parkowania",
                    color = Green,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )

                val savedWeather = selected.weather

                if (savedWeather != null) {

                    Text(
                        text = "Temperatura: ${savedWeather.temperature} °C",
                        color = DarkGreen
                    )

                    Text(
                        text = "Wilgotność: ${savedWeather.humidity} %",
                        color = DarkGreen
                    )

                    Text(
                        text = "Prędkość wiatru: ${savedWeather.windSpeed} km/h",
                        color = DarkGreen
                    )

                } else {

                    Text(
                        text = "Brak zapisanych danych pogodowych.",
                        color = GrayText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // AKTUALNA POGODA
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Text(
                    text = "Aktualna pogoda",
                    color = Green,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )

                val currentWeather = weather

                when {

                    isWeatherLoading -> {

                        CircularProgressIndicator(
                            color = Green
                        )

                        Text(
                            text = "Pobieranie pogody...",
                            color = GrayText
                        )
                    }

                    weatherError != null -> {

                        Text(
                            text = weatherError ?: "",
                            color = MaterialTheme.colorScheme.error
                        )

                        TextButton(
                            onClick = { retryKey++ }
                        ) {
                            Text(
                                "Spróbuj ponownie",
                                color = Green
                            )
                        }
                    }

                    currentWeather != null -> {

                        Text(
                            text = "Temperatura: ${currentWeather.temperature} °C",
                            color = DarkGreen
                        )

                        Text(
                            text = "Wilgotność: ${currentWeather.humidity} %",
                            color = DarkGreen
                        )

                        Text(
                            text = "Prędkość wiatru: ${currentWeather.windSpeed} km/h",
                            color = DarkGreen
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // NAWIGACJA DO SAMOCHODU
        Button(
            onClick = {

                val lat = selected.latitude
                val lon = selected.longitude

                val uri = Uri.parse(
                    "google.navigation:q=$lat,$lon&mode=w"
                )

                val intent = Intent(
                    Intent.ACTION_VIEW,
                    uri
                ).apply {
                    setPackage("com.google.android.apps.maps")
                }

                try {

                    context.startActivity(intent)

                } catch (e: ActivityNotFoundException) {

                    val webUri = Uri.parse(
                        "https://www.google.com/maps/dir/" +
                                "?api=1&destination=$lat,$lon" +
                                "&travelmode=walking"
                    )

                    try {

                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, webUri)
                        )

                    } catch (e: ActivityNotFoundException) {

                        message = "Brak aplikacji do nawigacji."
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Green,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {

            Text("Prowadź do samochodu")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // EDYCJA I USUWANIE PARKINGU
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {

            OutlinedButton(
                onClick = onEdit,
                enabled = !isDeleting,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Edytuj",
                    color = Green
                )
            }

            OutlinedButton(
                onClick = {
                    showDeleteDialog = true
                },
                enabled = !isDeleting,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Usuń",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        deleteError?.let {

            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        message?.let {

            Text(
                text = it,
                color = Green
            )
        }
    }

    // POTWIERDZENIE USUNIĘCIA PARKINGU
    if (showDeleteDialog) {

        AlertDialog(
            onDismissRequest = {

                if (!isDeleting) {
                    showDeleteDialog = false
                }
            },
            title = {
                Text("Usunąć parking?")
            },
            text = {
                Text(
                    "Czy na pewno chcesz usunąć to miejsce?"
                )
            },
            confirmButton = {

                TextButton(
                    enabled = !isDeleting,
                    onClick = {

                        scope.launch {

                            isDeleting = true
                            deleteError = null

                            try {

                                viewModel.deleteParking(parkingId)

                                showDeleteDialog = false

                                onDeleted()

                            } catch (e: CancellationException) {
                                throw e

                            } catch (e: Exception) {

                                deleteError =
                                    "Nie udało się usunąć parkingu."

                                showDeleteDialog = false

                            } finally {
                                isDeleting = false
                            }
                        }
                    }
                ) {

                    Text(
                        text = if (isDeleting) {
                            "Usuwanie..."
                        } else {
                            "Usuń"
                        },
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {

                TextButton(
                    enabled = !isDeleting,
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text("Anuluj")
                }
            }
        )
    }
}

private fun formatDetailsDate(value: String): String =
    runCatching {
        OffsetDateTime.parse(value).format(
            DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm")
        )
    }.getOrDefault(value)