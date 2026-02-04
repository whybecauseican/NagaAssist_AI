package com.example.nagaassist.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "requirements",
    foreignKeys = [
        ForeignKey(
            entity = HealthProgram::class,
            parentColumns = ["id"],
            childColumns = ["programId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["programId"])]
)
data class Requirement(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val programId: Long,
    val documentName: String,
    val description: String,
    val isRequired: Boolean = true
)

