package com.conestoga.travelcompanion.database

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface DestinationDao {
    @Query("SELECT * FROM destinations")
    fun getAll(): LiveData<List<Destination>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(destination: Destination): Long

    @Update
    suspend fun update(destination: Destination)

    @Delete
    suspend fun delete(destination: Destination)

    @Query("SELECT * FROM destinations WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Destination?
}
