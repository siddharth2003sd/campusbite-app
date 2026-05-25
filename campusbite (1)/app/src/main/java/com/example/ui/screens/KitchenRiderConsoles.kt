package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Order
import com.example.ui.CampusBiteViewModel
import com.example.ui.theme.CollegeOrange
import com.example.ui.theme.LightGrayBg
import com.example.ui.theme.NavyBlue

@Composable
fun KitchenDashboardRoot(viewModel: CampusBiteViewModel) {
    val orders by viewModel.allOrders.collectAsState()
    var selectedKitchenTab by remember { mutableStateOf("Pending") } // "Pending", "Cooking", "Ready"

    val pendingOrders = remember(orders) {
        orders.filter { it.status == "PLACED" || it.status == "ACCEPTED" }
    }
    val cookingOrders = remember(orders) {
        orders.filter { it.status == "PREPARING" }
    }
    val readyOrders = remember(orders) {
        orders.filter { it.status == "READY" || it.status == "ASSIGNED" || it.status == "OUT_FOR_DELIVERY" || it.status == "DELIVERED" }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrayBg)
            .padding(bottom = 80.dp)
    ) {
        // Kitchen Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyBlue)
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Column {
                Text(
                    text = "CANTEEN PRODUCTION LINE",
                    color = CollegeOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Kitchen Chef Console",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Production tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf("Pending", "Cooking", "Ready")
            for (t in tabs) {
                val active = selectedKitchenTab == t
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            color = if (active) CollegeOrange else Color.Gray.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedKitchenTab = t }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when(t) {
                            "Pending" -> "Inbox (${pendingOrders.size})"
                            "Cooking" -> "Prep (${cookingOrders.size})"
                            else -> "Finished (${readyOrders.size})"
                        },
                        color = if (active) Color.White else NavyBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Order Listings
        val activeTargetList = when (selectedKitchenTab) {
            "Pending" -> pendingOrders
            "Cooking" -> cookingOrders
            else -> readyOrders
        }

        if (activeTargetList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.List, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "No production work in this queue.", color = Color.Gray, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(activeTargetList) { order ->
                    KitchenOrderCard(order, onProgress = { targetStatus ->
                        viewModel.updateOrderStatusByActor(order.id, targetStatus)
                    })
                }
            }
        }
    }
}

