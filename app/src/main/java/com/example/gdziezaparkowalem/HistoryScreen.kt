package com.example.gdziezaparkowalem

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HistoryScreen(
    viewModel: AppViewModel,
    onParkingClick: (Int) -> Unit
) {
    val parkings by viewModel.parkings.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        item {
            Column {

                Text(
                    text = "TWOJE MIEJSCA",
                    color = Green,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Historia parkowania",
                    color = DarkGreen,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Wszystkie zapisane lokalizacje.",
                    color = GrayText,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Liczba miejsc: ${parkings.size}",
                    color = Green,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        if (parkings.isEmpty()) {
            item {
                Text(
                    text = "Nie masz jeszcze zapisanych parkingów.",
                    color = GrayText
                )
            }
        }

        items(
            items = parkings,
            key = { it.id }
        ) { parking ->

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onParkingClick(parking.id)
                    },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    Row {

                        Text(
                            text = "P",
                            color = Green,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {

                            Text(
                                text = parking.name,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkGreen
                            )

                            Text(
                                text = formatHistoryDate(
                                    parking.parkedAt
                                ),
                                color = GrayText,
                                fontSize = 13.sp
                            )
                        }
                    }

                    HorizontalDivider()

                    if (parking.level.isNotBlank()) {
                        Text(
                            text = "Poziom: ${parking.level}",
                            color = GrayText
                        )
                    }

                    if (parking.place.isNotBlank()) {
                        Text(
                            text = "Miejsce: ${parking.place}",
                            color = GrayText
                        )
                    }

                    if (parking.note.isNotBlank()) {
                        Text(
                            text = "Notatka: ${parking.note}",
                            color = GrayText
                        )
                    }

                    Text(
                        text = "Zobacz szczegóły",
                        color = Green,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

private fun formatHistoryDate(value: String): String =
    runCatching {
        OffsetDateTime.parse(value).format(
            DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm")
        )
    }.getOrDefault(value)