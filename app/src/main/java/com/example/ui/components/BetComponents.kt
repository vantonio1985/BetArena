package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
fun HorseDetailsDialog(
    runner: com.example.model.HorseRunner,
    viewModel: com.example.ui.viewmodel.BetViewModel,
    onDismiss: () -> Unit
) {
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    val context = androidx.compose.ui.platform.LocalContext.current
    var showUrlGuideDialog by remember { mutableStateOf<String?>(null) }
    val aiThoughts by viewModel.aiAnalysis.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()

    val retrospectKey = "retrospect_${runner.id}"
    val isGeneratingPP = isAnalyzing[retrospectKey] == true
    val ppResult = aiThoughts[retrospectKey] ?: ""

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .padding(vertical = 16.dp),
            colors = CardDefaults.cardColors(containerColor = CarbonSurface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CarbonBorder)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .fillMaxSize()
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ficha y Retrospecto #${runner.gateNumber}",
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
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 2.dp)
                )

                Text(
                    text = "Línea de Sangre y Entrenador",
                    color = TextGray,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Divider(color = CarbonBorder, modifier = Modifier.padding(bottom = 12.dp))

                // Scrollable Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(androidx.compose.foundation.rememberScrollState())
                ) {
                    // Stats Grid
                    Text(
                        text = "ESTADÍSTICAS DEL CORREDOR",
                        color = RadiantBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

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
                            val formattedRunnerOdds = try {
                                String.format(java.util.Locale.US, "%.2f", runner.odds)
                            } catch (e: Exception) {
                                runner.odds.toString()
                            }
                            Text(text = "x$formattedRunnerOdds", color = RadiantYellow, fontSize = 14.sp, fontWeight = FontWeight.Bold)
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

                    // Retrospect guides section (New!)
                    Text(
                        text = "RECURSOS DE RETROSPECTO GRATUITOS 🌐",
                        color = RadiantBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = "Consulta el retrospecto (Past Performances) oficial de este caballo utilizando portales hípicos autorizados mundiales:",
                        color = TextGray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    // Wrap layout or Row of quick guides buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { showUrlGuideDialog = "DRF" },
                            modifier = Modifier.weight(1f).height(32.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CarbonSurfaceVariant),
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, CarbonBorder)
                        ) {
                            Text("DRF 🇺🇸", color = TextWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { showUrlGuideDialog = "Brisnet" },
                            modifier = Modifier.weight(1f).height(32.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CarbonSurfaceVariant),
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, CarbonBorder)
                        ) {
                            Text("Brisnet 📋", color = TextWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { showUrlGuideDialog = "Timeform" },
                            modifier = Modifier.weight(1f).height(32.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CarbonSurfaceVariant),
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, CarbonBorder)
                        ) {
                            Text("Timeform 🇬🇧", color = TextWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { showUrlGuideDialog = "TwinSpires" },
                            modifier = Modifier.weight(1f).height(32.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CarbonSurfaceVariant),
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, CarbonBorder)
                        ) {
                            Text("TwinSpires 🐴", color = TextWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { showUrlGuideDialog = "Others" },
                            modifier = Modifier.weight(1f).height(32.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CarbonSurfaceVariant),
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, CarbonBorder)
                        ) {
                            Text("Fanduel/NYRA 🏆", color = TextWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Dynamic Gemini PP card (New!)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CarbonSurfaceVariant),
                        border = BorderStroke(1.dp, CarbonBorder),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Summarize,
                                        contentDescription = null,
                                        tint = AthleticNeon,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Retrospecto de Hoy con IA",
                                        color = TextWhite,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (!isGeneratingPP && ppResult.isEmpty()) {
                                    Button(
                                        onClick = {
                                            viewModel.obtainHorseRetrospect(
                                                runnerId = runner.id,
                                                runnerName = runner.name,
                                                father = runner.pedigreeFather,
                                                mother = runner.pedigreeMother,
                                                trainer = runner.trainer
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = AthleticNeon),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.height(26.dp)
                                    ) {
                                        Text(
                                            text = "Consultar 🌟",
                                            color = CarbonBackground,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            if (isGeneratingPP) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(
                                        color = AthleticNeon,
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Compilando fraccionales e índices Beyer...",
                                        color = TextGray,
                                        fontSize = 11.sp
                                    )
                                }
                            } else if (ppResult.isNotEmpty()) {
                                Text(
                                    text = ppResult,
                                    color = TextWhite,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Button(
                                    onClick = {
                                        viewModel.obtainHorseRetrospect(
                                            runnerId = runner.id,
                                            runnerName = runner.name,
                                            father = runner.pedigreeFather,
                                            mother = runner.pedigreeMother,
                                            trainer = runner.trainer
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CarbonSurface),
                                    border = BorderStroke(1.dp, CarbonBorder),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.fillMaxWidth().height(30.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = AthleticNeon, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Re-generar con IA 🌟", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            } else {
                                Text(
                                    text = "Genera de manera instantánea el resumen oficial completo de actuaciones pasadas (Past Performances) recreando un formato elegante de DRF hípico con IA.",
                                    color = TextGray,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    // Guide Dialog for deep links
    showUrlGuideDialog?.let { site ->
        AlertDialog(
            onDismissRequest = { showUrlGuideDialog = null },
            title = {
                Text(
                    text = when (site) {
                        "DRF" -> "Daily Racing Form (DRF)"
                        "Brisnet" -> "Brisnet.com"
                        "Timeform" -> "Timeform"
                        "TwinSpires" -> "TwinSpires Horse Racing"
                        else -> "Canales de Apuestas y Guías extra"
                    },
                    color = TextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column {
                    Text(
                        text = when (site) {
                            "DRF" -> "Daily Racing Form (drf.com) ofrece retrospectos e historiales hípicos oficiales para carreras en EE.UU., Canadá y el resto de América.\n\n💡 CONSEJO GRATUITO:\nIngresa a la sección 'Free Past Performances' de DRF o regístrate en portales asociados de apuestas autorizadas para descargar la versión original legal en PDF de las programaciones completas gratis sin costo adicional."
                            "Brisnet" -> "Brisnet (brisnet.com) es el portal líder en datos hípicos, fraccionales y Speed Ratings.\n\n💡 CÓMO OBTENERLOS GRATIS:\nBrisnet provee planes promocionales diarios y retrospectos gratuitos patrocinados en conjunto con hipódromos oficiales y operadoras licenciadas asociadas a su red nacional."
                            "Timeform" -> "Timeform (timeform.com) destaca por proveer clasificaciones de pedigrí retrospectivas gratuitas líderes y coberturas de carreras de caballos en el Reino Unido, Irlanda, Europa y Sudamérica.\n\n💡 DETALLES:\nSimplemente crea una cuenta gratuita en su web para acceder a la base de datos histórica interactiva y sus formidables ratings de estrellas gratis en línea."
                            "TwinSpires" -> "TwinSpires.com (y su red de hipódromos) brinda retrospectos completos y oficiales del Daily Racing Form totalmente gratis.\n\n💡 SECRETO DE JUGADORES:\nToda persona con una cuenta activa en TwinSpires puede descargar de forma gratuita los retrospectos de cualquier carrera en la que resuelva apostar durante la jornada diaria nacional o internacional."
                            else -> "También existen excelentes plataformas del mercado mundial de hipismo donde puedes descargar y ver retrospectos gratuitos y realizar tus análisis de pista profesionales:"
                        },
                        color = TextGray,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )

                    if (site == "Others") {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("PORTALES ADICIONALES RECOMENDADOS:", color = AthleticNeon, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        val othersList = listOf(
                            "FanDuel Racing 🏆" to "https://racing.fanduel.com/",
                            "Nyra Bets 🐎" to "https://www.nyrabets.com/",
                            "Paddy Power 🇮🇪" to "https://www.paddypower.com/horse-racing",
                            "1st Bet / Grupo First 🇺🇸" to "https://www.1st.com/"
                        )
                        
                        othersList.forEach { (name, url) ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable {
                                        try {
                                            uriHandler.openUri(url)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "No se pudo abrir el navegador", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                colors = CardDefaults.cardColors(containerColor = CarbonBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(name, color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Icon(imageVector = Icons.Default.OpenInNew, contentDescription = "Abrir", tint = AthleticNeon, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val targetUrl = when (site) {
                        "DRF" -> "https://www.drf.com/"
                        "Brisnet" -> "https://www.brisnet.com/"
                        "Timeform" -> "https://www.timeform.com/"
                        "TwinSpires" -> "https://www.twinspires.com/"
                        else -> null
                    }
                    if (targetUrl != null) {
                        Button(
                            onClick = {
                                try {
                                    uriHandler.openUri(targetUrl)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "No se pudo abrir el navegador", Toast.LENGTH_SHORT).show()
                                }
                                showUrlGuideDialog = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AthleticNeon)
                        ) {
                            Text("Visitar Sitio 🌐", color = CarbonBackground, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = { showUrlGuideDialog = null },
                        colors = ButtonDefaults.buttonColors(containerColor = CarbonBorder)
                    ) {
                        Text("Entendido", color = TextWhite)
                    }
                }
            },
            containerColor = CarbonSurface,
            shape = RoundedCornerShape(12.dp)
        )
    }
}