@Composable
fun KitchenOrderCard(order: Order, onProgress: (String) -> Unit) {
    val itemsList = remember(order.itemsJson) {
        com.example.data.Converters().toCartList(order.itemsJson)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = order.token, fontWeight = FontWeight.Black, fontSize = 15.sp, color = NavyBlue)
                    Text(text = "Delivery target block: ${order.deliveryBlock}", fontSize = 11.sp, color = Color.Gray)
                }
                Badge(containerColor = CollegeOrange.copy(alpha = 0.15f), contentColor = CollegeOrange) {
                    Text(text = "STATUS: ${order.status}", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(6.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = Color.Gray.copy(alpha = 0.15f))
            Spacer(modifier = Modifier.height(10.dp))

            // Food items in order
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (food in itemsList) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "• ${food.name}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NavyBlue)
                        Text(text = "QTY: x${food.quantity}", fontSize = 13.sp, color = Color.Gray)
                    }
                }
            }

            if (order.chefNotes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Red.copy(alpha = 0.05f), shape = RoundedCornerShape(6.dp))
                        .padding(8.dp)
                ) {
                    Text(text = "🗣️ Student notes: \"${order.chefNotes}\"", fontSize = 11.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Dynamic Step Progress controls
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                when (order.status) {
                    "PLACED" -> {
                        Button(
                            onClick = { onProgress("ACCEPTED") },
                            colors = ButtonDefaults.buttonColors(containerColor = NavyBlue),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("ACCEPT ORDER", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    "ACCEPTED" -> {
                        Button(
                            onClick = { onProgress("PREPARING") },
                            colors = ButtonDefaults.buttonColors(containerColor = CollegeOrange),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("START COOKING 🍳", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    "PREPARING" -> {
                        Button(
                            onClick = { onProgress("READY") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("MARK AS READY ✅", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    else -> {
                        Text(text = "In Delivery Transit...", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// --- DELIVERY RIDER DASHBOARD TAB ---
@Composable
fun DeliveryDashboardRoot(viewModel: CampusBiteViewModel) {
    val orders by viewModel.allOrders.collectAsState()
    var selectedDeliveryTab by remember { mutableStateOf("Available") } // "Available", "Transit", "Delivered"

    val availableJobs = remember(orders) {
        orders.filter { it.status == "READY" }
    }
    val activeTransit = remember(orders) {
        orders.filter { it.status == "ASSIGNED" || it.status == "OUT_FOR_DELIVERY" }
    }
    val finishedDelivered = remember(orders) {
        orders.filter { it.status == "DELIVERED" }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrayBg)
            .padding(bottom = 80.dp)
    ) {
        // Delivery Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyBlue)
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Column {
                Text(
                    text = "CAMPUS RECON LOGISTICS",
                    color = CollegeOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Delivery Staff Console",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Rider tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf("Available", "Transit", "Delivered")
            for (t in tabs) {
                val active = selectedDeliveryTab == t
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            color = if (active) NavyBlue else Color.Gray.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedDeliveryTab = t }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when(t) {
                            "Available" -> "Assigned (${availableJobs.size})"
                            "Transit" -> "Transit (${activeTransit.size})"
                            else -> "Done (${finishedDelivered.size})"
                        },
                        color = if (active) Color.White else NavyBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        val activeList = when (selectedDeliveryTab) {
            "Available" -> availableJobs
            "Transit" -> activeTransit
            else -> finishedDelivered
        }

        if (activeList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "No parcel tasks listed here.", color = Color.Gray, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(activeList) { order ->
                    RiderOrderCard(order, onPickUp = {
                        viewModel.assignOrderToDriver(order.id, "RIDER303")
                    }, onStartTransit = {
                        viewModel.updateOrderStatusByActor(order.id, "OUT_FOR_DELIVERY")
                    }, onCompleteDelivery = {
                        viewModel.updateOrderStatusByActor(order.id, "DELIVERED")
                    })
                }
            }
        }
    }
}

@Composable
fun RiderOrderCard(
    order: Order,
    onPickUp: () -> Unit,
    onStartTransit: () -> Unit,
    onCompleteDelivery: () -> Unit
) {
    var showRouterDetails by remember { mutableStateOf(false) }
    var showLiveSatellite by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = order.token, fontWeight = FontWeight.Black, fontSize = 15.sp, color = NavyBlue)
                    Text(text = "Deliver to: ${order.deliveryBlock}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CollegeOrange)
                }
                Badge(containerColor = NavyBlue, contentColor = Color.White) {
                    Text(text = "₹${order.totalAmount.toInt()} Collected", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(4.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Contact Phone: 9876543210 (Siddharth Arumugam)",
                fontSize = 11.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Action triggers depending on courier stages
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Display route map 🧭",
                    fontSize = 12.sp,
                    color = NavyBlue,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { showRouterDetails = !showRouterDetails }
                )

                when (order.status) {
                    "READY" -> {
                        Button(
                            onClick = onPickUp,
                            colors = ButtonDefaults.buttonColors(containerColor = CollegeOrange),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("PICK FROM CANTEEN", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    "ASSIGNED" -> {
                        Button(
                            onClick = onStartTransit,
                            colors = ButtonDefaults.buttonColors(containerColor = NavyBlue),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("START TRANSIT 🚲", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    "OUT_FOR_DELIVERY" -> {
                        Button(
                            onClick = onCompleteDelivery,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("DELIVERED & SIGN ✅", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    else -> {
                        Text(text = "Delivered successfully", fontSize = 12.sp, color = Color(0xFF22C55E), fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Router navigation maps inside dashboard (Step 16)
            AnimatedVisibility(visible = showRouterDetails) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showLiveSatellite = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (showLiveSatellite) CollegeOrange else Color.LightGray.copy(alpha = 0.5f),
                                contentColor = if (showLiveSatellite) Color.White else Color.DarkGray
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f).height(32.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Live GPS Satellite Map", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { showLiveSatellite = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!showLiveSatellite) CollegeOrange else Color.LightGray.copy(alpha = 0.5f),
                                contentColor = if (!showLiveSatellite) Color.White else Color.DarkGray
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f).height(32.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Interactive 2D Blueprint", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .background(Color(0xFFF1F5F9), shape = RoundedCornerShape(8.dp))
                    ) {
                        if (showLiveSatellite) {
                            CampusGoogleMapView(modifier = Modifier.fillMaxSize())
                        } else {
                            CampusMapRouteDrawer(selectedBlock = order.deliveryBlock)
                        }
                    }
                }
            }
        }
    }
}
