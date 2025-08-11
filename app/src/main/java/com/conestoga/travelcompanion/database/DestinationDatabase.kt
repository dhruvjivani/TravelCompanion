package com.conestoga.travelcompanion.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Destination::class], version = 1, exportSchema = false)
abstract class DestinationDatabase : RoomDatabase() {
    abstract fun destinationDao(): DestinationDao

    companion object {
        @Volatile private var INSTANCE: DestinationDatabase? = null

        fun getInstance(context: Context): DestinationDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DestinationDatabase::class.java,
                    "destinations_db"
                ).build().also { INSTANCE = it }
            }
    }
}
