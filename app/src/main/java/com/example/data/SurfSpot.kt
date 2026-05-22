package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "surf_spots")
data class SurfSpot(
    @PrimaryKey val id: String,
    val name: String,
    val locationName: String,
    val latitude: Double,
    val longitude: Double,
    val condition: String, // e.g. "Good", "Fair", "Epic", "Poor"
    val waveHeight: String, // e.g. "1.2-1.8m"
    val wavePeriod: String, // e.g. "12s"
    val distanceKm: Double, // e.g. 4.2
    val imageUrl: String = "", // e.g. hotlinked ocean image
    val isRecent: Boolean = false,
    val isFavorite: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
