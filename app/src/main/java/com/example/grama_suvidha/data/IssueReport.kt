package com.example.grama_suvidha.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "issue_reports")
data class IssueReport(
    @PrimaryKey(autoGenerate = true) val reportId: Int = 0,
    val projectId: String,
    val issueText: String,
    val dateReported: String
)