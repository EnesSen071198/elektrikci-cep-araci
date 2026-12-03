package io.github.enessen.cepelektrik.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ElectricMeter
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.Grass
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Power
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SettingsInputComponent
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

/** Ana ekrandaki gruplar. Yeni araç eklerken yalnızca [Tool] içinde kategorisini vermek yeterli. */
enum class Category(val title: String, val icon: ImageVector) {
    CALC("Hesaplar", Icons.Outlined.Calculate),
    MOTOR("Motor & Sürücü", Icons.Outlined.Speed),
    AUTOMATION("Otomasyon", Icons.Outlined.Memory),
    MAINTENANCE("Bakım & Güvenlik", Icons.Outlined.HealthAndSafety),
    REFERENCE("Başvuru", Icons.Outlined.Book),
}

enum class Tool(
    val route: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val category: Category,
) {
    CABLE("cable", "Kablo Kesiti", "Cable sizing", Icons.Outlined.Cable, Category.CALC),
    DROP("drop", "Gerilim Düşümü", "Voltage drop", Icons.Outlined.TrendingDown, Category.CALC),
    SHORT("short", "Kısa Devre & Şalter", "Isc, MCB / MCCB", Icons.Outlined.FlashOn, Category.CALC),
    TRAFO("trafo", "Trafo Seçimi", "kVA, yüklenme, Isc", Icons.Outlined.Power, Category.CALC),
    COMP("comp", "Kompanzasyon", "Power factor (cos φ)", Icons.Outlined.ElectricMeter, Category.CALC),
    EARTH("earth", "Topraklama", "Earthing / Zs", Icons.Outlined.Grass, Category.CALC),
    MOTOR("motor", "Motor Akımı", "Motor rated current", Icons.Outlined.SettingsInputComponent, Category.MOTOR),
    TROUBLE("trouble", "Motor Arıza Teşhisi", "Belirti → neden → kontrol", Icons.Outlined.Build, Category.MOTOR),
    PARAMS("params", "ACS580/880 Devreye Alma", "Parametre rehberi: 99.xx, rampa, AI", Icons.Outlined.Tune, Category.MOTOR),
    FAULT("fault", "ABB Arıza Kodları", "ACS580 / ACS880", Icons.Outlined.ReportProblem, Category.MOTOR),
    ANALOG("analog", "4–20 mA Ölçek", "Scaling, PLC raw, NE 43", Icons.Outlined.Sensors, Category.AUTOMATION),
    INSULATION("insulation", "İzolasyon Direnci", "Megger: PI, DAR, 40 °C düzeltme", Icons.Outlined.Shield, Category.MAINTENANCE),
    CHECKLIST("checklist", "Kontrol Listeleri", "LOTO, 5 kural, pano bakım", Icons.Outlined.Checklist, Category.MAINTENANCE),
    AUTOMATION("automation", "PLC & Haberleşme", "S7, Modbus CRC, Profibus, Profinet", Icons.Outlined.Router, Category.AUTOMATION),
    SAP("sap", "SAP PM", "İşlem kodu kopya kâğıdı", Icons.Outlined.Inventory2, Category.MAINTENANCE),
    CONVERT("convert", "Birim Çevirici", "kW↔HP, AWG, renk kodu", Icons.Outlined.SwapHoriz, Category.REFERENCE),
    REF("ref", "IP / IK / Renkler", "Koruma sınıfı, kablo renkleri", Icons.Outlined.Palette, Category.REFERENCE),
}

