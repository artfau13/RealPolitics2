package com.arthur.realpolitics

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arthur.realpolitics.data.createBrazil2026
import com.arthur.realpolitics.data.models.*
import com.arthur.realpolitics.domain.balancing.BalancingSystem
import com.arthur.realpolitics.domain.engines.*
import com.arthur.realpolitics.domain.events.*
import com.arthur.realpolitics.ui.screens.DiplomacyScreen
import java.util.Locale

/**
 * v2.1.0 - Tela de Diplomacia
 */
class MainActivity : ComponentActivity() {

    private val economyEngine = EconomyEngine()
    private val populationEngine = PopulationEngine()
    private val politicalEngine = PoliticalEngine()
    private val militaryEngine = MilitaryEngine()
    private val policyEngine = PolicyEngine()
    private val voterEngine = VoterEngine()
    private val eventSystem = EventSystem()
    private val balancingSystem = BalancingSystem()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )

        setContent {
            RealPoliticsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0A0E1A)
                ) {
                    GameScreen(
                        economyEngine = economyEngine,
                        populationEngine = populationEngine,
                        politicalEngine = politicalEngine,
                        militaryEngine = militaryEngine,
                        policyEngine = policyEngine,
                        voterEngine = voterEngine,
                        eventSystem = eventSystem,
                        balancingSystem = balancingSystem
                    )
                }
            }
        }
    }
}

@Composable
fun RealPoliticsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF00D9FF),
            background = Color(0xFF0A0E1A),
            surface = Color(0xFF1A1F2E),
            onPrimary = Color.Black,
            onBackground = Color.White,
            onSurface = Color.White
        ),
        content = content
    )
}

@Composable
fun GameScreen(
    economyEngine: EconomyEngine,
    populationEngine: PopulationEngine,
    politicalEngine: PoliticalEngine,
    militaryEngine: MilitaryEngine,
    policyEngine: PolicyEngine,
    voterEngine: VoterEngine,
    eventSystem: EventSystem,
    balancingSystem: BalancingSystem
) {
    var country by remember { mutableStateOf(createBrazil2026()) }
    var policies by remember { mutableStateOf(PolicyDatabase.getAllPolicies()) }
    var voterGroups by remember { mutableStateOf(VoterGroupDatabase.getAllGroups()) }
    val aiCountries by remember { mutableStateOf(AiCountryDatabase.getInitialAiCountries()) }
    var diplomaticRelations by remember {
        mutableStateOf(aiCountries.map { DiplomaticRelation(it.id) })
    }
    var selectedTab by remember { mutableStateOf(GameTab.DIPLOMACY) }
    var pendingEvents by remember { mutableStateOf<List<GameEvent>>(emptyList()) }
    var showEventDialog by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var autoAdvance by remember { mutableStateOf(false) }

    LaunchedEffect(autoAdvance) {
        if (autoAdvance && !isPaused) {
            kotlinx.coroutines.delay(1000)
        }
    }

    if (pendingEvents.isNotEmpty() && showEventDialog) {
        EventDialog(
            event = pendingEvents.first(),
            onDismiss = {
                pendingEvents = pendingEvents.drop(1)
                if (pendingEvents.isEmpty()) {
                    showEventDialog = false
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
    ) {
        GameHeader(country)

        ModernTabRow(selectedTab) { selectedTab = it }

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                GameTab.DASHBOARD -> DashboardScreen()
                GameTab.POLICIES -> PolicyScreen(policies)
                GameTab.ECONOMY -> EconomyTabV2(country) { country = it }
                GameTab.SOCIAL -> SocialTab(voterGroups)
                GameTab.POLITICS -> PoliticsTabV2(country) { country = it }
                GameTab.MILITARY -> MilitaryTabV2(country, militaryEngine) { country = it }
                GameTab.DIPLOMACY -> DiplomacyScreen(country, aiCountries, diplomaticRelations)
            }
        }

        AdvancedGameControls(
            isPaused = isPaused,
            autoAdvance = autoAdvance,
            onTogglePause = { isPaused = !isPaused },
            onToggleAuto = { autoAdvance = !autoAdvance },
            onAdvanceMonth = {
                if (!isPaused) {
                    val previousCountry = country.copy()
                    economyEngine.tick(country)
                    populationEngine.tick(country)
                    politicalEngine.tick(country)
                    militaryEngine.tick(country)
                    policyEngine.tick(country, policies)
                    voterEngine.tick(country, voterGroups, policies)
                    balancingSystem.applyBalancing(country, previousCountry)

                    val newEvents = eventSystem.checkAndTriggerEvents(country)
                    if (newEvents.isNotEmpty()) {
                        pendingEvents = newEvents
                        showEventDialog = true
                    }
                    country = country.copy(monthsElapsed = country.monthsElapsed + 1)
                }
            }
        )
    }
}

enum class GameTab(val displayName: String, val icon: String) {
    DASHBOARD("Dashboard", "📊"),
    POLICIES("Políticas", "📋"),
    ECONOMY("Economia", "💰"),
    SOCIAL("Social", "👥"),
    POLITICS("Política", "🏛️"),
    MILITARY("Militar", "⚔️"),
    DIPLOMACY("Diplomacia", "🌍")
}

@Composable
fun GameHeader(country: Country) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F2E))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = country.flagEmoji, fontSize = 32.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = country.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Row {
                        Text(text = "Mês ${country.monthsElapsed}", fontSize = 12.sp, color = Color(0xFF8B92A8))
                        Text(
                            text = " | ${getMonthName(country.monthsElapsed % 12)} ${2026 + country.monthsElapsed / 12}",
                            fontSize = 12.sp,
                            color = Color(0xFF00D9FF)
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                QuickStat("PIB", String.format(Locale.US, "R$ %.1fT", country.economy.gdp), Color(0xFF4CAF50))
                QuickStat("Aprovação", "${country.politics.popularSupport.toInt()}%%", getApprovalColor(country.politics.popularSupport))
                QuickStat("Estabilidade", "${country.politics.stability.toInt()}%%", getStabilityColor(country.politics.stability))
            }
        }
    }
}

