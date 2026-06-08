package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SportMatch
import com.example.ui.theme.*
import com.example.ui.viewmodel.BetViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

// Mock Event representation for the API data structure
data class MockApiSportEvent(
    val id: String,
    val sportType: String, // "FOOTBALL", "BASKETBALL", "BASEBALL", "TENNIS"
    val tournament: String,
    val teamHome: String,
    val teamAway: String,
    val scoreHome: Int,
    val scoreAway: Int,
    val minute: Int,
    val oddsHome: Double,
    val oddsDraw: Double,
    val oddsAway: Double,
    val isLive: Boolean,
    val status: String, // "LIVE", "UPCOMING"
    val possessionHome: Int,
    val shotsHome: Int,
    val shotsAway: Int,
    val startsAt: String = ""
)

@Composable
fun LiveSportsMockDashboard(
    viewModel: BetViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Query parameters / API filters
    var selectedSportQuery by remember { mutableStateOf("ALL") }
    var selectedStatusQuery by remember { mutableStateOf("ALL") } // "ALL", "LIVE", "UPCOMING"
    
    // API Fetch states
    var fetchStatus by remember { mutableStateOf("IDLE") } // "IDLE", "PENDING", "SUCCESS", "ERROR"
    var latencyMs by remember { mutableStateOf(0) }
    var payloadSizeKb by remember { mutableStateOf(0.0) }
    var showRawJson by remember { mutableStateOf(false) }
    var lastFetchTimestamp by remember { mutableStateOf(0L) }

    // Repository state derived from API calls
    val mockEventsState = remember { mutableStateListOf<MockApiSportEvent>() }

    // Seed mock data initially
    LaunchedEffect(Unit) {
        simulateApiCall(
            sport = "ALL",
            status = "ALL",
            onStart = { fetchStatus = "PENDING" },
            onComplete = { list, latency, size ->
                mockEventsState.clear()
                mockEventsState.addAll(list)
                latencyMs = latency
                payloadSizeKb = size
                fetchStatus = "SUCCESS"
                lastFetchTimestamp = System.currentTimeMillis()
            }
        )
    }

    // Live update simulator loop (incrementing minutes, randomizing scores/stats to simulate live streaming updates)
    LaunchedEffect(fetchStatus) {
        if (fetchStatus == "SUCCESS") {
            while (true) {
                delay(6000L) // update frequencies every 6 seconds
                val indexToUpdate = mockEventsState.indices.filter { mockEventsState[it].status == "LIVE" }.randomOrNull()
                if (indexToUpdate != null) {
                    val currentEvent = mockEventsState[indexToUpdate]
                    val updatedMinute = (currentEvent.minute + 1).coerceAtMost(90)
                    
                    // Small chance to score a point/goal
                    val scoreHomeAdd = if (Math.random() < 0.12) 1 else 0
                    val scoreAwayAdd = if (Math.random() < 0.09) 1 else 0

                    mockEventsState[indexToUpdate] = currentEvent.copy(
                        minute = updatedMinute,
                        scoreHome = currentEvent.scoreHome + scoreHomeAdd,
                        scoreAway = currentEvent.scoreAway + scoreAwayAdd,
                        shotsHome = currentEvent.shotsHome + if (Math.random() < 0.4) 1 else 0,
                        shotsAway = currentEvent.shotsAway + if (Math.random() < 0.3) 1 else 0,
                        possessionHome = (currentEvent.possessionHome + (-3..3).random()).coerceIn(35, 65)
                    )

                    if (scoreHomeAdd > 0 || scoreAwayAdd > 0) {
                        Toast.makeText(
                            context,
                            "⚽ ¡MOGO GOAL! Nuevo marcador: ${currentEvent.teamHome} ${currentEvent.scoreHome + scoreHomeAdd} - ${currentEvent.scoreAway + scoreAwayAdd} ${currentEvent.teamAway}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    // Compose custom format for Raw JSON representation
    val formattedJsonString = remember(mockEventsState, selectedSportQuery, selectedStatusQuery, lastFetchTimestamp) {
        buildAnnotatedJsonString(
            status = "success",
            endpoint = "/v1/sports/live-dashboard",
            querySport = selectedSportQuery,
            queryStatus = selectedStatusQuery,
            timestamp = lastFetchTimestamp,
            events = mockEventsState
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("live_sports_mock_dashboard")
    ) {
        // Upper console: Developer tool headers
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(containerColor = CarbonSurface),
            border = BorderStroke(1.dp, CarbonBorder),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Endpoint Banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(CarbonBackground)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(RadiantBlue)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "GET",
                                color = AthleticNeon,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "/v3/sports/dashboard?sport=$selectedSportQuery&status=$selectedStatusQuery",
                            color = TextWhite,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                    }

                    // Network Status Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                when (fetchStatus) {
                                    "PENDING" -> RadiantYellow.copy(alpha = 0.2f)
                                    "SUCCESS" -> AthleticNeon.copy(alpha = 0.15f)
                                    else -> NeonCoral.copy(alpha = 0.15f)
                                }
                            )
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = when (fetchStatus) {
                                "PENDING" -> "FETCHING"
                                "SUCCESS" -> "200 OK"
                                else -> "IDLE"
                            },
                            color = when (fetchStatus) {
                                "PENDING" -> RadiantYellow
                                "SUCCESS" -> AthleticNeon
                                else -> TextGray
                            },
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Query Selectors Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Sport Filter Dropdown Mimic
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .border(1.dp, CarbonBorder, RoundedCornerShape(6.dp))
                            .background(CarbonBackground)
                            .clickable {
                                val list = listOf("ALL", "FOOTBALL", "BASKETBALL", "BASEBALL", "TENNIS")
                                val nextIndex = (list.indexOf(selectedSportQuery) + 1) % list.size
                                selectedSportQuery = list[nextIndex]
                                
                                scope.launch {
                                    simulateApiCall(
                                        sport = selectedSportQuery,
                                        status = selectedStatusQuery,
                                        onStart = { fetchStatus = "PENDING" },
                                        onComplete = { listEvents, latency, size ->
                                            mockEventsState.clear()
                                            mockEventsState.addAll(listEvents)
                                            latencyMs = latency
                                            payloadSizeKb = size
                                            fetchStatus = "SUCCESS"
                                        }
                                    )
                                }
                            }
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Deporte: $selectedSportQuery",
                                color = TextWhite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(imageVector = Icons.Default.FilterList, contentDescription = null, tint = TextGray, modifier = Modifier.size(12.dp))
                        }
                    }

                    // Status Filter Dropdown Mimic
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .border(1.dp, CarbonBorder, RoundedCornerShape(6.dp))
                            .background(CarbonBackground)
                            .clickable {
                                val list = listOf("ALL", "LIVE", "UPCOMING")
                                val nextIndex = (list.indexOf(selectedStatusQuery) + 1) % list.size
                                selectedStatusQuery = list[nextIndex]

                                scope.launch {
                                    simulateApiCall(
                                        sport = selectedSportQuery,
                                        status = selectedStatusQuery,
                                        onStart = { fetchStatus = "PENDING" },
                                        onComplete = { listEvents, latency, size ->
                                            mockEventsState.clear()
                                            mockEventsState.addAll(listEvents)
                                            latencyMs = latency
                                            payloadSizeKb = size
                                            fetchStatus = "SUCCESS"
                                        }
                                    )
                                }
                            }
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Estado: $selectedStatusQuery",
                                color = TextWhite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = TextGray, modifier = Modifier.size(12.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Stats, fetch and json toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Latencia: ${latencyMs}ms | Tamaño: ${String.format(Locale.US, "%.2f", payloadSizeKb)} KB",
                            color = TextGray,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Raw JSON toggle button
                        OutlinedButton(
                            onClick = { showRawJson = !showRawJson },
                            modifier = Modifier.height(28.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            border = BorderStroke(1.dp, CarbonBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (showRawJson) AthleticNeon else TextWhite
                            ),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Code, contentDescription = null, modifier = Modifier.size(11.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("JSON RAW", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }

                        // Send refresh call
                        Button(
                            onClick = {
                                scope.launch {
                                    simulateApiCall(
                                        sport = selectedSportQuery,
                                        status = selectedStatusQuery,
                                        onStart = { fetchStatus = "PENDING" },
                                        onComplete = { listEvents, latency, size ->
                                            mockEventsState.clear()
                                            mockEventsState.addAll(listEvents)
                                            latencyMs = latency
                                            payloadSizeKb = size
                                            fetchStatus = "SUCCESS"
                                            Toast.makeText(context, "Mock API actualizado con éxito", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            },
                            modifier = Modifier.height(28.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AthleticNeon),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = CarbonBackground, modifier = Modifier.size(11.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("FORZAR FETCH", color = CarbonBackground, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }

                // Smooth unfolding raw JSON inspector panel
                AnimatedVisibility(
                    visible = showRawJson,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .heightIn(max = 180.dp)
                            .background(CarbonBackground, RoundedCornerShape(6.dp))
                            .border(1.dp, CarbonBorder, RoundedCornerShape(6.dp))
                            .verticalScroll(rememberScrollState())
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "MOCK STREAM CONTROLLER ENGINE RESPONSE (JSON RAW FORMAT):",
                            color = AthleticNeon,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Text(
                            text = formattedJsonString,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 12.sp
                        )
                    }
                }
            }
        }

        // Output Display section for matches
        if (fetchStatus == "PENDING") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = AthleticNeon)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Iniciando Handshake HTTP con Mock Endpoint...", color = TextGray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }
        } else {
            val liveEvents = mockEventsState.filter { it.status == "LIVE" }
            val upcomingEvents = mockEventsState.filter { it.status == "UPCOMING" }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                if (liveEvents.isNotEmpty()) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(NeonCoral, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "EVENTOS EN VIVO REPORTANDO AL INSTANTE (${liveEvents.size})",
                                color = TextWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    items(liveEvents, key = { it.id }) { mockEvent ->
                        MockLiveEventCard(
                            event = mockEvent,
                            onOddsSelected = { selection, odds ->
                                val mappedMatch = mapMockToRealModel(mockEvent)
                                viewModel.draftSportsBet(mappedMatch, selection, odds)
                                Toast.makeText(context, "Draft añadido para ${mappedMatch.teamHome} vs ${mappedMatch.teamAway}", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }

                if (upcomingEvents.isNotEmpty()) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = AthleticNeon,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "PRÓXIMOS ENCUENTROS PROGRAMADOS (${upcomingEvents.size})",
                                color = TextWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    items(upcomingEvents, key = { it.id }) { mockEvent ->
                        MockUpcomingEventCard(
                            event = mockEvent,
                            onOddsSelected = { selection, odds ->
                                val mappedMatch = mapMockToRealModel(mockEvent)
                                viewModel.draftSportsBet(mappedMatch, selection, odds)
                                Toast.makeText(context, "Draft deportivo añadido con cuota x$odds", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }

                if (liveEvents.isEmpty() && upcomingEvents.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(imageVector = Icons.Default.SportsBaseball, contentDescription = null, tint = CarbonBorder, modifier = Modifier.size(48.dp))
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "El filtro seleccionado no devolvió resultados del Mock API.",
                                    color = TextGray,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MockLiveEventCard(
    event: MockApiSportEvent,
    onOddsSelected: (String, Double) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CarbonBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(RadiantBlue)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = event.sportType,
                            color = AthleticNeon,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = event.tournament,
                        color = TextGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    LivePulseIndicator()
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${event.minute}'",
                        color = AthleticNeon,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Teams and Score
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = event.teamHome, color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = event.teamAway, color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Text(text = "${event.scoreHome}", color = AthleticNeon, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "${event.scoreAway}", color = AthleticNeon, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Mini statistics view
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CarbonBackground, RoundedCornerShape(6.dp))
                    .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Estadísticas Rápidas API (En Vivo)", color = AthleticNeon, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Posesión: ${event.possessionHome}% - ${100 - event.possessionHome}%", color = TextGray, fontSize = 9.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "Remates local: ${event.shotsHome}", color = TextWhite, fontSize = 9.sp, modifier = Modifier.weight(1f))
                    Text(text = "Remates visita: ${event.shotsAway}", color = TextWhite, fontSize = 9.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick live odds buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OddsBox(
                    label = "1 (Local)",
                    value = String.format(Locale.US, "%.2f", event.oddsHome),
                    modifier = Modifier.weight(1f),
                    onClick = { onOddsSelected(event.teamHome, event.oddsHome) }
                )
                if (event.oddsDraw > 1.01) {
                    OddsBox(
                        label = "X (Empate)",
                        value = String.format(Locale.US, "%.2f", event.oddsDraw),
                        modifier = Modifier.weight(1f),
                        onClick = { onOddsSelected("Empate", event.oddsDraw) }
                    )
                }
                OddsBox(
                    label = "2 (Visita)",
                    value = String.format(Locale.US, "%.2f", event.oddsAway),
                    modifier = Modifier.weight(1f),
                    onClick = { onOddsSelected(event.teamAway, event.oddsAway) }
                )
            }
        }
    }
}

@Composable
fun MockUpcomingEventCard(
    event: MockApiSportEvent,
    onOddsSelected: (String, Double) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CarbonBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(CarbonSurfaceVariant)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = event.sportType,
                            color = TextGray,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = event.tournament,
                        color = TextGray,
                        fontSize = 11.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .background(CarbonBackground, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = event.startsAt, color = RadiantYellow, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Teams display
            Text(
                text = "${event.teamHome} contra ${event.teamAway}",
                color = TextWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Betting Odds
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OddsBox(
                    label = "1",
                    value = String.format(Locale.US, "%.2f", event.oddsHome),
                    modifier = Modifier.weight(1f),
                    onClick = { onOddsSelected(event.teamHome, event.oddsHome) }
                )
                if (event.oddsDraw > 1.01) {
                    OddsBox(
                        label = "X",
                        value = String.format(Locale.US, "%.2f", event.oddsDraw),
                        modifier = Modifier.weight(1f),
                        onClick = { onOddsSelected("Empate", event.oddsDraw) }
                    )
                }
                OddsBox(
                    label = "2",
                    value = String.format(Locale.US, "%.2f", event.oddsAway),
                    modifier = Modifier.weight(1f),
                    onClick = { onOddsSelected(event.teamAway, event.oddsAway) }
                )
            }
        }
    }
}

// Map Mock model to full SportMatch to pipe seamlessly with viewModel basket
private fun mapMockToRealModel(mock: MockApiSportEvent): SportMatch {
    return SportMatch(
        id = mock.id,
        sportType = mock.sportType,
        tournament = mock.tournament,
        teamHome = mock.teamHome,
        teamAway = mock.teamAway,
        scoreHome = mock.scoreHome,
        scoreAway = mock.scoreAway,
        minute = mock.minute,
        oddsHome = mock.oddsHome,
        oddsDraw = mock.oddsDraw,
        oddsAway = mock.oddsAway,
        isLive = mock.isLive,
        status = mock.status,
        possessionHome = mock.possessionHome,
        shotsHome = mock.shotsHome,
        shotsAway = mock.shotsAway,
        passAccuracyHome = 84,
        passAccuracyAway = 81,
        foulsHome = 11,
        foulsAway = 13,
        cornersHome = 5,
        cornersAway = 4,
        teamHomeForm = "V E V D V",
        teamAwayForm = "E E V V D",
        headToHeadRecord = "Registro Face to Face equilibrado de última temporada"
    )
}

// Function simulating a networking delay and returning structured Mock events
private suspend fun simulateApiCall(
    sport: String,
    status: String,
    onStart: () -> Unit,
    onComplete: (List<MockApiSportEvent>, Int, Double) -> Unit
) {
    onStart()
    
    // Simulate API Network Handshake delay
    val simulatedDelay = (120..310).random()
    delay(simulatedDelay.toLong())

    val rawMockList = listOf(
        MockApiSportEvent(
            id = "SM_MOCK_LIVE_1",
            sportType = "FOOTBALL",
            tournament = "UEFA Champions League 🇪🇺",
            teamHome = "Real Madrid CF",
            teamAway = "Manchester City",
            scoreHome = 2,
            scoreAway = 2,
            minute = 71,
            oddsHome = 2.45,
            oddsDraw = 3.20,
            oddsAway = 2.90,
            isLive = true,
            status = "LIVE",
            possessionHome = 53,
            shotsHome = 12,
            shotsAway = 11
        ),
        MockApiSportEvent(
            id = "SM_MOCK_LIVE_2",
            sportType = "BASKETBALL",
            tournament = "NBA Playoffs 🏀",
            teamHome = "Los Angeles Lakers",
            teamAway = "Golden State Warriors",
            scoreHome = 104,
            scoreAway = 102,
            minute = 44,
            oddsHome = 1.70,
            oddsDraw = 1.00,
            oddsAway = 2.25,
            isLive = true,
            status = "LIVE",
            possessionHome = 50,
            shotsHome = 40,
            shotsAway = 39
        ),
        MockApiSportEvent(
            id = "SM_MOCK_LIVE_3",
            sportType = "FOOTBALL",
            tournament = "Copa Libertadores 🏆",
            teamHome = "Boca Juniors (ARG)",
            teamAway = "Palmeiras (BRA)",
            scoreHome = 1,
            scoreAway = 0,
            minute = 54,
            oddsHome = 2.10,
            oddsDraw = 3.00,
            oddsAway = 3.80,
            isLive = true,
            status = "LIVE",
            possessionHome = 44,
            shotsHome = 7,
            shotsAway = 5
        ),
        MockApiSportEvent(
            id = "SM_MOCK_UPC_1",
            sportType = "BASEBALL",
            tournament = "Major League Baseball ⚾",
            teamHome = "New York Yankees",
            teamAway = "Boston Red Sox",
            scoreHome = 0,
            scoreAway = 0,
            minute = 0,
            oddsHome = 1.65,
            oddsDraw = 1.00,
            oddsAway = 2.20,
            isLive = false,
            status = "UPCOMING",
            possessionHome = 50,
            shotsHome = 0,
            shotsAway = 0,
            startsAt = "Hoy, 19:30"
        ),
        MockApiSportEvent(
            id = "SM_MOCK_UPC_2",
            sportType = "TENNIS",
            tournament = "Wimbledon Finals 🎾",
            teamHome = "Carlos Alcaraz",
            teamAway = "Novak Djokovic",
            scoreHome = 0,
            scoreAway = 0,
            minute = 0,
            oddsHome = 1.80,
            oddsDraw = 1.00,
            oddsAway = 1.95,
            isLive = false,
            status = "UPCOMING",
            possessionHome = 50,
            shotsHome = 0,
            shotsAway = 0,
            startsAt = "Mañana, 15:00"
        ),
        MockApiSportEvent(
            id = "SM_MOCK_UPC_3",
            sportType = "FOOTBALL",
            tournament = "Eliminatorias Mundialistas 🌎",
            teamHome = "Venezuela 🇻🇪",
            teamAway = "Argentina 🇦🇷",
            scoreHome = 0,
            scoreAway = 0,
            minute = 0,
            oddsHome = 5.20,
            oddsDraw = 3.90,
            oddsAway = 1.62,
            isLive = false,
            status = "UPCOMING",
            possessionHome = 50,
            shotsHome = 0,
            shotsAway = 0,
            startsAt = "Viernes, 18:00"
        )
    )

    // Filter list sequentially based on request query parameters
    var filtered = rawMockList
    if (sport != "ALL") {
        filtered = filtered.filter { it.sportType == sport }
    }
    if (status != "ALL") {
        filtered = filtered.filter { it.status == status }
    }

    val simulatedPayloadSizeKb = (filtered.size * 0.72) + 0.34
    onComplete(filtered, simulatedDelay, simulatedPayloadSizeKb)
}

// Text Highlighter styling function to output real-time aesthetic JSON Code viewer inside app
private fun buildAnnotatedJsonString(
    status: String,
    endpoint: String,
    querySport: String,
    queryStatus: String,
    timestamp: Long,
    events: List<MockApiSportEvent>
): AnnotatedString {
    return buildAnnotatedString {
        withStyle(style = SpanStyle(color = Color(0xFFC792EA))) { append("{\n") }
        
        // Metadata headers
        appendJsonField("status", status, 1)
        appendJsonField("endpoint", endpoint, 1)
        appendJsonField("query_sport", querySport, 1)
        appendJsonField("query_status", queryStatus, 1)
        appendJsonField("timestamp", timestamp.toString(), 1, isNumeric = true)
        appendJsonField("results_count", events.size.toString(), 1, isNumeric = true)

        // Data list array
        indent(1)
        withStyle(style = SpanStyle(color = Color(0xFFC792EA))) { append("\"data\": [\n") }
        
        events.forEachIndexed { i, ev ->
            indent(2)
            withStyle(style = SpanStyle(color = Color(0xFFC792EA))) { append("{\n") }
            
            appendJsonField("id", ev.id, 3)
            appendJsonField("sport", ev.sportType, 3)
            appendJsonField("tournament", ev.tournament, 3)
            appendJsonField("team_home", ev.teamHome, 3)
            appendJsonField("team_away", ev.teamAway, 3)
            appendJsonField("score_home", ev.scoreHome.toString(), 3, isNumeric = true)
            appendJsonField("score_away", ev.scoreAway.toString(), 3, isNumeric = true)
            appendJsonField("minute", ev.minute.toString(), 3, isNumeric = true)
            
            // Nested object odds
            indent(3)
            withStyle(style = SpanStyle(color = Color(0xFFC792EA))) { append("\"odds\": {\n") }
            appendJsonField("home", ev.oddsHome.toString(), 4, isNumeric = true)
            appendJsonField("draw", ev.oddsDraw.toString(), 4, isNumeric = true)
            appendJsonField("away", ev.oddsAway.toString(), 4, isNumeric = true, lastField = true)
            indent(3)
            withStyle(style = SpanStyle(color = Color(0xFFC792EA))) { append("},\n") }

            appendJsonField("is_live", ev.isLive.toString(), 3, isNumeric = true, isBoolean = true)
            appendJsonField("status", ev.status, 3, lastField = true)

            indent(2)
            withStyle(style = SpanStyle(color = Color(0xFFC792EA))) { 
                append("}")
                if (i < events.size - 1) append(",")
                append("\n")
            }
        }

        indent(1)
        withStyle(style = SpanStyle(color = Color(0xFFC792EA))) { append("]\n") }

        withStyle(style = SpanStyle(color = Color(0xFFC792EA))) { append("}") }
    }
}

private fun AnnotatedString.Builder.indent(level: Int) {
    append("  ".repeat(level))
}

private fun AnnotatedString.Builder.appendJsonField(
    key: String,
    value: String,
    indentation: Int,
    isNumeric: Boolean = false,
    isBoolean: Boolean = false,
    lastField: Boolean = false
) {
    indent(indentation)
    withStyle(style = SpanStyle(color = Color(0xFF82B1FF))) { // sky blue fields
        append("\"$key\"")
    }
    withStyle(style = SpanStyle(color = Color(0xFFE2E2E6))) {
        append(": ")
    }
    
    if (isNumeric) {
        withStyle(style = SpanStyle(color = Color(0xFFF77669))) { // coral numbers
            append(value)
        }
    } else if (isBoolean) {
        withStyle(style = SpanStyle(color = Color(0xFFFF9E2F))) { // orange booleans
            append(value)
        }
    } else {
        withStyle(style = SpanStyle(color = Color(0xFFC3E88D))) { // green strings
            append("\"$value\"")
        }
    }

    if (!lastField) {
        withStyle(style = SpanStyle(color = Color(0xFFE2E2E6))) {
            append(",")
        }
    }
    append("\n")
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

