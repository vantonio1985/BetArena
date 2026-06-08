package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.BetViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: BetViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isRegisterMode by remember { mutableStateOf(false) }

    // Login Form State
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    // Register Form State
    var regName by remember { mutableStateOf("") }
    var regLastName by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regPhone by remember { mutableStateOf("") }
    var regBirthDay by remember { mutableStateOf("") } // YYYY-MM-DD
    var regCountry by remember { mutableStateOf("Venezuela") }
    var regCurrency by remember { mutableStateOf("USD") }

    // Modal dialogs state
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var forgotEmail by remember { mutableStateOf("") }

    var showGoogleSsoSheet by remember { mutableStateOf(false) }

    // Security/OTP verification state
    var showOtpDialog by remember { mutableStateOf(false) }
    var generatedOtpCode by remember { mutableStateOf("") }
    var enteredOtpCode by remember { mutableStateOf("") }

    // Constants/Lists
    val countries = listOf("Venezuela", "Colombia", "España", "Argentina", "Estados Unidos", "México", "Chile", "Perú")
    val currencies = listOf("USD", "VES", "EUR", "BTC", "ETH")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CarbonBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // --- HEADER BRAND LOGO ---
            Spacer(modifier = Modifier.height(30.dp))
            Icon(
                imageVector = Icons.Default.SportsSoccer,
                contentDescription = "BetArena Logo",
                tint = AthleticNeon,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "BETARENA",
                color = AthleticNeon,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp,
                letterSpacing = 2.sp
            )
            Text(
                text = "Tu Arena de Apuestas de Elite",
                color = TextGray,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(32.dp))

            AnimatedContent(
                targetState = isRegisterMode,
                transitionSpec = {
                    slideInHorizontally { width -> if (targetState) width else -width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> if (targetState) -width else width } + fadeOut()
                },
                label = "auth_transition"
            ) { isRegister ->
                if (!isRegister) {
                    // --- LOGIN INTERFACE ---
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "¡Hola de nuevo!",
                            color = TextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )
                        Text(
                            text = "Inicia sesión para acceder a tus apuestas en deportes e hipismo en vivo.",
                            color = TextGray,
                            fontSize = 13.sp,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                            textAlign = TextAlign.Start
                        )

                        // Email Field
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text("Correo Electrónico", color = TextGray) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("login_email_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = RadiantYellow) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AthleticNeon,
                                unfocusedBorderColor = CarbonBorder,
                                focusedLabelColor = AthleticNeon,
                                cursorColor = AthleticNeon,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Password Field
                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = { passwordInput = it },
                            label = { Text("Contraseña", color = TextGray) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("login_password_input"),
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = RadiantYellow) },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Ver Contraseña",
                                        tint = TextGray
                                    )
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AthleticNeon,
                                unfocusedBorderColor = CarbonBorder,
                                focusedLabelColor = AthleticNeon,
                                cursorColor = AthleticNeon,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Forgot Password Link
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = "¿Olvidaste tu contraseña?",
                                color = RadiantYellow,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { showForgotPasswordDialog = true }
                                    .padding(vertical = 12.dp)
                                    .testTag("forgot_password_link")
                            )
                        }

                        // Entrar Button
                        Button(
                            onClick = {
                                if (emailInput.isBlank() || passwordInput.isBlank()) {
                                    Toast.makeText(context, "Por favor llena todos los campos.", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.loginUser(emailInput) { success ->
                                        if (success) {
                                            Toast.makeText(context, "Sesión Iniciada con Éxito", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("login_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = AthleticNeon, contentColor = CarbonBackground),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Entrar de manera Segura", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Google SSO Button
                        OutlinedButton(
                            onClick = { showGoogleSsoSheet = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("google_sso_btn"),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextWhite),
                            border = BorderStroke(1.dp, CarbonBorder),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = "Google Icon",
                                    tint = AthleticNeon,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Iniciar sesión con Google", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Link to register
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("¿No tienes una cuenta aún? ", color = TextGray, fontSize = 13.sp)
                            Text(
                                text = "Regístrate aquí",
                                color = AthleticNeon,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .clickable { isRegisterMode = true }
                                    .testTag("go_to_register_link")
                            )
                        }
                    }
                } else {
                    // --- REGISTER INTERFACE ---
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Registro de Usuario 18+",
                            color = TextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )
                        Text(
                            text = "Introduce tus datos reales. Se requiere ser mayor de edad para participar.",
                            color = TextGray,
                            fontSize = 13.sp,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                            textAlign = TextAlign.Start
                        )

                        // Name & Surname
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = regName,
                                onValueChange = { regName = it },
                                label = { Text("Nombre", color = TextGray, fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("reg_first_name"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AthleticNeon,
                                    unfocusedBorderColor = CarbonBorder,
                                    focusedTextColor = TextWhite,
                                    unfocusedTextColor = TextWhite
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = regLastName,
                                onValueChange = { regLastName = it },
                                label = { Text("Apellido", color = TextGray, fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("reg_last_name"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AthleticNeon,
                                    unfocusedBorderColor = CarbonBorder,
                                    focusedTextColor = TextWhite,
                                    unfocusedTextColor = TextWhite
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Email
                        OutlinedTextField(
                            value = regEmail,
                            onValueChange = { regEmail = it },
                            label = { Text("Correo Electrónico (Registrar)", color = TextGray) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("reg_email"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = RadiantYellow) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AthleticNeon,
                                unfocusedBorderColor = CarbonBorder,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Birthday Field with age logic verification
                        OutlinedTextField(
                            value = regBirthDay,
                            onValueChange = { regBirthDay = it },
                            label = { Text("Fecha Nacimiento (AAAA-MM-DD)", color = TextGray) },
                            placeholder = { Text("Ej: 1995-10-12", color = TextGray.copy(alpha = 0.5f)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("reg_birthday"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = RadiantYellow) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AthleticNeon,
                                unfocusedBorderColor = CarbonBorder,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Phone Number
                        OutlinedTextField(
                            value = regPhone,
                            onValueChange = { regPhone = it },
                            label = { Text("Teléfono de Contacto", color = TextGray) },
                            placeholder = { Text("Ej: +584121234567", color = TextGray.copy(alpha = 0.5f)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("reg_phone"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = RadiantYellow) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AthleticNeon,
                                unfocusedBorderColor = CarbonBorder,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Country Dropdown Selector
                        var showCountrySelect by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = regCountry,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("País", color = TextGray) },
                                modifier = Modifier.fillMaxWidth().clickable { showCountrySelect = true },
                                trailingIcon = {
                                    IconButton(onClick = { showCountrySelect = true }) {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = AthleticNeon)
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AthleticNeon,
                                    unfocusedBorderColor = CarbonBorder,
                                    focusedTextColor = TextWhite,
                                    unfocusedTextColor = TextWhite
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            DropdownMenu(
                                expanded = showCountrySelect,
                                onDismissRequest = { showCountrySelect = false },
                                modifier = Modifier.fillMaxWidth(0.8f).background(CarbonSurface)
                            ) {
                                countries.forEach { c ->
                                    DropdownMenuItem(
                                        text = { Text(c, color = TextWhite) },
                                        onClick = {
                                            regCountry = c
                                            showCountrySelect = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Moneda / Currency Dropdown Selector
                        var showCurrencySelect by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = regCurrency,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Selecciona Divisa Principal", color = TextGray) },
                                modifier = Modifier.fillMaxWidth().clickable { showCurrencySelect = true },
                                trailingIcon = {
                                    IconButton(onClick = { showCurrencySelect = true }) {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = AthleticNeon)
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AthleticNeon,
                                    unfocusedBorderColor = CarbonBorder,
                                    focusedTextColor = TextWhite,
                                    unfocusedTextColor = TextWhite
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            DropdownMenu(
                                expanded = showCurrencySelect,
                                onDismissRequest = { showCurrencySelect = false },
                                modifier = Modifier.fillMaxWidth(0.8f).background(CarbonSurface)
                            ) {
                                currencies.forEach { cur ->
                                    DropdownMenuItem(
                                        text = { Text(cur, color = TextWhite) },
                                        onClick = {
                                            regCurrency = cur
                                            showCurrencySelect = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Register submit button (verify 18+ and trigger code)
                        Button(
                            onClick = {
                                // Validation of inputs
                                if (regName.isBlank() || regLastName.isBlank() || regEmail.isBlank() ||
                                    regPhone.isBlank() || regBirthDay.isBlank()
                                ) {
                                    Toast.makeText(context, "Por favor llena todos los campos.", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }

                                // 18+ verification logic
                                val isOver18 = try {
                                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                                    sdf.isLenient = false
                                    val birthDate = sdf.parse(regBirthDay)
                                    if (birthDate == null) {
                                        false
                                    } else {
                                        val calBirth = Calendar.getInstance().apply { time = birthDate }
                                        val cal18Ago = Calendar.getInstance().apply {
                                            add(Calendar.YEAR, -18)
                                        }
                                        calBirth.before(cal18Ago)
                                    }
                                } catch (e: Exception) {
                                    null
                                }

                                if (isOver18 == null) {
                                    Toast.makeText(context, "Formato de fecha inválido. Usa AAAA-MM-DD", Toast.LENGTH_LONG).show()
                                    return@Button
                                }

                                if (!isOver18) {
                                    Toast.makeText(context, "⚠️ Registro denegado: Debes ser mayor de edad (+18) para poder registrarte.", Toast.LENGTH_LONG).show()
                                    return@Button
                                }

                                // Trigger simulated Verification Code OTP
                                val randomOtp = (100000..999999).random().toString()
                                generatedOtpCode = randomOtp
                                showOtpDialog = true

                                // Simulate OTP arrival via toast/alert
                                Toast.makeText(
                                    context,
                                    "✨ CÓDIGO DE SEGURIDAD ENVIADO a $regEmail y $regPhone!\nCódigo: $randomOtp",
                                    Toast.LENGTH_LONG
                                ).show()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("register_submit_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = AthleticNeon, contentColor = CarbonBackground),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Registrarse y Recibir Código", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Link back to Login
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("¿Ya tienes una cuenta registrada? ", color = TextGray, fontSize = 13.sp)
                            Text(
                                text = "Inicia sesión",
                                color = AthleticNeon,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .clickable { isRegisterMode = false }
                                    .testTag("back_to_login_link")
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
        }

        // --- PASSWORD RECOVERY DIALOG ("OLVIDÓ CONTRASEÑA") ---
        if (showForgotPasswordDialog) {
            AlertDialog(
                onDismissRequest = { showForgotPasswordDialog = false },
                containerColor = CarbonSurface,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.LockReset, contentDescription = null, tint = AthleticNeon)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Recuperar Contraseña", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column {
                        Text(
                            "Ingresa tu correo para recibir un enlace seguro de restauración.",
                            color = TextGray,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        OutlinedTextField(
                            value = forgotEmail,
                            onValueChange = { forgotEmail = it },
                            label = { Text("Correo Electrónico", color = TextGray) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("forgot_email_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AthleticNeon,
                                unfocusedBorderColor = CarbonBorder,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (forgotEmail.isBlank()) {
                                Toast.makeText(context, "Por favor introduce tu correo.", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(
                                    context,
                                    "📧 Enlace de restauración enviado con éxito a: $forgotEmail",
                                    Toast.LENGTH_LONG
                                ).show()
                                showForgotPasswordDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AthleticNeon, contentColor = CarbonBackground)
                    ) {
                        Text("Enviar Enlace", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showForgotPasswordDialog = false }) {
                        Text("Cancelar", color = NeonCoral)
                    }
                }
            )
        }

        // --- GOOGLE SSO GOOGLE SHEET DIALOG SIMULATOR ---
        if (showGoogleSsoSheet) {
            AlertDialog(
                onDismissRequest = { showGoogleSsoSheet = false },
                containerColor = CarbonSurface,
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.AccountBox, contentDescription = null, tint = AthleticNeon)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Google Smart Lock", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Elige una cuenta de Google para iniciar sesión en BetArena de forma instantánea:",
                            color = TextGray,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // Google account mock choice 1
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.loginUser("vantoniomolina@gmail.com") { success ->
                                        if (success) {
                                            Toast.makeText(context, "Sesión Iniciada como Víctor Molina", Toast.LENGTH_LONG).show()
                                            showGoogleSsoSheet = false
                                        }
                                    }
                                }
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = CarbonBorder),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(36.dp).clip(CircleShape).background(AthleticNeon),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("VM", color = CarbonBackground, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Víctor Molina", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("vantoniomolina@gmail.com", color = TextGray, fontSize = 11.sp)
                                }
                            }
                        }

                        // Google account mock choice 2
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.loginUser("invitado@betarena.com") { success ->
                                        if (success) {
                                            Toast.makeText(context, "Sesión Iniciada con Éxito", Toast.LENGTH_LONG).show()
                                            showGoogleSsoSheet = false
                                        }
                                    }
                                }
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = CarbonBorder),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(36.dp).clip(CircleShape).background(RadiantYellow),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("IN", color = CarbonBackground, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Invitado Express", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("invitado@betarena.com", color = TextGray, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showGoogleSsoSheet = false }) {
                        Text("Cancelar", color = NeonCoral)
                    }
                }
            )
        }

        // --- OTP SECURITY CODE DIALOG ---
        if (showOtpDialog) {
            AlertDialog(
                onDismissRequest = {}, // Lock dismiss to force OTP verification
                containerColor = CarbonSurface,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Shield, contentDescription = null, tint = AthleticNeon)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Verificación Segura", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column {
                        Text(
                            "Hemos enviado un código a tu correo/teléfono. Introdúcelo a continuación para confirmar tu registro.",
                            color = TextGray,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        OutlinedTextField(
                            value = enteredOtpCode,
                            onValueChange = { enteredOtpCode = it },
                            label = { Text("Código de 6 dígitos", color = TextGray) },
                            singleLine = true,
                            placeholder = { Text("Ej: $generatedOtpCode", color = TextGray.copy(alpha = 0.5f)) },
                            modifier = Modifier.fillMaxWidth().testTag("otp_code_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AthleticNeon,
                                unfocusedBorderColor = CarbonBorder,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        Text(
                            text = "Tip flotante: Código generado es $generatedOtpCode",
                            color = RadiantYellow,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (enteredOtpCode.trim() == generatedOtpCode.trim()) {
                                // Save registered profile completely and switch to Dashboard!
                                val fullName = "${regName.trim()} ${regLastName.trim()}"
                                viewModel.registerUserCompleto(
                                    name = fullName,
                                    email = regEmail.trim(),
                                    birthday = regBirthDay.trim(),
                                    country = regCountry.trim(),
                                    phone = regPhone.trim(),
                                    currency = regCurrency.trim()
                                ) { success ->
                                    if (success) {
                                        Toast.makeText(context, "¡Verificado! Registro completado y sesión iniciada.", Toast.LENGTH_LONG).show()
                                        showOtpDialog = false
                                        isRegisterMode = false
                                    }
                                }
                            } else {
                                Toast.makeText(context, "⚠️ Código inválido. Por favor intenta de nuevo.", Toast.LENGTH_LONG).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AthleticNeon, contentColor = CarbonBackground)
                    ) {
                        Text("Confirmar Código", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { 
                        showOtpDialog = false
                        enteredOtpCode = "" 
                    }) {
                        Text("Cancelar", color = NeonCoral)
                    }
                }
            )
        }
    }
}
