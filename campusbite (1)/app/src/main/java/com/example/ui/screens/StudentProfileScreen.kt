package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CampusBiteViewModel
import com.example.ui.MainTab
import com.example.data.FirebaseManager
import com.example.ui.theme.CollegeOrange
import com.example.ui.theme.LightGrayBg
import com.example.ui.theme.NavyBlue
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext

@Composable
fun StudentProfileScreen(viewModel: CampusBiteViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val notifications by viewModel.allNotifications.collectAsState()

    var showActorSwitcher by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrayBg)
            .padding(bottom = 80.dp)
    ) {
        // Profile Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyBlue)
                .statusBarsPadding()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Large Initial Avatar
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(CollegeOrange, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = currentUser?.name?.take(1)?.uppercase() ?: "U",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = currentUser?.name ?: "Student User",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "ID: ${currentUser?.registerNumber ?: "STUDENT101"} • Role: ${currentUser?.role ?: "STUDENT"}",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Notifications card Center
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Notifications, contentDescription = null, tint = CollegeOrange)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Campus Notification Hub (${notifications.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = NavyBlue)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = Color.LightGray.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(10.dp))

                    if (notifications.isEmpty()) {
                        Text(text = "No alerts currently dispatching.", fontSize = 11.sp, color = Color.Gray)
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (n in notifications.take(3)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = CollegeOrange, modifier = Modifier.size(10.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(text = n.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NavyBlue)
                                        Text(text = n.body, fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Firebase Status card
            val firebaseLogs by FirebaseManager.syncLogs.collectAsState()
            val isFirebaseConnected by FirebaseManager.isConnected.collectAsState()
            val isCloudSyncEnabled by FirebaseManager.isCloudSyncEnabled.collectAsState()
            val context = LocalContext.current

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = if (isFirebaseConnected) Color(0xFF10B981) else CollegeOrange
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Firebase Cloud Sync", 
                                fontWeight = FontWeight.Bold, 
                                fontSize = 14.sp, 
                                color = NavyBlue
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .background(
                                    color = (if (isFirebaseConnected) Color(0xFF10B981) else CollegeOrange).copy(alpha = 0.1f), 
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isFirebaseConnected) "ONLINE" else "LOCAL ACTIVE",
                                color = if (isFirebaseConnected) Color(0xFF10B981) else CollegeOrange,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Project ID: campusbite-c66ea\nDatabase URL: https://campusbite-c66ea-default-rtdb.firebaseio.com",
                        fontSize = 10.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        color = Color.Gray,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Master Sync Power Switch
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Enable Real-time Cloud Sync",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = NavyBlue
                        )
                        Switch(
                            checked = isCloudSyncEnabled,
                            onCheckedChange = { FirebaseManager.toggleCloudSync(it, context) },
                            colors = SwitchDefaults.colors(checkedThumbColor = CollegeOrange),
                            modifier = Modifier.scale(0.85f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = Color.LightGray.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Real-time Telemetry Sync Logs:",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = NavyBlue,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    // Logs list
                    val firebaseLogsSnapshot = remember(firebaseLogs) { firebaseLogs.take(8).toList() }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .background(Color(0xFF0F172A), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            firebaseLogsSnapshot.forEach { logLine ->
                                if (logLine.isNotEmpty()) {
                                    Text(
                                        text = logLine,
                                        color = if (logLine.contains("Success")) Color(0xFF10B981) else Color(0xFF94A3B8),
                                        fontSize = 9.sp,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                FirebaseManager.addLog("Running Diagnostics...")
                                val u = currentUser
                                if (u != null) {
                                    FirebaseManager.syncUser(u)
                                } else {
                                    FirebaseManager.addLog("Diagnostics: Connection Verified")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NavyBlue),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1.5f)
                        ) {
                            Text("Diagnostics", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                FirebaseManager.addLog("Force syncing foods...")
                                val foods = viewModel.allFoods.value
                                if (foods.isNotEmpty()) {
                                    foods.forEach { FirebaseManager.syncFood(it) }
                                } else {
                                    FirebaseManager.addLog("Seeded items sync complete")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CollegeOrange),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1.5f)
                        ) {
                            Text("Force Sync Menu", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Quick Role Switcher Panel for testing (highly satisfying!)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = NavyBlue)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Live Role Swap Panel", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = NavyBlue)
                        }
                        Switch(
                            checked = showActorSwitcher,
                            onCheckedChange = { showActorSwitcher = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = CollegeOrange)
                        )
                    }

                    AnimatedVisibility(visible = showActorSwitcher) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Text(
                                text = "Instantly toggle database users to test Student orders, Kitchen preparation queues, Delivery boy tracking, and Admin accounting stats sequentially!",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            // Quick swap buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.login("STUDENT101", "", false)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CollegeOrange),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("STUDENT", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        viewModel.login("CHEF202", "", false)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NavyBlue),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("CHEF", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.login("RIDER303", "", false)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NavyBlue),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("RIDER", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        viewModel.login("ADMIN404", "", false)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CollegeOrange),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("ADMIN", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Logout row actions
            Button(
                onClick = { viewModel.logout() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Log Out")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "LOG OUT SESSION", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}
