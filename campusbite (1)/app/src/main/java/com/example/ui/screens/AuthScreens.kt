package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AuthScreen
import com.example.ui.CampusBiteViewModel
import com.example.ui.theme.CollegeOrange
import com.example.ui.theme.NavyBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthRootScreen(viewModel: CampusBiteViewModel) {
    val authScreenState by viewModel.currentAuthScreen.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(NavyBlue, NavyBlue.copy(alpha = 0.85f))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Branded Logo Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = "CampusBite Logo",
                    tint = CollegeOrange,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "CAMPUSBITE",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp
                )
            }
            Text(
                text = "Smart Campus Canteen Management System",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Dynamic Inner Form card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    when (authScreenState) {
                        is AuthScreen.Login -> LoginView(viewModel)
                        is AuthScreen.Signup -> SignupView(viewModel)
                        is AuthScreen.ForgotPassword -> ForgotPasswordView(viewModel)
                        is AuthScreen.OtpVerify -> OtpVerifyView(viewModel)
                        is AuthScreen.EmailVerify -> EmailVerifyView(viewModel)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginView(viewModel: CampusBiteViewModel) {
    var registerNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(true) }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var studentDropdownExpanded by remember { mutableStateOf(false) }

    val predefinedStudents = listOf(
        "25261201" to "Abinaya M",
        "25261202" to "Deepak Vishakan K M",
        "25261203" to "Dhileepan M",
        "25261204" to "Dominic S",
        "25261205" to "Durkesh Andiappan",
        "25261206" to "Dusyanth J",
        "25261207" to "Gokulraj V",
        "25262294" to "Guruprasath S",
        "25261209" to "Karthick K",
        "25261210" to "Kumaravel N",
        "25261211" to "Madhu Mitha P",
        "25261212" to "Madhumitha V",
        "25261213" to "Madhumitha Devi Sri K",
        "25261214" to "Manoj K",
        "25262291" to "Monalisa P",
        "25262296" to "Niranjana V",
        "25261216" to "Prithiv G K",
        "25261217" to "Priyadharshini M",
        "25261218" to "Radhakrishnan V",
        "25261219" to "Ragavan E",
        "25261283" to "Ramkumar G M",
        "25261220" to "Ranjith S",
        "25261221" to "Riyasdheen T",
        "25261222" to "Siddharth A",
        "25261277" to "Siva V",
        "25261223" to "Srinaveen R",
        "25261224" to "Srinithi N V",
        "25262295" to "Subash S",
        "25261225" to "Sujith T",
        "25261226" to "Suriyan S P",
        "25261227" to "Suruthika T",
        "25261228" to "Suvetha S",
        "25261229" to "Vikas S"
    )

    Text(
        text = "Welcome Back",
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = NavyBlue,
        modifier = Modifier.padding(bottom = 16.dp)
    )

    // Quick Select pre-registered profile
    ExposedDropdownMenuBox(
        expanded = studentDropdownExpanded,
        onExpandedChange = { studentDropdownExpanded = !studentDropdownExpanded },
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
    ) {
        OutlinedTextField(
            value = if (registerNumber.isEmpty()) "Quick Load Student..." else "$registerNumber - ${predefinedStudents.find { it.first == registerNumber }?.second ?: ""}",
            onValueChange = {},
            readOnly = true,
            label = { Text("Quick Select Registered Student") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = CollegeOrange) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = studentDropdownExpanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CollegeOrange,
                unfocusedBorderColor = NavyBlue.copy(alpha = 0.2f),
                unfocusedLabelColor = CollegeOrange
            )
        )
        ExposedDropdownMenu(
            expanded = studentDropdownExpanded,
            onDismissRequest = { studentDropdownExpanded = false }
        ) {
            predefinedStudents.forEach { (reg, name) ->
                DropdownMenuItem(
                    text = { Text("$name ($reg)", fontSize = 13.sp) },
                    onClick = {
                        registerNumber = reg
                        password = "demo"
                        studentDropdownExpanded = false
                    }
                )
            }
        }
    }

    OutlinedTextField(
        value = registerNumber,
        onValueChange = { registerNumber = it },
        label = { Text("Register Number") },
        placeholder = { Text("e.g., STUDENT101, ADMIN404") },
        leadingIcon = { Icon(Icons.Default.AccountBox, contentDescription = null, tint = NavyBlue) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("username_input")
            .padding(bottom = 12.dp)
    )

    OutlinedTextField(
        value = password,
        onValueChange = { password = it },
        label = { Text("Password") },
        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = NavyBlue) },
        trailingIcon = {
            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                Icon(
                    imageVector = if (isPasswordVisible) Icons.Default.Check else Icons.Default.Lock,
                    contentDescription = null,
                    tint = NavyBlue
                )
            }
        },
        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("password_input")
            .padding(bottom = 12.dp)
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = rememberMe,
                onCheckedChange = { rememberMe = it },
                colors = CheckboxDefaults.colors(checkedColor = CollegeOrange)
            )
            Text(text = "Remember Me", fontSize = 13.sp, color = NavyBlue)
        }
        Text(
            text = "Forgot Password?",
            fontSize = 13.sp,
            color = CollegeOrange,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { viewModel.currentAuthScreen.value = AuthScreen.ForgotPassword }
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    Button(
        onClick = { viewModel.login(registerNumber, password, rememberMe) },
        colors = ButtonDefaults.buttonColors(containerColor = NavyBlue),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("login_button")
    ) {
        Text(text = "LOGIN", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Helper text info
    Card(
        colors = CardDefaults.cardColors(containerColor = CollegeOrange.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "💡 Quick Testing Credentials:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = CollegeOrange
            )
            Text(
                text = "• Quick Load Dropdown: Select any of the 33 pre-registered students (Abinaya, Deepak, Siddharth, etc.)\n• Kitchen Code: CHEF202\n• Delivery Code: RIDER303\n• Admin Code: ADMIN404\n(Any password works)",
                fontSize = 11.sp,
                color = NavyBlue,
                lineHeight = 15.sp
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(text = "Don't have an account? ", fontSize = 14.sp)
        Text(
            text = "Sign Up",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = CollegeOrange,
            modifier = Modifier.clickable { viewModel.currentAuthScreen.value = AuthScreen.Signup }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupView(viewModel: CampusBiteViewModel) {
    var name by remember { mutableStateOf("") }
    var regNo by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var roleExpanded by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf("STUDENT") }

    Text(
        text = "Create Account",
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = NavyBlue,
        modifier = Modifier.padding(bottom = 16.dp)
    )

    OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text("Full Name") },
        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = NavyBlue) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    )

    OutlinedTextField(
        value = regNo,
        onValueChange = { regNo = it },
        label = { Text("Register Number") },
        placeholder = { Text("e.g. STUDENT150, CHEF800") },
        leadingIcon = { Icon(Icons.Default.AccountBox, contentDescription = null, tint = NavyBlue) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    )

    OutlinedTextField(
        value = email,
        onValueChange = { email = it },
        label = { Text("Email Address") },
        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = NavyBlue) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    )

    OutlinedTextField(
        value = phone,
        onValueChange = { phone = it },
        label = { Text("Phone Number") },
        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = NavyBlue) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    )

    OutlinedTextField(
        value = password,
        onValueChange = { password = it },
        label = { Text("Password") },
        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = NavyBlue) },
        visualTransformation = PasswordVisualTransformation(),
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    )

    // Role Selection drop-down
    ExposedDropdownMenuBox(
        expanded = roleExpanded,
        onExpandedChange = { roleExpanded = !roleExpanded },
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
    ) {
        OutlinedTextField(
            value = selectedRole,
            onValueChange = {},
            readOnly = true,
            label = { Text("Select Role") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = NavyBlue) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleExpanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = roleExpanded,
            onDismissRequest = { roleExpanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Student") },
                onClick = { selectedRole = "STUDENT"; roleExpanded = false }
            )
            DropdownMenuItem(
                text = { Text("Canteen Admin") },
                onClick = { selectedRole = "ADMIN"; roleExpanded = false }
            )
            DropdownMenuItem(
                text = { Text("Kitchen Staff") },
                onClick = { selectedRole = "KITCHEN"; roleExpanded = false }
            )
            DropdownMenuItem(
                text = { Text("Campus Delivery Boy") },
                onClick = { selectedRole = "DELIVERY"; roleExpanded = false }
            )
        }
    }

    Button(
        onClick = { viewModel.signup(name, regNo, email, phone, password, selectedRole) },
        colors = ButtonDefaults.buttonColors(containerColor = CollegeOrange),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
    ) {
        Text(text = "VERIFY & SIGN UP", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }

    Spacer(modifier = Modifier.height(16.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(text = "Already have an account? ", fontSize = 14.sp)
        Text(
            text = "Login",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = NavyBlue,
            modifier = Modifier.clickable { viewModel.currentAuthScreen.value = AuthScreen.Login }
        )
    }
}

@Composable
fun ForgotPasswordView(viewModel: CampusBiteViewModel) {
    var email by remember { mutableStateOf("") }

    Text(
        text = "Reset Password",
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = NavyBlue,
        modifier = Modifier.padding(bottom = 12.dp)
    )

    Text(
        text = "Enter your registered email address below, and we will send a simulated magic link to verify and reset your account.",
        fontSize = 13.sp,
        color = Color.Gray,
        modifier = Modifier.padding(bottom = 16.dp)
    )

    OutlinedTextField(
        value = email,
        onValueChange = { email = it },
        label = { Text("Email Address") },
        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = NavyBlue) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp)
    )

    Button(
        onClick = { viewModel.forgotPassword(email) },
        colors = ButtonDefaults.buttonColors(containerColor = NavyBlue),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Text(text = "SEND RESTORATION LINK", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }

    Spacer(modifier = Modifier.height(16.dp))

    Text(
        text = "Back to Login",
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = CollegeOrange,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { viewModel.currentAuthScreen.value = AuthScreen.Login }
    )
}

