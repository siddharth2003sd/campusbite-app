package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Expense
import com.example.data.FoodItem
import com.example.data.Order
import com.example.ui.CampusBiteViewModel
import com.example.ui.theme.CollegeOrange
import com.example.ui.theme.LightGrayBg
import com.example.ui.theme.NavyBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminConsoleScreen(viewModel: CampusBiteViewModel) {
    val orders by viewModel.allOrders.collectAsState()
    val foods by viewModel.allFoods.collectAsState()
    val students by viewModel.allStudents.collectAsState()
    val expenses by viewModel.allExpenses.collectAsState()

    // 1. Math Analytics (Steps 18, 19)
    val deliveredOrders = remember(orders) { orders.filter { it.status == "DELIVERED" } }
    val totalRevenue = remember(deliveredOrders) { deliveredOrders.sumOf { it.totalAmount } }
    val totalExpenses = remember(expenses) { expenses.sumOf { it.amount } }
    val calculatedProfit = totalRevenue - totalExpenses

    // Local states
    var activeSubTab by remember { mutableStateOf("Analytics") } // "Analytics", "Foods", "Users", "Expenses"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrayBg)
            .padding(bottom = 80.dp)
    ) {
        // Upper Admin Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyBlue)
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Column {
                Text(
                    text = "CAPITOL POWER CABINET",
                    color = CollegeOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "CampusBite Admin Console",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Sub tab scroller
        ScrollableTabRow(
            selectedTabIndex = when (activeSubTab) {
                "Analytics" -> 0
                "Foods" -> 1
                "Users" -> 2
                "Expenses" -> 3
                else -> 0
            },
            containerColor = Color.White,
            contentColor = NavyBlue,
            edgePadding = 16.dp
        ) {
            Tab(selected = activeSubTab == "Analytics", onClick = { activeSubTab = "Analytics" }) {
                Text("Stats & Charts", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Tab(selected = activeSubTab == "Foods", onClick = { activeSubTab = "Foods" }) {
                Text("Manage Foods", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Tab(selected = activeSubTab == "Users", onClick = { activeSubTab = "Users" }) {
                Text("Manage Students", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Tab(selected = activeSubTab == "Expenses", onClick = { activeSubTab = "Expenses" }) {
                Text("Expense Ledger", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            when (activeSubTab) {
                "Analytics" -> AnalyticsStatsTab(totalRevenue, totalExpenses, calculatedProfit, deliveredOrders, orders)
                "Foods" -> ManageFoodsTab(foods, viewModel)
                "Users" -> ManageUsersTab(students, viewModel)
                "Expenses" -> ExpenseLedgerTab(expenses, viewModel)
            }
        }
    }
}

@Composable
fun AnalyticsStatsTab(
    revenue: Double,
    expenses: Double,
    profit: Double,
    delivered: List<Order>,
    allOrders: List<Order>
) {
    Text(
        text = "Financial Profit Dashboard",
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = NavyBlue,
        modifier = Modifier.padding(bottom = 12.dp)
    )

    // Metric Grid Blocks (Step 18, 19)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatCard(
            title = "TODAY'S REVENUE",
            value = "₹${revenue.toInt()}",
            icon = Icons.Default.Check,
            color = Color(0xFF22C55E),
            modifier = Modifier.weight(1f)
        )
        StatCard(
            title = "TOTAL EXPENSES",
            value = "₹${expenses.toInt()}",
            icon = Icons.Default.ShoppingCart,
            color = Color(0xFFEF4444),
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val profitColor = if (profit >= 0) Color(0xFF22C55E) else Color(0xFFEF4444)
        StatCard(
            title = "NET COLISEUM PROFIT",
            value = "₹${profit.toInt()}",
            icon = Icons.Default.Star,
            color = profitColor,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            title = "ORDER VOLUME",
            value = "${allOrders.size} orders",
            icon = Icons.Default.List,
            color = NavyBlue,
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Canvas Line Chart (Step 18 charts demand)
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Revenue Curve Dynamics (Weekly)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NavyBlue
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Simulated Line coordinates representation (Monday to Sunday)
            val chartData = listOf(500f, 950f, 700f, 1500f, 1200f, 2100f, (revenue.toFloat()).coerceAtLeast(300f))
            MinimalistLineChart(
                dataPoints = chartData,
                labels = listOf("M", "T", "W", "T", "F", "S", "S"),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Mon", fontSize = 10.sp, color = Color.Gray)
                Text("Wed", fontSize = 10.sp, color = Color.Gray)
                Text("Fri", fontSize = 10.sp, color = Color.Gray)
                Text("Sun", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Orders backlog
    Text(
        text = "Recent Campus Orders (${allOrders.size})",
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = NavyBlue,
        modifier = Modifier.padding(bottom = 10.dp)
    )

    for (ord in allOrders.take(5)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = ord.token, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(text = "Student: ${ord.userId} • block: ${ord.deliveryBlock}", fontSize = 10.sp, color = Color.Gray)
                }
                Text(text = "₹${ord.totalAmount.toInt()}", fontWeight = FontWeight.Bold, color = CollegeOrange)
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Black, color = NavyBlue)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageFoodsTab(foods: List<FoodItem>, viewModel: CampusBiteViewModel) {
    var foodName by remember { mutableStateOf("") }
    var foodDesc by remember { mutableStateOf("") }
    var foodPrice by remember { mutableStateOf("") }
    var foodCategory by remember { mutableStateOf("South Indian") }
    var isVegFood by remember { mutableStateOf(true) }

    var dropdownExp by remember { mutableStateOf(false) }

    // Add Food Form
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Add New Culinary Food", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = NavyBlue)
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = foodName,
                onValueChange = { foodName = it },
                label = { Text("Food Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = foodDesc,
                onValueChange = { foodDesc = it },
                label = { Text("Description") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = foodPrice,
                onValueChange = { foodPrice = it },
                label = { Text("Price (INR)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            ExposedDropdownMenuBox(
                expanded = dropdownExp,
                onExpandedChange = { dropdownExp = !dropdownExp },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                OutlinedTextField(
                    value = foodCategory,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExp) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = dropdownExp,
                    onDismissRequest = { dropdownExp = false }
                ) {
                    listOf("South Indian", "North Indian", "Beverages", "Snacks").forEach { c ->
                        DropdownMenuItem(
                            text = { Text(c) },
                            onClick = { foodCategory = c; dropdownExp = false }
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isVegFood, onCheckedChange = { isVegFood = it }, colors = CheckboxDefaults.colors(checkedColor = Color(0xFF22C55E)))
                Text(text = "Pure Vegetarian Food Item 🌱", fontSize = 12.sp, color = NavyBlue)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    viewModel.addNewFood(foodName, foodDesc, foodCategory, foodPrice, isVegFood)
                    foodName = ""
                    foodDesc = ""
                    foodPrice = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = CollegeOrange),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "ADD TO MENU", fontWeight = FontWeight.Bold)
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // List with delete actions
    Text(text = "Existing Menu Items (${foods.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = NavyBlue, modifier = Modifier.padding(bottom = 10.dp))

    for (food in foods) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = food.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(text = "${food.category} • ₹${food.price.toInt()}", fontSize = 11.sp, color = Color.Gray)
                }
                IconButton(onClick = { viewModel.deleteFood(food.id) }) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                }
            }
        }
    }
}

@Composable
fun ManageUsersTab(students: List<com.example.data.User>, viewModel: CampusBiteViewModel) {
    Text(
        text = "Registered Students Portal (${students.size})",
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = NavyBlue,
        modifier = Modifier.padding(bottom = 12.dp)
    )

    if (students.isEmpty()) {
        Text("No students currently registered.")
    } else {
        for (stu in students) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = stu.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(text = "Reg No: ${stu.registerNumber} • Email: ${stu.email}", fontSize = 10.sp, color = Color.Gray)
                        if (stu.isBlocked) {
                            Badge(containerColor = Color.Red, contentColor = Color.White) {
                                Text("Blocked by Warden", fontSize = 9.sp, modifier = Modifier.padding(horizontal = 4.dp))
                            }
                        }
                    }

                    Row {
                        IconButton(onClick = { viewModel.toggleBlockStudent(stu.registerNumber, stu.isBlocked) }) {
                            Icon(
                                imageVector = if (stu.isBlocked) Icons.Default.CheckCircle else Icons.Default.Lock,
                                contentDescription = "Block",
                                tint = if (stu.isBlocked) Color.Green else CollegeOrange
                            )
                        }
                        IconButton(onClick = { viewModel.deleteUser(stu.registerNumber) }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete User", tint = Color.Red)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExpenseLedgerTab(expenses: List<Expense>, viewModel: CampusBiteViewModel) {
    var expenseTitle by remember { mutableStateOf("") }
    var expenseAmt by remember { mutableStateOf("") }
    var expenseCategory by remember { mutableStateOf("Groceries") }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Record Daily Campus Expenses", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = NavyBlue)
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = expenseTitle,
                onValueChange = { expenseTitle = it },
                label = { Text("Expense Details / Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = expenseAmt,
                onValueChange = { expenseAmt = it },
                label = { Text("Amount (INR)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            // Simplest row category selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Groceries", "Utility", "Wages", "Maintenance").forEach { cat ->
                    val active = expenseCategory == cat
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (active) NavyBlue else Color.LightGray.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { expenseCategory = cat }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(text = cat, fontSize = 10.sp, color = if (active) Color.White else NavyBlue, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    viewModel.addExpense(expenseTitle, expenseAmt, expenseCategory)
                    expenseTitle = ""
                    expenseAmt = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("RECORD TRANSACTION")
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    Text(text = "Previous Recorded Expenses (${expenses.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = NavyBlue, modifier = Modifier.padding(bottom = 10.dp))

    for (exp in expenses) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = exp.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(text = "Category: ${exp.category}", fontSize = 11.sp, color = Color.Gray)
                }
                Text(text = "- ₹${exp.amount.toInt()}", fontWeight = FontWeight.Bold, color = Color.Red)
            }
        }
    }
}
