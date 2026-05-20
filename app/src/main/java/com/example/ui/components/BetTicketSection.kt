package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.BetTicketDraft

@Composable
fun BetTicketSection(
    draft: BetTicketDraft?,
    userBalance: Double,
    onCancel: () -> Unit,
    onConfirm: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var stakeText by remember(draft) { mutableStateOf("10.0") }
    val stakeVal = stakeText.toDoubleOrNull() ?: 0.0
    val potentialReturn = if (draft != null) stakeVal * draft.odds else 0.0

    AnimatedVisibility(
        visible = draft != null,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        if (draft != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CarbonBorder, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .navigationBarsPadding()
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.AttachMoney, contentDescription = "Cupón", tint = AthleticNeon)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "CUPÓN DE APUESTA",
                                color = TextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                letterSpacing = 1.sp
                            )
                        }
                        IconButton(onClick = onCancel, modifier = Modifier.testTag("cancel_bet_button")) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar", tint = TextGray)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Selection Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(CarbonSurfaceVariant)
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = draft.eventTitle,
                                color = TextGray,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Tu pronóstico: ${draft.selection}",
                                    color = TextWhite,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Cuota: x" + String.format("%.2f", draft.odds),
                                    color = RadiantYellow,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Stake settings
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextField(
                            value = stakeText,
                            onValueChange = { stakeText = it },
                            label = { Text("Monto a Apostar ($)", color = TextGray, fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stake_input")
                                .height(56.dp),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = CarbonSurfaceVariant,
                                unfocusedContainerColor = CarbonSurfaceVariant,
                                focusedIndicatorColor = AthleticNeon,
                                unfocusedIndicatorColor = CarbonBorder,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            )
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CarbonSurfaceVariant),
                            modifier = Modifier
                                .height(56.dp)
                                .width(120.dp),
                            border = BorderStroke(1.dp, CarbonBorder)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "Retorno Estimado", color = TextGray, fontSize = 10.sp)
                                Text(
                                    text = "$" + String.format("%.2f", potentialReturn),
                                    color = AthleticNeon,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Quick buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(10.0, 50.0, 100.0, 200.0).forEach { amt ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(CarbonSurfaceVariant)
                                    .clickable { stakeText = amt.toString() }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "$$amt", color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Submit
                    val hasFunds = userBalance >= stakeVal
                    val errorMsg = if (!hasFunds) "Saldo Insuficiente" else "Realizar Apuesta de $${String.format("%.2f", stakeVal)}"

                    Button(
                        onClick = { onConfirm(stakeVal) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("submit_bet_button"),
                        enabled = stakeVal > 0 && hasFunds,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AthleticNeon,
                            contentColor = CarbonBackground,
                            disabledContainerColor = CarbonBorder,
                            disabledContentColor = TextGray
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = errorMsg.uppercase(),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
