package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CartWithFood
import com.example.ui.CampusBiteViewModel
import com.example.ui.MainTab
import com.example.ui.theme.CollegeOrange
import com.example.ui.theme.LightGrayBg
import com.example.ui.theme.NavyBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartCheckoutScreen(viewModel: CampusBiteViewModel) {
    val cartWithFoods by viewModel.cartWithFoodsState.collectAsState()
    val rawCoupons by viewModel.allCoupons.collectAsState()

    val activeCoupon by viewModel.activeCouponCode.collectAsState()
    val activeBlock by viewModel.activeDeliveryBlock.collectAsState()
    val activePayment by viewModel.activePaymentMethod.collectAsState()

    var couponInput by remember { mutableStateOf("") }
    var showMapSelector by remember { mutableStateOf(false) }
    var useLiveGoogleMap by remember { mutableStateOf(false) }

    // Summary math (Step 8)
    val subtotal = remember(cartWithFoods) {
        cartWithFoods.sumOf { it.price * it.quantity }
    }

    // Coupon verification
    val couponObj = remember(activeCoupon, rawCoupons) {
        rawCoupons.find { it.code == activeCoupon }
    }

    var couponDiscount = 0.0
    if (couponObj != null && subtotal >= couponObj.minOrderAmount) {
        couponDiscount = (subtotal * couponObj.discountPercent) / 100.0
    }

    val deliveryCharge = if (activeCoupon == "FREESHIP") 0.0 else 15.0
    val tax = subtotal * 0.05 // 5% GST
    val grandTotal = (subtotal - couponDiscount + deliveryCharge + tax).coerceAtLeast(0.0)

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrayBg)
            .verticalScroll(scrollState)
            .padding(bottom = 80.dp)
    ) {
        // App bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyBlue)
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Text(
                text = "My University Cart",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (cartWithFoods.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Empty Basket",
                        tint = Color.Gray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Your cart is empty!", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NavyBlue)
                    Text(text = "Let's explore the hot canteen items.", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.currentMainTab.value = MainTab.StudentHome },
                        colors = ButtonDefaults.buttonColors(containerColor = CollegeOrange)
                    ) {
                        Text(text = "BROWSE FOOD MENU")
                    }
                }
            }
        } else {
            Column(modifier = Modifier.padding(16.dp)) {
                // Cart Items Section (Step 8)
                Text(
                    text = "Items Added (${cartWithFoods.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (item in cartWithFoods) {
                        CartRowItem(item, onQtyUpdate = { qty ->
                            viewModel.updateCartQuantity(item.foodId, qty)
                        })
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Digital Coupon box (Step 8)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = "Coupons & Offers", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NavyBlue)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = couponInput,
                                onValueChange = { couponInput = it.uppercase() },
                                label = { Text("Coupon Code") },
                                placeholder = { Text("BITE10, CAMPUS50, FREESHIP") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).background(Color.White)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val matched = rawCoupons.find { it.code == couponInput }
                                    if (matched != null) {
                                        viewModel.activeCouponCode.value = couponInput
                                        viewModel.showToast("Coupon Applied: ${matched.description}")
                                    } else {
                                        viewModel.showToast("Invalid Coupon Code")
                                    }
                                    couponInput = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NavyBlue),
                                modifier = Modifier.align(Alignment.CenterVertically)
                            ) {
                                Text("APPLY")
                            }
                        }
                        if (activeCoupon.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                                    .background(CollegeOrange.copy(alpha = 0.1f))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Applied Code: $activeCoupon",
                                    fontSize = 12.sp,
                                    color = CollegeOrange,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Cancel",
                                    color = Color.Red,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { viewModel.activeCouponCode.value = "" }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Campus Delivery selection (Step 11)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Deliver to Campus Block",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = NavyBlue
                            )
                            Text(
                                text = "Show on Map 🗺️",
                                color = CollegeOrange,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.clickable { showMapSelector = !showMapSelector }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val blocks = listOf("Main Block", "Library", "Hostel", "CSE Block", "ECE Block", "Mechanical Block", "Food Court", "Auditorium")
                        var blockExpanded by remember { mutableStateOf(false) }

                        ExposedDropdownMenuBox(
                            expanded = blockExpanded,
                            onExpandedChange = { blockExpanded = !blockExpanded }
                        ) {
                            OutlinedTextField(
                                value = activeBlock,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = blockExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = blockExpanded,
                                onDismissRequest = { blockExpanded = false }
                            ) {
                                for (b in blocks) {
                                    DropdownMenuItem(
                                        text = { Text(b) },
                                        onClick = {
                                            viewModel.activeDeliveryBlock.value = b
                                            blockExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Route Drawer Custom Canvas representing Campus Map layout (Step 11)
                        AnimatedVisibility(visible = showMapSelector) {
                            Column(modifier = Modifier.padding(top = 10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { useLiveGoogleMap = true },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (useLiveGoogleMap) CollegeOrange else Color.LightGray.copy(alpha = 0.5f),
                                            contentColor = if (useLiveGoogleMap) Color.White else Color.DarkGray
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(1f).height(32.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Live GPS Satellite Map", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = { useLiveGoogleMap = false },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (!useLiveGoogleMap) CollegeOrange else Color.LightGray.copy(alpha = 0.5f),
                                            contentColor = if (!useLiveGoogleMap) Color.White else Color.DarkGray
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
                                        .height(180.dp)
                                        .background(Color(0xFFE2E8F0), shape = RoundedCornerShape(8.dp))
                                        .border(1.dp, Color.Gray.copy(alpha = 0.3f), shape = RoundedCornerShape(8.dp))
                                ) {
                                    if (useLiveGoogleMap) {
                                        CampusGoogleMapView(modifier = Modifier.fillMaxSize())
                                    } else {
                                        CampusMapRouteDrawer(selectedBlock = activeBlock)
                                    }
                                    // Map helper legend
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(6.dp)
                                            .background(Color.White.copy(alpha = 0.9f), shape = RoundedCornerShape(4.dp))
                                            .padding(4.dp)
                                    ) {
                                        Text(text = "ETA: ~${getEta(activeBlock)} mins", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NavyBlue)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Payment selector (Step 9)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(text = "Payment Methods (Razorpay SECURE)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = NavyBlue)
                        Spacer(modifier = Modifier.height(8.dp))

                        val methods = listOf(
                            PaymentOption("Google Pay", Icons.Default.Lock, "Google Pay", "GPay secure"),
                            PaymentOption("PhonePe", Icons.Default.List, "PhonePe", "Instant deposit"),
                            PaymentOption("Debit/Credit Card", Icons.Default.Lock, "Debit/Credit Card", "Simulate Razorpay API"),
                            PaymentOption("Cash On Delivery", Icons.Default.Person, "Cash On Delivery", "Pay cash inside campus")
                        )

                        for (opt in methods) {
                            val isSelected = activePayment == opt.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.activePaymentMethod.value = opt.id }
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { viewModel.activePaymentMethod.value = opt.id },
                                    colors = RadioButtonDefaults.colors(selectedColor = CollegeOrange)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(imageVector = opt.icon, contentDescription = null, tint = NavyBlue, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(text = opt.label, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NavyBlue)
                                    Text(text = opt.subtitle, fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Summary calculations display (Step 8)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(text = "Receipt Invoice Summary", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = NavyBlue)
                        Spacer(modifier = Modifier.height(8.dp))

                        InvoiceLine(label = "Subtotal Items", amount = subtotal)
                        if (couponDiscount > 0) {
                            InvoiceLine(label = "Coupon Savings ($activeCoupon)", amount = -couponDiscount, color = CollegeOrange)
                        }
                        InvoiceLine(label = "Delivery Fee (Campus rate)", amount = deliveryCharge)
                        InvoiceLine(label = "Taxes & Cess (5% GST)", amount = tax)

                        Divider(modifier = Modifier.padding(vertical = 10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Grand Total", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = NavyBlue)
                            Text(text = "₹${"%.2f".format(grandTotal)}", fontWeight = FontWeight.Black, fontSize = 18.sp, color = CollegeOrange)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Modern CTA Razorpay Pay Button (Step 9)
                Button(
                    onClick = { viewModel.checkout() },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("submit_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SECURE PAY & PLACE ORDER • ₹${"%.2f".format(grandTotal)}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CartRowItem(item: CartWithFood, onQtyUpdate: (Int) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.width(160.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VegBadge(isVeg = item.isVeg)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = item.category, fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = item.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NavyBlue)
                Text(text = "₹${item.price.toInt()} each", fontSize = 11.sp, color = Color.Gray)
            }

            // Interactive Qty Select buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(Color.Gray.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                IconButton(onClick = { onQtyUpdate(item.quantity - 1) }, modifier = Modifier.size(24.dp)) {
                    Text("-", color = NavyBlue, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Text(
                    text = item.quantity.toString(),
                    color = NavyBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                IconButton(onClick = { onQtyUpdate(item.quantity + 1) }, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = NavyBlue, modifier = Modifier.size(16.dp))
                }
            }

            Text(
                text = "₹${(item.price * item.quantity).toInt()}",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = CollegeOrange
            )
        }
    }
}

@Composable
fun InvoiceLine(label: String, amount: Double, color: Color = Color.Gray) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 12.sp, color = Color.Gray)
        val symbol = if (amount < 0) "-₹" else "₹"
        val amtAbs = kotlin.math.abs(amount)
        Text(text = "$symbol${"%.2f".format(amtAbs)}", fontSize = 12.sp, color = color, fontWeight = FontWeight.Medium)
    }
}

// Custom 2D map rendering in Jetpack Compose
@Composable
fun CampusMapRouteDrawer(selectedBlock: String, orderStatus: String = "PLACED") {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        val pointCanteen = Offset(width * 0.5f, height * 0.85f) // Starting Food Court node

        val pointBlock = when(selectedBlock) {
            "Main Block" -> Offset(width * 0.2f, height * 0.2f)
            "Library" -> Offset(width * 0.5f, height * 0.15f)
            "Hostel" -> Offset(width * 0.8f, height * 0.3f)
            "CSE Block" -> Offset(width * 0.35f, height * 0.45f)
            "ECE Block" -> Offset(width * 0.65f, height * 0.45f)
            "Mechanical Block" -> Offset(width * 0.15f, height * 0.6f)
            "Food Court" -> Offset(width * 0.5f, height * 0.85f)
            "Auditorium" -> Offset(width * 0.8f, height * 0.7f)
            else -> Offset(width * 0.5f, height * 0.5f)
        }

        // Draw Map Grid Roads
        drawLine(color = Color.White, start = Offset(width * 0.5f, 0f), end = Offset(width * 0.5f, height), strokeWidth = 8.dp.toPx())
        drawLine(color = Color.White, start = Offset(0f, height * 0.5f), end = Offset(width, height * 0.5f), strokeWidth = 8.dp.toPx())
        drawLine(color = Color.White, start = Offset(0f, height * 0.2f), end = Offset(width, height * 0.2f), strokeWidth = 8.dp.toPx())

        // Draw Map Nodes labels representing campus blocks
        val mapLocationsRef = listOf(
            Triple("Main Block", Offset(width * 0.2f, height * 0.2f), Color(0xFF1E293B)),
            Triple("Library", Offset(width * 0.5f, height * 0.15f), Color(0xFF1E293B)),
            Triple("Hostel", Offset(width * 0.8f, height * 0.3f), Color(0xFF1E293B)),
            Triple("CSE Block", Offset(width * 0.35f, height * 0.45f), Color(0xFF1E293B)),
            Triple("ECE Block", Offset(width * 0.65f, height * 0.45f), Color(0xFF1E293B)),
            Triple("Mechanical Block", Offset(width * 0.15f, height * 0.6f), Color(0xFF1E293B)),
            Triple("Canteen Food Court", Offset(width * 0.5f, height * 0.85f), Color(0xFFF47C20)), // Canteen origin
            Triple("Auditorium", Offset(width * 0.8f, height * 0.7f), Color(0xFF1E293B))
        )

        for (loc in mapLocationsRef) {
            drawCircle(color = loc.third, radius = 6.dp.toPx(), center = loc.second)
        }

        // Compute courier position dynamically
        val courierPosition = when (orderStatus) {
            "PLACED", "ACCEPTED", "PREPARING", "READY" -> pointCanteen
            "ASSIGNED" -> Offset(pointCanteen.x, pointCanteen.y - (pointCanteen.y - pointBlock.y) * 0.15f)
            "OUT_FOR_DELIVERY" -> Offset((pointCanteen.x + pointBlock.x) / 2f, pointBlock.y)
            "DELIVERED" -> pointBlock
            else -> Offset((pointCanteen.x + pointBlock.x) / 2f, pointBlock.y)
        }

        // Draw active Route path (Step 11)
        if (pointBlock != pointCanteen) {
            val routePath = Path().apply {
                moveTo(pointCanteen.x, pointCanteen.y)
                // Generate a styled polyline route making L-turns
                lineTo(pointCanteen.x, pointBlock.y)
                lineTo(pointBlock.x, pointBlock.y)
            }
            drawPath(
                path = routePath,
                color = Color(0xFFF47C20),
                style = Stroke(width = 4.dp.toPx())
            )

            // Current Real-time Vehicle/Driver position based on orderStatus
            drawCircle(
                color = Color(0xFF22C55E),
                radius = 8.dp.toPx(),
                center = courierPosition
            )
        }
    }
}

fun getEta(block: String): Int {
    return when(block) {
        "Main Block" -> 12
        "Library" -> 8
        "Hostel" -> 15
        "CSE Block" -> 10
        "ECE Block" -> 10
        "Mechanical Block" -> 18
        "Food Court" -> 2
        "Auditorium" -> 14
        else -> 10
    }
}

data class PaymentOption(
    val id: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String,
    val subtitle: String
)