@Composable
fun OtpVerifyView(viewModel: CampusBiteViewModel) {
    var code1 by remember { mutableStateOf("") }

    Text(
        text = "Enter 4-Digit OTP",
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = NavyBlue,
        modifier = Modifier.padding(bottom = 8.dp)
    )

    Text(
        text = "Simulation OTP has been sent. Check the Toast notice or type below.",
        fontSize = 13.sp,
        color = Color.Gray,
        modifier = Modifier.padding(bottom = 16.dp)
    )

    OutlinedTextField(
        value = code1,
        onValueChange = { if (it.length <= 4) code1 = it },
        label = { Text("Code") },
        placeholder = { Text("Enter 4839") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    )

    Button(
        onClick = { viewModel.verifyOtp(code1.trim()) },
        colors = ButtonDefaults.buttonColors(containerColor = CollegeOrange),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Text(text = "CONFIRM CODE", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }

    Spacer(modifier = Modifier.height(16.dp))

    Text(
        text = "Cancel",
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = NavyBlue,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { viewModel.currentAuthScreen.value = AuthScreen.Signup }
    )
}

@Composable
fun EmailVerifyView(viewModel: CampusBiteViewModel) {
    Text(
        text = "Link Transmitted!",
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = NavyBlue,
        modifier = Modifier.padding(bottom = 8.dp)
    )

    Text(
        text = "Check your email and tap the verification link. For simulation purposes, click the button below to log back in directly.",
        fontSize = 13.sp,
        color = Color.Gray,
        modifier = Modifier.padding(bottom = 20.dp)
    )

    Button(
        onClick = { viewModel.currentAuthScreen.value = AuthScreen.Login },
        colors = ButtonDefaults.buttonColors(containerColor = NavyBlue),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Text(text = "NAVIGATE TO LOGIN", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}
