package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inventory_transactions")
data class InventoryTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val productName: String,
    val categoryKey: String,
    val type: String,          // "IN" (ورود) or "OUT" (خروج)
    val quantity: Int,         // Branches / Sheets / Pieces
    val actualWeight: Double,  // Scale/Weighbridge weight recorded in Kg
    val driverName: String,    // e.g. "حسین رضایی"
    val truckPlate: String,    // e.g. " ایران ۷۲-۳۴۵ب۱۲"
    val partyName: String,     // Name of Supplier (for IN) or Customer (for OUT)
    val invoiceNumber: String, // e.g. "حواله-۱۲۸۴"
    val timestamp: Long = System.currentTimeMillis()
)
