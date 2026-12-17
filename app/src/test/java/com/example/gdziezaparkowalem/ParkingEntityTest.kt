package com.example.gdziezaparkowalem

import org.junit.Test
import org.junit.Assert.*

class ParkingEntityTest {

    private val parking = ParkingEntity(
        id = 1,
        ownerUid = "test_user",
        name = "Parking testowy",
        latitude = 52.23,
        longitude = 21.01,
        parkedAt = "2026-11-30T10:00:00+01:00",
        level = "2",
        place = "15",
        note = "Obok wejścia",
        weatherTemperature = 10.0,
        weatherHumidity = 70,
        weatherWindSpeed = 12.0
    )

    @Test
    fun parkingDataIsCorrect() {

        val result = parking.toParkingData()

        assertEquals(1, result.id)
        assertEquals("Parking testowy", result.name)
        assertEquals("2", result.level)
        assertEquals("15", result.place)
        assertEquals("Obok wejścia", result.note)
    }

    @Test
    fun coordinatesAreCorrect() {

        val result = parking.toParkingData()

        assertEquals(52.23, result.latitude, 0.000001)
        assertEquals(21.01, result.longitude, 0.000001)
    }

    @Test
    fun weatherDataIsCorrect() {

        val result = parking.toParkingData()
        val weather = requireNotNull(result.weather)

        assertEquals(10.0, weather.temperature, 0.001)
        assertEquals(70, weather.humidity)
        assertEquals(12.0, weather.windSpeed, 0.001)
    }

    @Test
    fun parkingWithoutWeatherIsCorrect() {

        val parkingWithoutWeather = parking.copy(
            weatherTemperature = null,
            weatherHumidity = null,
            weatherWindSpeed = null
        )

        val result = parkingWithoutWeather.toParkingData()

        assertNull(result.weather)
        assertEquals("Parking testowy", result.name)
    }

    @Test
    fun incompleteWeatherDataIsRejected() {

        val incompleteParking = parking.copy(
            weatherHumidity = null
        )

        val result = incompleteParking.toParkingData()

        assertNull(result.weather)
    }
}