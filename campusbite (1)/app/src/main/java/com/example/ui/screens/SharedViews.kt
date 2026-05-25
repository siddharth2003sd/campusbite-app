package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Path
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CollegeOrange
import com.example.ui.theme.NavyBlue

@Composable
fun VegBadge(isVeg: Boolean, modifier: Modifier = Modifier) {
    val borderColor = if (isVeg) Color(0xFF22C55E) else Color(0xFFEF4444)
    Row(
        modifier = modifier
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(2.dp))
            .padding(1.dp)
            .size(12.dp)
            .background(Color.White),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(color = borderColor, shape = RoundedCornerShape(100.dp))
        )
    }
}

@Composable
fun StarRatingBar(rating: Double, size: Int = 14) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = "Rating",
            tint = CollegeOrange,
            modifier = Modifier.size(size.dp)
        )
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = "%.1f".format(rating),
            fontSize = (size - 1).sp,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ElegantBanner(title: String, subtitle: String, buttonText: String, onBtnClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp),
        colors = CardDefaults.cardColors(containerColor = NavyBlue),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp
                )
            }
            Button(
                onClick = onBtnClick,
                colors = ButtonDefaults.buttonColors(containerColor = CollegeOrange),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = buttonText, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

// Canvas-based premium chart for Step 18 (Analytics Dashboard)
@Composable
fun MinimalistLineChart(
    dataPoints: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    lineColor: Color = CollegeOrange,
    gridColor: Color = Color.Gray.copy(alpha = 0.2f)
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val maxVal = (dataPoints.maxOrNull() ?: 1f).coerceAtLeast(1f)
        val spacingX = width / (dataPoints.size - 1).coerceAtLeast(1)

        // Draw horizontal grid lines
        val linesCount = 4
        for (i in 0..linesCount) {
            val y = height / linesCount * i
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(width, y),
                strokeWidth = 1f
            )
        }

        // Draw data Line path
        val points = dataPoints.mapIndexed { idx, value ->
            val x = idx * spacingX
            val y = height - (value / maxVal) * height * 0.85f
            Offset(x, y)
        }

        for (i in 0 until points.size - 1) {
            drawLine(
                color = lineColor,
                start = points[i],
                end = points[i + 1],
                strokeWidth = 3.dp.toPx()
            )
            // Draw points
            drawCircle(
                color = NavyBlue,
                radius = 4.dp.toPx(),
                center = points[i]
            )
        }
        if (points.isNotEmpty()) {
            drawCircle(
                color = NavyBlue,
                radius = 4.dp.toPx(),
                center = points.last()
            )
        }
    }
}

@Composable
fun CampusGoogleMapView(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "RadarSweep")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutCirc),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .background(Color(0xFF0F172A)) // Slate 900
            .border(1.dp, Color(0xFF334155), shape = RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val center = Offset(width * 0.5f, height * 0.5f)
            val maxRadius = kotlin.math.min(width, height) * 0.45f

            // 1. Draw digital radar grid background
            // Concentric radar circles
            for (i in 1..4) {
                drawCircle(
                    color = Color(0xFF10B981).copy(alpha = 0.15f * i),
                    radius = maxRadius * (i / 4.0f),
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Crosshair lines
            drawLine(
                color = Color(0xFF10B981).copy(alpha = 0.2f),
                start = Offset(width * 0.1f, center.y),
                end = Offset(width * 0.9f, center.y),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = Color(0xFF10B981).copy(alpha = 0.2f),
                start = Offset(center.x, height * 0.1f),
                end = Offset(center.x, height * 0.9f),
                strokeWidth = 1.dp.toPx()
            )

            // 2. Draw Simulated Terrain Topography Lines/Contours
            val contourColor = Color(0xFF1E293B)
            val path1 = Path().apply {
                moveTo(0f, height * 0.2f)
                quadraticTo(width * 0.3f, height * 0.1f, width * 0.5f, height * 0.3f)
                quadraticTo(width * 0.7f, height * 0.5f, width, height * 0.4f)
            }
            drawPath(path = path1, color = contourColor, style = Stroke(width = 1.dp.toPx()))

            val path2 = Path().apply {
                moveTo(0f, height * 0.7f)
                quadraticTo(width * 0.4f, height * 0.8f, width * 0.6f, height * 0.6f)
                quadraticTo(width * 0.8f, height * 0.4f, width, height * 0.8f)
            }
            drawPath(path = path2, color = contourColor, style = Stroke(width = 1.dp.toPx()))

            // 3. Draw Radar sweep beam line rotating around center
            val beamEnd = Offset(
                x = center.x + maxRadius * kotlin.math.cos(Math.toRadians(sweepAngle.toDouble())).toFloat(),
                y = center.y + maxRadius * kotlin.math.sin(Math.toRadians(sweepAngle.toDouble())).toFloat()
            )
            drawLine(
                color = Color(0xFF10B981).copy(alpha = 0.7f),
                start = center,
                end = beamEnd,
                strokeWidth = 2.dp.toPx()
            )

            // 4. Draw Driver/Rider moving point flashing softly
            val driverOffset = Offset(center.x + maxRadius * 0.3f, center.y - maxRadius * 0.2f)
            drawCircle(
                color = Color(0xFF10B981).copy(alpha = pulseAlpha),
                radius = 12.dp.toPx(),
                center = driverOffset
            )
            drawCircle(
                color = Color(0xFF10B981),
                radius = 6.dp.toPx(),
                center = driverOffset
            )

            // Canteen origin pin
            drawCircle(
                color = Color(0xFFEF4444), // red ping
                radius = 5.dp.toPx(),
                center = center
            )
        }

        // Overlay status panel for maximum UI slickness (looks like high-tech satellite telematics)
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .background(Color.Black.copy(alpha = 0.6f), shape = RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(Color(0xFF10B981), shape = RoundedCornerShape(100.dp))
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "GPS LOCK: LOCKED (11°21'41\"N 77°49'36\"E)",
                color = Color(0xFF10B981),
                fontSize = 8.sp,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
            )
        }

        Text(
            text = "LIVE SATELLITE TELEMETRY",
            color = Color.White.copy(alpha = 0.3f),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
        )
    }
}

