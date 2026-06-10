package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userRole: String,       // "ADMIN" or "NORMAL"
    val actionType: String,     // e.g. "CREATE_PRODUCT", "UPDATE_PRODUCT", "DELETE_PRODUCT", "ADD_TRANSACTION", "ADD_SUPPLIER", "DELETE_SUPPLIER"
    val affectedItemName: String,
    val details: String,        // JSON or descriptive text detailing the change
    val timestamp: Long = System.currentTimeMillis()
)
