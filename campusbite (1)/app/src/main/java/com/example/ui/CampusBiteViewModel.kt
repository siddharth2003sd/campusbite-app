package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CartItem
import com.example.data.CartWithFood
import com.example.data.Coupon
import com.example.data.Expense
import com.example.data.FoodItem
import com.example.data.Notifications
import com.example.data.Order
import com.example.data.Repository
import com.example.data.User
import com.example.data.FirebaseManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class AuthScreen {
    object Login : AuthScreen()
    object Signup : AuthScreen()
    object ForgotPassword : AuthScreen()
    object OtpVerify : AuthScreen()
    object EmailVerify : AuthScreen()
}

sealed class MainTab {
    object StudentHome : MainTab()
    object StudentCart : MainTab()
    object StudentOrders : MainTab()
    object StudentProfile : MainTab()

    object AdminHome : MainTab()
    object KitchenHome : MainTab()
    object DeliveryHome : MainTab()
}

class CampusBiteViewModel(application: Application) : AndroidViewModel(application) {

    val repository = Repository(application)

    init {
        viewModelScope.launch {
            FirebaseManager.isCloudSyncEnabled.collect { enabled ->
                if (enabled) {
                    FirebaseManager.startRealtimeOrdersListener(repository, viewModelScope)
                } else {
                    FirebaseManager.stopRealtimeOrdersListener()
                }
            }
        }
    }

    // Current screen routing states
    val currentAuthScreen = MutableStateFlow<AuthScreen>(AuthScreen.Login)
    val currentMainTab = MutableStateFlow<MainTab>(MainTab.StudentHome)

    // Logged in User state
    val currentUser = repository.currentUser

