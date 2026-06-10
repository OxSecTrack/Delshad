package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class SteelRepository(private val dao: InventoryDao) {

    val allProducts: Flow<List<SteelProduct>> = dao.getAllProducts()
    val allTransactions: Flow<List<InventoryTransaction>> = dao.getAllTransactions()
    val allSuppliers: Flow<List<Supplier>> = dao.getAllSuppliers()
    val allAuditLogs: Flow<List<AuditLog>> = dao.getAllAuditLogs()

    suspend fun addAuditLog(log: AuditLog) {
        dao.insertAuditLog(log)
    }

    suspend fun clearAllAuditLogs() {
        dao.clearAllAuditLogs()
    }

    suspend fun getProductById(id: Int): SteelProduct? {
        return dao.getProductById(id)
    }

    suspend fun addProduct(product: SteelProduct): Long {
        return dao.insertProduct(product)
    }

    suspend fun updateProduct(product: SteelProduct) {
        dao.updateProduct(product)
    }

    suspend fun deleteProduct(product: SteelProduct) {
        dao.deleteProduct(product)
    }

    // --- Supplier CRUD ---
    suspend fun addSupplier(supplier: Supplier): Long {
        return dao.insertSupplier(supplier)
    }

    suspend fun deleteSupplier(supplier: Supplier) {
        dao.deleteSupplier(supplier)
    }

    /**
     * Registers a transaction and automatically updates the product inventory stock accordingly.
     */
    suspend fun registerTransaction(transaction: InventoryTransaction): Boolean {
        val product = dao.getProductById(transaction.productId) ?: return false

        val newQuantity = if (transaction.type == "IN") {
            product.quantity + transaction.quantity
        } else {
            product.quantity - transaction.quantity
        }

        // We can allow transactions, but let's update product quantity
        val updatedProduct = product.copy(
            quantity = newQuantity,
            updatedAt = System.currentTimeMillis()
        )

        dao.updateProduct(updatedProduct)
        dao.insertTransaction(transaction)
        return true
    }

    fun getTransactionsForProduct(productId: Int): Flow<List<InventoryTransaction>> {
        return dao.getTransactionsForProduct(productId)
    }

    /**
     * Seeds the database with standard steel products and supplier templates.
     */
    suspend fun checkAndSeedDatabase() {
        // Seed Suppliers first if empty
        val currentSuppliers = allSuppliers.first()
        if (currentSuppliers.isEmpty()) {
            val seedSuppliers = listOf(
                Supplier(
                    name = "فولاد اصفهان (سپهر)",
                    phone = "021-88882233",
                    address = "تهران، بازار آهن شادآباد، مجتمع بهاران ۲",
                    notes = "تامین‌کننده اصلی تیرآهن و میلگرد ذوب آهن اصفهان"
                ),
                Supplier(
                    name = "پروفیل کویر (یزد)",
                    phone = "035-3224455",
                    address = "یزد، شهرک صنعتی خضرآباد، بلوار کاج",
                    notes = "پروفیل‌های صنعتی سرد و گرم باکیفیت"
                ),
                Supplier(
                    name = "بازرگانی فلزات مهرآرا",
                    phone = "021-66315544",
                    address = "تهران، بازار آهن لوله و پروفیل غرب",
                    notes = "تهیه و توزیع انواع ورق سیاه، گالوانیزه و روغنی"
                )
            )
            for (sup in seedSuppliers) {
                dao.insertSupplier(sup)
            }
        }

        val currentProducts = allProducts.first()
        if (currentProducts.isEmpty()) {
            val seedItems = listOf(
                SteelProduct(
                    name = "میلگرد ۱۴ آجدار A3",
                    categoryKey = "REBAR",
                    size = "14",
                    factory = "ذوب آهن اصفهان",
                    unit = "شاخه",
                    quantity = 250,
                    unitWeight = 14.5,
                    minimumStock = 50,
                    warehouseCode = "الف-۱۰۱",
                    pricePerUnit = 4350000.0 // 4,350,000 Rial per Branch
                ),
                SteelProduct(
                    name = "میلگرد ۱۶ آجدار A3",
                    categoryKey = "REBAR",
                    size = "16",
                    factory = "فولاد کویر کاشان",
                    unit = "شاخه",
                    quantity = 180,
                    unitWeight = 18.9,
                    minimumStock = 40,
                    warehouseCode = "الف-۱۰۲",
                    pricePerUnit = 5670000.0
                ),
                SteelProduct(
                    name = "تیرآهن ۱۶ IPE",
                    categoryKey = "BEAM",
                    size = "16",
                    factory = "ذوب آهن اصفهان",
                    unit = "شاخه",
                    quantity = 45,
                    unitWeight = 190.0,
                    minimumStock = 10,
                    warehouseCode = "ب-۲۰۱",
                    pricePerUnit = 57000000.0 // 57M Rial per branch
                ),
                SteelProduct(
                    name = "تیرآهن ۱۴ IPE",
                    categoryKey = "BEAM",
                    size = "14",
                    factory = "جهان فولاد غرب",
                    unit = "شاخه",
                    quantity = 35,
                    unitWeight = 155.0,
                    minimumStock = 10,
                    warehouseCode = "ب-۲۰۲",
                    pricePerUnit = 46500000.0
                ),
                SteelProduct(
                    name = "قوطی پروفیل ۴۰×۴۰ ضخامت ۲",
                    categoryKey = "PROFILE",
                    size = "40x40",
                    factory = "پروفیل ساوه",
                    unit = "شاخه",
                    quantity = 120,
                    unitWeight = 15.0,
                    minimumStock = 30,
                    warehouseCode = "ج-۳۰۱",
                    pricePerUnit = 4500000.0
                ),
                SteelProduct(
                    name = "پروفیل ۸۰×۴۰ ضخامت ۲.۵",
                    categoryKey = "PROFILE",
                    size = "80x40",
                    factory = "فولاد مبارکه اصفهان",
                    unit = "شاخه",
                    quantity = 85,
                    unitWeight = 27.5,
                    minimumStock = 20,
                    warehouseCode = "ج-۳۰۲",
                    pricePerUnit = 8250000.0
                ),
                SteelProduct(
                    name = "ورق سیاه ۲ میل ۱.۲۵×۲.۵",
                    categoryKey = "PLATE",
                    size = "2mm",
                    factory = "فولاد مبارکه اصفهان",
                    unit = "برگ",
                    quantity = 50,
                    unitWeight = 49.0,
                    minimumStock = 15,
                    warehouseCode = "د-۴۰۱",
                    pricePerUnit = 14750000.0
                ),
                SteelProduct(
                    name = "نبشی ۵×۵ ضخامت ۵",
                    categoryKey = "ANGLE_CHANNEL",
                    size = "50x50x5",
                    factory = "فولاد ناب تبریز",
                    unit = "شاخه",
                    quantity = 75,
                    unitWeight = 22.8,
                    minimumStock = 20,
                    warehouseCode = "هـ-۵۰۱",
                    pricePerUnit = 6840000.0
                )
            )

            for (item in seedItems) {
                dao.insertProduct(item)
            }
        }
    }
}
