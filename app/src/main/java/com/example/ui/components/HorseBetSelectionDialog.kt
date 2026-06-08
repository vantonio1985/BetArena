package com.example.ui.components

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
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.HorseRunner
import com.example.model.RaceEvent
import com.example.ui.theme.*

@Composable
fun HorseBetSelectionDialog(
    race: RaceEvent,
    onDismiss: () -> Unit,
    onConfirmBet: (selection: String, odds: Double) -> Unit
) {
    val betTypes = listOf(
        "WIN" to "Ganador",
        "PLACE" to "Placer (2)",
        "SHOW" to "Show (3)",
        "EXACTA" to "Exacta",
        "EXACTA_BOX" to "Exacta Box",
        "TRIFECTA" to "Trifecta",
        "TRIFECTA_BOX" to "Trifecta Box",
        "SUPERFECTA" to "Superfecta"
    )

    var selectedType by remember { mutableStateOf("WIN") }

    // Selection holders
    var singleSelectedHorse by remember { mutableStateOf<HorseRunner?>(race.runners.firstOrNull()) }
    
    // For Box Bets (Checkbox Selection)
    val boxSelectedHorses = remember { mutableStateListOf<HorseRunner>() }
    // Ensure box selection only has valid elements when type changes
    LaunchedEffect(selectedType) {
        boxSelectedHorses.clear()
        if (selectedType == "EXACTA_BOX") {
            // Pre-select first 2 horses
            boxSelectedHorses.addAll(race.runners.take(2))
        } else if (selectedType == "TRIFECTA_BOX") {
            // Pre-select first 3 horses
            boxSelectedHorses.addAll(race.runners.take(3))
        }
    }

    // For Exacta / Trifecta / Superfecta straight selections
    var straight1s by remember { mutableStateOf<HorseRunner?>(race.runners.getOrNull(0)) }
    var straight2s by remember { mutableStateOf<HorseRunner?>(race.runners.getOrNull(1)) }
    var straight3s by remember { mutableStateOf<HorseRunner?>(race.runners.getOrNull(2)) }
    var straight4s by remember { mutableStateOf<HorseRunner?>(race.runners.getOrNull(3)) }

    // Helpers for dropdown triggers
    var dropDownStage by remember { mutableStateOf<String?>(null) } // "1", "2", "3", "4"

    // Dynamic calculations
    val (computedSelection, computedOdds) = remember(
        selectedType, singleSelectedHorse, boxSelectedHorses.size, straight1s, straight2s, straight3s, straight4s
    ) {
        when (selectedType) {
            "WIN" -> {
                val h = singleSelectedHorse
                if (h != null) {
                    "[Ganador] ${h.name}" to h.odds
                } else "" to 0.0
            }
            "PLACE" -> {
                val h = singleSelectedHorse
                if (h != null) {
                    "[Placer (Segundo)] ${h.name}" to (h.odds * 0.45).coerceAtLeast(1.10)
                } else "" to 0.0
            }
            "SHOW" -> {
                val h = singleSelectedHorse
                if (h != null) {
                    "[Show (Tercero)] ${h.name}" to (h.odds * 0.25).coerceAtLeast(1.05)
                } else "" to 0.0
            }
            "EXACTA" -> {
                val h1 = straight1s
                val h2 = straight2s
                if (h1 != null && h2 != null && h1.id != h2.id) {
                    "[Exacta] 1º ${h1.name} | 2º ${h2.name}" to (h1.odds * h2.odds * 0.60).coerceAtLeast(2.00)
                } else "" to 0.0
            }
            "EXACTA_BOX" -> {
                if (boxSelectedHorses.size == 2) {
                    val hA = boxSelectedHorses[0]
                    val hB = boxSelectedHorses[1]
                    "[Exacta Box] ${hA.name} y ${hB.name}" to (hA.odds * hB.odds * 0.30).coerceAtLeast(1.50)
                } else "" to 0.0
            }
            "TRIFECTA" -> {
                val h1 = straight1s
                val h2 = straight2s
                val h3 = straight3s
                if (h1 != null && h2 != null && h3 != null && h1.id != h2.id && h1.id != h3.id && h2.id != h3.id) {
                    "[Trifecta] 1º ${h1.name} | 2º ${h2.name} | 3º ${h3.name}" to (h1.odds * h2.odds * h3.odds * 0.40).coerceAtLeast(5.00)
                } else "" to 0.0
            }
            "TRIFECTA_BOX" -> {
                if (boxSelectedHorses.size == 3) {
                    val hA = boxSelectedHorses[0]
                    val hB = boxSelectedHorses[1]
                    val hC = boxSelectedHorses[2]
                    "[Trifecta Box] ${hA.name} + ${hB.name} + ${hC.name}" to (hA.odds * hB.odds * hC.odds * 0.07).coerceAtLeast(2.00)
                } else "" to 0.0
            }
            "SUPERFECTA" -> {
                val h1 = straight1s
                val h2 = straight2s
                val h3 = straight3s
                val h4 = straight4s
                if (h1 != null && h2 != null && h3 != null && h4 != null &&
                    h1.id != h2.id && h1.id != h3.id && h1.id != h4.id &&
                    h2.id != h3.id && h2.id != h4.id && h3.id != h4.id) {
                    val rawOdds = h1.odds * h2.odds * h3.odds * h4.odds * 0.25
                    "[Superfecta] 1º ${h1.name} | 2º ${h2.name} | 3º ${h3.name} | 4º ${h4.name}" to rawOdds.coerceIn(10.0, 1000.0)
                } else "" to 0.0
            }
            else -> "" to 0.0
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            colors = CardDefaults.cardColors(containerColor = CarbonSurface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CarbonBorder)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "APUESTAS DE HIPISMO",
                            color = AthleticNeon,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = race.name,
                            color = TextWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar", tint = TextWhite)
                    }
                }

                Divider(color = CarbonBorder, modifier = Modifier.padding(vertical = 10.dp))

                // Scrollable content
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. Bet Type Category Selection Scroll row
                    item {
                        Text(
                            text = "TIPO DE APUESTA",
                            color = TextGray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        androidx.compose.foundation.lazy.LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(betTypes) { (type, label) ->
                                FilterChip(
                                    selected = selectedType == type,
                                    onClick = { selectedType = type },
                                    label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RadiantBlue,
                                        selectedLabelColor = TextWhite,
                                        containerColor = CarbonSurfaceVariant,
                                        labelColor = TextGray
                                    )
                                )
                            }
                        }
                    }

                    // 2. Guide description of the selected bet type
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CarbonSurfaceVariant, RoundedCornerShape(6.dp))
                                .padding(8.dp)
                        ) {
                            val desc = when (selectedType) {
                                "WIN" -> "El caballo que elijas debe ganar el 1º lugar."
                                "PLACE" -> "El caballo elegido debe registrarse en 1º o 2º lugar."
                                "SHOW" -> "El caballo elegido debe culminar podio: 1º, 2º o 3º lugar."
                                "EXACTA" -> "Selecciona 2 caballos que queden exactamente 1º y 2º en el orden preciso."
                                "EXACTA_BOX" -> "Selecciona 2 caballos. Ganas si finalizan 1º y 2º en cualquier orden."
                                "TRIFECTA" -> "Selecciona 3 caballos que logren 1º, 2º y 3º en el orden específico."
                                "TRIFECTA_BOX" -> "Selecciona 3 caballos. Ganas si finalizan en el podio de 1º, 2º y 3º en cualquier orden."
                                "SUPERFECTA" -> "Escoge los 4 caballos que saldrán en las primeras 4 posiciones en el orden exacto."
                                else -> ""
                            }
                            Text(text = desc, color = AthleticNeon, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    // 3. Selection inputs based on the mode
                    item {
                        Text(
                            text = "HAGA SUS SELECCIONES",
                            color = TextGray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (selectedType == "WIN" || selectedType == "PLACE" || selectedType == "SHOW") {
                        // Standard single horse
                        items(race.runners) { runner ->
                            val isSelected = singleSelectedHorse?.id == runner.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) RadiantBlue.copy(alpha = 0.2f) else CarbonSurfaceVariant)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) RadiantBlue else CarbonBorder,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { singleSelectedHorse = runner }
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { singleSelectedHorse = runner },
                                        colors = RadioButtonDefaults.colors(selectedColor = RadiantBlue)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "${runner.gateNumber}. ${runner.name}", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                val computedValue = when (selectedType) {
                                    "WIN" -> runner.odds
                                    "PLACE" -> (runner.odds * 0.45).coerceAtLeast(1.10)
                                    else -> (runner.odds * 0.25).coerceAtLeast(1.05)
                                }
                                val formattedComputedValue = try {
                                    String.format(java.util.Locale.US, "%.2f", computedValue)
                                } catch (e: Exception) {
                                    computedValue.toString()
                                }
                                Text(
                                    text = "Cuota: x$formattedComputedValue",
                                    color = RadiantYellow,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else if (selectedType == "EXACTA_BOX" || selectedType == "TRIFECTA_BOX") {
                        // Box bets allows selection of checkboxes
                        val limit = if (selectedType == "EXACTA_BOX") 2 else 3
                        items(race.runners) { runner ->
                            val isChecked = boxSelectedHorses.any { it.id == runner.id }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isChecked) RadiantBlue.copy(alpha = 0.2f) else CarbonSurfaceVariant)
                                    .border(
                                        width = 1.dp,
                                        color = if (isChecked) RadiantBlue else CarbonBorder,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        if (isChecked) {
                                            boxSelectedHorses.removeIf { it.id == runner.id }
                                        } else {
                                            if (boxSelectedHorses.size < limit) {
                                                boxSelectedHorses.add(runner)
                                            }
                                        }
                                    }
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { checked ->
                                            if (checked) {
                                                if (boxSelectedHorses.size < limit) {
                                                    boxSelectedHorses.add(runner)
                                                }
                                            } else {
                                                boxSelectedHorses.removeIf { it.id == runner.id }
                                            }
                                        },
                                        colors = CheckboxDefaults.colors(checkedColor = RadiantBlue)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "${runner.gateNumber}. ${runner.name}", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = "Cuota Win: x${runner.odds}",
                                    color = TextGray,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        item {
                            val missing = limit - boxSelectedHorses.size
                            if (missing > 0) {
                                Text(
                                    text = "Falta seleccionar $missing caballo(s) para habilitar esta apuesta Box.",
                                    color = NeonCoral,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    } else {
                        // Straight Position selectors for EXACTA, TRIFECTA, SUPERFECTA
                        val stages = mutableListOf("1" to "1º Lugar")
                        stages.add("2" to "2º Lugar")
                        if (selectedType == "TRIFECTA" || selectedType == "SUPERFECTA") {
                            stages.add("3" to "3º Lugar")
                        }
                        if (selectedType == "SUPERFECTA") {
                            stages.add("4" to "4º Lugar")
                        }

                        items(stages) { (code, label) ->
                            val currentAssignedValue = when (code) {
                                "1" -> straight1s
                                "2" -> straight2s
                                "3" -> straight3s
                                "4" -> straight4s
                                else -> null
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(CarbonSurfaceVariant, RoundedCornerShape(8.dp))
                                    .border(1.dp, CarbonBorder, RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = label, color = RadiantYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(CarbonBorder)
                                            .clickable { dropDownStage = if (dropDownStage == code) null else code }
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = currentAssignedValue?.name ?: "Elegir Caballo",
                                            color = if (currentAssignedValue != null) TextWhite else TextGray,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Elegir", tint = TextWhite, modifier = Modifier.size(16.dp))
                                    }
                                }

                                if (dropDownStage == code) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        // List all runners except those already assigned to other positions
                                        val restrictedRunnerIds = mutableListOf<String>()
                                        if (code != "1" && straight1s != null) restrictedRunnerIds.add(straight1s!!.id)
                                        if (code != "2" && straight2s != null) restrictedRunnerIds.add(straight2s!!.id)
                                        if (code != "3" && straight3s != null) restrictedRunnerIds.add(straight3s!!.id)
                                        if (code != "4" && straight4s != null) restrictedRunnerIds.add(straight4s!!.id)

                                        race.runners.filter { !restrictedRunnerIds.contains(it.id) }.forEach { r ->
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(CarbonBorder, RoundedCornerShape(4.dp))
                                                    .clickable {
                                                        when (code) {
                                                            "1" -> straight1s = r
                                                            "2" -> straight2s = r
                                                            "3" -> straight3s = r
                                                            "4" -> straight4s = r
                                                        }
                                                        dropDownStage = null
                                                    }
                                                    .padding(8.dp)
                                            ) {
                                                Text(text = "${r.gateNumber}. ${r.name} (x${r.odds} odds)", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Validation warning
                        item {
                            val uniqueSize = listOfNotNull(straight1s?.id, straight2s?.id,
                                if (selectedType == "TRIFECTA" || selectedType == "SUPERFECTA") straight3s?.id else null,
                                if (selectedType == "SUPERFECTA") straight4s?.id else null
                            ).distinct().size

                            val expectedSize = when (selectedType) {
                                "EXACTA" -> 2
                                "TRIFECTA" -> 3
                                "SUPERFECTA" -> 4
                                else -> 0
                            }

                            if (uniqueSize < expectedSize) {
                                Text(
                                    text = "Debes seleccionar caballos distintos para cada posición para habilitar la apuesta.",
                                    color = NeonCoral,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom overview of the selected bet slips
                if (computedSelection.isNotEmpty() && computedOdds > 0.0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(RadiantBlue.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .border(1.dp, RadiantBlue.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Cuota Compuesta:", color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "x" + try {
                                        String.format(java.util.Locale.US, "%.2f", computedOdds)
                                    } catch (e: Exception) {
                                        computedOdds.toString()
                                    },
                                    color = RadiantYellow,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Pronóstico: $computedSelection",
                                color = TextWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Action confirm button
                    Button(
                        onClick = {
                            onConfirmBet(computedSelection, computedOdds)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AthleticNeon, contentColor = CarbonBackground),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Agregar al Cupón", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                } else {
                    Button(
                        onClick = {},
                        enabled = false,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CarbonSurfaceVariant,
                            disabledContainerColor = CarbonSurfaceVariant,
                            disabledContentColor = TextGray
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = "Completa la Selección", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
