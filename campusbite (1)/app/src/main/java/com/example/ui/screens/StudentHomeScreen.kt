package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.data.FoodItem
import com.example.ui.CampusBiteViewModel
import com.example.ui.MainTab
import com.example.ui.theme.CollegeOrange
import com.example.ui.theme.LightGrayBg
import com.example.ui.theme.NavyBlue

@Composable
fun StudentHomeScreen(viewModel: CampusBiteViewModel, onNavigateToDetail: (FoodItem) -> Unit) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allFoods by viewModel.allFoods.collectAsState()
    val searchQ by viewModel.searchQuery.collectAsState()
    val activeCat by viewModel.selectedCategory.collectAsState()

    // Filters from model
    val vegOnly by viewModel.filterVegOnly.collectAsState()
    val nonVegOnly by viewModel.filterNonVegOnly.collectAsState()
    val priceAscending by viewModel.orderPriceAscending.collectAsState()

    // Smart Features
    val rawFavorites by viewModel.favoriteItemIds.collectAsState()

    // Filter Foods based on search query, category, and checkboxes
    val filteredFoods = remember(allFoods, searchQ, activeCat, vegOnly, nonVegOnly, priceAscending) {
        var list = allFoods.filter { food ->
            val matchSearch = food.name.contains(searchQ, ignoreCase = true) ||
                    food.description.contains(searchQ, ignoreCase = true)
            val matchCat = activeCat == "All" || food.category == activeCat
            val matchVeg = !vegOnly || food.isVeg
            val matchNonVeg = !nonVegOnly || !food.isVeg

            matchSearch && matchCat && matchVeg && matchNonVeg
        }

        if (priceAscending != null) {
            list = if (priceAscending == true) {
                list.sortedBy { it.price }
            } else {
                list.sortedByDescending { it.price }
            }
        }
        list
    }

    val todaySpecials = remember(allFoods) {
        allFoods.filter { it.isTodaySpecial }
    }

    val popularFoods = remember(allFoods) {
        allFoods.filter { it.isPopular }
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrayBg)
            .verticalScroll(scrollState)
            .padding(bottom = 80.dp) // Avoid Nav overlap
    ) {
        // Upper Header Branding & Overlapping Search Box
        Box(modifier = Modifier.fillMaxWidth()) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = NavyBlue,
                            shape = RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp)
                        )
                        .padding(top = 32.dp, bottom = 48.dp, start = 24.dp, end = 24.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Welcome back,",
                                    color = Color(0xFFFFCC80),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = currentUser?.name ?: "Student",
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Notification + Avatar container
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(Color.White.copy(alpha = 0.1f), shape = CircleShape)
                                        .border(width = 1.dp, color = Color.White.copy(alpha = 0.2f), shape = CircleShape)
                                        .clickable { viewModel.currentMainTab.value = MainTab.StudentProfile },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color.White, modifier = Modifier.size(20.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .background(CollegeOrange, shape = CircleShape)
                                            .align(Alignment.TopEnd)
                                            .offset(x = 2.dp, y = (-2).dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("3", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(CollegeOrange, shape = CircleShape)
                                        .clickable { viewModel.currentMainTab.value = MainTab.StudentProfile },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = currentUser?.name?.take(1)?.uppercase() ?: "S",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }

                        // Delivery Location Row style
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 18.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(CollegeOrange.copy(alpha = 0.3f), shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(CollegeOrange, shape = CircleShape)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Delivering to ",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Main Library, Block B",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                style = androidx.compose.ui.text.TextStyle(
                                    textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                                )
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(28.dp))
            }

            // Floating Search Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp)
                    .offset(y = (-4).dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextField(
                            value = searchQ,
                            onValueChange = { viewModel.searchQuery.value = it },
                            placeholder = { Text("Search for Biryani, Dosa, Coffee...", color = Color.Gray, fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NavyBlue) },
                            trailingIcon = {
                                if (searchQ.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = null, tint = NavyBlue)
                                    }
                                }
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            // Elegant Offer Banner (Step 4)
            ElegantBanner(
                title = "Super Campus Deal!",
                subtitle = "Flat 50% discount on food orders above ₹300 using code CAMPUS50",
                buttonText = "USE NOW",
                onBtnClick = { viewModel.activeCouponCode.value = "CAMPUS50"; viewModel.currentMainTab.value = MainTab.StudentCart }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Categories",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue
                )
                TextButton(
                    onClick = { viewModel.selectedCategory.value = "All" }
                ) {
                    Text(
                        text = "VIEW ALL",
                        color = CollegeOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            val categories = listOf("All", "South Indian", "North Indian", "Beverages", "Snacks")
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                for (cat in categories) {
                    val isSelected = activeCat == cat
                    val bgCol = if (isSelected) NavyBlue else Color.White
                    val txtCol = if (isSelected) Color.White else Color(0xFF6B7280)
                    val emoji = when (cat) {
                        "All" -> "🍽️"
                        "South Indian" -> "🍛"
                        "North Indian" -> "🥘"
                        "Beverages" -> "☕"
                        "Snacks" -> "🥪"
                        else -> "🍽️"
                    }
                    val displayLabel = when (cat) {
                        "All" -> "ALL"
                        "South Indian" -> "SOUTH"
                        "North Indian" -> "NORTH"
                        "Beverages" -> "DRINKS"
                        "Snacks" -> "SNACKS"
                        else -> cat.uppercase()
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.selectedCategory.value = cat },
                        colors = CardDefaults.cardColors(containerColor = bgCol),
                        shape = RoundedCornerShape(16.dp),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, CollegeOrange) else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF1F5F9)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        color = if (isSelected) Color.White.copy(alpha = 0.15f) else Color(0xFFF8FAFC),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 18.sp)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = displayLabel,
                                color = txtCol,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Quick Toggle Filters (Step 6)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = vegOnly,
                    onClick = { viewModel.filterVegOnly.value = !vegOnly },
                    label = { Text("Veg Only 🌱") }
                )
                FilterChip(
                    selected = nonVegOnly,
                    onClick = { viewModel.filterNonVegOnly.value = !nonVegOnly },
                    label = { Text("Non-Veg 🍗") }
                )
                FilterChip(
                    selected = priceAscending == true,
                    onClick = {
                        viewModel.orderPriceAscending.value = if (priceAscending == true) null else true
                    },
                    label = { Text("Price: Low-High") }
                )
            }

            // Today's Specials (Sleek Theme Featured Section)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Specials",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(6.dp).background(CollegeOrange, shape = CircleShape))
                    Box(modifier = Modifier.size(6.dp).background(Color.LightGray.copy(alpha = 0.5f), shape = CircleShape))
                    Box(modifier = Modifier.size(6.dp).background(Color.LightGray.copy(alpha = 0.5f), shape = CircleShape))
                }
            }

            val specialFood = todaySpecials.firstOrNull() ?: allFoods.firstOrNull()
            if (specialFood != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp)
                        .clickable { onNavigateToDetail(specialFood) },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF1F5F9))
                ) {
                    Column {
                        // Image/Gradient Backdrop overlay height 130dp
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(NavyBlue.copy(alpha = 0.75f), NavyBlue)
                                    )
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(Color.White.copy(alpha = 0.9f), shape = RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "⭐ %.1f".format(specialFood.rating),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CollegeOrange
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .background(if (specialFood.isVeg) Color(0xFF22C55E) else Color(0xFFEF4444), shape = RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = if (specialFood.isVeg) "VEG" else "NON-VEG",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "${specialFood.category} Special",
                                    color = Color.White.copy(alpha = 0.75f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = specialFood.name,
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Bottom Info
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = specialFood.description,
                                color = Color(0xFF6B7280),
                                fontSize = 12.sp,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 16.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text(
                                        text = "STARTING FROM",
                                        color = Color.Gray.copy(alpha = 0.6f),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                    Text(
                                        text = "₹${specialFood.price.toInt()}",
                                        color = NavyBlue,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                                Button(
                                    onClick = { viewModel.addToCart(specialFood.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CollegeOrange),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
                                    modifier = Modifier.height(38.dp)
                                ) {
                                    Text(
                                        text = "ADD +",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Food Grid Lists (Step 6)
            Text(
                text = if (searchQ.isNotEmpty()) "Search Results (${filteredFoods.size})" else "On the Menu",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = NavyBlue,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (filteredFoods.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.List, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "No culinary items matched.", color = Color.Gray, fontSize = 14.sp)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (food in filteredFoods) {
                        FoodFullCard(
                            food = food,
                            isFavorite = food.id in rawFavorites,
                            onFavoriteToggle = { viewModel.toggleFavorite(food.id) },
                            onCardClick = { onNavigateToDetail(food) },
                            onAddToCart = { viewModel.addToCart(food.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FoodFullCard(
    food: FoodItem,
    isFavorite: Boolean,
    onFavoriteToggle: () -> Unit,
    onCardClick: () -> Unit,
    onAddToCart: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Food Image loading with Coil AsyncImage
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF8FAFC))
                    .border(width = 1.dp, color = Color(0xFFF1F5F9), shape = RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = getFoodImageUrl(food.name),
                    contentDescription = food.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VegBadge(isVeg = food.isVeg)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = food.category,
                        color = Color.Gray,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = food.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = NavyBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = food.description,
                    color = Color.Gray,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 14.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StarRatingBar(rating = food.rating)
                    Text(
                        text = "⏱️ ${food.prepTimeMinutes} mins",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.height(80.dp)
            ) {
                IconButton(
                    onClick = onFavoriteToggle,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) Color.Red else Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "₹${food.price.toInt()}",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = NavyBlue,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    IconButton(
                        onClick = onAddToCart,
                        colors = IconButtonDefaults.iconButtonColors(containerColor = CollegeOrange),
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
