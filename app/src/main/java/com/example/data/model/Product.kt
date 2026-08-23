package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ProductType {
    PRODUCT,
    SERVICE
}

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String = "",
    val codeSku: String = "",
    val description: String = "",
    val category: String = "General",
    val type: ProductType = ProductType.PRODUCT,
    val unit: String = "Pcs", // Pcs, Kg, Hours, Sets, Liters, Boxes
    val sellingPrice: Double = 0.0, // in LKR
    val costPrice: Double = 0.0, // in LKR
    val stockQuantity: Double = 0.0,
    val lowStockThreshold: Double = 5.0,
    val taxRatePercent: Double = 18.0,
    val isTaxInclusive: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val isService: Boolean
        get() = type == ProductType.SERVICE
}
