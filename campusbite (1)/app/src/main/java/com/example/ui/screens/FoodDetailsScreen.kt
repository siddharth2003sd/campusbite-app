package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.data.FoodItem
import com.example.ui.CampusBiteViewModel
import com.example.ui.theme.CollegeOrange
import com.example.ui.theme.LightGrayBg
import com.example.ui.theme.NavyBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodDetailsScreen(
    food: FoodItem,
    viewModel: CampusBiteViewModel,
    onBack: () -> Unit
) {
    var quantity by remember { mutableStateOf(1) }
    var specialInstructions by remember { mutableStateOf("") }
    val isFav = remember(viewModel.favoriteItemIds.collectAsState().value) {
        food.id in viewModel.favoriteItemIds.value
    }

    val simulatedReviews = remember {
        listOf(
            ReviewItem("Rahul Sharma", 5, "Unbelievably good! Fresh and piping hot when it reached Hostels."),
            ReviewItem("Ananya Krishnan", 4, "Extremely flavorful. The coconut chutney is matching perfectly."),
            ReviewItem("Prof. Arunkumar", 5, "My daily tea break booster. Highly hygienic.")
        )
    }

    val mockIngredients = remember {
        when (food.category) {
            "South Indian" -> listOf("Basmati Rice", "Urad Dal", "Fenugreek", "Pure Ghee", "Spices")
            "North Indian" -> listOf("Wheat Flour", "Dairy Paneer", "Fresh Tomatoes", "Butter", "Indian Garam Masala")
            "Beverages" -> listOf("Premium Assam Tea", "Fresh Milk", "Spiced Ginger", "Natural Cardamom")
            else -> listOf("All-purpose flour", "Cheddar Cheese", "Assorted Veggies", "Special Garlic Dressing")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Food Details", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleFavorite(food.id) }) {
                        Icon(
                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFav) Color.Red else Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyBlue)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LightGrayBg)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Hero Visual Presentation Box (Step 7) with Unsplash food image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(NavyBlue),
                contentAlignment = Alignment.BottomStart
            ) {
                AsyncImage(
                    model = getFoodImageUrl(food.name),
                    contentDescription = food.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Translucent shade gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                            )
                        )
                )

                // Premium category overlay badge
                Box(
                    modifier = Modifier
                        .padding(16.dp)
                        .background(CollegeOrange, shape = RoundedCornerShape(12.dp))
                        .align(Alignment.BottomEnd)
                ) {
                    Text(
                        text = food.category.uppercase(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(20.dp)) {
                // Name & Veg Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VegBadge(isVeg = food.isVeg)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = food.name,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyBlue
                        )
                    }
                    Text(
                        text = "₹${food.price.toInt()}",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = CollegeOrange
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Ratings & Time
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    StarRatingBar(rating = food.rating, size = 16)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "${food.prepTimeMinutes} mins prep", fontSize = 13.sp, color = Color.Gray)
                    }
                }

                Divider(color = Color.Gray.copy(alpha = 0.2f))

                // Description (Step 7)
                Text(
                    text = "Description",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
                Text(
                    text = food.description,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Ingredients (Step 7)
                Text(
                    text = "Ingredients",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (ing in mockIngredients) {
                        Box(
                            modifier = Modifier
                                .background(Color.White, shape = RoundedCornerShape(8.dp))
                                .border(1.dp, Color.Gray.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(text = ing, fontSize = 11.sp, color = NavyBlue)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Special Chef Note Card
                Text(
                    text = "Special Chef Instructions",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = specialInstructions,
                    onValueChange = { specialInstructions = it },
                    placeholder = { Text("e.g. Less spicy, make it extra hot, pack curry separately...") },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Quantity and CTA Add to Cart Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(NavyBlue, shape = RoundedCornerShape(12.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        IconButton(onClick = { if (quantity > 1) quantity-- }) {
                            Text("-", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Text(
                            text = quantity.toString(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        IconButton(onClick = { quantity++ }) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Plus", tint = Color.White)
                        }
                    }

                    Button(
                        onClick = {
                            for (i in 1..quantity) {
                                viewModel.addToCart(food.id, specialInstructions)
                            }
                            onBack()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CollegeOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(50.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.ShoppingCart, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "ADD TO CART • ₹${(food.price * quantity).toInt()}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Custom User Reviews Panel (Step 7)
                Text(
                    text = "Customer Reviews (${simulatedReviews.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyBlue,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (rev in simulatedReviews) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = rev.author, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NavyBlue)
                                    Row {
                                        repeat(rev.stars) {
                                            Icon(Icons.Default.Star, contentDescription = null, tint = CollegeOrange, modifier = Modifier.size(12.dp))
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = rev.comment, fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

data class ReviewItem(
    val author: String,
    val stars: Int,
    val comment: String
)
