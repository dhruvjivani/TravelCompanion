package com.conestoga.travelcompanion.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "destinations")
data class Destination(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val country: String,
    val description: String? = null,
    val date: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
) : Serializable
