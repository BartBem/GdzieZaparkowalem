
package com.example.gdziezaparkowalem

//data class - Kotlin automatycznie generuje dla data class przydatne metody. toString(), equals(), hashCode(), copy(), componentN()

// klasa przeznaczona do przechowywania danych pogodowych

data class ParkingWeatherSnapshot(
    val temperature: Double,
    val humidity: Int,
    val windSpeed: Double
)

// klasa przeznaczona do przechowywania danych parkingu
data class ParkingData(
    val id: Int,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val parkedAt: String,
    val level: String,
    val place: String,
    val note: String,
    val weather: ParkingWeatherSnapshot?
)
