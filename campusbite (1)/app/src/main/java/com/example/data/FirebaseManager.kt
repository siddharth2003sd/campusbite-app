package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

object FirebaseManager {
    private const val TAG = "FirebaseManager"
    
    val isConnected = MutableStateFlow(false)
    val syncLogs = MutableStateFlow<List<String>>(listOf("Firebase Offline Active - Toggle sync on in Profile"))
    val isCloudSyncEnabled = MutableStateFlow(false) // Toggleable, safe on non-GMS devices by default

    @Synchronized
    fun addLog(message: String) {
        try {
            val current = syncLogs.value.toMutableList()
            current.add(0, "[SyncLog] $message")
            syncLogs.value = if (current.size > 30) current.take(30) else current
        } catch (t: Throwable) {
            Log.e(TAG, "Error adding log: ${t.message}")
        }
    }

    fun toggleCloudSync(enabled: Boolean, context: Context) {
        if (enabled) {
            try {
                // Safely test if Firebase classes are present and can initialize
                val app = try {
                    FirebaseApp.getInstance()
                } catch (e: Exception) {
                    try {
                        FirebaseApp.initializeApp(context)
                    } catch (inner: Exception) {
                        null
                    }
                }
                
                if (app == null) {
                    addLog("Init Fail: Firebase app context missing.")
                    isCloudSyncEnabled.value = false
                    isConnected.value = false
                    return
                }
                
                isCloudSyncEnabled.value = true
                val ref = getDbRef()
                if (ref != null) {
                    addLog("Cloud Sync ACTIVE: Realtime database connected!")
                    isConnected.value = true
                } else {
                    addLog("GMS/PlayServices Unavailable or network blocked.")
                    isCloudSyncEnabled.value = false
                    isConnected.value = false
                }
            } catch (t: Throwable) {
                addLog("Cloud Sync is not supported on this device's runtime.")
                Log.e(TAG, "Failed to enable sync: ${t.message}", t)
                isCloudSyncEnabled.value = false
                isConnected.value = false
            }
        } else {
            isCloudSyncEnabled.value = false
            isConnected.value = false
            addLog("Cloud Sync Disabled. Running in 100% local safe cache mode.")
        }
    }

    fun getDbRef(): DatabaseReference? {
        if (!isCloudSyncEnabled.value) {
            return null
        }
        return try {
            val db = try {
                FirebaseDatabase.getInstance("https://campusbite-c66ea-default-rtdb.firebaseio.com")
            } catch (inner: Throwable) {
                FirebaseDatabase.getInstance()
            }
            isConnected.value = true
            db.reference
        } catch (t: Throwable) {
            Log.e(TAG, "Error getting Firebase Database instance: ${t.message}", t)
            isConnected.value = false
            null
        }
    }

    fun syncOrder(order: Order) {
        try {
            val ref = getDbRef()
            if (ref != null) {
                val orderMap = mapOf(
                    "id" to order.id,
                    "userId" to order.userId,
                    "subtotal" to order.subtotal,
                    "discount" to order.discount,
                    "tax" to order.tax,
                    "totalAmount" to order.totalAmount,
                    "status" to order.status,
                    "couponCode" to order.couponCode,
                    "paymentStatus" to order.paymentStatus,
                    "paymentMethod" to order.paymentMethod,
                    "deliveryBlock" to order.deliveryBlock,
                    "deliveryPersonId" to order.deliveryPersonId,
                    "token" to order.token,
                    "timestamp" to order.timestamp
                )
                ref.child("orders").child(order.id.toString()).setValue(orderMap)
                    .addOnSuccessListener {
                        addLog("Success: Synced Order #${order.id} (${order.status}) to Cloud")
                    }
                    .addOnFailureListener { e ->
                        addLog("Failed Order #${order.id}: ${e.message}")
                    }
            } else {
                addLog("Local Save: Firebase Database is pending configuration")
            }
        } catch (t: Throwable) {
            addLog("Offline Buffer Active: ${t.message}")
        }
    }

    fun syncUser(user: User) {
        try {
            val ref = getDbRef()
            if (ref != null) {
                val userMap = mapOf(
                    "registerNumber" to user.registerNumber,
                    "name" to user.name,
                    "email" to user.email,
                    "phone" to user.phone,
                    "role" to user.role,
                    "isBlocked" to user.isBlocked
                )
                ref.child("users").child(user.registerNumber).setValue(userMap)
                    .addOnSuccessListener {
                        addLog("Success: Synced User ${user.registerNumber} to Cloud")
                    }
                    .addOnFailureListener { e ->
                        addLog("Failed User ${user.registerNumber}: ${e.message}")
                    }
            } else {
                addLog("Local Register: User ${user.registerNumber} saved to Room local")
            }
        } catch (t: Throwable) {
            addLog("Offline Register: ${t.message}")
        }
    }

    fun syncFood(food: FoodItem) {
        try {
            val ref = getDbRef()
            if (ref != null) {
                val foodMap = mapOf(
                    "id" to food.id,
                    "name" to food.name,
                    "description" to food.description,
                    "category" to food.category,
                    "price" to food.price,
                    "rating" to food.rating,
                    "isVeg" to food.isVeg,
                    "isPopular" to food.isPopular,
                    "prepTimeMinutes" to food.prepTimeMinutes
                )
                ref.child("foods").child(food.id.toString()).setValue(foodMap)
                    .addOnSuccessListener {
                        addLog("Success: Synced Food '${food.name}' to Cloud")
                    }
                    .addOnFailureListener { e ->
                        addLog("Failed Food '${food.name}': ${e.message}")
                    }
            } else {
                addLog("Local Save: Food '${food.name}' saved to Room local")
            }
        } catch (t: Throwable) {
            addLog("Offline Food Save: ${t.message}")
        }
    }

