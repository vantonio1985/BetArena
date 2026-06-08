package com.example.ui.screens

import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SportMatch
import com.example.ui.components.LivePulseIndicator
import com.example.ui.components.MatchDetailsDialog
import com.example.ui.components.LiveSportsMockDashboard
import com.example.ui.theme.*
import com.example.ui.viewmodel.BetViewModel

@Composable
fun SportsTab(
    viewModel: BetViewModel,
    modifier: Modifier = Modifier
) {
    val matches by viewModel.sportsMatches.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
    val aiThoughts by viewModel.aiAnalysis.collectAsState()
    val wallet by viewModel.walletState.collectAsState()
    val isSyncingSports by viewModel.isSyncingSports.collectAsState()

    val context = LocalContext.current
    val todayDateStr = remember {
        java.text.SimpleDateFormat("dd 'de' MMMM, yyyy", java.util.Locale("es", "ES")).format(java.util.Date())
    }

    var isDashboardMode by remember { mutableStateOf(true) }
    var selectedFilter by remember { mutableStateOf("ALL") } 
    var activeStatsDialogMatch by remember { mutableStateOf<SportMatch?>(null) }
    var activeAiMatchAdvice by remember { mutableStateOf<SportMatch?>(null) }
    var showAiPaymentDialogForMatch by remember { mutableStateOf<SportMatch?>(null) }

    val filteredMatches = remember(matches, selectedFilter) {
        if (selectedFilter == "ALL") {
            matches
        } else {
            matches.filter { it.sportType == selectedFilter }
        }
    }

    val filterOptions = listOf(
        "ALL" to "Todos 🌐",
        "FOOTBALL" to "Fútbol ⚽",
        "BASEBALL" to "Béisbol ⚾",
        "BASKETBALL" to "Basket 🏀",
        "HOCKEY" to "Hockey 🏒",
        "TENNIS" to "Tenis 🎾",
        "VOLLEYBALL" to "Voleibol 🏐",
        "FUTSAL" to "Futsal ⚽💨",
        "ATHLETICS" to "Atletismo 🏃",
        "TABLE_TENNIS" to "Ping-Pong 🏓",
        "ESPORTS" to "eSports 🎮",
        "LOTTERY" to "Lotería 🎰"
    )

    Column(modifier = modifier.fillMaxSize()) {
        // Mode Selector: Live API Dashboard VS Traditional Schedule List
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 4.dp, start = 16.dp, end = 16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(CarbonSurface)
                .border(1.dp, CarbonBorder, RoundedCornerShape(8.dp))
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isDashboardMode) AthleticNeon else Color.Transparent)
                    .clickable { isDashboardMode = true }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "TABLERO API DEPORTES 📡",
                    color = if (isDashboardMode) CarbonBackground else TextWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (!isDashboardMode) AthleticNeon else Color.Transparent)
                    .clickable { isDashboardMode = false }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Torneos y Sorteos 🎰",
                    color = if (!isDashboardMode) CarbonBackground else TextWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        if (isDashboardMode) {
            LiveSportsMockDashboard(
                viewModel = viewModel,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        } else {
            // Quick Filters LazyRow
            androidx.compose.foundation.lazy.LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filterOptions.size) { index ->
                    val opt = filterOptions[index]
                    FilterChip(
                        selected = selectedFilter == opt.first,
                        onClick = { selectedFilter = opt.first },
                        label = { Text(opt.second, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AthleticNeon,
                            selectedLabelColor = CarbonBackground,
                            containerColor = CarbonSurface,
                            labelColor = TextWhite
                        )
                    )
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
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
                                text = "JORNADA DEPORTIVA Y LOTERÍAS",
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

                        if (isSyncingSports) {
                            CircularProgressIndicator(
                                color = AthleticNeon,
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Button(
                                onClick = {
                                    viewModel.synchronizeDailySportsFromGemini(todayDateStr) { success ->
                                        if (success) {
                                            Toast.makeText(context, "¡Sorteos y eventos deportivos de hoy sincronizados con éxito!", Toast.LENGTH_LONG).show()
                                        } else {
                                            Toast.makeText(context, "Sincronizado con base de datos del día (Partidos y Loterías)", Toast.LENGTH_SHORT).show()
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
                        text = "Consulta los partidos, cuotas reales y sorteos oficiales de loterías nacionales e internacionales para el día de hoy.",
                        color = TextGray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (filteredMatches.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.SportsBasketball,
                            contentDescription = "Sin Eventos",
                            tint = CarbonBorder,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No hay eventos deportivos activos en este momento.",
                            color = TextGray,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Sincroniza para obtener los de hoy.",
                            color = TextGray,
                            fontSize = 11.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredMatches, key = { it.id }) { match ->
                        SportMatchCard(
                            match = match,
                            onOddsSelect = { selection, odds ->
                                viewModel.draftSportsBet(match, selection, odds)
                            },
                            onOpenStats = { activeStatsDialogMatch = match },
                            onAskAi = {
                                showAiPaymentDialogForMatch = match
                            }
                        )
                    }
                }
            }
        }
    }

    showAiPaymentDialogForMatch?.let { match ->
        AlertDialog(
            onDismissRequest = { showAiPaymentDialogForMatch = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Paid, contentDescription = null, tint = RadiantYellow, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Confirmar Asesor IA", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    text = "¿Deseas contratar al asistente Gemini IA para predecir el partido de ${match.teamHome} vs ${match.teamAway}?\n\nCosto: ${viewModel.getAiPredictionCostString(wallet.selectedCurrency)}\n\nEl cobro se debitará de tu billetera.",
                    color = TextGray,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val targetMatch = showAiPaymentDialogForMatch ?: match
                        showAiPaymentDialogForMatch = null
                        activeAiMatchAdvice = targetMatch
                        val prompt = "Dame un análisis predictivo y consejos de apuestas cortas basados en estos datos concretos: " +
                                "${targetMatch.teamHome} contra ${targetMatch.teamAway} en torneo ${targetMatch.tournament}. " +
                                "Marcador actual: ${targetMatch.scoreHome}-${targetMatch.scoreAway}. Minuto: ${targetMatch.minute}. " +
                                "Última forma local: ${targetMatch.teamHomeForm}. Última forma visitante: ${targetMatch.teamAwayForm}. " +
                                "Registros previos face-to-face: ${targetMatch.headToHeadRecord}. " +
                                "Cuotas vigentes: Local x${targetMatch.oddsHome}, Empate x${targetMatch.oddsDraw}, Visitante x${targetMatch.oddsAway}."
                        viewModel.obtainAiAdviceWithPayment(
                            eventId = targetMatch.id,
                            detailPrompt = prompt,
                            onInsufficientBalance = {
                                Toast.makeText(context, "Saldo insuficiente para pagar esta predicción con IA.", Toast.LENGTH_LONG).show()
                                activeAiMatchAdvice = null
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
                TextButton(onClick = { showAiPaymentDialogForMatch = null }) {
                    Text("Cancelar", color = TextGray)
                }
            },
            containerColor = CarbonSurface
        )
    }

    // Statistcs Dialog Display
    activeStatsDialogMatch?.let { match ->
        MatchDetailsDialog(match = match, onDismiss = { activeStatsDialogMatch = null })
    }

    // AI Analysis advice Dialog
    activeAiMatchAdvice?.let { match ->
        val analyzing = isAnalyzing[match.id] == true
        val text = aiThoughts[match.id] ?: ""

        AlertDialog(
            onDismissRequest = { activeAiMatchAdvice = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = AthleticNeon, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Análisis Experto IA", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp)) {
                    if (analyzing) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = AthleticNeon)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Gemini procesando cuotas y alineaciones...", color = TextGray, fontSize = 12.sp)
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
                TextButton(onClick = { activeAiMatchAdvice = null }) {
                    Text("Clement", color = AthleticNeon)
                }
            },
            containerColor = CarbonSurface,
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
fun SportMatchCard(
    match: SportMatch,
    onOddsSelect: (String, Double) -> Unit,
    onOpenStats: () -> Unit,
    onAskAi: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CarbonBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: League & status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.tournament,
                    color = TextGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                if (match.status == "LIVE") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LivePulseIndicator()
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${match.minute}'",
                            color = AthleticNeon,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .background(CarbonBorder, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = "PROGRAMADO", color = TextWhite, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Score area
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = match.teamHome, color = TextWhite, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = match.teamAway, color = TextWhite, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }

                if (match.status != "UPCOMING") {
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Text(text = "${match.scoreHome}", color = AthleticNeon, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "${match.scoreAway}", color = AthleticNeon, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Betting odds boxes row
            Text(text = "MERCADO CAMPEÓN DEL PARTIDO (1X2)", color = TextGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Team Home
                OddsBox(
                    label = "1 (Local)",
                    value = try {
                        String.format(java.util.Locale.US, "%.2f", match.oddsHome)
                    } catch (e: Exception) {
                        match.oddsHome.toString()
                    },
                    modifier = Modifier.weight(1f),
                    onClick = { onOddsSelect(match.teamHome, match.oddsHome) }
                )
                // Draw (only if soccer / not basketball)
                if (match.oddsDraw > 1.01) {
                    OddsBox(
                        label = "X (Empate)",
                        value = try {
                            String.format(java.util.Locale.US, "%.2f", match.oddsDraw)
                        } catch (e: Exception) {
                            match.oddsDraw.toString()
                        },
                        modifier = Modifier.weight(1f),
                        onClick = { onOddsSelect("Empate", match.oddsDraw) }
                    )
                }
                // Team Away
                OddsBox(
                    label = "2 (Visita)",
                    value = try {
                        String.format(java.util.Locale.US, "%.2f", match.oddsAway)
                    } catch (e: Exception) {
                        match.oddsAway.toString()
                    },
                    modifier = Modifier.weight(1f),
                    onClick = { onOddsSelect(match.teamAway, match.oddsAway) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Extra Actions Details
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onOpenStats,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RadiantBlue),
                    border = BorderStroke(1.dp, CarbonBorder),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Info, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Estadísticas de Enfrentamiento", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun OddsBox(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(CarbonSurfaceVariant)
            .border(1.dp, CarbonBorder, RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = label, color = TextGray, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, color = RadiantYellow, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}