private enum class Tab(val route: String, val title: String, val icon: ImageVector) {
    TOOLS("home", "Araçlar", Icons.Outlined.Apps),
    HISTORY("history", "Geçmiş", Icons.Outlined.History),
    SETTINGS("settings", "Ayarlar", Icons.Outlined.Settings),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    val context = LocalContext.current
    val appState = remember { AppState(context.applicationContext) }
    val themeMode by appState.theme
    val lang by appState.lang
    CepTheme(themeMode) {
        CompositionLocalProvider(LocalAppState provides appState, LocalLang provides lang) {
            val accepted by appState.disclaimerAccepted
            if (!accepted) DisclaimerDialog { appState.acceptDisclaimer() }
            val nav = rememberNavController()
            val entry by nav.currentBackStackEntryAsState()
            val route = entry?.destination?.route
            val tool = Tool.entries.firstOrNull { it.route == route }
            val tab = Tab.entries.firstOrNull { it.route == route }
            Scaffold(
                containerColor = MaterialTheme.colorScheme.surface,
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                        title = {
                            Text(
                                tx(tool?.title ?: if (tab == null || tab == Tab.TOOLS) "Elektrikçi Cep" else tab.title),
                                fontWeight = FontWeight.SemiBold,
                            )
                        },
                        navigationIcon = {
                            if (tool != null) {
                                IconButton(onClick = { nav.popBackStack() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tx("Geri"))
                                }
                            } else {
                                Icon(
                                    Icons.Outlined.Bolt, null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(start = 16.dp, end = 4.dp),
                                )
                            }
                        },
                    )
                },
                bottomBar = {
                    if (tool == null) {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                            Tab.entries.forEach { t ->
                                NavigationBarItem(
                                    selected = tab == t,
                                    onClick = {
                                        nav.navigate(t.route) {
                                            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(t.icon, null) },
                                    label = { Text(tx(t.title)) },
                                )
                            }
                        }
                    }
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
                    tool(Tool.INSULATION) { InsulationScreen() }
                    tool(Tool.CHECKLIST) { ChecklistScreen() }
                    tool(Tool.PARAMS) { DriveParamScreen() }
                    tool(Tool.AUTOMATION) { AutomationScreen() }
                    tool(Tool.TRAFO) { TransformerScreen() }
                }
            }
        }
    }
}

private fun NavGraphBuilder.tool(t: Tool, content: @Composable () -> Unit) {
    composable(t.route) {
        CompositionLocalProvider(LocalToolTitle provides t.title) { content() }
    }
}

/** Türkçe karakter ve büyük/küçük harf duyarsız arama anahtarı. */
private fun String.searchKey(): String = lowercase()
    .replace('ı', 'i').replace('ş', 's').replace('ğ', 'g').replace('ü', 'u')
    .replace('ö', 'o').replace('ç', 'c').replace("̇", "")

@Composable
private fun Home(open: (Tool) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<Category?>(null) }
    val haystack = Tool.entries.associateWith {
        "${it.title} ${it.subtitle} ${tx(it.title)} ${tx(it.subtitle)} ${it.category.title}".searchKey()
    }
    val q = query.trim().searchKey()
    val visible = Tool.entries.filter { (category == null || it.category == category) && (q.isEmpty() || q in haystack.getValue(it)) }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(320.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(tx("Araç ara: kablo, motor, 4–20…")) },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                trailingIcon = {
                    if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Outlined.Close, tx("Temizle")) }
                },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                FilterChip(selected = category == null, onClick = { category = null }, label = { Text(tx("Tümü")) })
                Category.entries.filter { c -> Tool.entries.any { it.category == c } }.forEach { c ->
                    FilterChip(
                        selected = category == c,
                        onClick = { category = if (category == c) null else c },
                        label = { Text(tx(c.title)) },
                        leadingIcon = { Icon(c.icon, null, Modifier.size(18.dp)) },
                    )
                }
            }
        }
        Category.entries.forEach { c ->
            val list = visible.filter { it.category == c }
            if (list.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "h_${c.name}") { SectionHeader(c) }
                items(list, key = { it.route }) { ToolRow(it) { open(it) } }
            }
        }
        if (visible.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(tx("Eşleşen araç yok."), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(8.dp))
            }
        }
    }
}

@Composable
private fun SectionHeader(c: Category) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 12.dp, bottom = 2.dp, start = 4.dp),
    ) {
        Icon(c.icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Text(tx(c.title), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ToolRow(t: Tool, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer),
            ) {
                Icon(t.icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(tx(t.title), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    tx(t.subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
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
