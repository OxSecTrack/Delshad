package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {

    // --- Steel Product Queries ---
    @Query("SELECT * FROM steel_products ORDER BY categoryKey ASC, name ASC")
    fun getAllProducts(): Flow<List<SteelProduct>>

    @Query("SELECT * FROM steel_products WHERE id = :productId")
    suspend fun getProductById(productId: Int): SteelProduct?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: SteelProduct): Long

    @Update
    suspend fun updateProduct(product: SteelProduct)

    @Delete
    suspend fun deleteProduct(product: SteelProduct)

    // --- Inventory Transaction Queries ---
    @Query("SELECT * FROM inventory_transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<InventoryTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: InventoryTransaction)

    @Query("SELECT * FROM inventory_transactions WHERE productId = :productId ORDER BY timestamp DESC")
    fun getTransactionsForProduct(productId: Int): Flow<List<InventoryTransaction>>

    // --- Supplier Queries ---
    @Query("SELECT * FROM suppliers ORDER BY name ASC")
    fun getAllSuppliers(): Flow<List<Supplier>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplier(supplier: Supplier): Long

    @Delete
    suspend fun deleteSupplier(supplier: Supplier)

    // --- Audit Log Queries ---
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAllAuditLogs(): Flow<List<AuditLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLog)

    @Query("DELETE FROM audit_logs")
    suspend fun clearAllAuditLogs()
}
