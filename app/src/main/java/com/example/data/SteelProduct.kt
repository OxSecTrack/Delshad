package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "steel_products")
data class SteelProduct(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val categoryKey: String, // "REBAR", "BEAM", "PROFILE", "PLATE", "ANGLE", "ANGLE_CHANNEL"
    val size: String,        // e.g. "12", "14", "40x40", "2mm"
    val factory: String,     // e.g. "ذوب آهن اصفهان", "کویر کاشان"
    val unit: String,        // e.g. "شاخه" (Branch), "برگ" (Sheet), "عدد" (Piece)
    val quantity: Int,       // Stock count
    val unitWeight: Double,  // Theoretical weight of a single unit in kg
    val minimumStock: Int = 10,
    val warehouseCode: String = "الف-۱۰۱", // Warehouse code / Bin ID
    val pricePerUnit: Double = 3500000.0,   // IRR Price per unit (e.g. 350,000 Tomans = 3.5M Rials)
    val updatedAt: Long = System.currentTimeMillis()
)
