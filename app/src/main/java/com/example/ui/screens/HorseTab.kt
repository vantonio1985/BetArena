package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HorseRunner
import com.example.model.RaceEvent
import com.example.ui.components.HorseDetailsDialog
import com.example.ui.components.HorseBetSelectionDialog
import com.example.ui.theme.*
import com.example.ui.viewmodel.BetViewModel

@Composable
fun HorseTab(
    viewModel: BetViewModel,
    modifier: Modifier = Modifier
) {
    val races by viewModel.raceEvents.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
    val aiThoughts by viewModel.aiAnalysis.collectAsState()

    var activeDetailsRunner by remember { mutableStateOf<HorseRunner?>(null) }
    var activeAiRaceAdvice by remember { mutableStateOf<RaceEvent?>(null) }
    var activeBetSelectionRace by remember { mutableStateOf<RaceEvent?>(null) }

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Text(
            text = "CARRERAS DE CABALLOS EN VIVO",
            color = RadiantYellow,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.padding(vertical = 14.dp)
        )

        if (races.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "No hay eventos hípicos programados", color = TextGray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(races, key = { it.id }) { race ->
                    RaceEventCard(
                        race = race,
                        onBetOnHorse = { runner ->
                            activeBetSelectionRace = race
                        },
                        onOpenHorseStats = { runner ->
                            activeDetailsRunner = runner
                        },
                        onStartRace = {
                            viewModel.startRaceSim(race.id)
                        },
                        onRestartRace = {
                            viewModel.restartRaceSim(race.id)
                        },
                        onAskAi = {
                            activeAiRaceAdvice = race
                            val runListText = race.runners.joinToString("; ") { h ->
                                "Nombre: ${h.name}, Puerta: ${h.gateNumber}, Jinete: ${h.jockeyName}, " +
                                        "Forma reciente: ${h.formHistory}, Probabilidad: ${h.winProbability}%, Cuotas: x${h.odds}"
                            }
                            val prompt = "Evalúa científicamente la forma reciente y la cuota de los siguientes caballos para " +
                                    "la carrera ${race.name} de longitud ${race.lengthMeters} metros: $runListText. " +
                                    "Elige el candidato ganador idóneo explicando los factores clave como la forma hípica."
                            viewModel.obtainAiAdvice(race.id, prompt)
                        }
                    )
                }
            }
        }
    }

    // Horse detailed specifications modal
    activeDetailsRunner?.let { runner ->
        HorseDetailsDialog(runner = runner, onDismiss = { activeDetailsRunner = null })
    }

    activeBetSelectionRace?.let { race ->
        HorseBetSelectionDialog(
            race = race,
            onDismiss = { activeBetSelectionRace = null },
            onConfirmBet = { selection, odds ->
                viewModel.draftCustomHorseBet(race, selection, odds)
                activeBetSelectionRace = null
            }
        )
    }

    // AI Race expert feedback modal
    activeAiRaceAdvice?.let { race ->
        val analyzing = isAnalyzing[race.id] == true
        val text = aiThoughts[race.id] ?: ""

        AlertDialog(
            onDismissRequest = { activeAiRaceAdvice = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = AthleticNeon, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pronóstico Experto IA Hípica", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp)) {
                    if (analyzing) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = AthleticNeon)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Analizando pedigrís y condición del terreno...", color = TextGray, fontSize = 12.sp)
                            }
                        }
                    } else {
                        LazyColumn {
                            item {
                                Text(text = text, color = TextWhite, fontSize = 13.sp, lineHeight = 18.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { activeAiRaceAdvice = null }) {
                    Text("Clement", color = AthleticNeon)
                }
            },
            containerColor = CarbonSurface,
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
fun RaceEventCard(
    race: RaceEvent,
    onBetOnHorse: (HorseRunner) -> Unit,
    onOpenHorseStats: (HorseRunner) -> Unit,
    onStartRace: () -> Unit,
    onRestartRace: () -> Unit,
    onAskAi: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CarbonBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Race Location, Track and Length
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(text = race.name, color = TextWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(text = "${race.location} • ${race.lengthMeters}m", color = TextGray, fontSize = 11.sp)
                }

                if (race.status == "LIVE") {
                    Box(
                        modifier = Modifier
                            .background(NeonCoral.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = "CARRERA EN VIVO", color = NeonCoral, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                } else if (race.status == "FINISHED") {
                    Box(
                        modifier = Modifier
                            .background(CarbonBorder, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = "FINALIZADA", color = TextGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .background(RadiantBlue.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = "APUESTAS ABIERTAS", color = RadiantBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Condición de pista: ${race.trackCondition}",
                    color = AthleticNeon,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Divider(color = CarbonBorder, modifier = Modifier.padding(vertical = 12.dp))

            // Action section to simulate
            if (race.status == "UPCOMING") {
                Button(
                    onClick = onStartRace,
                    modifier = Modifier.fillMaxWidth().height(38.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RadiantBlue, contentColor = TextWhite),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("¡Iniciar Simulación de Carrera!", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            } else if (race.status == "FINISHED") {
                Button(
                    onClick = onRestartRace,
                    modifier = Modifier.fillMaxWidth().height(38.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CarbonSurfaceVariant, contentColor = TextWhite),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, CarbonBorder)
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reiniciar y Volver a Correr", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Live track visual simulator
            if (race.status == "LIVE") {
                Text(
                    text = "PREVISUALIZACIÓN DE LA PISTA (RECTA FINAL)",
                    color = TextGray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CarbonBackground)
                        .border(1.dp, CarbonBorder)
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    race.runners.sortedByDescending { it.distanceProgress }.forEachIndexed { index, runner ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Horse Circle Number
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .background(
                                        when (index) {
                                            0 -> RadiantYellow
                                            1 -> TextWhite
                                            2 -> RadiantBlue
                                            else -> CarbonSurfaceVariant
                                        }, CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${runner.gateNumber}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CarbonBackground
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = runner.name,
                                color = TextWhite,
                                fontSize = 11.sp,
                                modifier = Modifier.width(80.dp),
                                maxLines = 1
                            )

                            // Track Line
                            val pct = (runner.distanceProgress / race.lengthMeters).toFloat()
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(4.dp)
                                    .background(CarbonBorder, RoundedCornerShape(2.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(pct)
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(AthleticNeon, RadiantBlue)
                                            ),
                                            RoundedCornerShape(2.dp)
                                        )
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            // Position Indicator
                            Text(
                                text = "${runner.currentPosition}º",
                                color = if (runner.currentPosition == 1) RadiantYellow else TextGray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // AI Pick button
            OutlinedButton(
                onClick = onAskAi,
                modifier = Modifier.fillMaxWidth().height(34.dp),
                border = BorderStroke(1.dp, CarbonBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RadiantYellow),
                shape = RoundedCornerShape(6.dp)
            ) {
                Icon(imageVector = Icons.Default.Star, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Predecir Ganador con Gemini IA", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Runners list
            Text(
                text = "CABALLOS PARTICIPANTES (Haz clic en un caballo para apostar)",
                color = TextGray,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                race.runners.forEach { runner ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(CarbonSurfaceVariant)
                            .border(1.dp, CarbonBorder, RoundedCornerShape(8.dp))
                            .clickable { onBetOnHorse(runner) }
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Horse gate circle
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(CarbonBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${runner.gateNumber}",
                                        color = RadiantYellow,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(text = runner.name, color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    Text(text = "Jinete: ${runner.jockeyName}", color = TextGray, fontSize = 11.sp)
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Detailed specs launcher
                                IconButton(
                                    onClick = { onOpenHorseStats(runner) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = "Detalles",
                                        tint = RadiantBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                // Odds Badge
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(CarbonBorder)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "x" + String.format("%.2f", runner.odds),
                                        color = RadiantYellow,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
