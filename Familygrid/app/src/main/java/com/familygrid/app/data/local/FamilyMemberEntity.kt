package com.familygrid.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "family_members")
data class FamilyMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val relationship: String,
    val age: Int? = null,
    val gender: String? = null,
    val photoUri: String? = null,
    val notes: String = "",
    val savedSizesCsv: String = "",
    val accentColorIndex: Int = 0
) {
    fun savedSizesList(): List<String> =
        savedSizesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    fun initials(): String =
        name.trim()
            .split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "?" }
}
