package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.BetTicketSection
import com.example.ui.screens.AiAnalystTab
import com.example.ui.screens.BetsTab
import com.example.ui.screens.HorseTab
import com.example.ui.screens.SportsTab
import com.example.ui.screens.SupportTab
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.AthleticNeon
import com.example.ui.theme.CarbonBackground
import com.example.ui.theme.CarbonBorder
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.RadiantYellow
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TextGray
import com.example.ui.viewmodel.BetViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: BetViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                BetArenaApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BetArenaApp(viewModel: BetViewModel) {
    val wallet by viewModel.walletState.collectAsState()
    val betTicketDraft by viewModel.betTicketDraft.collectAsState()
    val context = LocalContext.current

    var currentScreenTab by remember { mutableStateOf("SPORTS") } // "SPORTS", "HORSES", "BETS", "AI"

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "BETARENA",
                            color = AthleticNeon,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            letterSpacing = 1.5.sp
                        )

                        // Wallet Balance pill
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(30.dp))
                                .background(CarbonBorder)
                                .clickable {
                                    viewModel.reloadWalletBalance()
                                    Toast.makeText(context, "Balance recargado (+$500.00)", Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = "Billetera",
                                tint = RadiantYellow,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$" + String.format("%.2f", wallet.balance),
                                color = TextWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Recargar",
                                tint = AthleticNeon,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CarbonSurface,
                    titleContentColor = TextWhite
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = CarbonSurface,
                tonalElevation = 8.dp,
                modifier = Modifier.testTag("app_navigation_bar")
            ) {
                NavigationBarItem(
                    selected = currentScreenTab == "SPORTS",
                    onClick = { currentScreenTab = "SPORTS" },
                    icon = { Icon(imageVector = Icons.Default.SportsSoccer, contentDescription = "Deportes") },
                    label = { Text("Deportes", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CarbonBackground,
                        selectedTextColor = AthleticNeon,
                        indicatorColor = AthleticNeon,
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray
                    ),
                    modifier = Modifier.testTag("nav_sports_tab")
                )

                NavigationBarItem(
                    selected = currentScreenTab == "HORSES",
                    onClick = { currentScreenTab = "HORSES" },
                    icon = { Icon(imageVector = Icons.Default.DirectionsRun, contentDescription = "Hípica") },
                    label = { Text("Hípica", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CarbonBackground,
                        selectedTextColor = AthleticNeon,
                        indicatorColor = AthleticNeon,
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray
                    ),
                    modifier = Modifier.testTag("nav_horses_tab")
                )

                NavigationBarItem(
                    selected = currentScreenTab == "BETS",
                    onClick = { currentScreenTab = "BETS" },
                    icon = { Icon(imageVector = Icons.Default.ReceiptLong, contentDescription = "Mis Apuestas") },
                    label = { Text("Mis Apuestas", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CarbonBackground,
                        selectedTextColor = AthleticNeon,
                        indicatorColor = AthleticNeon,
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray
                    ),
                    modifier = Modifier.testTag("nav_bets_tab")
                )

                NavigationBarItem(
                    selected = currentScreenTab == "AI",
                    onClick = { currentScreenTab = "AI" },
                    icon = { Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Asesor IA") },
                    label = { Text("Asesor IA", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CarbonBackground,
                        selectedTextColor = AthleticNeon,
                        indicatorColor = AthleticNeon,
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray
                    ),
                    modifier = Modifier.testTag("nav_ai_tab")
                )

                NavigationBarItem(
                    selected = currentScreenTab == "SUPPORT",
                    onClick = { currentScreenTab = "SUPPORT" },
                    icon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Soporte") },
                    label = { Text("Soporte", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CarbonBackground,
                        selectedTextColor = AthleticNeon,
                        indicatorColor = AthleticNeon,
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray
                    ),
                    modifier = Modifier.testTag("nav_support_tab")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(CarbonBackground)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Content Pane
                Box(modifier = Modifier.weight(1f)) {
                    when (currentScreenTab) {
                        "SPORTS" -> SportsTab(viewModel = viewModel)
                        "HORSES" -> HorseTab(viewModel = viewModel)
                        "BETS" -> BetsTab(viewModel = viewModel)
                        "AI" -> AiAnalystTab(viewModel = viewModel)
                        "SUPPORT" -> SupportTab(viewModel = viewModel)
                    }
                }
            }

            // Ticket bottom sheet overlay
            BetTicketSection(
                draft = betTicketDraft,
                userBalance = wallet.balance,
                onCancel = { viewModel.clearDraft() },
                onConfirm = { stake ->
                    viewModel.confirmDraftBet(
                        stake = stake,
                        onSuccess = {
                            Toast.makeText(context, "¡Apuesta Realizada con Éxito!", Toast.LENGTH_SHORT).show()
                        },
                        onError = { errMsg ->
                            Toast.makeText(context, "Error: $errMsg", Toast.LENGTH_SHORT).show()
                        }
                    )
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
