package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.BetTicketSection
import com.example.ui.screens.AiAnalystTab
import com.example.ui.screens.BetsTab
import com.example.ui.screens.HorseTab
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ProfileTab
import com.example.ui.screens.SportsTab
import com.example.ui.theme.AthleticNeon
import com.example.ui.theme.CarbonBackground
import com.example.ui.theme.CarbonBorder
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.RadiantYellow
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextWhite
import com.example.ui.viewmodel.BetViewModel
import kotlinx.coroutines.launch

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
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentScreenTab by remember { mutableStateOf("SPORTS") } // "SPORTS", "HORSES", "BETS", "AI", "SUPPORT"

    if (!wallet.isLoggedIn) {
        LoginScreen(viewModel = viewModel)
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = CarbonSurface,
                        contentColor = TextWhite,
                        actionColor = AthleticNeon,
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 12.dp),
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
                                    currentScreenTab = "SUPPORT"
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(
                                            "Abriendo tu Panel de Usuario",
                                            duration = SnackbarDuration.Short
                                        )
                                    }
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
                            
                            val formattedBalance = try {
                                when (wallet.selectedCurrency) {
                                    "VES" -> "Bs. " + String.format(java.util.Locale.US, "%,.2f", wallet.balance)
                                    "USD" -> "$" + String.format(java.util.Locale.US, "%,.2f", wallet.balance)
                                    "EUR" -> "€" + String.format(java.util.Locale.US, "%,.2f", wallet.balance)
                                    "BTC" -> "₿" + String.format(java.util.Locale.US, "%.5f", wallet.balance)
                                    "ETH" -> "Ξ" + String.format(java.util.Locale.US, "%.4f", wallet.balance)
                                    else -> "$" + String.format(java.util.Locale.US, "%,.2f", wallet.balance)
                                }
                            } catch (e: Exception) {
                                "${wallet.selectedCurrency} " + String.format(java.util.Locale.US, "%.2f", wallet.balance)
                            }

                            Text(
                                text = formattedBalance,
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
                    label = {
                        Text(
                            "Deportes",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    },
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
                    icon = { Icon(painter = painterResource(id = R.drawable.ic_hipismo), contentDescription = "Hipismo", modifier = Modifier.size(24.dp)) },
                    label = {
                        Text(
                            "Hipismo",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    },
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
                    icon = { Icon(imageVector = Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = "Mis Apuestas") },
                    label = {
                        Text(
                            "Apuestas",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    },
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
                    icon = {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Analista IA"
                        )
                    },
                    label = {
                        Text(
                            "IA",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    },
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
                    icon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Usuario") },
                    label = {
                        Text(
                            "Usuario",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    },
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
                        "SUPPORT" -> ProfileTab(viewModel = viewModel)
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
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("¡Apuesta Realizada con Éxito!")
                            }
                        },
                        onError = { errMsg ->
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Error: $errMsg")
                            }
                        }
                    )
                },
                currency = wallet.selectedCurrency,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
  }
}
