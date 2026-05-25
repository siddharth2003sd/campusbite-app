package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.JsonClass
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

enum class UserRole {
    STUDENT, ADMIN, KITCHEN, DELIVERY
}

enum class OrderStatus {
    PLACED, ACCEPTED, PREPARING, READY, ASSIGNED, OUT_FOR_DELIVERY, DELIVERED
}

@Entity(tableName = "users")
data class User(
    @PrimaryKey val registerNumber: String,
    val name: String,
    val email: String,
    val phone: String,
    val role: String = "STUDENT",
    val isBlocked: Boolean = false
)

@Entity(tableName = "food_items")
data class FoodItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val category: String, // "South Indian", "North Indian", "Beverages", "Snacks"
    val price: Double,
    val rating: Double = 4.5,
    val isVeg: Boolean = true,
    val isPopular: Boolean = false,
    val isTodaySpecial: Boolean = false,
    val isRecommended: Boolean = false,
    val imageUrl: String = "",
    val prepTimeMinutes: Int = 15,
    val stockCount: Int = 50
)

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey val foodId: Int,
    val quantity: Int,
    val specialNotes: String = ""
)

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val itemsJson: String, // Moshi serialized List<CartWithFood>
    val subtotal: Double,
    val discount: Double,
    val deliveryCharge: Double = 15.0,
    val tax: Double,
    val totalAmount: Double,
    val couponCode: String = "",
    val paymentStatus: String = "PENDING", // PENDING, PAID, COD
    val paymentMethod: String = "UPI",
    val deliveryBlock: String = "Hostel", // "Main Block", "Library", etc.
    val status: String = "PLACED", // Placed, Accepted, Preparing, Ready, Assigned, Out For Delivery, Delivered
    val deliveryPersonId: String = "",
    val chefNotes: String = "",
    val ratingFood: Int = 0,
    val ratingDelivery: Int = 0,
    val reviewText: String = "",
    val token: String = "", // Token code like CB-4932
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "coupons")
data class Coupon(
    @PrimaryKey val code: String,
    val discountPercent: Int,
    val minOrderAmount: Double,
    val description: String
)

@Entity(tableName = "notifications")
data class Notifications(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val body: String,
    val type: String = "ORDER",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val amount: Double,
    val category: String, // "Groceries", "Utility", "Wages", "Maintenance"
    val timestamp: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class CartWithFood(
    val foodId: Int,
    val name: String,
    val category: String,
    val price: Double,
    val quantity: Int,
    val isVeg: Boolean,
    val imageUrl: String = ""
)

class Converters {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val type = Types.newParameterizedType(List::class.java, CartWithFood::class.java)
    private val adapter = moshi.adapter<List<CartWithFood>>(type)

    @TypeConverter
    fun fromCartList(value: List<CartWithFood>?): String {
        return value?.let { adapter.toJson(it) } ?: "[]"
    }

    @TypeConverter
    fun toCartList(value: String?): List<CartWithFood> {
        return value?.let { adapter.fromJson(it) } ?: emptyList()
    }
}
