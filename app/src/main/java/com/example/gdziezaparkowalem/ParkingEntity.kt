
package com.example.gdziezaparkowalem

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "parkings",
    indices = [Index(value = ["ownerUid"])]
)
data class ParkingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val ownerUid: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val parkedAt: String,
    val level: String,
    val place: String,
    val note: String,

    val weatherTemperature: Double?,
    val weatherHumidity: Int?,
    val weatherWindSpeed: Double?
) {
    fun toParkingData(): ParkingData {
        val snapshot =
            if (
                weatherTemperature != null &&
                weatherHumidity != null &&
                weatherWindSpeed != null
            ) {
                ParkingWeatherSnapshot(
                    temperature = weatherTemperature,
                    humidity = weatherHumidity,
                    windSpeed = weatherWindSpeed
                )
            } else {
                null
            }

        return ParkingData(
            id = id,
            name = name,
            latitude = latitude,
            longitude = longitude,
            parkedAt = parkedAt,
            level = level,
            place = place,
            note = note,
            weather = snapshot
        )
    }
}
