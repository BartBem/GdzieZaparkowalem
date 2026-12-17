
package com.example.gdziezaparkowalem

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class LightSensor(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(
        Context.SENSOR_SERVICE
    ) as SensorManager

    private val lightSensor = sensorManager.getDefaultSensor(
        Sensor.TYPE_LIGHT
    )

    var lux by mutableStateOf<Float?>(null)
        private set

    var isDarkMode by mutableStateOf(false)
        private set

    // Uruchomienie czujnika
    fun start() {
        lightSensor?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }
    }

    // Zatrzymanie czujnika
    fun stop() {
        sensorManager.unregisterListener(this)
    }

    // Odczyt natężenia światła
    override fun onSensorChanged(event: SensorEvent) {

        if (event.sensor.type != Sensor.TYPE_LIGHT) {
            return
        }

        val light = event.values[0]

        lux = light

        if (light < 10f) {
            isDarkMode = true
        } else if (light > 30f) {
            isDarkMode = false
        }
    }

    override fun onAccuracyChanged(
        sensor: Sensor?,
        accuracy: Int
    ) {
        // Nie potrzebujemy obsługi zmiany dokładności.
    }
}
