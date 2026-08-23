package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class UserRole {
    OWNER,
    MANAGER,
    BILLING_STAFF
}

@Entity(tableName = "users")
data class UserAccount(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val email: String,
    val fullName: String,
    val role: UserRole = UserRole.OWNER,
    val passwordHash: String,
    val isLocked: Boolean = false,
    val failedAttempts: Int = 0,
    val lastLoginAt: Long = System.currentTimeMillis()
)
