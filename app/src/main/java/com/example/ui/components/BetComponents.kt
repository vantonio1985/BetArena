package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.HorseRunner
import com.example.model.SportMatch
import com.example.ui.theme.*

@Composable
fun LivePulseIndicator(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "livePulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "liveAlpha"
    )
    Row(
        modifier = modifier
            .background(NeonCoral.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(NeonCoral.copy(alpha = alpha), CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "EN VIVO",
            color = NeonCoral,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
fun StatRow(label: String, homeValue: String, awayValue: String, homeRatio: Float) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = homeValue, color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(text = label, color = TextGray, fontSize = 12.sp)
            Text(text = awayValue, color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        // Visual horizontal bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(CarbonBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(homeRatio.coerceIn(0.01f, 0.99f))
                    .background(RadiantBlue)
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight((1f - homeRatio).coerceIn(0.01f, 0.99f))
                    .background(RadiantYellow)
            )
        }
    }
}

// Sports dialog
@Composable
fun MatchDetailsDialog(match: SportMatch, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = CarbonSurface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CarbonBorder)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = match.tournament,
                        color = AthleticNeon,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar", tint = TextWhite)
                    }
                }

                Text(
                    text = "${match.teamHome} vs ${match.teamAway}",
                    color = TextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Divider(color = CarbonBorder, modifier = Modifier.padding(vertical = 8.dp))

                Text(
                    text = "ESTADÍSTICAS DETALLADAS",
                    color = RadiantBlue,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                if (match.status == "UPCOMING") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Este evento aún no ha comenzado. Las estadísticas en vivo se actualizarán en tiempo real cuando empiece.",
                            color = TextGray,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    val totalPossession = (match.possessionHome + (100 - match.possessionHome)).toFloat()
                    val totalShots = (match.shotsHome + match.shotsAway).toFloat().coerceAtLeast(1.0f)

                    StatRow(
                        label = "Posesión de balón",
                        homeValue = "${match.possessionHome}%",
                        awayValue = "${100 - match.possessionHome}%",
                        homeRatio = match.possessionHome / totalPossession
                    )

                    StatRow(
                        label = "Remates totales",
                        homeValue = "${match.shotsHome}",
                        awayValue = "${match.shotsAway}",
                        homeRatio = match.shotsHome / totalShots
                    )

                    val totalFouls = (match.foulsHome + match.foulsAway).toFloat().coerceAtLeast(1.0f)
                    StatRow(
                        label = "Faltas",
                        homeValue = "${match.foulsHome}",
                        awayValue = "${match.foulsAway}",
                        homeRatio = match.foulsHome / totalFouls
                    )

                    val totalCorners = (match.cornersHome + match.cornersAway).toFloat().coerceAtLeast(1.0f)
                    StatRow(
                        label = "Tiros de esquina",
                        homeValue = "${match.cornersHome}",
                        awayValue = "${match.cornersAway}",
                        homeRatio = match.cornersHome / totalCorners
                    )
                }

                Divider(color = CarbonBorder, modifier = Modifier.padding(vertical = 12.dp))

                Text(
                    text = "FORMA RECIENTE (ÚLTIMOS 5)",
                    color = RadiantYellow,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = match.teamHome, color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(text = match.teamHomeForm, color = AthleticNeon, fontSize = 12.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = match.teamAway, color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(text = match.teamAwayForm, color = AthleticNeon, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "HISTORIAL CARA A CARA (H2H)",
                    color = TextGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = match.headToHeadRecord,
                    color = TextWhite,
                    fontSize = 13.sp
                )
            }
        }
    }
}

// Horse Dialog
@Composable
fun HorseDetailsDialog(runner: HorseRunner, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = CarbonSurface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CarbonBorder)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ficha del Caballo #${runner.gateNumber}",
                        color = AthleticNeon,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar", tint = TextWhite)
                    }
                }

                Text(
                    text = runner.name,
                    color = TextWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Text(
                    text = "Jinete: ${runner.jockeyName}",
                    color = TextGray,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Divider(color = CarbonBorder, modifier = Modifier.padding(vertical = 8.dp))

                Text(
                    text = "ESTADÍSTICAS DEL CORREDOR",
                    color = RadiantBlue,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Info Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "Edad", color = TextGray, fontSize = 11.sp)
                        Text(text = "${runner.age} años", color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text(text = "Peso", color = TextGray, fontSize = 11.sp)
                        Text(text = "${runner.weightKg} kg", color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text(text = "Probabilidad", color = TextGray, fontSize = 11.sp)
                        Text(text = "${runner.winProbability}%", color = AthleticNeon, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text(text = "Cuota", color = TextGray, fontSize = 11.sp)
                        Text(text = "x" + String.format("%.2f", runner.odds), color = RadiantYellow, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "DETALLES DE HISTORIAL Y PEDIGRÍ",
                    color = RadiantYellow,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Padre Sire:", color = TextGray, fontSize = 12.sp)
                    Text(text = runner.pedigreeFather, color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Madre Dam:", color = TextGray, fontSize = 12.sp)
                    Text(text = runner.pedigreeMother, color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Entrenador:", color = TextGray, fontSize = 12.sp)
                    Text(text = runner.trainer, color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Forma Reciente:", color = TextGray, fontSize = 12.sp)
                    Text(text = runner.formHistory, color = AthleticNeon, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Análisis: Caballo de excelente contextura con gran resistencia en terrenos de 1400m-1600m.",
                    color = TextGray,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }
    }
}