    private var ordersListener: ChildEventListener? = null

    fun startRealtimeOrdersListener(repository: Repository, coroutineScope: kotlinx.coroutines.CoroutineScope) {
        try {
            val ref = getDbRef() ?: return
            if (ordersListener != null) {
                return
            }
            
            val listener = object : ChildEventListener {
                override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                    handleOrderSnapshot(snapshot, repository, coroutineScope)
                }

                override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
                    handleOrderSnapshot(snapshot, repository, coroutineScope)
                }

                override fun onChildRemoved(snapshot: DataSnapshot) {}

                override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}

                override fun onCancelled(error: DatabaseError) {
                    Log.e(TAG, "Orders list cancelled: ${error.message}")
                }
            }
            ref.child("orders").addChildEventListener(listener)
            ordersListener = listener
            addLog("Real-time Status Sync ACTIVE: Listening for updates!")
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to start real-time listener: ${t.message}", t)
        }
    }

    fun stopRealtimeOrdersListener() {
        try {
            val ref = getDbRef()
            if (ref != null && ordersListener != null) {
                ref.child("orders").removeEventListener(ordersListener!!)
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Error removing listener: ${t.message}")
        }
        ordersListener = null
    }

    private fun handleOrderSnapshot(
        snapshot: DataSnapshot, 
        repository: Repository, 
        coroutineScope: kotlinx.coroutines.CoroutineScope
    ) {
        try {
            val orderIdStr = snapshot.key ?: return
            val orderId = orderIdStr.toIntOrNull() ?: return
            
            val status = snapshot.child("status").getValue(String::class.java) ?: return
            val deliveryPersonId = snapshot.child("deliveryPersonId").getValue(String::class.java) ?: ""
            val paymentStatus = snapshot.child("paymentStatus").getValue(String::class.java) ?: ""
            val ratingFood = snapshot.child("ratingFood").value?.toString()?.toIntOrNull() ?: 0
            val ratingDelivery = snapshot.child("ratingDelivery").value?.toString()?.toIntOrNull() ?: 0
            val reviewText = snapshot.child("reviewText").getValue(String::class.java) ?: ""

            coroutineScope.launch(Dispatchers.IO) {
                val existingLocalOrder = repository.orderDao.getOrderById(orderId)
                if (existingLocalOrder != null) {
                    if (existingLocalOrder.status != status || 
                        existingLocalOrder.deliveryPersonId != deliveryPersonId ||
                        existingLocalOrder.paymentStatus != paymentStatus ||
                        existingLocalOrder.ratingFood != ratingFood ||
                        existingLocalOrder.ratingDelivery != ratingDelivery ||
                        existingLocalOrder.reviewText != reviewText
                    ) {
                        val updatedOrder = existingLocalOrder.copy(
                            status = status,
                            deliveryPersonId = deliveryPersonId,
                            paymentStatus = paymentStatus,
                            ratingFood = ratingFood,
                            ratingDelivery = ratingDelivery,
                            reviewText = reviewText
                        )
                        repository.orderDao.insertOrder(updatedOrder)
                        addLog("Sync [Order #$orderId]: Status changed to $status")
                        
                        repository.notificationDao.insertNotification(
                            Notifications(
                                title = "Order Alert: #$orderId",
                                body = "Status of your meal ${existingLocalOrder.token} changed to $status"
                            )
                        )
                    }
                } else {
                    val userId = snapshot.child("userId").getValue(String::class.java) ?: ""
                    if (userId.isNotEmpty()) {
                        val subtotal = snapshot.child("subtotal").value?.toString()?.toDoubleOrNull() ?: 0.0
                        val discount = snapshot.child("discount").value?.toString()?.toDoubleOrNull() ?: 0.0
                        val tax = snapshot.child("tax").value?.toString()?.toDoubleOrNull() ?: 0.0
                        val totalAmount = snapshot.child("totalAmount").value?.toString()?.toDoubleOrNull() ?: 0.0
                        val couponCode = snapshot.child("couponCode").getValue(String::class.java) ?: ""
                        val paymentMethod = snapshot.child("paymentMethod").getValue(String::class.java) ?: "UPI"
                        val deliveryBlock = snapshot.child("deliveryBlock").getValue(String::class.java) ?: "Hostel"
                        val token = snapshot.child("token").getValue(String::class.java) ?: "CB-$orderId"
                        val timestamp = snapshot.child("timestamp").value?.toString()?.toLongOrNull() ?: System.currentTimeMillis()
                        
                        val newOrder = Order(
                            id = orderId,
                            userId = userId,
                            itemsJson = "[]",
                            subtotal = subtotal,
                            discount = discount,
                            tax = tax,
                            totalAmount = totalAmount,
                            couponCode = couponCode,
                            paymentStatus = paymentStatus,
                            paymentMethod = paymentMethod,
                            deliveryBlock = deliveryBlock,
                            status = status,
                            deliveryPersonId = deliveryPersonId,
                            ratingFood = ratingFood,
                            ratingDelivery = ratingDelivery,
                            reviewText = reviewText,
                            token = token,
                            timestamp = timestamp
                        )
                        repository.orderDao.insertOrder(newOrder)
                        addLog("Recount Order #$orderId from cloud.")
                    }
                }
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Error handling order snapshot: ${t.message}", t)
        }
    }
}
