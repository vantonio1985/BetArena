package com.example.ui.screens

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
    val aiThoughts by viewModel.aiAnalysis.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()

    var userQueryText by remember { mutableStateOf("") }
    val topicId = "GENERAL_AI_ANALYST"
    val analyzing = isAnalyzing[topicId] == true
    val analystResponse = aiThoughts[topicId] ?: ""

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
                            text = "BetBot es un modelo avanzado entrenado para auditar estadísticas de juego xG, goles históricos y pedigrí de carreras.",
                            color = TextGray,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // Quick analysis suggestions
            item {
                Text(text = "OPCIONES DE ANÁLISIS RÁPIDO", color = TextGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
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
                                viewModel.obtainAiAdvice(topicId, prompt1)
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
                                viewModel.obtainAiAdvice(topicId, prompt2)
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
                                Text(text = "BetBot analizando estadísticas en tiempo real...", color = TextGray, fontSize = 12.sp)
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
                        viewModel.obtainAiAdvice(topicId, userQueryText)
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
                        viewModel.obtainAiAdvice(topicId, userQueryText)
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
}
