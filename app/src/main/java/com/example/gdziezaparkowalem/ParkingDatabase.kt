package com.example.gdziezaparkowalem

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ParkingEntity::class],
    version = 2,
    exportSchema = false
)
abstract class ParkingDatabase : RoomDatabase() {

    abstract fun parkingDao(): ParkingDao

    //companion object to obiekt powiązany z klasą.
    //Umożliwia wywoływanie jego funkcji przez nazwę klasy bez wcześniejszego tworzenia jej instancji.
    companion object {

        @Volatile
        private var INSTANCE: ParkingDatabase? = null

        fun getDatabase(context: Context): ParkingDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ParkingDatabase::class.java,
                    "parking_database"
                ).build().also {

                    INSTANCE = it
                }
            }
        }
    }
}