    // Loaded datasets
    val allFoods = repository.foodDao.getAllFoods().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allCoupons = repository.couponDao.getAllCoupons().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allNotifications = repository.notificationDao.getAllNotifications().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allExpenses = repository.expenseDao.getAllExpenses().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allOrders = repository.orderDao.getAllOrders().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allStudents = repository.userDao.getAllStudents().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // Cart details
    val rawCartItems = repository.cartDao.getCartItems().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // Joined Cart details with rich food item info
    val cartWithFoodsState: StateFlow<List<CartWithFood>> = combine(rawCartItems, allFoods) { rawItems, foods ->
        rawItems.mapNotNull { raw ->
            foods.find { it.id == raw.foodId }?.let { food ->
                CartWithFood(
                    foodId = food.id,
                    name = food.name,
                    category = food.category,
                    price = food.price,
                    quantity = raw.quantity,
                    isVeg = food.isVeg,
                    imageUrl = food.imageUrl
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Checkout details
    val activeCouponCode = MutableStateFlow("")
    val activeDeliveryBlock = MutableStateFlow("Hostel")
    val activePaymentMethod = MutableStateFlow("UPI")

    // Real-time tracking target order state
    val trackingOrderId = MutableStateFlow<Int?>(null)

    // Search and filters
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow("All")
    val filterVegOnly = MutableStateFlow(false)
    val filterNonVegOnly = MutableStateFlow(false)
    val orderPriceAscending = MutableStateFlow<Boolean?>(null) // null = default, true = low-high, false = high-low

    // Favorites mapping
    val favoriteItemIds = MutableStateFlow<Set<Int>>(emptySet())

    // OTP Code and registration data buffer
    var otpBufferCode = "4839"
    var registrationBufferUser: User? = null

    // For toast feedback
    private val _toastEvent = MutableSharedFlow<String>()
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    fun showToast(message: String) {
        viewModelScope.launch {
            _toastEvent.emit(message)
        }
    }

    // --- AUTHENTICATION FLOWS ---
    fun login(regNo: String, pass: String, rememberMe: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val trimmedReg = regNo.trim().uppercase()
            val u = repository.userDao.getUserByRegisterNumber(trimmedReg)
            if (u == null) {
                withContext(Dispatchers.Main) {
                    showToast("User not found! Please sign up first.")
                }
            } else if (u.isBlocked) {
                withContext(Dispatchers.Main) {
                    showToast("Your account is blocked by the campus authorities.")
                }
            } else {
                // For demo/prototype, we accept any matching register numbers.
                withContext(Dispatchers.Main) {
                    repository.currentUser.value = u
                    FirebaseManager.syncUser(u)
                    // Navigate to correct home page depending on user role
                    when (u.role) {
                        "ADMIN" -> currentMainTab.value = MainTab.AdminHome
                        "KITCHEN" -> currentMainTab.value = MainTab.KitchenHome
                        "DELIVERY" -> currentMainTab.value = MainTab.DeliveryHome
                        else -> currentMainTab.value = MainTab.StudentHome
                    }
                    showToast("Joined as ${u.name} [${u.role}]")
                }
            }
        }
    }

    fun signup(name: String, regNo: String, email: String, phone: String, pass: String, role: String) {
        if (name.isEmpty() || regNo.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            showToast("Please fill all signup fields.")
            return
        }
        val trimmedReg = regNo.trim().uppercase()
        registrationBufferUser = User(trimmedReg, name, email, phone, role)

        // OTP simulation trigger
        currentAuthScreen.value = AuthScreen.OtpVerify
        showToast("Simulating OTP sent! Use: $otpBufferCode")
    }

    fun verifyOtp(code: String) {
        if (code == otpBufferCode) {
            val userToCreate = registrationBufferUser
            if (userToCreate != null) {
                viewModelScope.launch(Dispatchers.IO) {
                    repository.userDao.insertUser(userToCreate)
                    FirebaseManager.syncUser(userToCreate)
                    withContext(Dispatchers.Main) {
                        repository.currentUser.value = userToCreate
                        showToast("Verification successful! Registered as ${userToCreate.role}")
                        when (userToCreate.role) {
                            "ADMIN" -> currentMainTab.value = MainTab.AdminHome
                            "KITCHEN" -> currentMainTab.value = MainTab.KitchenHome
                            "DELIVERY" -> currentMainTab.value = MainTab.DeliveryHome
                            else -> currentMainTab.value = MainTab.StudentHome
                        }
                    }
                }
            } else {
                showToast("Something went wrong with registration data buffer.")
                currentAuthScreen.value = AuthScreen.Signup
            }
        } else {
            showToast("Invalid OTP code! Please retry.")
        }
    }

    fun forgotPassword(email: String) {
        if (email.isEmpty()) {
            showToast("Please enter email first.")
            return
        }
        currentAuthScreen.value = AuthScreen.EmailVerify
        showToast("Password reset link sent to $email")
    }

    fun logout() {
        repository.currentUser.value = null
        currentAuthScreen.value = AuthScreen.Login
        showToast("Successfully logged out.")
    }

    // --- CART ACTIONS ---
    fun addToCart(foodId: Int, note: String = "") {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = rawCartItems.value.find { it.foodId == foodId }
            if (existing != null) {
                repository.cartDao.insertCartItem(CartItem(foodId, existing.quantity + 1, note))
            } else {
                repository.cartDao.insertCartItem(CartItem(foodId, 1, note))
            }
            withContext(Dispatchers.Main) {
                showToast("Item added to cart")
            }
        }
    }

    fun updateCartQuantity(foodId: Int, newQuantity: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            if (newQuantity <= 0) {
                repository.cartDao.deleteCartItem(foodId)
            } else {
                val currentNote = rawCartItems.value.find { it.foodId == foodId }?.specialNotes ?: ""
                repository.cartDao.insertCartItem(CartItem(foodId, newQuantity, currentNote))
            }
        }
    }

    fun toggleFavorite(foodId: Int) {
        val currentSet = favoriteItemIds.value
        if (foodId in currentSet) {
            favoriteItemIds.value = currentSet - foodId
            showToast("Removed from favorites")
        } else {
            favoriteItemIds.value = currentSet + foodId
            showToast("Added to favorites ❤️")
        }
    }

    // --- ORDER & CHECKOUT FLOWS ---
    fun checkout() {
        viewModelScope.launch(Dispatchers.IO) {
            val user = currentUser.value
            if (user == null) {
                withContext(Dispatchers.Main) { showToast("Error: No logged-in user.") }
                return@launch
            }

            val cartItems = cartWithFoodsState.value
            if (cartItems.isEmpty()) {
                withContext(Dispatchers.Main) { showToast("Cart is empty.") }
                return@launch
            }

            val subtotal = cartItems.sumOf { it.price * it.quantity }
            val coupon = allCoupons.value.find { it.code == activeCouponCode.value }

            var discount = 0.0
            if (coupon != null && subtotal >= coupon.minOrderAmount) {
                discount = (subtotal * coupon.discountPercent) / 100.0
            }

            val deliveryCharge = if (coupon?.code == "FREESHIP") 0.0 else 15.0
            val tax = subtotal * 0.05 // 5% GST
            val totalAmount = subtotal - discount + deliveryCharge + tax

            val randomTokenId = (1000..9999).random()
            val orderToken = "CB-$randomTokenId"

            val converters = com.example.data.Converters()
            val order = Order(
                userId = user.registerNumber,
                itemsJson = converters.fromCartList(cartItems),
                subtotal = subtotal,
                discount = discount,
                deliveryCharge = deliveryCharge,
                tax = tax,
                totalAmount = totalAmount,
                couponCode = activeCouponCode.value,
                paymentStatus = if (activePaymentMethod.value == "COD") "COD" else "PAID",
                paymentMethod = activePaymentMethod.value,
                deliveryBlock = activeDeliveryBlock.value,
                status = "PLACED",
                token = orderToken
            )

            val orderIdLong = repository.orderDao.insertOrder(order)
            val insertedId = orderIdLong.toInt()
            FirebaseManager.syncOrder(order.copy(id = insertedId))

            repository.cartDao.clearCart()
            withContext(Dispatchers.Main) {
                activeCouponCode.value = ""
                trackingOrderId.value = insertedId
                currentMainTab.value = MainTab.StudentOrders
                showToast("Order placed successfully! Token: $orderToken")

                // Auto Trigger FCM Simulation flow
                triggerStatusNotificationSimulations(insertedId, orderToken)
            }
        }
    }

    private fun triggerStatusNotificationSimulations(orderId: Int, token: String) {
        // Simulate progress intervals of order lifecycle on background to show real-time Socket.io effect
        viewModelScope.launch(Dispatchers.IO) {
            delay(10000)
            repository.orderDao.updateOrderStatus(orderId, "ACCEPTED")
            repository.orderDao.getOrderById(orderId)?.let { FirebaseManager.syncOrder(it) }
            repository.notificationDao.insertNotification(Notifications(title = "Order Accepted", body = "Your Order $token is accepted by canteen!"))

            delay(12000)
            repository.orderDao.updateOrderStatus(orderId, "PREPARING")
            repository.orderDao.getOrderById(orderId)?.let { FirebaseManager.syncOrder(it) }
            repository.notificationDao.insertNotification(Notifications(title = "Preparing Order", body = "Chef inside kitchen is preparing order $token."))

            delay(14000)
            repository.orderDao.updateOrderStatus(orderId, "READY")
            repository.orderDao.getOrderById(orderId)?.let { FirebaseManager.syncOrder(it) }
            repository.notificationDao.insertNotification(Notifications(title = "Order Ready", body = "Your hot food is packed and ready! Token: $token"))

            delay(16000)
            repository.orderDao.assignOrder(orderId, "RIDER303")
            repository.orderDao.getOrderById(orderId)?.let { FirebaseManager.syncOrder(it) }
            repository.notificationDao.insertNotification(Notifications(title = "Rider Assigned", body = "Delivery boy Ramesh Kumar has picked your order."))

            delay(18000)
            repository.orderDao.updateOrderStatus(orderId, "OUT_FOR_DELIVERY")
            repository.orderDao.getOrderById(orderId)?.let { FirebaseManager.syncOrder(it) }
            repository.notificationDao.insertNotification(Notifications(title = "Out for Delivery", body = "Ramesh is out for delivery to Hostel."))

            delay(2000) // Fast tracker for testing
            repository.orderDao.updateOrderStatus(orderId, "DELIVERED")
            repository.orderDao.getOrderById(orderId)?.let { FirebaseManager.syncOrder(it) }
            repository.notificationDao.insertNotification(Notifications(title = "Delivered", body = "Enjoy your CampusBite meal! Feedback is appreciated."))
        }
    }

    // --- ACTOR CONSOLE OVERRIDES (ADMIN/KITCHEN/DELIVERY) ---
    fun updateOrderStatusByActor(orderId: Int, status: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.orderDao.updateOrderStatus(orderId, status)
            val order = repository.orderDao.getOrderById(orderId)
            if (order != null) {
                FirebaseManager.syncOrder(order)
                repository.notificationDao.insertNotification(
                    Notifications(
                        title = "Order $status",
                        body = "Order ${order.token} is now status: $status"
                    )
                )
            }
            withContext(Dispatchers.Main) {
                showToast("Order is now $status")
            }
        }
    }

