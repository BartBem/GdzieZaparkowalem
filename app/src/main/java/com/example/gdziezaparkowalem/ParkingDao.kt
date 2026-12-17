
package com.example.gdziezaparkowalem

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ParkingDao {

    @Query(
        "SELECT * FROM parkings " +
                "WHERE ownerUid = :uid ORDER BY id DESC"
    )
    fun observeParkings(uid: String): Flow<List<ParkingEntity>>

    @Query(
        "SELECT * FROM parkings " +
                "WHERE id = :parkingId AND ownerUid = :uid LIMIT 1"
    )
    suspend fun getParking(
        parkingId: Int,
        uid: String
    ): ParkingEntity?

    @Insert
    suspend fun insert(parking: ParkingEntity): Long

    @Query(
        """
        UPDATE parkings
        SET name = :name,
            level = :level,
            place = :place,
            note = :note
        WHERE id = :parkingId AND ownerUid = :uid
        """
    )
    suspend fun updateParking(
        parkingId: Int,
        uid: String,
        name: String,
        level: String,
        place: String,
        note: String
    ): Int

    @Query(
        "DELETE FROM parkings WHERE id = :parkingId AND ownerUid = :uid"
    )
    suspend fun deleteParking(
        parkingId: Int,
        uid: String
    ): Int
}
