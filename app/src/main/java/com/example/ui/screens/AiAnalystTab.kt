package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.BetViewModel

@Composable
fun AiAnalystTab(
    viewModel: BetViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val wallet by viewModel.walletState.collectAsState()
    val aiThoughts by viewModel.aiAnalysis.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()

    var userQueryText by remember { mutableStateOf("") }
    val topicId = "GENERAL_AI_ANALYST"
    val analyzing = isAnalyzing[topicId] == true
    val analystResponse = aiThoughts[topicId] ?: ""

    // Payment confirmation dialog states
    var showPaymentConfirmDialog by remember { mutableStateOf(false) }
    var pendingPromptToProcess by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Text(
            text = "ASESOR COGNITIVO GEMINI IA",
            color = RadiantYellow,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.padding(vertical = 14.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(1.dp, CarbonBorder),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = AthleticNeon, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Pregúntale a BetBot", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "BetBot es un modelo de IA avanzado que analiza estadísticas de xG, variables meteorológicas, rendimiento histórico y pedigrí de competición. Cada consulta inteligente tiene un costo fijo según tu divisa activa.",
                            color = TextGray,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // Quick analysis suggestions
            item {
                Text(text = "OPCIONES DE ANÁLISIS DE LA IA", color = TextGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val prompt1 = "Dame 3 consejos clave para analizar el rendimiento de un caballo basándome en su jinete y velocidad."
                    val prompt2 = "¿Qué importancia tiene la posesión en el fútbol europeo y cómo afecta las cuotas de apuestas en vivo?"
                    
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CarbonSurface)
                            .clickable {
                                userQueryText = prompt1
                                pendingPromptToProcess = prompt1
                                showPaymentConfirmDialog = true
                            }
                            .padding(10.dp)
                    ) {
                        Text(text = "Análisis de Pedigrí y Jinete", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CarbonSurface)
                            .clickable {
                                userQueryText = prompt2
                                pendingPromptToProcess = prompt2
                                showPaymentConfirmDialog = true
                            }
                            .padding(10.dp)
                    ) {
                        Text(text = "Posesión vs Cuota Live", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                    }
                }
            }

            // Analysis outcomes
            item {
                if (analyzing) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                        border = BorderStroke(1.dp, CarbonBorder),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = AthleticNeon)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(text = "BetBot analizando estadísticas con Gemini...", color = TextGray, fontSize = 12.sp)
                            }
                        }
                    }
                } else if (analystResponse.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                        border = BorderStroke(1.dp, CarbonBorder),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = AthleticNeon, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Análisis Resultante:", color = AthleticNeon, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = analystResponse,
                                color = TextWhite,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Escribe tu consulta o selecciona un tema de arriba para iniciar la auditoría inteligente.",
                            color = TextGray,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Input bottom bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = userQueryText,
                onValueChange = { userQueryText = it },
                placeholder = { Text("Pregúntale a Gemini sobre estadísticas...", color = TextGray, fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_custom_query_input"),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (userQueryText.isNotBlank()) {
                        pendingPromptToProcess = userQueryText
                        showPaymentConfirmDialog = true
                    }
                }),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = CarbonSurface,
                    unfocusedContainerColor = CarbonSurface,
                    focusedIndicatorColor = AthleticNeon,
                    unfocusedIndicatorColor = CarbonBorder,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                shape = RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (userQueryText.isNotBlank()) {
                        pendingPromptToProcess = userQueryText
                        showPaymentConfirmDialog = true
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(AthleticNeon)
                    .testTag("ai_send_query_button"),
                colors = IconButtonDefaults.iconButtonColors(contentColor = CarbonBackground)
            ) {
                Icon(imageVector = Icons.Default.Send, contentDescription = "Enviar", modifier = Modifier.size(20.dp))
            }
        }
    }

    if (showPaymentConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showPaymentConfirmDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Paid, contentDescription = null, tint = RadiantYellow, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Confirmar Consulta Inteligente",
                        color = TextWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Text(
                    text = "Esta consulta inteligente ejecutará un análisis con el asistente Gemini IA.\n\nCosto del servicio: ${viewModel.getAiPredictionCostString(wallet.selectedCurrency)}\n\n¿Deseas descontar este monto de tu saldo en ${wallet.selectedCurrency}?",
                    color = TextGray,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPaymentConfirmDialog = false
                        viewModel.obtainAiAdviceWithPayment(
                            eventId = topicId,
                            detailPrompt = pendingPromptToProcess,
                            onInsufficientBalance = {
                                Toast.makeText(context, "Saldo insuficiente para pagar esta predicción con IA.", Toast.LENGTH_LONG).show()
                            },
                            onPaymentSuccess = {
                                Toast.makeText(context, "Pago de consulta de IA debitado con éxito.", Toast.LENGTH_SHORT).show()
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AthleticNeon)
                ) {
                    Text("Pagar y Analizar", color = CarbonBackground, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPaymentConfirmDialog = false }) {
                    Text("Cancelar", color = TextGray)
                }
            },
            containerColor = CarbonSurface
        )
    }
}