    fun assignOrderToDriver(orderId: Int, driverId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.orderDao.assignOrder(orderId, driverId)
            val order = repository.orderDao.getOrderById(orderId)
            if (order != null) {
                FirebaseManager.syncOrder(order)
                repository.notificationDao.insertNotification(
                    Notifications(
                        title = "Driver Assigned",
                        body = "Courier has picked up order ${order.token}"
                    )
                )
            }
            withContext(Dispatchers.Main) {
                showToast("Assigned successfully")
            }
        }
    }

    fun submitFeedback(orderId: Int, foodRating: Int, deliveryRating: Int, review: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.orderDao.rateOrder(orderId, foodRating, deliveryRating, review)
            withContext(Dispatchers.Main) {
                showToast("Thank you for your rating and review!")
            }
        }
    }

    // --- FOOD MANAGEMENT (ADMIN) ---
    fun addNewFood(name: String, desc: String, cat: String, priceStr: String, isVeg: Boolean) {
        val price = priceStr.toDoubleOrNull() ?: 0.0
        if (name.isEmpty() || desc.isEmpty() || price <= 0.0) {
            showToast("Please enter valid food name, description, and price.")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val food = FoodItem(
                name = name,
                description = desc,
                category = cat,
                price = price,
                isVeg = isVeg
            )
            repository.foodDao.insertFood(food)
            FirebaseManager.syncFood(food)
            withContext(Dispatchers.Main) {
                showToast("Food added: $name")
            }
        }
    }

    fun deleteFood(foodId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.foodDao.deleteFoodById(foodId)
            withContext(Dispatchers.Main) {
                showToast("Food item deleted")
            }
        }
    }

    // --- REORDER ---
    fun quickReorder(order: Order) {
        viewModelScope.launch(Dispatchers.IO) {
            val items = com.example.data.Converters().toCartList(order.itemsJson)
            for (item in items) {
                repository.cartDao.insertCartItem(CartItem(item.foodId, item.quantity, "Reordered"))
            }
            withContext(Dispatchers.Main) {
                currentMainTab.value = MainTab.StudentCart
                showToast("Items added back to cart!")
            }
        }
    }

    // --- USER MANAGEMENT & BLOCK/DELETE ---
    fun toggleBlockStudent(regNo: String, currentBlocked: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.userDao.updateBlockStatus(regNo, !currentBlocked)
            withContext(Dispatchers.Main) {
                showToast("${if (currentBlocked) "Unblocked" else "Blocked"} user $regNo")
            }
        }
    }

    fun deleteUser(regNo: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.userDao.deleteUser(regNo)
            withContext(Dispatchers.Main) {
                showToast("Deleted user $regNo")
            }
        }
    }

    // --- FINANCIAL EXPENSES ---
    fun addExpense(title: String, amountStr: String, category: String) {
        val amount = amountStr.toDoubleOrNull() ?: 0.0
        if (title.isEmpty() || amount <= 0) {
            showToast("Please enter valid title and expense amount.")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.expenseDao.insertExpense(Expense(title = title, amount = amount, category = category))
            withContext(Dispatchers.Main) {
                showToast("Added expense: $title (₹$amount)")
            }
        }
    }
}
