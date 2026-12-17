
package com.example.gdziezaparkowalem

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.suspendCancellableCoroutine
import java.time.OffsetDateTime
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(application: Application) :
    AndroidViewModel(application) {

    private val auth = FirebaseAuth.getInstance()

    private val dao = ParkingDatabase
        .getDatabase(application)
        .parkingDao()

    private val _userId = MutableStateFlow(auth.currentUser?.uid)

    val userId: StateFlow<String?> = _userId.asStateFlow()

    private val authListener = FirebaseAuth.AuthStateListener {
        _userId.value = it.currentUser?.uid
    }

    init {
        auth.addAuthStateListener(authListener)
    }

    // Lista parkingów odświeża się automatycznie
    val parkings: StateFlow<List<ParkingData>> =
        userId.flatMapLatest { uid ->

            if (uid == null) {
                flowOf(emptyList())

            } else {
                dao.observeParkings(uid).map { entities ->
                    entities.map { it.toParkingData() }
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private fun currentUid(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException(
                "Użytkownik nie jest zalogowany."
            )
    }

    // LOGOWANIE
    suspend fun signIn(email: String, password: String) {
        suspendCancellableCoroutine<Unit> { continuation ->

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->

                    if (!continuation.isActive) {
                        return@addOnCompleteListener
                    }

                    if (task.isSuccessful) {
                        _userId.value = auth.currentUser?.uid
                        continuation.resume(Unit)
                    } else {
                        continuation.resumeWithException(
                            task.exception ?: Exception(
                                "Nie udało się zalogować."
                            )
                        )
                    }
                }
        }
    }

    // REJESTRACJA
    suspend fun register(email: String, password: String) {
        suspendCancellableCoroutine<Unit> { continuation ->

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->

                    if (!continuation.isActive) {
                        return@addOnCompleteListener
                    }

                    if (task.isSuccessful) {
                        _userId.value = auth.currentUser?.uid
                        continuation.resume(Unit)
                    } else {
                        continuation.resumeWithException(
                            task.exception ?: Exception(
                                "Nie udało się utworzyć konta."
                            )
                        )
                    }
                }
        }
    }

    fun signOut() {
        auth.signOut()
        _userId.value = null
    }

    // ODCZYT JEDNEGO PARKINGU
    suspend fun getParking(parkingId: Int): ParkingData? {
        val uid = currentUid()

        return dao.getParking(parkingId, uid)
            ?.toParkingData()
    }

    // DODAWANIE PARKINGU
    suspend fun addParking(
        name: String,
        latitude: Double,
        longitude: Double,
        level: String,
        place: String,
        note: String,
        weather: ParkingWeatherSnapshot?
    ) {
        val uid = currentUid()

        dao.insert(
            ParkingEntity(
                ownerUid = uid,
                name = name,
                latitude = latitude,
                longitude = longitude,
                parkedAt = OffsetDateTime.now().toString(),
                level = level,
                place = place,
                note = note,
                weatherTemperature = weather?.temperature,
                weatherHumidity = weather?.humidity,
                weatherWindSpeed = weather?.windSpeed
            )
        )
    }

    // EDYCJA PARKINGU
    suspend fun editParking(
        parkingId: Int,
        name: String,
        level: String,
        place: String,
        note: String
    ) {
        val changed = dao.updateParking(
            parkingId = parkingId,
            uid = currentUid(),
            name = name,
            level = level,
            place = place,
            note = note
        )

        if (changed == 0) {
            throw IllegalStateException(
                "Nie znaleziono parkingu."
            )
        }
    }

    // USUWANIE PARKINGU
    suspend fun deleteParking(parkingId: Int) {
        val deleted = dao.deleteParking(
            parkingId = parkingId,
            uid = currentUid()
        )

        if (deleted == 0) {
            throw IllegalStateException(
                "Nie znaleziono parkingu."
            )
        }
    }

    override fun onCleared() {
        auth.removeAuthStateListener(authListener)
        super.onCleared()
    }
}
