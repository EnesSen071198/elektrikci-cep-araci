package io.github.enessen.cepelektrik.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material.icons.outlined.ElectricMeter
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.Grass
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SettingsInputComponent
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

enum class Tool(val route: String, val title: String, val subtitle: String, val icon: ImageVector) {
    CABLE("cable", "Kablo Kesiti", "Cable sizing", Icons.Outlined.Cable),
    DROP("drop", "Gerilim Düşümü", "Voltage drop", Icons.Outlined.TrendingDown),
    SHORT("short", "Kısa Devre & Şalter", "Isc, MCB / MCCB", Icons.Outlined.FlashOn),
    MOTOR("motor", "Motor Akımı", "Motor rated current", Icons.Outlined.SettingsInputComponent),
    TROUBLE("trouble", "Motor Arıza Teşhisi", "Belirti → neden → kontrol", Icons.Outlined.Build),
    ANALOG("analog", "4–20 mA Ölçek", "Scaling, PLC raw, NE 43", Icons.Outlined.Sensors),
    COMP("comp", "Kompanzasyon", "Power factor (cos φ)", Icons.Outlined.ElectricMeter),
    EARTH("earth", "Topraklama", "Earthing / Zs", Icons.Outlined.Grass),
    CONVERT("convert", "Birim Çevirici", "kW↔HP, AWG, renk kodu", Icons.Outlined.SwapHoriz),
    REF("ref", "IP / IK / Renkler", "Koruma sınıfı, kablo renkleri", Icons.Outlined.Palette),
    FAULT("fault", "ABB Arıza Kodları", "ACS580 / ACS880", Icons.Outlined.Memory),
    SAP("sap", "SAP PM", "İşlem kodu kopya kâğıdı", Icons.Outlined.ListAlt),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val appState = androidx.compose.runtime.remember { AppState(context.applicationContext) }
    val themeMode by appState.theme
    val lang by appState.lang
    CepTheme(themeMode) {
        androidx.compose.runtime.CompositionLocalProvider(LocalAppState provides appState, LocalLang provides lang) {
            val accepted by appState.disclaimerAccepted
            if (!accepted) DisclaimerDialog { appState.acceptDisclaimer() }
            val nav = rememberNavController()
            val entry by nav.currentBackStackEntryAsState()
            val route = entry?.destination?.route
            val current = Tool.entries.firstOrNull { it.route == route }
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                tx(
                                    current?.title ?: when (route) {
                                        "history" -> "Hesap Geçmişi"
                                        "settings" -> "Ayarlar"
                                        else -> "Elektrikçi Cep"
                                    },
                                ),
                            )
                        },
                        actions = {
                            if (route == "home") {
                                IconButton(onClick = { nav.navigate("history") }) {
                                    Icon(Icons.Outlined.History, contentDescription = tx("Hesap geçmişi"))
                                }
                                IconButton(onClick = { nav.navigate("settings") }) {
                                    Icon(Icons.Outlined.Settings, contentDescription = tx("Ayarlar"))
                                }
                            }
                        },
                        navigationIcon = {
                            if (route != null && route != "home") {
                                IconButton(onClick = { nav.popBackStack() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tx("Geri"))
                                }
                            } else {
                                Icon(Icons.Outlined.Bolt, null, Modifier.padding(start = 12.dp))
                            }
                        },
                    )
                },
            ) { pad ->
                NavHost(nav, startDestination = "home", modifier = Modifier.padding(pad)) {
                    composable("home") { Home { nav.navigate(it.route) } }
                    composable("history") { HistoryScreen() }
                    composable("settings") { SettingsScreen() }
                    tool(Tool.CABLE) { CableScreen() }
                    tool(Tool.DROP) { VoltageDropScreen() }
                    tool(Tool.SHORT) { ShortCircuitScreen() }
                    tool(Tool.MOTOR) { MotorScreen() }
                    tool(Tool.TROUBLE) { TroubleshootScreen() }
                    tool(Tool.ANALOG) { AnalogScreen() }
                    tool(Tool.COMP) { CompensationScreen() }
                    tool(Tool.EARTH) { EarthingScreen() }
                    tool(Tool.CONVERT) { ConverterScreen() }
                    tool(Tool.REF) { ReferenceScreen() }
                    tool(Tool.FAULT) { FaultCodeScreen() }
                    tool(Tool.SAP) { SapScreen() }
                }
            }
        }
    }
}

private fun androidx.navigation.NavGraphBuilder.tool(t: Tool, content: @Composable () -> Unit) {
    composable(t.route) {
        androidx.compose.runtime.CompositionLocalProvider(LocalToolTitle provides t.title) { content() }
    }
}

@Composable
private fun Home(open: (Tool) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(160.dp),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(Tool.entries) { t ->
            Card(onClick = { open(t) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(t.icon, null, tint = MaterialTheme.colorScheme.primary)
                    Text(tx(t.title), style = MaterialTheme.typography.titleMedium)
                    Text(tx(t.subtitle), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun DisclaimerDialog(onAccept: () -> Unit) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = {},
        title = { Text(tx("Sorumluluk reddi")) },
        text = { Text(tx(DISCLAIMER)) },
        confirmButton = { androidx.compose.material3.TextButton(onClick = onAccept) { Text(tx("Anladım")) } },
    )
}

const val DISCLAIMER =
    "Bu uygulama ön boyutlandırma ve sahada hızlı başvuru içindir. Sonuçlar; proje onayı, ölçüm, " +
        "üretici kataloğu ve yetkili mühendis kararı yerine geçmez. Tablolar ve arıza kodları kaynaklarıyla " +
        "birlikte verilmiştir; kritik işlerde asıl standart ve kılavuzla kontrol et. " +
        "Elektrik işleri yalnızca yetkili kişilerce, enerji kesilip güvenlik önlemleri alınarak yapılmalıdır."