fun getFoodImageUrl(foodName: String): String {
    return when {
        foodName.contains("Idli", ignoreCase = true) -> 
            "https://images.unsplash.com/photo-1668236543090-82eba5ee5976?auto=format&fit=crop&w=200&q=60"
        foodName.contains("Dosa", ignoreCase = true) -> 
            "https://images.unsplash.com/photo-1668236543090-82eba5ee5976?auto=format&fit=crop&w=200&q=60"
        foodName.contains("Pongal", ignoreCase = true) -> 
            "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?auto=format&fit=crop&w=200&q=60"
        foodName.contains("Poori", ignoreCase = true) -> 
            "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?auto=format&fit=crop&w=200&q=60"
        foodName.contains("Meals", ignoreCase = true) -> 
            "https://images.unsplash.com/photo-1610192244261-3f33de3f55e4?auto=format&fit=crop&w=200&q=60"
        foodName.contains("Naan", ignoreCase = true) -> 
            "https://images.unsplash.com/photo-1533777857889-4bc7c70b4395?auto=format&fit=crop&w=200&q=60"
        foodName.contains("Paneer", ignoreCase = true) -> 
            "https://images.unsplash.com/photo-1631452180519-c014fe946bc7?auto=format&fit=crop&w=200&q=60"
        foodName.contains("Fried Rice", ignoreCase = true) -> 
            "https://images.unsplash.com/photo-1512058564366-18510be2db19?auto=format&fit=crop&w=200&q=60"
        foodName.contains("Chicken", ignoreCase = true) -> 
            "https://images.unsplash.com/photo-1603894584373-5ac82b2ae398?auto=format&fit=crop&w=200&q=60"
        foodName.contains("Tea", ignoreCase = true) -> 
            "https://images.unsplash.com/photo-1576092768241-dec231879fc3?auto=format&fit=crop&w=200&q=60"
        foodName.contains("Coffee", ignoreCase = true) -> 
            "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?auto=format&fit=crop&w=200&q=60"
        foodName.contains("Watermelon", ignoreCase = true) -> 
            "https://images.unsplash.com/photo-1587049352846-4a222e784d38?auto=format&fit=crop&w=200&q=60"
        foodName.contains("Milkshake", ignoreCase = true) -> 
            "https://images.unsplash.com/photo-1572490122747-3968b75cc699?auto=format&fit=crop&w=200&q=60"
        foodName.contains("Burger", ignoreCase = true) -> 
            "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?auto=format&fit=crop&w=200&q=60"
        foodName.contains("Sandwich", ignoreCase = true) -> 
            "https://images.unsplash.com/photo-1539252554453-80ab65ce3586?auto=format&fit=crop&w=200&q=60"
        foodName.contains("Puffs", ignoreCase = true) -> 
            "https://images.unsplash.com/photo-1608039829572-78524f79c4c7?auto=format&fit=crop&w=200&q=60"
        foodName.contains("Samosa", ignoreCase = true) -> 
            "https://images.unsplash.com/photo-1601050690597-df056fb4ce78?auto=format&fit=crop&w=200&q=60"
        else -> 
            "https://images.unsplash.com/photo-1498837167922-ddd27525d352?auto=format&fit=crop&w=200&q=60"
    }
}
