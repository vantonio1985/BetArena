package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BetSlipEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.BetViewModel

fun formatBetCurrency(currency: String, value: Double): String {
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

@Composable
fun BetsTab(
    viewModel: BetViewModel,
    modifier: Modifier = Modifier
) {
    val bets by viewModel.betSlipsState.collectAsState()
    val wallet by viewModel.walletState.collectAsState()

    val (totalCount, winCount, winRateText, totalWinnings) = remember(bets) {
        val count = bets.size
        val wins = bets.count { it.outcome == "WON" }
        val rate = if (count > 0) (wins.toDouble() / count * 100).toInt() else 0
        val earned = bets.filter { it.outcome == "WON" }.sumOf { it.potentialPayout - it.stake }
        val lost = bets.filter { it.outcome == "LOST" }.sumOf { it.stake }
        val netGain = earned - lost
        Quadruple(count, wins, "$rate%", netGain)
    }

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        // Bets status dashboard summary
        Text(
            text = "MIS APUESTAS Y RENDIMIENTO",
            color = RadiantYellow,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.padding(vertical = 14.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CarbonSurface),
            border = BorderStroke(1.dp, CarbonBorder),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "Cupones Totales", color = TextGray, fontSize = 11.sp)
                        Text(text = "$totalCount Jugados", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Tasa de Acierto", color = TextGray, fontSize = 11.sp)
                        Text(text = winRateText, color = AthleticNeon, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "Ganancia Neta", color = TextGray, fontSize = 11.sp)
                        val formattedWinnings = formatBetCurrency(wallet.selectedCurrency, totalWinnings)
                        Text(
                            text = (if (totalWinnings >= 0) "+" else "") + formattedWinnings,
                            color = if (totalWinnings >= 0) AthleticNeon else NeonCoral,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                // Clean visual linear gauge
                LinearProgressIndicator(
                    progress = { if (totalCount > 0) winCount.toFloat() / totalCount.toFloat() else 0f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = AthleticNeon,
                    trackColor = CarbonBorder
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "HISTORIAL RECIENTE",
                color = TextWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )

            if (bets.isNotEmpty()) {
                TextButton(
                    onClick = { viewModel.resetSlips() },
                    colors = ButtonDefaults.textButtonColors(contentColor = NeonCoral),
                    modifier = Modifier.testTag("clear_history_button")
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Limpiar Todo", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (bets.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = TextGray,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No has realizado apuestas en esta cuenta aún.", color = TextGray, fontSize = 12.sp)
                    Text("Selecciona una cuota en Deportes o Hipismo para empezar.", color = TextGray, fontSize = 11.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(bets, key = { it.id }) { bet ->
                    BetSlipCard(bet = bet)
                }
            }
        }
    }
}

@Composable
fun BetSlipCard(bet: BetSlipEntity) {
    val accentColor = when (bet.outcome) {
        "WON" -> AthleticNeon
        "LOST" -> NeonCoral
        else -> RadiantBlue
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, CarbonBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status bar
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(52.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accentColor)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = bet.eventTitle, color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = bet.outcome,
                        color = accentColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Pronóstico: ${bet.selection}", color = TextGray, fontSize = 12.sp)
                    val formattedOdds = try {
                        String.format(java.util.Locale.US, "%.2f", bet.odds)
                    } catch (e: Exception) {
                        bet.odds.toString()
                    }
                    Text(text = "Cuota: x$formattedOdds", color = RadiantYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val formattedStake = formatBetCurrency(bet.currency, bet.stake)
                    val formattedPayout = formatBetCurrency(bet.currency, bet.potentialPayout)
                    val formattedZero = formatBetCurrency(bet.currency, 0.0)
                    Text(text = "Importe: $formattedStake", color = TextWhite, fontSize = 12.sp)
                    Text(
                        text = if (bet.outcome == "WON") "Pagado: $formattedPayout" else "Retorno: $formattedZero",
                        color = if (bet.outcome == "WON") AthleticNeon else TextGray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
