package com.example.grama_suvidha.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val budget: String,
    val status: String,
    val completionPercent: Int,
    val startDate: String,
    val expectedEnd: String,
    val description: String,
    val beforeImage: String,
    val afterImage: String
)