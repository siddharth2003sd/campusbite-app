package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import com.example.data.FoodItem
import com.example.ui.CampusBiteViewModel
import com.example.ui.MainTab
import com.example.ui.screens.*
import com.example.ui.theme.CampusBiteTheme
import com.example.ui.theme.CollegeOrange
import com.example.ui.theme.NavyBlue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CampusBiteTheme {
                val viewModel: CampusBiteViewModel = viewModel()
                val context = LocalContext.current

                // Listen to reactive ViewModel Toast commands
                LaunchedEffect(key1 = true) {
                    viewModel.toastEvent.collect { msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                }

                val currentUser by viewModel.currentUser.collectAsState()
                val activeTab by viewModel.currentMainTab.collectAsState()

                // State to inspect individual food detailed panels
                var selectedDetailFood by remember { mutableStateOf<FoodItem?>(null) }

                var showSplash by remember { mutableStateOf(true) }
                LaunchedEffect(key1 = true) {
                    delay(2500) // Beautiful 2.5s splash animation
                    showSplash = false
                }

                if (showSplash) {
                    SplashScreen()
                } else {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = {
                            if (currentUser != null && selectedDetailFood == null) {
                                BottomNavBar(
                                    currentTab = activeTab,
                                    userRole = currentUser!!.role,
                                    cartCountProvider = {
                                        viewModel.cartWithFoodsState.value.sumOf { it.quantity }
                                    },
                                    onTabSelect = { tab ->
                                        viewModel.currentMainTab.value = tab
                                    }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (currentUser == null) {
                                AuthRootScreen(viewModel)
                            } else {
                                if (selectedDetailFood != null) {
                                    FoodDetailsScreen(
                                        food = selectedDetailFood!!,
                                        viewModel = viewModel,
                                        onBack = { selectedDetailFood = null }
                                    )
                                } else {
                                    Box(modifier = Modifier.padding(innerPadding)) {
                                        when (activeTab) {
                                            is MainTab.StudentHome -> StudentHomeScreen(
                                                viewModel = viewModel,
                                                onNavigateToDetail = { selectedDetailFood = it }
                                            )
                                            is MainTab.StudentCart -> CartCheckoutScreen(viewModel = viewModel)
                                            is MainTab.StudentOrders -> OrderHistoryScreen(viewModel = viewModel)
                                            is MainTab.StudentProfile -> StudentProfileScreen(viewModel = viewModel)

                                            is MainTab.AdminHome -> AdminConsoleScreen(viewModel = viewModel)
                                            is MainTab.KitchenHome -> KitchenDashboardRoot(viewModel = viewModel)
                                            is MainTab.DeliveryHome -> DeliveryDashboardRoot(viewModel = viewModel)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BottomNavBar(
    currentTab: MainTab,
    userRole: String,
    cartCountProvider: () -> Int,
    onTabSelect: (MainTab) -> Unit
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        tonalElevation = 8.dp,
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            if (userRole == "STUDENT") {
                val cartCount = cartCountProvider()

                // Tab 1: Home (Menu)
                val homeSelected = currentTab is MainTab.StudentHome
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            onClick = { onTabSelect(MainTab.StudentHome) },
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (homeSelected) NavyBlue.copy(alpha = 0.1f) else Color.Transparent)
                            .padding(horizontal = 24.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Home",
                            tint = if (homeSelected) NavyBlue else Color(0xFF6B7280),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Home",
                        fontSize = 11.sp,
                        fontWeight = if (homeSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (homeSelected) NavyBlue else Color(0xFF6B7280)
                    )
                }

                // Tab 2: Orders (History)
                val ordersSelected = currentTab is MainTab.StudentOrders
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            onClick = { onTabSelect(MainTab.StudentOrders) },
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (ordersSelected) NavyBlue.copy(alpha = 0.1f) else Color.Transparent)
                            .padding(horizontal = 24.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = "Orders",
                            tint = if (ordersSelected) NavyBlue else Color(0xFF6B7280),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Orders",
                        fontSize = 11.sp,
                        fontWeight = if (ordersSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (ordersSelected) NavyBlue else Color(0xFF6B7280)
                    )
                }

                // Tab 3: Cart (Elevated Central Floating Button style)
                val cartSelected = currentTab is MainTab.StudentCart
                Box(
                    modifier = Modifier.weight(1.2f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .clickable(
                                onClick = { onTabSelect(MainTab.StudentCart) },
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                indication = null
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(y = (-8).dp)
                                .size(52.dp)
                                .background(
                                    color = CollegeOrange,
                                    shape = CircleShape
                                )
                                .border(width = 3.dp, color = Color.White, shape = CircleShape)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Cart",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                            if (cartCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .background(NavyBlue, shape = CircleShape)
                                        .align(Alignment.TopEnd)
                                        .offset(x = 4.dp, y = (-4).dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cartCount.toString(),
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Cart",
                            fontSize = 11.sp,
                            fontWeight = if (cartSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (cartSelected) NavyBlue else Color(0xFF6B7280),
                            modifier = Modifier.offset(y = (-4).dp)
                        )
                    }
                }

                // Tab 4: Profile
                val profileSelected = currentTab is MainTab.StudentProfile
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            onClick = { onTabSelect(MainTab.StudentProfile) },
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (profileSelected) NavyBlue.copy(alpha = 0.1f) else Color.Transparent)
                            .padding(horizontal = 24.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = if (profileSelected) NavyBlue else Color(0xFF6B7280),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Profile",
                        fontSize = 11.sp,
                        fontWeight = if (profileSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (profileSelected) NavyBlue else Color(0xFF6B7280)
                    )
                }
            } else {
                // Staff / Admin Console custom layout items
                val isConsoleActive = when (userRole) {
                    "ADMIN" -> currentTab is MainTab.AdminHome
                    "KITCHEN" -> currentTab is MainTab.KitchenHome
                    "DELIVERY" -> currentTab is MainTab.DeliveryHome
                    else -> false
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            onClick = {
                                val targetTab = when (userRole) {
                                    "ADMIN" -> MainTab.AdminHome
                                    "KITCHEN" -> MainTab.KitchenHome
                                    "DELIVERY" -> MainTab.DeliveryHome
                                    else -> MainTab.StudentHome
                                }
                                onTabSelect(targetTab)
                            },
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                         modifier = Modifier
                             .clip(RoundedCornerShape(20.dp))
                             .background(if (isConsoleActive) NavyBlue.copy(alpha = 0.1f) else Color.Transparent)
                             .padding(horizontal = 24.dp, vertical = 6.dp),
                         contentAlignment = Alignment.Center
                    ) {
                         Icon(
                             imageVector = when (userRole) {
                                 "ADMIN" -> Icons.Default.Home
                                 "KITCHEN" -> Icons.Default.Info
                                 "DELIVERY" -> Icons.Default.LocationOn
                                 else -> Icons.Default.Home
                             },
                             contentDescription = "Console",
                             tint = if (isConsoleActive) NavyBlue else Color(0xFF6B7280),
                             modifier = Modifier.size(22.dp)
                         )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Console",
                        fontSize = 11.sp,
                        fontWeight = if (isConsoleActive) FontWeight.Bold else FontWeight.Medium,
                        color = if (isConsoleActive) NavyBlue else Color(0xFF6B7280)
                    )
                }

                val profileSelected = currentTab is MainTab.StudentProfile
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            onClick = { onTabSelect(MainTab.StudentProfile) },
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (profileSelected) NavyBlue.copy(alpha = 0.1f) else Color.Transparent)
                            .padding(horizontal = 24.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "My Account",
                            tint = if (profileSelected) NavyBlue else Color(0xFF6B7280),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Account",
                        fontSize = 11.sp,
                        fontWeight = if (profileSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (profileSelected) NavyBlue else Color(0xFF6B7280)
                    )
                }
            }
        }
    }
}
