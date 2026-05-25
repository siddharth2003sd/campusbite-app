package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.data.CartWithFood
import com.example.data.Order
import com.example.ui.CampusBiteViewModel
import com.example.ui.theme.CollegeOrange
import com.example.ui.theme.LightGrayBg
import com.example.ui.theme.NavyBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrderHistoryScreen(viewModel: CampusBiteViewModel) {
    val orders by viewModel.allOrders.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val trackingOrderId by viewModel.trackingOrderId.collectAsState()

    // Filter orders belonging to the logged-in student
    val studentOrders = remember(orders, currentUser) {
        orders.filter { it.userId == currentUser?.registerNumber }
    }

    // Modal dialog state for ratings
    var activeRatingOrder by remember { mutableStateOf<Order?>(null) }
    var foodRatingVal by remember { mutableStateOf(5) }
    var deliveryRatingVal by remember { mutableStateOf(5) }
    var userReviewInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrayBg)
            .padding(bottom = 80.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyBlue)
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Text(
                text = "My Order Ledger",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        if (studentOrders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = "Empty History",
                        tint = Color.Gray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "No previous orders found", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = NavyBlue)
                    Text(text = "Order foods from the canteen to see ledger here.", fontSize = 11.sp, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(studentOrders) { order ->
                    OrderHistoryCard(
                        order = order,
                        isCurrentlyTracked = (order.id == trackingOrderId),
                        onReorder = { viewModel.quickReorder(order) },
                        onRateClick = { activeRatingOrder = order },
                        onDownloadInvoice = {
                            viewModel.showToast("Invoice CB-${order.id}.pdf successfully downloaded to device!")
                        }
                    )
                }
            }
        }
    }

    // Comprehensive Ratings and reviews Dialog (Step 13)
    if (activeRatingOrder != null) {
        AlertDialog(
            onDismissRequest = { activeRatingOrder = null },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.submitFeedback(
                            activeRatingOrder!!.id,
                            foodRatingVal,
                            deliveryRatingVal,
                            userReviewInput
                        )
                        activeRatingOrder = null
                        foodRatingVal = 5
                        deliveryRatingVal = 5
                        userReviewInput = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyBlue)
                ) {
                    Text("SUBMIT RATING")
                }
            },
            dismissButton = {
                TextButton(onClick = { activeRatingOrder = null }) {
                    Text("Cancel", color = Color.Gray)
                }
            },
            title = {
                Text(
                    text = "Rate Dinner - ${activeRatingOrder?.token}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "How was the food flavor?", fontSize = 14.sp, color = NavyBlue, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (star in 1..5) {
                            val active = star <= foodRatingVal
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = if (active) CollegeOrange else Color.LightGray,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clickable { foodRatingVal = star }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = "How was the delivery boy service?", fontSize = 14.sp, color = NavyBlue, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (star in 1..5) {
                            val active = star <= deliveryRatingVal
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = if (active) CollegeOrange else Color.LightGray,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clickable { deliveryRatingVal = star }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = userReviewInput,
                        onValueChange = { userReviewInput = it },
                        label = { Text("Write extra comments") },
                        placeholder = { Text("e.g. delicious, super fast delivery services...") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        )
    }
}

@Composable
fun OrderHistoryCard(
    order: Order,
    isCurrentlyTracked: Boolean,
    onReorder: () -> Unit,
    onRateClick: () -> Unit,
    onDownloadInvoice: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var showLiveSatellite by remember { mutableStateOf(false) }
    val formatter = remember { SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault()) }
    val dateStr = remember(order.timestamp) { formatter.format(Date(order.timestamp)) }

    val cartItems = remember(order.itemsJson) {
        com.example.data.Converters().toCartList(order.itemsJson)
    }

    LaunchedEffect(isCurrentlyTracked) {
        if (isCurrentlyTracked) {
            expanded = true
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Token & Status (Step 10 / 12)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = order.token,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = NavyBlue
                    )
                    Text(
                        text = dateStr,
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }

                // Status Badge reflecting Order Progression
                val statusColor = when (order.status) {
                    "DELIVERED" -> Color(0xFF22C55E)
                    "PLACED" -> Color(0xFF3B82F6)
                    else -> CollegeOrange
                }
                Badge(
                    containerColor = statusColor,
                    contentColor = Color.White,
                    modifier = Modifier.padding(4.dp)
                ) {
                    Text(
                        text = order.status,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Cart details description summary
            Text(
                text = cartItems.joinToString { "${it.name} x${it.quantity}" },
                fontSize = 12.sp,
                color = Color.Gray,
                maxLines = 1
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Paid: ₹${"%.2f".format(order.totalAmount)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = NavyBlue
                )
                Text(
                    text = if (expanded) "Hide Details 🔼" else "Live Tracking & History 🔽",
                    color = CollegeOrange,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { expanded = !expanded }
                )
            }

            // Expanded view containing: Timeline & Action buttons (Step 10 Timeline UI)
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Divider(color = Color.Gray.copy(alpha = 0.2f))

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Real-Time Campus Pipeline (Simulated Socket.IO)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = NavyBlue,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Vertical Timeline steps (Step 10)
                    val stepsList = listOf("PLACED", "ACCEPTED", "PREPARING", "READY", "ASSIGNED", "OUT_FOR_DELIVERY", "DELIVERED")
                    val currentStepIdx = stepsList.indexOf(order.status)

                    Column {
                        for (idx in stepsList.indices) {
                            val stepName = stepsList[idx]
                            val isActive = idx <= currentStepIdx
                            val label = getStatusLabel(stepName)
                            val subLabel = getStatusDesc(stepName, order.deliveryBlock)

                            TimelineNode(
                                label = label,
                                subtitle = subLabel,
                                isActive = isActive,
                                isLast = idx == stepsList.size - 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Detail blocks
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(LightGrayBg, shape = RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text(text = "Delivery Block: ${order.deliveryBlock}", fontSize = 11.sp, color = NavyBlue, fontWeight = FontWeight.Bold)
                        Text(text = "Payment Option: ${order.paymentMethod} (${order.paymentStatus})", fontSize = 11.sp, color = PlayColors(order.paymentStatus))
                        if (order.ratingFood > 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "My Prepared Rating: ⭐ ${order.ratingFood}/5", fontSize = 11.sp, color = CollegeOrange)
                            Text(text = "My Delivery Rating: ⭐ ${order.ratingDelivery}/5", fontSize = 11.sp, color = CollegeOrange)
                            if (order.reviewText.isNotEmpty()) {
                                Text(text = "Review comment: \"${order.reviewText}\"", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }

                    if (order.status != "DELIVERED") {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Campus Map & Route Signal:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = CollegeOrange
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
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
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .background(Color(0xFFE2E8F0), shape = RoundedCornerShape(8.dp))
                                .border(1.dp, Color.Gray.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp))
                        ) {
                            if (showLiveSatellite) {
                                CampusGoogleMapView(modifier = Modifier.fillMaxSize())
                            } else {
                                CampusMapRouteDrawer(selectedBlock = order.deliveryBlock, orderStatus = order.status)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Buttons (Step 12: Reorder & Invoice)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onReorder,
                            colors = ButtonDefaults.buttonColors(containerColor = CollegeOrange),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "REORDER", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onDownloadInvoice,
                            colors = ButtonDefaults.buttonColors(containerColor = NavyBlue),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Default.List, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "INVOICE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        if (order.status == "DELIVERED" && order.ratingFood == 0) {
                            Button(
                                onClick = onRateClick,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(imageVector = Icons.Default.ThumbUp, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "FEEDBACK", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineNode(
    label: String,
    subtitle: String,
    isActive: Boolean,
    isLast: Boolean
) {
    val ballColor = if (isActive) CollegeOrange else Color.LightGray
    val strokeColor = if (isActive) NavyBlue else Color.LightGray

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(55.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(color = ballColor, shape = CircleShape)
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .background(color = strokeColor)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isActive) NavyBlue else Color.LightGray
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = Color.Gray
            )
        }
    }
}

fun getStatusLabel(status: String): String {
    return when(status) {
        "PLACED" -> "Order Transmitted"
        "ACCEPTED" -> "Approved by Canteen"
        "PREPARING" -> "In Chef Preparation"
        "READY" -> "Hot Meal Packed"
        "ASSIGNED" -> "Assigned to Courier"
        "OUT_FOR_DELIVERY" -> "Out For Campus Delivery"
        "DELIVERED" -> "Order Delivered"
        else -> status
    }
}

fun getStatusDesc(status: String, block: String): String {
    return when(status) {
        "PLACED" -> "Canteen received your coupon options."
        "ACCEPTED" -> "Preparation scheduling assigned."
        "PREPARING" -> "Ghee & spices added in optimal amounts"
        "READY" -> "Secured with environment wrapper"
        "ASSIGNED" -> "Delivery boy Ramesh Kumar packing carrier"
        "OUT_FOR_DELIVERY" -> "Fast transit heading towards $block"
        "DELIVERED" -> "Verified via code token. Enjoy!"
        else -> ""
    }
}

fun PlayColors(status: String): Color {
    return if (status == "PAID") Color(0xFF22C55E) else Color(0xFFEA580C)
}
