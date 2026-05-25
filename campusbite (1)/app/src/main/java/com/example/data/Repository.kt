package com.example.data

import android.content.Context
import androidx.room.Room
import com.example.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class Repository(private val context: Context) {

    private val db: AppDatabase = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "campus_bite_db"
    ).fallbackToDestructiveMigration().build()

    val userDao = db.userDao()
    val foodDao = db.foodDao()
    val cartDao = db.cartDao()
    val orderDao = db.orderDao()
    val couponDao = db.couponDao()
    val notificationDao = db.notificationDao()
    val expenseDao = db.expenseDao()

    private val _isDbInitialized = MutableStateFlow(false)
    val isDbInitialized: StateFlow<Boolean> = _isDbInitialized

    // Live Session State
    val currentUser = MutableStateFlow<User?>(null)

    init {
        CoroutineScope(Dispatchers.IO).launch {
            seedInitialData()
            _isDbInitialized.value = true
        }
    }

    private suspend fun seedInitialData() {
        // Seed users (Student, Kitchen chef, Delivery guy, Admin)
        if (userDao.getUserByRegisterNumber("STUDENT101") == null) {
            userDao.insertUser(User("STUDENT101", "Siddharth Arumugam", "siddhartharumugam0306@gmail.com", "9876543210", "STUDENT"))
            userDao.insertUser(User("CHEF202", "Master Chef Roy", "roy@campusbite.com", "9123456780", "KITCHEN"))
            userDao.insertUser(User("RIDER303", "Ramesh Kumar", "ramesh@campusbite.com", "9345678901", "DELIVERY"))
            userDao.insertUser(User("ADMIN404", "Campus Admin", "admin@campusbite.com", "9000011111", "ADMIN"))
        }

        // Seed 33 custom student users from register list
        val customStudents = listOf(
            User("25261201", "Abinaya M", "abinaya@campusbite.com", "9876543001", "STUDENT"),
            User("25261202", "Deepak Vishakan K M", "deepak@campusbite.com", "9876543002", "STUDENT"),
            User("25261203", "Dhileepan M", "dhileepan@campusbite.com", "9876543003", "STUDENT"),
            User("25261204", "Dominic S", "dominic@campusbite.com", "9876543004", "STUDENT"),
            User("25261205", "Durkesh Andiappan", "durkesh@campusbite.com", "9876543005", "STUDENT"),
            User("25261206", "Dusyanth J", "dusyanth@campusbite.com", "9876543006", "STUDENT"),
            User("25261207", "Gokulraj V", "gokulraj@campusbite.com", "9876543007", "STUDENT"),
            User("25262294", "Guruprasath S", "guruprasath@campusbite.com", "9876543008", "STUDENT"),
            User("25261209", "Karthick K", "karthick@campusbite.com", "9876543009", "STUDENT"),
            User("25261210", "Kumaravel N", "kumaravel@campusbite.com", "9876543010", "STUDENT"),
            User("25261211", "Madhu Mitha P", "madhu@campusbite.com", "9876543011", "STUDENT"),
            User("25261212", "Madhumitha V", "madhumitha.v@campusbite.com", "9876543012", "STUDENT"),
            User("25261213", "Madhumitha Devi Sri K", "madhumitha.k@campusbite.com", "9876543013", "STUDENT"),
            User("25261214", "Manoj K", "manoj@campusbite.com", "9876543014", "STUDENT"),
            User("25262291", "Monalisa P", "monalisa@campusbite.com", "9876543015", "STUDENT"),
            User("25262296", "Niranjana V", "niranjana@campusbite.com", "9876543016", "STUDENT"),
            User("25261216", "Prithiv G K", "prithiv@campusbite.com", "9876543017", "STUDENT"),
            User("25261217", "Priyadharshini M", "priyadharshini@campusbite.com", "9876543018", "STUDENT"),
            User("25261218", "Radhakrishnan V", "radhakrishnan@campusbite.com", "9876543019", "STUDENT"),
            User("25261219", "Ragavan E", "ragavan@campusbite.com", "9876543020", "STUDENT"),
            User("25261283", "Ramkumar G M", "ramkumar@campusbite.com", "9876543021", "STUDENT"),
            User("25261220", "Ranjith S", "ranjith@campusbite.com", "9876543022", "STUDENT"),
            User("25261221", "Riyasdheen T", "riyasdheen@campusbite.com", "9876543023", "STUDENT"),
            User("25261222", "Siddharth A", "siddhartharumugam0306@gmail.com", "9876543210", "STUDENT"),
            User("25261277", "Siva V", "siva@campusbite.com", "9876543025", "STUDENT"),
            User("25261223", "Srinaveen R", "srinaveen@campusbite.com", "9876543026", "STUDENT"),
            User("25261224", "Srinithi N V", "srinithi@campusbite.com", "9876543027", "STUDENT"),
            User("25262295", "Subash S", "subash@campusbite.com", "9876543028", "STUDENT"),
            User("25261225", "Sujith T", "sujith@campusbite.com", "9876543029", "STUDENT"),
            User("25261226", "Suriyan S P", "suriyan@campusbite.com", "9876543030", "STUDENT"),
            User("25261227", "Suruthika T", "suruthika@campusbite.com", "9876543031", "STUDENT"),
            User("25261228", "Suvetha S", "suvetha@campusbite.com", "9876543032", "STUDENT"),
            User("25261229", "Vikas S", "vikas@campusbite.com", "9876543033", "STUDENT")
        )
        for (student in customStudents) {
            if (userDao.getUserByRegisterNumber(student.registerNumber) == null) {
                userDao.insertUser(student)
            }
        }

        // Check if database has food items, if not seed them
        val existingFoods = foodDao.getAllFoods().first()
        if (existingFoods.isEmpty()) {
            val defaultFoods = listOf(
                // South Indian
                FoodItem(
                    name = "Idli (2 Pcs)",
                    description = "Soft, fluffy steamed rice cakes served with spicy sambar and fresh coconut chutney.",
                    category = "South Indian",
                    price = 40.0,
                    rating = 4.7,
                    isVeg = true,
                    isPopular = true,
                    isTodaySpecial = false,
                    isRecommended = true,
                    prepTimeMinutes = 5
                ),
                FoodItem(
                    name = "Masala Dosa",
                    description = "Crispy golden crepe with potato masala filling, served with coconut and tomato chutneys.",
                    category = "South Indian",
                    price = 60.0,
                    rating = 4.8,
                    isVeg = true,
                    isPopular = true,
                    isTodaySpecial = true,
                    isRecommended = true,
                    prepTimeMinutes = 8
                ),
                FoodItem(
                    name = "Pongal",
                    description = "Creamy rice and lentil porridge tempered with black pepper, cumin, ginger, and ghee.",
                    category = "South Indian",
                    price = 50.0,
                    rating = 4.5,
                    isVeg = true,
                    prepTimeMinutes = 10
                ),
                FoodItem(
                    name = "Poori Masala",
                    description = "Deep fried puffed bread served with a flavorful spiced potato curry.",
                    category = "South Indian",
                    price = 55.0,
                    rating = 4.6,
                    isVeg = true,
                    prepTimeMinutes = 10
                ),
                FoodItem(
                    name = "Special South Indian Meals",
                    description = "Full traditional lunch with Rice, Sambar, Rasam, Poriyal, Kootu, Curd, and Appalam.",
                    category = "South Indian",
                    price = 90.0,
                    rating = 4.9,
                    isVeg = true,
                    isTodaySpecial = true,
                    prepTimeMinutes = 12
                ),

                // North Indian
                FoodItem(
                    name = "Butter Naan",
                    description = "Oven-baked flatbread glazed with rich Amul butter.",
                    category = "North Indian",
                    price = 30.0,
                    rating = 4.5,
                    isVeg = true,
                    prepTimeMinutes = 12
                ),
                FoodItem(
                    name = "Paneer Butter Masala",
                    description = "Cottage cheese cubes simmered in a creamy tomato sauce with rich spices.",
                    category = "North Indian",
                    price = 120.0,
                    rating = 4.8,
                    isVeg = true,
                    isPopular = true,
                    isRecommended = true,
                    prepTimeMinutes = 15
                ),
                FoodItem(
                    name = "Schezwan Fried Rice",
                    description = "Spicy fried rice tossed with seasonal vegetables and loaded Schezwan sauce.",
                    category = "North Indian",
                    price = 100.0,
                    rating = 4.4,
                    isVeg = true,
                    prepTimeMinutes = 10
                ),
                FoodItem(
                    name = "Butter Chicken Curry",
                    description = "Juicy chicken roasted in clay-oven and served in cream, tomato, butter curry.",
                    category = "North Indian",
                    price = 150.0,
                    rating = 4.9,
                    isVeg = false,
                    isPopular = true,
                    isRecommended = true,
                    prepTimeMinutes = 15
                ),

                // Beverages
                FoodItem(
                    name = "Special Masala Tea",
                    description = "Brewed black tea with aromatic Indian spices, milk, and ginger.",
                    category = "Beverages",
                    price = 15.0,
                    rating = 4.6,
                    isVeg = true,
                    isPopular = true,
                    prepTimeMinutes = 4
                ),
                FoodItem(
                    name = "Filter Coffee",
                    description = "Traditional South Indian frothy filter coffee brewed from premium chicory beans.",
                    category = "Beverages",
                    price = 20.0,
                    rating = 4.7,
                    isVeg = true,
                    prepTimeMinutes = 5
                ),
                FoodItem(
                    name = "Fresh Watermelons Juice",
                    description = "Hydrating ice-cold fresh watermelon juice with a hint of lemon.",
                    category = "Beverages",
                    price = 45.0,
                    rating = 4.3,
                    isVeg = true,
                    prepTimeMinutes = 5
                ),
                FoodItem(
                    name = "Chocolate Belgian Milkshake",
                    description = "Creamy thick milkshake loaded with Belgian chocolate syrup and vanilla ice cream.",
                    category = "Beverages",
                    price = 70.0,
                    rating = 4.7,
                    isVeg = true,
                    prepTimeMinutes = 6
                ),

                // Snacks
                FoodItem(
                    name = "Double Cheese Burger",
                    description = "Juicy veg patty loaded with cheddar cheese, crisp lettuce, tomatoes, and spicy mayo.",
                    category = "Snacks",
                    price = 85.0,
                    rating = 4.6,
                    isVeg = true,
                    isPopular = true,
                    prepTimeMinutes = 10
                ),
                FoodItem(
                    name = "Grilled Club Sandwich",
                    description = "Multi-tier sandwich stuffed with tomatoes, capsicum, sweet corn, and grated cheese.",
                    category = "Snacks",
                    price = 75.0,
                    rating = 4.5,
                    isVeg = true,
                    isRecommended = true,
                    prepTimeMinutes = 8
                ),
                FoodItem(
                    name = "Egg & Masala Puffs",
                    description = "Golden crust crispy puff pastry with curried egg filling.",
                    category = "Snacks",
                    price = 25.0,
                    rating = 4.4,
                    isVeg = false,
                    prepTimeMinutes = 3
                ),
                FoodItem(
                    name = "Onion Samosa (3 Pcs)",
                    description = "Crispy thin triangles filled with spiced caramelized onion and roasted peanuts.",
                    category = "Snacks",
                    price = 30.0,
                    rating = 4.5,
                    isVeg = true,
                    prepTimeMinutes = 5
                )
            )
            foodDao.insertFoods(defaultFoods)
        }

        // Seed Coupons
        if (couponDao.getAllCoupons().first().isEmpty()) {
            val defaultCoupons = listOf(
                Coupon("BITE10", 10, 100.0, "Get 10% off for orders above ₹100"),
                Coupon("CAMPUS50", 50, 300.0, "Super campus deal: Flat 50% off above ₹300!"),
                Coupon("FREESHIP", 100, 150.0, "Get free delivery for orders above ₹150 (Discounted delivery charge)")
            )
            for (c in defaultCoupons) {
                couponDao.insertCoupon(c)
            }
        }

        // Seed Expenses
        if (expenseDao.getAllExpenses().first().isEmpty()) {
            expenseDao.insertExpense(Expense(title = "Vegetables & Groceries", amount = 1200.0, category = "Groceries"))
            expenseDao.insertExpense(Expense(title = "Canteen Utility & Gas", amount = 800.0, category = "Utility"))
            expenseDao.insertExpense(Expense(title = "Staff Daily Wages", amount = 1500.0, category = "Wages"))
        }

        // Seed Initial Notifications
        if (notificationDao.getAllNotifications().first().isEmpty()) {
            notificationDao.insertNotification(
                Notifications(
                    title = "Welcome to CampusBite!",
                    body = "Get soft idlis, crispy dosas, and double cheese burgers delivered straight to your block!"
                )
            )
        }
    }

}