@Composable
fun QuickStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 10.sp, color = Color(0xFF8B92A8))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun ModernTabRow(selectedTab: GameTab, onTabSelected: (GameTab) -> Unit) {
    ScrollableTabRow(
        selectedTabIndex = selectedTab.ordinal,
        containerColor = Color(0xFF1A1F2E),
        contentColor = Color.White,
        edgePadding = 8.dp
    ) {
        GameTab.entries.forEach { tab ->
            Tab(
                selected = tab == selectedTab,
                onClick = { onTabSelected(tab) },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(tab.icon, fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tab.displayName, fontSize = 13.sp, fontWeight = if (tab == selectedTab) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            )
        }
    }
}

@Composable
fun AdvancedGameControls(
    isPaused: Boolean,
    autoAdvance: Boolean,
    onTogglePause: () -> Unit,
    onToggleAuto: () -> Unit,
    onAdvanceMonth: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxWidth(), color = Color(0xFF1A1F2E), shadowElevation = 8.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onTogglePause, modifier = Modifier.size(48.dp)) {
                Text(if (isPaused) "▶️" else "⏸️", fontSize = 20.sp)
            }
            Button(
                onClick = onAdvanceMonth,
                enabled = !isPaused,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00D9FF), disabledContainerColor = Color(0xFF3A4255)),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 14.dp)
            ) {
                Text("⏭️ Avançar 1 Mês", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = if (!isPaused) Color.Black else Color.Gray)
            }
            IconButton(onClick = onToggleAuto, modifier = Modifier.size(48.dp)) {
                Text(if (autoAdvance) "⏹️" else "⏩", fontSize = 20.sp, color = if (autoAdvance) Color(0xFFFF6B6B) else Color.White)
            }
        }
    }
}

@Composable
fun EventDialog(event: GameEvent, onDismiss: () -> Unit) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = when (event.severity) {
                    EventSeverity.CRITICAL -> Color(0xFF4A0E0E)
                    EventSeverity.WARNING -> Color(0xFF4A3A0E)
                    EventSeverity.INFO -> Color(0xFF0E2A4A)
                }
            )
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = event.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (event.severity) {
                        EventSeverity.CRITICAL -> Color(0xFFFF6B6B)
                        EventSeverity.WARNING -> Color(0xFFFFB84D)
                        EventSeverity.INFO -> Color(0xFF4DA6FF)
                    }
                )
                Text(text = event.description, fontSize = 14.sp, color = Color.White)
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00D9FF))) {
                    Text("Entendi", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun DashboardScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Dashboard", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("Visão geral do país - Em desenvolvimento", color = Color(0xFF8B92A8))
    }
}

@Composable
fun PolicyScreen(policies: List<Policy>) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Políticas Públicas", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("${policies.size} políticas disponíveis", color = Color(0xFF8B92A8))
    }
}

@Composable
fun EconomyTabV2(country: Country, onUpdate: (Country) -> Unit) {
    Text("Economy Tab V2 - Em desenvolvimento", color = Color.White, modifier = Modifier.padding(16.dp))
}

@Composable
fun SocialTab(groups: List<VoterGroup>) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Social Tab", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(12.dp))
        groups.forEach { group ->
            Text("${group.icon} ${group.name}: ${group.satisfaction.toInt()}%", color = Color.White)
        }
    }
}

@Composable
fun PoliticsTabV2(country: Country, onUpdate: (Country) -> Unit) {
    Text("Politics Tab V2 - Em desenvolvimento", color = Color.White, modifier = Modifier.padding(16.dp))
}

@Composable
fun MilitaryTabV2(country: Country, engine: MilitaryEngine, onUpdate: (Country) -> Unit) {
    Text("Military Tab V2 - Em desenvolvimento", color = Color.White, modifier = Modifier.padding(16.dp))
}

fun getMonthName(month: Int) = when(month) {
    0 -> "Jan"; 1 -> "Fev"; 2 -> "Mar"; 3 -> "Abr"; 4 -> "Mai"; 5 -> "Jun"; 6 -> "Jul"; 7 -> "Ago"; 8 -> "Set"; 9 -> "Out"; 10 -> "Nov"; 11 -> "Dez"; else -> "???"
}

fun getApprovalColor(approval: Double): Color {
    return when {
        approval >= 70.0 -> Color(0xFF4CAF50)
        approval >= 50.0 -> Color(0xFFFFB84D)
        approval >= 30.0 -> Color(0xFFFF8A65)
        else -> Color(0xFFFF6B6B)
    }
}

fun getStabilityColor(stability: Double): Color {
    return when {
        stability >= 70.0 -> Color(0xFF4CAF50)
        stability >= 50.0 -> Color(0xFFFFB84D)
        stability >= 30.0 -> Color(0xFFFF8A65)
        else -> Color(0xFFFF6B6B)
    }
}
