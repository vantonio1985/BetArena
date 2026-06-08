package com.example.ui.screens

import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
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
import com.example.R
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
    val wallet by viewModel.walletState.collectAsState()
    val isSyncingRaces by viewModel.isSyncingRaces.collectAsState()

    val context = LocalContext.current
    val todayDateStr = remember {
        java.text.SimpleDateFormat("dd 'de' MMMM, yyyy", java.util.Locale("es", "ES")).format(java.util.Date())
    }

    var activeDetailsRunner by remember { mutableStateOf<HorseRunner?>(null) }
    var activeAiRaceAdvice by remember { mutableStateOf<RaceEvent?>(null) }
    var activeBetSelectionRace by remember { mutableStateOf<RaceEvent?>(null) }
    var showAiPaymentDialogForRace by remember { mutableStateOf<RaceEvent?>(null) }

    // Streaming simulator state
    var selectedChannelId by remember { mutableStateOf("RE_VEN") }
    var isStreamPlaying by remember { mutableStateOf(true) }
    var isStreamMuted by remember { mutableStateOf(false) }
    var streamQuality by remember { mutableStateOf("1080p (FHD)") }
    var isCabinAudioEnabled by remember { mutableStateOf(true) }
    
    // Simulated live progress of the streaming event
    var simulatedStreamTick by remember { mutableStateOf(0) }
    
    val selectedRace = races.find { it.id == selectedChannelId } ?: races.firstOrNull()

    val currentCommentary = remember(selectedChannelId, simulatedStreamTick) {
        val raceName = selectedRace?.name ?: "Carrera"
        val runnersList = selectedRace?.runners ?: emptyList()
        val horse1 = runnersList.getOrNull(0)?.name ?: "Caballo 1"
        val horse2 = runnersList.getOrNull(1)?.name ?: "Caballo 2"
        val horse3 = runnersList.getOrNull(2)?.name ?: "Caballo 3"
        val jockey1 = runnersList.getOrNull(0)?.jockeyName ?: "Jinete 1"
        val jockey2 = runnersList.getOrNull(1)?.jockeyName ?: "Jinete 2"

        when (simulatedStreamTick % 8) {
            0 -> "🔴 Transmisión iniciada desde el paddock. Los ejemplares de ${selectedRace?.location} se reportan listos."
            1 -> "📋 Alineaciones confirmadas en la pista. El favorito es $horse1, jineteado por $jockey1."
            2 -> "⚠️ Sintonizando señal satelital hípica exclusiva de TriunfoBet. Óptimas condiciones climáticas."
            3 -> "📢 ¡LOS CABALLOS ENTRAN AL APARATO DE PARTIDAS! Tensión absoluta en el hipódromo de la carrera $raceName..."
            4 -> "🟢 ¡PARTIDA! ¡PARTIDA! Salen limpios todos los competidores en los primeros metros de carrera."
            5 -> "⚡ ¡INCREÍBLE! $horse1 por la baranda toma ligera ventaja, pero $horse2 con $jockey2 presiona fuertemente."
            6 -> "🏇 ¡Giran la última curva en ${selectedRace?.location}! Entran en la emocionante recta de las emociones..."
            7 -> "🏆 ¡Atención fanáticos! Se decide la victoria en la propia sentencia. ¡Vaya espectáculo de hipismo internacional!"
            else -> "📡 Buscando mejor de ángulo de telemetría de pista..."
        }
    }

    val simulatedPositions = remember(simulatedStreamTick, selectedRace) {
        val runners = selectedRace?.runners ?: emptyList()
        runners.mapIndexed { index, runner ->
            val baseSpeed = 35 + (runner.winProbability * 0.3)
            val variation = kotlin.math.sin(simulatedStreamTick.toDouble() + index * 1.5) * 10
            val progressPercentage = ((baseSpeed + variation) % 100).coerceIn(15.0, 90.0)
            runner.name to progressPercentage
        }
    }

    LaunchedEffect(isStreamPlaying, selectedChannelId) {
        while (isStreamPlaying) {
            kotlinx.coroutines.delay(4000L)
            simulatedStreamTick += 1
        }
    }

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Text(
            text = "CARRERAS DE CABALLOS EN VIVO",
            color = RadiantYellow,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.padding(vertical = 14.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            colors = CardDefaults.cardColors(containerColor = CarbonSurface),
            border = BorderStroke(1.dp, CarbonBorder),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "PROGRAMACIÓN DE HOY",
                            color = TextWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = todayDateStr,
                            color = AthleticNeon,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (isSyncingRaces) {
                        CircularProgressIndicator(
                            color = AthleticNeon,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Button(
                            onClick = {
                                viewModel.synchronizeDailyRacesFromGemini(todayDateStr) { success ->
                                    if (success) {
                                        Toast.makeText(context, "¡Cartelera hípica real de hoy sincronizada con éxito!", Toast.LENGTH_LONG).show()
                                    } else {
                                        Toast.makeText(context, "Sincronizado con base de datos del día (Hipódromos Reales)", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AthleticNeon),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = CarbonBackground,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Sincronizar Hoy 🌟",
                                color = CarbonBackground,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Sigue tus caballos y jinetes favoritos de los hipódromos nacionales e internacionales para realizar tus apuestas.",
                    color = TextGray,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }

        if (races.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(id = R.drawable.ic_hipismo),
                        contentDescription = "Sin Carreras",
                        tint = CarbonBorder,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No hay carreras de caballos activas.",
                        color = TextGray,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Vuelve más tarde o sincroniza para actualizar.",
                        color = TextGray,
                        fontSize = 11.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                        border = BorderStroke(1.dp, CarbonBorder),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            // Header of transmission
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(if (isStreamPlaying) NeonCoral else TextGray, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "SEÑAL MULTITRANSMISIÓN EN VIVO 🔴",
                                        color = TextWhite,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .background(CarbonSurfaceVariant, RoundedCornerShape(4.dp))
                                            .border(1.dp, CarbonBorder, RoundedCornerShape(4.dp))
                                            .clickable {
                                                streamQuality = when (streamQuality) {
                                                    "1080p (FHD)" -> "720p (HD)"
                                                    "720p (HD)" -> "360p (Móvil)"
                                                    else -> "1080p (FHD)"
                                                }
                                            }
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = streamQuality,
                                            color = AthleticNeon,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // horizontal scroll for hipódromo channels
                            androidx.compose.foundation.lazy.LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 8.dp)
                            ) {
                                items(races) { itemRace ->
                                    val isSelected = itemRace.id == selectedChannelId
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) RadiantBlue else CarbonSurfaceVariant)
                                            .border(1.dp, if (isSelected) AthleticNeon else CarbonBorder, RoundedCornerShape(8.dp))
                                            .clickable { selectedChannelId = itemRace.id }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .background(if (isSelected && isStreamPlaying) NeonCoral else TextGray, CircleShape)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            val shortName = itemRace.name.split(" (").firstOrNull() ?: itemRace.name
                                            Text(
                                                text = shortName,
                                                color = if (isSelected) TextWhite else TextGray,
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Virtual telecast display
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CarbonBackground)
                                    .border(1.dp, CarbonBorder, RoundedCornerShape(8.dp))
                            ) {
                                if (isStreamPlaying) {
                                    Column(
                                        modifier = Modifier.fillMaxSize().padding(8.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .background(NeonCoral, RoundedCornerShape(2.dp))
                                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                                ) {
                                                    Text("CÁMARA COAXIAL HÍPICA", color = TextWhite, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                                }
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = selectedRace?.location ?: "Hipódromo",
                                                    color = TextGray,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }

                                            Text(
                                                text = "HD LATENCY: ~0.3s",
                                                color = TextGray,
                                                fontSize = 8.sp
                                            )
                                        }

                                        // Horse tracks
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f)
                                                .padding(vertical = 4.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            val trackRunners = selectedRace?.runners?.take(3) ?: emptyList()
                                            trackRunners.forEachIndexed { index, runner ->
                                                val progressNamePair = simulatedPositions.find { it.first == runner.name }
                                                val progress = progressNamePair?.second ?: 30.0

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(12.dp)
                                                            .background(
                                                                when (index) {
                                                                    0 -> RadiantYellow
                                                                    1 -> TextWhite
                                                                    2 -> RadiantBlue
                                                                    else -> CarbonBorder
                                                                }, CircleShape
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = "${runner.gateNumber}",
                                                            color = CarbonBackground,
                                                            fontSize = 7.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(4.dp))

                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(14.dp)
                                                            .background(CarbonSurfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                                            .border(0.5.dp, CarbonBorder, RoundedCornerShape(4.dp))
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxHeight()
                                                                .fillMaxWidth((progress / 100f).toFloat())
                                                                .background(
                                                                    Brush.horizontalGradient(
                                                                        listOf(
                                                                            Color.Transparent,
                                                                            when (index) {
                                                                                0 -> RadiantYellow.copy(alpha = 0.15f)
                                                                                1 -> AthleticNeon.copy(alpha = 0.15f)
                                                                                else -> RadiantBlue.copy(alpha = 0.15f)
                                                                            }
                                                                        )
                                                                    )
                                                                )
                                                        )

                                                        Box(
                                                            modifier = Modifier
                                                                .align(Alignment.CenterStart)
                                                                .padding(start = (((progress - 5) / 100.0) * 150).coerceAtLeast(0.0).dp)
                                                                .clip(RoundedCornerShape(4.dp))
                                                                .background(
                                                                    when (index) {
                                                                        0 -> RadiantYellow
                                                                        1 -> AthleticNeon
                                                                        else -> RadiantBlue
                                                                    }
                                                                )
                                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                                        ) {
                                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                                Text("🏇", fontSize = 10.sp)
                                                                Spacer(modifier = Modifier.width(2.dp))
                                                                Text(
                                                                    text = runner.name,
                                                                    color = CarbonBackground,
                                                                    fontSize = 8.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    maxLines = 1
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val leader = selectedRace?.runners?.getOrNull(0)?.name ?: "Caballo"
                                            val leaderOdds = selectedRace?.runners?.getOrNull(0)?.odds ?: 1.0
                                            Text(
                                                text = "🏆 Puntero: $leader (Cuota: x$leaderOdds)",
                                                color = RadiantYellow,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(CarbonSurfaceVariant)
                                                    .clickable { isCabinAudioEnabled = !isCabinAudioEnabled }
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isCabinAudioEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                                    contentDescription = "Audio Comentarista",
                                                    tint = if (isCabinAudioEnabled) AthleticNeon else TextGray,
                                                    modifier = Modifier.size(9.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = if (isCabinAudioEnabled) "CON AUDIO" else "SILENCIO",
                                                    color = if (isCabinAudioEnabled) TextWhite else TextGray,
                                                    fontSize = 7.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(
                                                imageVector = Icons.Default.PlayCircle,
                                                contentDescription = "Play stream",
                                                tint = TextGray,
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clickable { isStreamPlaying = true }
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Transmisión en Pausa. Activar señal.",
                                                color = TextGray,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(8.dp)
                                ) {
                                    IconButton(
                                        onClick = { isStreamPlaying = !isStreamPlaying },
                                        modifier = Modifier
                                            .size(22.dp)
                                            .background(CarbonSurface.copy(alpha = 0.8f), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = if (isStreamPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = "Play Pause",
                                            tint = TextWhite,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            if (isCabinAudioEnabled && isStreamPlaying) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = CarbonBackground),
                                    border = BorderStroke(1.dp, CarbonBorder),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Tv,
                                            contentDescription = "Voice Commentary Logo",
                                            tint = AthleticNeon,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = currentCommentary,
                                            color = TextWhite,
                                            fontSize = 9.5.sp,
                                            lineHeight = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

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
                            showAiPaymentDialogForRace = race
                        }
                    )
                }
            }
        }
    }

    showAiPaymentDialogForRace?.let { race ->
        AlertDialog(
            onDismissRequest = { showAiPaymentDialogForRace = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Paid, contentDescription = null, tint = RadiantYellow, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Confirmar Asesor IA - Hipismo", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    text = "¿Deseas contratar al asistente Gemini IA para predecir el ganador de la carrera ${race.name}?\n\nCosto: ${viewModel.getAiPredictionCostString(wallet.selectedCurrency)}\n\nEl cobro se debitará de tu billetera.",
                    color = TextGray,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val targetRace = showAiPaymentDialogForRace ?: race
                        showAiPaymentDialogForRace = null
                        activeAiRaceAdvice = targetRace
                        val runListText = targetRace.runners.joinToString("; ") { h ->
                            "Nombre: ${h.name}, Puerta: ${h.gateNumber}, Jinete: ${h.jockeyName}, " +
                                    "Forma reciente: ${h.formHistory}, Probabilidad: ${h.winProbability}%, Cuotas: x${h.odds}"
                        }
                        val prompt = "Evalúa científicamente la forma reciente y la cuota de los siguientes caballos para " +
                                "la carrera ${targetRace.name} de longitud ${targetRace.lengthMeters} metros: $runListText. " +
                                "Elige el candidato ganador idóneo explicando los factores clave como la forma en hipismo o condición física."
                        viewModel.obtainAiAdviceWithPayment(
                            eventId = targetRace.id,
                            detailPrompt = prompt,
                            onInsufficientBalance = {
                                Toast.makeText(context, "Saldo insuficiente para pagar esta predicción con IA.", Toast.LENGTH_LONG).show()
                                activeAiRaceAdvice = null
                            },
                            onPaymentSuccess = {
                                Toast.makeText(context, "Pago de asesoría de IA procesado.", Toast.LENGTH_SHORT).show()
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AthleticNeon)
                ) {
                    Text("Pagar y Analizar", color = CarbonBackground, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAiPaymentDialogForRace = null }) {
                    Text("Cancelar", color = TextGray)
                }
            },
            containerColor = CarbonSurface
        )
    }

    // Horse detailed specifications modal
    activeDetailsRunner?.let { runner ->
        HorseDetailsDialog(runner = runner, viewModel = viewModel, onDismiss = { activeDetailsRunner = null })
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
                    Text("Pronóstico Experto IA Hipismo", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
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
                                    val formattedOdds = try {
                                        String.format(java.util.Locale.US, "%.2f", runner.odds)
                                    } catch (e: Exception) {
                                        runner.odds.toString()
                                    }
                                    Text(
                                        text = "x" + formattedOdds,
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
