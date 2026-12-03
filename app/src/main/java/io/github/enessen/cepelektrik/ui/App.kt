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
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material.icons.outlined.ElectricMeter
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.Grass
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.SwapHoriz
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
    CepTheme {
        val nav = rememberNavController()
        val entry by nav.currentBackStackEntryAsState()
        val current = Tool.entries.firstOrNull { it.route == entry?.destination?.route }
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(current?.title ?: "Elektrikçi Cep") },
                    navigationIcon = {
                        if (current != null) IconButton(onClick = { nav.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                        } else Icon(Icons.Outlined.Bolt, null, Modifier.padding(start = 12.dp))
                    },
                )
            },
        ) { pad ->
            NavHost(nav, startDestination = "home", modifier = Modifier.padding(pad)) {
                composable("home") { Home { nav.navigate(it.route) } }
                composable(Tool.CABLE.route) { CableScreen() }
                composable(Tool.DROP.route) { VoltageDropScreen() }
                composable(Tool.SHORT.route) { ShortCircuitScreen() }
                composable(Tool.MOTOR.route) { MotorScreen() }
                composable(Tool.ANALOG.route) { AnalogScreen() }
                composable(Tool.COMP.route) { CompensationScreen() }
                composable(Tool.EARTH.route) { EarthingScreen() }
                composable(Tool.CONVERT.route) { ConverterScreen() }
                composable(Tool.REF.route) { ReferenceScreen() }
                composable(Tool.FAULT.route) { FaultCodeScreen() }
                composable(Tool.SAP.route) { SapScreen() }
            }
        }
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
                    Text(t.title, style = MaterialTheme.typography.titleMedium)
                    Text(t.subtitle, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
