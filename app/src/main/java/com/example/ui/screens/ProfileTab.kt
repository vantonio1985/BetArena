package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.BetViewModel
import kotlinx.coroutines.launch

fun formatCurrencyAmount(currency: String, value: Double): String {
    return try {
        when (currency) {
            "VES" -> "Bs. " + String.format(java.util.Locale.US, "%,.2f", value)
            "USD" -> "$" + String.format(java.util.Locale.US, "%,.2f", value)
            "EUR" -> "€" + String.format(java.util.Locale.US, "%,.2f", value)
            "BTC" -> "₿" + String.format(java.util.Locale.US, "%.5f", value)
            "ETH" -> "Ξ" + String.format(java.util.Locale.US, "%.4f", value)
            else -> "$" + String.format(java.util.Locale.US, "%,.2f", value)
        }
    } catch (e: Exception) {
        "$currency " + String.format(java.util.Locale.US, "%.2f", value)
    }
}

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProfileTab(
    viewModel: BetViewModel,
    modifier: Modifier = Modifier
) {
    val wallet by viewModel.walletState.collectAsState()
    val context = LocalContext.current
    var promoCodeInput by remember { mutableStateOf("") }
    
    // User Registration Dialog State
    var showRegisterDialog by remember { mutableStateOf(false) }
    var regName by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regMembership by remember { mutableStateOf("") }
    
    // Deposit Multi-divisa state
    var showDepositDialog by remember { mutableStateOf(false) }
    var depositCurrency by remember { mutableStateOf("USD") }
    var depositAmountInput by remember { mutableStateOf("100") }
    
    // Support Chat inside profile screen
    val messages by viewModel.supportMessages.collectAsState()
    val isTyping by viewModel.isSupportTyping.collectAsState()
    val chatListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var supportTextInput by remember { mutableStateOf("") }
    var isChatExpanded by remember { mutableStateOf(false) }

    // Scroll chat to end
    LaunchedEffect(messages.size, isTyping) {
        if (messages.isNotEmpty() && isChatExpanded) {
            chatListState.animateScrollToItem(messages.size - 1)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // --- 1. USER PROFILE HEADER ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(CarbonSurface, CarbonBackground)
                        )
                    )
                    .border(1.dp, CarbonBorder, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Profile Avatar with Neon Golden Ring
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(AthleticNeon, RadiantYellow)
                                )
                            )
                            .padding(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(CarbonBackground),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "VM",
                                color = AthleticNeon,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = wallet.username,
                                color = TextWhite,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            // Gold/VIP Tag
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(RadiantYellow.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = wallet.membershipTier,
                                    color = RadiantYellow,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = wallet.email,
                            color = TextGray,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = TextGray,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Miembro desde: ${wallet.registrationDate}",
                                color = TextGray,
                                fontSize = 11.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    regName = ""
                                    regEmail = ""
                                    regMembership = ""
                                    showRegisterDialog = true
                                },
                                modifier = Modifier.height(30.dp).testTag("register_different_user_btn"),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                border = BorderStroke(1.dp, AthleticNeon.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AthleticNeon),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Icon(imageVector = Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Registrar Otro", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    viewModel.logoutUser {
                                        Toast.makeText(context, "Sesión Cerrada con Éxito", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.height(30.dp).testTag("logout_btn"),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCoral, contentColor = Color.White),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Icon(imageVector = Icons.Default.ExitToApp, contentDescription = null, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Cerrar Sesión", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // --- 2. THE WALLET & STATS PANEL ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                border = BorderStroke(1.dp, CarbonBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "MI BILLETERA ARENA MULTI-DIVISA",
                        color = RadiantYellow,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Currency Toggle selector chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            Triple("USD", "$", "USD"),
                            Triple("VES", "Bs.", "VES"),
                            Triple("EUR", "€", "EUR"),
                            Triple("BTC", "₿", "BTC"),
                            Triple("ETH", "Ξ", "ETH")
                        ).forEach { (curr, label, tag) ->
                            val isSel = wallet.selectedCurrency == curr
                            Box(
                                modifier = Modifier
                                    .weight(1.5f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) AthleticNeon else CarbonBackground)
                                    .border(1.dp, if (isSel) AthleticNeon else CarbonBorder, RoundedCornerShape(8.dp))
                                    .clickable {
                                        viewModel.switchWalletCurrency(curr)
                                        Toast.makeText(context, "Divisa activa: $curr", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = label,
                                        color = if (isSel) CarbonBackground else TextWhite,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = curr,
                                        color = if (isSel) CarbonBackground else TextGray,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(AthleticNeon)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Saldo Activo (${wallet.selectedCurrency})",
                                    color = TextGray,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatCurrencyAmount(wallet.selectedCurrency, wallet.balance),
                                color = TextWhite,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        // Deposit/Reload Button inside local view opens Dialog
                        Button(
                            onClick = {
                                depositCurrency = wallet.selectedCurrency
                                depositAmountInput = when (wallet.selectedCurrency) {
                                    "USD" -> "100"
                                    "VES" -> "5000"
                                    "EUR" -> "100"
                                    "BTC" -> "0.002"
                                    "ETH" -> "0.05"
                                    else -> "100"
                                }
                                showDepositDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AthleticNeon),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("action_recharge_wallet")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddCircleOutline,
                                contentDescription = null,
                                tint = CarbonBackground,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Depositar", color = CarbonBackground, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = CarbonBorder)

                    // Show connected balances preview
                    Text(
                        "MIS DIVISAS CONECTADAS:",
                        color = TextGray,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            Triple("USD", "$", wallet.balanceUSD),
                            Triple("VES", "Bs", wallet.balanceVES),
                            Triple("EUR", "€", wallet.balanceEUR),
                            Triple("BTC", "₿", wallet.balanceBTC),
                            Triple("ETH", "Ξ", wallet.balanceETH)
                        ).forEach { (curr, symbol, bal) ->
                            val isSel = wallet.selectedCurrency == curr
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) CarbonBackground else Color.Transparent)
                                    .border(1.dp, if (isSel) AthleticNeon.copy(alpha = 0.3f) else Color.Transparent, RoundedCornerShape(8.dp))
                                    .padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = curr,
                                    color = if (isSel) AthleticNeon else TextGray,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                val formattedBal = try {
                                    if (curr == "BTC" || curr == "ETH") {
                                        String.format(java.util.Locale.US, if (curr == "BTC") "%.4f" else "%.3f", bal)
                                    } else {
                                        String.format(java.util.Locale.US, "%.0f", bal)
                                    }
                                } catch (e: java.lang.Exception) {
                                    bal.toString()
                                }

                                Text(
                                    text = formattedBal,
                                    color = if (isSel) TextWhite else TextWhite.copy(alpha = 0.7f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = CarbonBorder)

                    // User Betting stats
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Apuestas", color = TextGray, fontSize = 11.sp)
                            Text("${wallet.totalBetsCount}", color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Promocode Activo", color = TextGray, fontSize = 11.sp)
                            Text(
                                text = if (wallet.activePromoApplied.isEmpty()) "Ninguno" else wallet.activePromoApplied,
                                color = if (wallet.activePromoApplied.isEmpty()) TextGray else AthleticNeon,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Promo Code Entry
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = promoCodeInput,
                            onValueChange = { promoCodeInput = it },
                            placeholder = { Text("Código de Cupón (Ej: IA_SPECIAL)", fontSize = 11.sp, color = TextGray) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite,
                                focusedContainerColor = CarbonBackground,
                                unfocusedContainerColor = CarbonBackground,
                                focusedBorderColor = RadiantYellow,
                                unfocusedBorderColor = CarbonBorder
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("promo_code_input")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (promoCodeInput.isNotBlank()) {
                                    viewModel.applyPromoCode(
                                        code = promoCodeInput,
                                        onSuccess = { msg ->
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                            promoCodeInput = ""
                                        },
                                        onError = { err ->
                                            Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CarbonBorder),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Text("Canjear", fontSize = 12.sp, color = TextWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // --- 3. MONEY BACK SPECIAL (CASHBACK) ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                border = BorderStroke(1.dp, CarbonBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Percent,
                                contentDescription = null,
                                tint = NeonCoral,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "MONEY BACK SPECIAL (CASHBACK)",
                                color = NeonCoral,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }

                        // Hot Indicator
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(NeonCoral.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "15% RETORNO",
                                color = NeonCoral,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Garantía de reembolso de BetArena: Retorna un 15% de todas tus jugadas no ganadoras para reclamarlo de vuelta como saldo real en cualquier momento.",
                        color = TextGray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Saldo Acumulado en Bolsa",
                                color = TextGray,
                                fontSize = 11.sp
                            )
                            val formattedAccCash = try {
                                String.format(java.util.Locale.US, "%.2f", wallet.accumulatedCashback)
                            } catch (e: Exception) {
                                wallet.accumulatedCashback.toString()
                            }
                            Text(
                                text = "$" + formattedAccCash,
                                color = AthleticNeon,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = {
                                viewModel.redeemCashback(
                                    onSuccess = { amount ->
                                        val formattedAmount = try {
                                            String.format(java.util.Locale.US, "%.2f", amount)
                                        } catch (e: Exception) {
                                            amount.toString()
                                        }
                                        Toast.makeText(context, "¡Reembolso procesado de $$formattedAmount!", Toast.LENGTH_LONG).show()
                                    },
                                    onError = { err ->
                                        Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                    }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCoral),
                            shape = RoundedCornerShape(8.dp),
                            enabled = wallet.accumulatedCashback > 0.0,
                            modifier = Modifier.testTag("claim_cashback_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CurrencyExchange,
                                contentDescription = null,
                                tint = CarbonBackground,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reclama Cash", color = CarbonBackground, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Histórico de Reembolsos Cobrados: $" + try {
                            String.format(java.util.Locale.US, "%.2f", wallet.totalCashbackClaimed)
                        } catch (e: Exception) {
                            wallet.totalCashbackClaimed.toString()
                        },
                        color = TextGray,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // --- 4. EXCLUSIVE BONUSES (BONOS DE BIENVENIDA & FIDELIDAD) ---
        item {
            Column(modifier = Modifier.padding(bottom = 16.dp)) {
                Text(
                    text = "BONOS Y CAMPAÑAS ACTIVAS",
                    color = RadiantYellow,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Welcome Bonus Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (!wallet.welcomeBonusClaimed) RadiantYellow else CarbonBorder
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(RadiantYellow.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CardGiftcard,
                                    contentDescription = null,
                                    tint = RadiantYellow,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Bono de Bienvenida",
                                    color = TextWhite,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Te regalamos $250.00 por unirte hoy",
                                    color = TextGray,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        if (!wallet.welcomeBonusClaimed) {
                            Button(
                                onClick = {
                                    viewModel.claimWelcomeBonus(
                                        onSuccess = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() },
                                        onError = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = RadiantYellow),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("welcome_bonus_button")
                            ) {
                                Text("Reclamar", color = CarbonBackground, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = AthleticNeon,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reclamado", color = AthleticNeon, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Loyalty Match Bonus Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (!wallet.loyaltyBonusClaimed) RadiantYellow.copy(alpha = 0.5f) else CarbonBorder
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(RadiantYellow.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stars,
                                    contentDescription = null,
                                    tint = RadiantYellow,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Duplicador de Fidelidad",
                                    color = TextWhite,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Añade $150.00 por apoyo continuo",
                                    color = TextGray,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        if (!wallet.loyaltyBonusClaimed) {
                            Button(
                                onClick = {
                                    viewModel.claimLoyaltyBonus(
                                        onSuccess = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() },
                                        onError = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = RadiantYellow),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("loyalty_bonus_button")
                            ) {
                                Text("Reclamar", color = CarbonBackground, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = AthleticNeon,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reclamado", color = AthleticNeon, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // --- 5. CHAT WITH AI AGENT MATEO (EXPANDABLE) ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                border = BorderStroke(1.dp, CarbonBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isChatExpanded = !isChatExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.SupportAgent,
                                contentDescription = null,
                                tint = AthleticNeon,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "SOPORTE Y SERVICIOS VIP EN VIVO",
                                    color = AthleticNeon,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "Canal de voz y técnico disponible las 24 hrs",
                                    color = TextGray,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        Icon(
                            imageVector = if (isChatExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = TextWhite
                        )
                    }

                    AnimatedVisibility(visible = isChatExpanded) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider(color = CarbonBorder)
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Soporte de Cuenta con Mateo",
                                    color = TextWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                TextButton(
                                    onClick = { viewModel.clearSupportChat() },
                                    colors = ButtonDefaults.textButtonColors(contentColor = NeonCoral)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Limpiar", fontSize = 11.sp)
                                }
                            }

                            // Quick queries shortcuts
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val queries = listOf(
                                    "Bono Especial?" to "¿Cómo obtengo más bonos en BetArena?",
                                    "¿Qué es Cashback?" to "Explícame cómo funciona el reembolso especial del 15%.",
                                    "Problema balance" to "Tengo una duda sobre cómo recargar saldo de mi cuenta corporativa."
                                )

                                queries.forEach { (label, fullQuery) ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(CarbonBackground)
                                            .border(1.dp, CarbonBorder, RoundedCornerShape(12.dp))
                                            .clickable {
                                                viewModel.sendSupportMessage(fullQuery)
                                            }
                                            .padding(horizontal = 6.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            color = RadiantYellow,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Chat Box Container
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CarbonBackground)
                                    .border(1.dp, CarbonBorder, RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                if (messages.isEmpty()) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text("No hay mensajes en este chat.", color = TextGray, fontSize = 11.sp)
                                    }
                                } else {
                                    LazyColumn(
                                        state = chatListState,
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(messages) { message ->
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalAlignment = if (message.isFromUser) Alignment.End else Alignment.Start
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(
                                                            RoundedCornerShape(
                                                                topStart = 12.dp,
                                                                topEnd = 12.dp,
                                                                bottomStart = if (message.isFromUser) 12.dp else 2.dp,
                                                                bottomEnd = if (message.isFromUser) 2.dp else 12.dp
                                                            )
                                                        )
                                                        .background(
                                                            if (message.isFromUser) RadiantYellow.copy(alpha = 0.2f) else CarbonSurface
                                                        )
                                                        .border(
                                                            width = 1.dp,
                                                            color = if (message.isFromUser) RadiantYellow.copy(alpha = 0.4f) else CarbonBorder,
                                                            shape = RoundedCornerShape(
                                                                topStart = 12.dp,
                                                                topEnd = 12.dp,
                                                                bottomStart = if (message.isFromUser) 12.dp else 2.dp,
                                                                bottomEnd = if (message.isFromUser) 2.dp else 12.dp
                                                            )
                                                        )
                                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                                ) {
                                                    Text(
                                                        text = message.text,
                                                        color = TextWhite,
                                                        fontSize = 11.sp
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = message.sender,
                                                    color = TextGray,
                                                    fontSize = 9.sp,
                                                    modifier = Modifier.padding(horizontal = 4.dp)
                                                )
                                            }
                                        }

                                        if (isTyping) {
                                            item {
                                                Row(
                                                    modifier = Modifier.padding(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        "Mateo está escribiendo...",
                                                        color = AthleticNeon,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Chat input
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = supportTextInput,
                                    onValueChange = { supportTextInput = it },
                                    placeholder = { Text("Escribe una consulta de soporte VIP...", fontSize = 11.sp, color = TextGray) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = TextWhite,
                                        unfocusedTextColor = TextWhite,
                                        focusedContainerColor = CarbonBackground,
                                        unfocusedContainerColor = CarbonBackground,
                                        focusedBorderColor = AthleticNeon,
                                        unfocusedBorderColor = CarbonBorder
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Send),
                                    keyboardActions = KeyboardActions(onSend = {
                                        if (supportTextInput.isNotBlank()) {
                                            viewModel.sendSupportMessage(supportTextInput)
                                            supportTextInput = ""
                                        }
                                    }),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        if (supportTextInput.isNotBlank()) {
                                            viewModel.sendSupportMessage(supportTextInput)
                                            supportTextInput = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AthleticNeon),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Default.Send, contentDescription = "Enviar", tint = CarbonBackground, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDepositDialog) {
        val minAllowed = when (depositCurrency) {
            "VES" -> 1000.0
            "USD" -> 1.0
            "EUR" -> 1.0
            "BTC" -> 0.00001
            "ETH" -> 0.001
            else -> 1.0
        }
        val formattedMinAllowed = formatCurrencyAmount(depositCurrency, minAllowed)

        AlertDialog(
            onDismissRequest = { showDepositDialog = false },
            title = {
                Text(
                    "DEPÓSITO MULTI-DIVISA",
                    color = RadiantYellow,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Selecciona la divisa y el monto que deseas depositar en tu billetera:",
                        color = TextWhite,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(RadiantYellow)
                        )
                        Text(
                            "Depósito mínimo requerido: $formattedMinAllowed",
                            color = RadiantYellow,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Currency Selector in Dialog
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            "USD" to "$",
                            "VES" to "Bs",
                            "EUR" to "€",
                            "BTC" to "₿",
                            "ETH" to "Ξ"
                        ).forEach { (curr, symbol) ->
                            val isSel = depositCurrency == curr
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) AthleticNeon else CarbonBackground)
                                    .border(1.dp, if (isSel) AthleticNeon else CarbonBorder, RoundedCornerShape(8.dp))
                                    .clickable {
                                        depositCurrency = curr
                                        // Set sensible default input based on currency
                                        depositAmountInput = when (curr) {
                                            "USD" -> "100"
                                            "VES" -> "5000"
                                            "EUR" -> "100"
                                            "BTC" -> "0.002"
                                            "ETH" -> "0.05"
                                            else -> "100"
                                        }
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(symbol, color = if (isSel) CarbonBackground else TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text(curr, color = if (isSel) CarbonBackground else TextGray, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Predefined Quick buttons
                    Text("Montos sugeridos:", color = TextGray, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val quickAmounts = when (depositCurrency) {
                            "USD" -> listOf("50", "100", "500", "1000")
                            "VES" -> listOf("1000", "5000", "20000", "50000")
                            "EUR" -> listOf("50", "100", "500", "1000")
                            "BTC" -> listOf("0.001", "0.005", "0.01", "0.05")
                            "ETH" -> listOf("0.02", "0.1", "0.5", "1.0")
                            else -> listOf("10", "50", "100", "500")
                        }
                        
                        quickAmounts.forEach { amt ->
                            val isSel = depositAmountInput == amt
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSel) RadiantYellow.copy(alpha = 0.2f) else CarbonBackground)
                                    .border(1.dp, if (isSel) RadiantYellow else CarbonBorder, RoundedCornerShape(6.dp))
                                    .clickable { depositAmountInput = amt }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(amt, color = if (isSel) RadiantYellow else TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Custom Edit text field
                    OutlinedTextField(
                        value = depositAmountInput,
                        onValueChange = { depositAmountInput = it },
                        label = { Text("Monto personalizado (Min: $formattedMinAllowed)", color = TextGray, fontSize = 11.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedBorderColor = AthleticNeon,
                            unfocusedBorderColor = CarbonBorder,
                            focusedContainerColor = CarbonBackground,
                            unfocusedContainerColor = CarbonBackground
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = depositAmountInput.toDoubleOrNull()
                        if (amt != null && amt >= minAllowed) {
                            viewModel.makeSpecificDeposit(depositCurrency, amt) {
                                val formatted = formatCurrencyAmount(depositCurrency, amt)
                                Toast.makeText(context, "¡Depósito exitoso de $formatted!", Toast.LENGTH_LONG).show()
                                showDepositDialog = false
                            }
                        } else {
                            if (amt == null) {
                                Toast.makeText(context, "Por favor ingrese un monto válido", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(
                                    context,
                                    "El monto mínimo de depósito en $depositCurrency es $formattedMinAllowed",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AthleticNeon)
                ) {
                    Text("Confirmar Depósito", color = CarbonBackground, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDepositDialog = false }) {
                    Text("Cancelar", color = TextGray)
                }
            },
            containerColor = CarbonSurface
        )
    }

    if (showRegisterDialog) {
        AlertDialog(
            onDismissRequest = { showRegisterDialog = false },
            title = {
                Text(
                    text = "Registro de Usuario",
                    color = RadiantYellow,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Ingrese los datos del nuevo usuario a registrar. Los campos se muestran totalmente vacíos para evitar pre-cargar sus credenciales personales anteriores.",
                        color = TextGray,
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = regName,
                        onValueChange = { regName = it },
                        label = { Text("Nombre Completo", color = TextGray, fontSize = 11.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedBorderColor = AthleticNeon,
                            unfocusedBorderColor = CarbonBorder,
                            focusedContainerColor = CarbonBackground,
                            unfocusedContainerColor = CarbonBackground
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = regEmail,
                        onValueChange = { regEmail = it },
                        label = { Text("Email", color = TextGray, fontSize = 11.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedBorderColor = AthleticNeon,
                            unfocusedBorderColor = CarbonBorder,
                            focusedContainerColor = CarbonBackground,
                            unfocusedContainerColor = CarbonBackground
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = regMembership,
                        onValueChange = { regMembership = it },
                        label = { Text("Membresía (Ej: Socio Estándar)", color = TextGray, fontSize = 11.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedBorderColor = AthleticNeon,
                            unfocusedBorderColor = CarbonBorder,
                            focusedContainerColor = CarbonBackground,
                            unfocusedContainerColor = CarbonBackground
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (regName.isNotBlank() && regEmail.isNotBlank() && regMembership.isNotBlank()) {
                            viewModel.registerUserProfile(
                                name = regName,
                                email = regEmail,
                                membership = regMembership
                            ) {
                                Toast.makeText(context, "¡Usuario registrado y activado con éxito!", Toast.LENGTH_SHORT).show()
                                showRegisterDialog = false
                            }
                        } else {
                            Toast.makeText(context, "Por favor complete todos los campos.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AthleticNeon)
                ) {
                    Text("Registrar", color = CarbonBackground, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRegisterDialog = false }) {
                    Text("Cancelar", color = TextGray)
                }
            },
            containerColor = CarbonSurface
        )
    }
}
