package com.arthur.realpolitics.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arthur.realpolitics.data.models.*

/**
 * Dashboard principal - Visão geral do país
 * Localização: ui/screens/DashboardScreen.kt
 */

@Composable
fun DashboardScreen(
    country: Country,
    voterGroups: List<VoterGroup>,
    economicHistory: List<EconomicSnapshot> = emptyList()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0E1A))
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // KPIs principais
        MainKPIsRow(country)

        // Gráfico econômico
        if (economicHistory.isNotEmpty()) {
            EconomicChartCard(economicHistory)
        }

        // Grid de indicadores
        IndicatorsGrid(country)

        // Grupos sociais
        VoterGroupsCard(voterGroups)

        // Alertas e avisos
        AlertsCard(country)
    }
}

@Composable
fun MainKPIsRow(country: Country) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        KPICard(
            title = "PIB",
            value = "R$ ${String.format("%.2f", country.economy.gdp)}T",
            subtitle = "${if (country.economy.gdpGrowthRate >= 0) "+" else ""}${String.format("%.1f", country.economy.gdpGrowthRate)}%",
            color = if (country.economy.gdpGrowthRate >= 0) Color(0xFF4CAF50) else Color(0xFFFF6B6B),
            icon = "💰",
            modifier = Modifier.weight(1f)
        )

        KPICard(
            title = "Aprovação",
            value = "${country.politics.popularSupport.toInt()}%",
            subtitle = getApprovalText(country.politics.popularSupport),
            color = getApprovalColor(country.politics.popularSupport),
            icon = "📊",
            modifier = Modifier.weight(1f)
        )

        KPICard(
            title = "Estabilidade",
            value = "${country.politics.stability.toInt()}%",
            subtitle = getStabilityText(country.politics.stability),
            color = getStabilityColor(country.politics.stability),
            icon = "🏛️",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun KPICard(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    icon: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(100.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F2E)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    title,
                    fontSize = 11.sp,
                    color = Color(0xFF8B92A8),
                    fontWeight = FontWeight.Medium
                )
                Text(icon, fontSize = 18.sp)
            }

            Column {
                Text(
                    value,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Text(
                    subtitle,
                    fontSize = 10.sp,
                    color = Color(0xFF8B92A8)
                )
            }
        }
    }
}

@Composable
fun IndicatorsGrid(country: Country) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F2E)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "📈 INDICADORES ECONÔMICOS",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                IndicatorRow(
                    label = "Inflação (IPCA)",
                    value = "${String.format("%.2f", country.economy.inflation)}%",
                    target = "Meta: 3.0%",
                    progress = (5.0 - kotlin.math.abs(country.economy.inflation - 3.0)) / 5.0,
                    color = if (country.economy.inflation > 6.0) Color(0xFFFF6B6B) else Color(0xFF4CAF50)
                )

                IndicatorRow(
                    label = "Desemprego",
                    value = "${String.format("%.1f", country.economy.unemployment)}%",
                    target = "Meta: <6.0%",
                    progress = (15.0 - country.economy.unemployment) / 15.0,
                    color = if (country.economy.unemployment > 10.0) Color(0xFFFF6B6B) else Color(0xFF4CAF50)
                )

                IndicatorRow(
                    label = "Dívida Pública",
                    value = "${String.format("%.1f", country.economy.publicDebt)}% PIB",
                    target = "Sustentável: <90%",
                    progress = (150.0 - country.economy.publicDebt) / 150.0,
                    color = if (country.economy.publicDebt > 100.0) Color(0xFFFF6B6B) else Color(0xFF4CAF50)
                )

                IndicatorRow(
                    label = "Taxa SELIC",
                    value = "${String.format("%.2f", country.economy.interestRate)}%",
                    target = "",
                    progress = 0.5,
                    color = Color(0xFF00D9FF)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "👥 INDICADORES SOCIAIS",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                IndicatorRow(
                    label = "Educação",
                    value = "${country.population.educationIndex.toInt()}/100",
                    target = "Meta: >70",
                    progress = country.population.educationIndex / 100.0,
                    color = Color(0xFF4CAF50)
                )

                IndicatorRow(
                    label = "Saúde",
                    value = "${country.population.healthIndex.toInt()}/100",
                    target = "Meta: >75",
                    progress = country.population.healthIndex / 100.0,
                    color = Color(0xFFE53935)
                )

                IndicatorRow(
                    label = "Pobreza",
                    value = "${String.format("%.1f", country.population.povertyRate)}%",
                    target = "Meta: <15%",
                    progress = (50.0 - country.population.povertyRate) / 50.0,
                    color = if (country.population.povertyRate > 30.0) Color(0xFFFF6B6B) else Color(0xFF4CAF50)
                )

                IndicatorRow(
                    label = "Desigualdade (Gini)",
                    value = String.format("%.3f", country.population.giniCoefficient),
                    target = "Meta: <0.400",
                    progress = (0.70 - country.population.giniCoefficient) / 0.50,
                    color = if (country.population.giniCoefficient > 0.50) Color(0xFFFF6B6B) else Color(0xFF4CAF50)
                )
            }
        }
    }
}

@Composable
fun IndicatorRow(
    label: String,
    value: String,
    target: String,
    progress: Double,
    color: Color
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 12.sp, color = Color(0xFFD1D5DD))
            Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
        }

        if (target.isNotEmpty()) {
            Text(target, fontSize = 10.sp, color = Color(0xFF8B92A8))
        }

        Spacer(modifier = Modifier.height(4.dp))

        LinearProgressIndicator(
            progress = progress.toFloat().coerceIn(0f, 1f),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = color,
            trackColor = Color(0xFF3A4255)
        )
    }
}

@Composable
fun VoterGroupsCard(groups: List<VoterGroup>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F2E)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "👥 GRUPOS SOCIAIS",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Top 5 grupos por tamanho
            groups.sortedByDescending { it.size }.take(5).forEach { group ->
                VoterGroupRow(group)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun VoterGroupRow(group: VoterGroup) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0A0E1A), RoundedCornerShape(8.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Text(group.icon, fontSize = 24.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    group.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    "${String.format("%.1f", group.size)}% da população",
                    fontSize = 10.sp,
                    color = Color(0xFF8B92A8)
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                "${group.satisfaction.toInt()}%",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = getSatisfactionColor(group.satisfaction)
            )
            Text(
                getSatisfactionText(group.satisfaction),
                fontSize = 9.sp,
                color = Color(0xFF8B92A8)
            )
        }
    }
}

@Composable
fun AlertsCard(country: Country) {
    val alerts = mutableListOf<Alert>()

    // Detectar problemas
    if (country.economy.inflation > 10.0) {
        alerts.add(Alert("🔥", "Inflação muito alta!", Color(0xFFE53935)))
    }
    if (country.economy.unemployment > 15.0) {
        alerts.add(Alert("💼", "Desemprego crítico!", Color(0xFFE53935)))
    }
    if (country.economy.publicDebt > 100.0) {
        alerts.add(Alert("💸", "Dívida pública insustentável!", Color(0xFFFF9800)))
    }
    if (country.politics.popularSupport < 30.0) {
        alerts.add(Alert("📉", "Governo impopular!", Color(0xFFFF9800)))
    }
    if (country.politics.protestRisk > 70.0) {
        alerts.add(Alert("✊", "Alto risco de protestos!", Color(0xFFE53935)))
    }
    if (country.politics.coupRisk > 75.0) {
        alerts.add(Alert("⚔️", "RISCO DE GOLPE!", Color(0xFFE53935)))
    }
    if (country.population.povertyRate > 40.0) {
        alerts.add(Alert("🆘", "Crise de pobreza!", Color(0xFFFF9800)))
    }

    if (alerts.isNotEmpty()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F2E)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "⚠️ ALERTAS",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(12.dp))

                alerts.forEach { alert ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(alert.color.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(alert.icon, fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            alert.message,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = alert.color
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun EconomicChartCard(history: List<EconomicSnapshot>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F2E)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "📈 EVOLUÇÃO DO PIB (12 meses)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Gráfico em desenvolvimento...",
                fontSize = 12.sp,
                color = Color(0xFF8B92A8)
            )
        }
    }
}

data class Alert(val icon: String, val message: String, val color: Color)

data class EconomicSnapshot(
    val month: Int,
    val gdp: Double,
    val gdpGrowth: Double,
    val inflation: Double,
    val unemployment: Double
)

// Helper functions
fun getApprovalColor(value: Double) = when {
    value > 60 -> Color(0xFF4CAF50)
    value > 40 -> Color(0xFFFF9800)
    else -> Color(0xFFE53935)
}

fun getApprovalText(value: Double) = when {
    value > 70 -> "Muito Popular"
    value > 50 -> "Popular"
    value > 30 -> "Impopular"
    else -> "Muito Impopular"
}

fun getStabilityColor(value: Double) = when {
    value > 70 -> Color(0xFF4CAF50)
    value > 40 -> Color(0xFFFF9800)
    else -> Color(0xFFE53935)
}

fun getStabilityText(value: Double) = when {
    value > 80 -> "Muito Estável"
    value > 60 -> "Estável"
    value > 40 -> "Instável"
    else -> "Muito Instável"
}

fun getSatisfactionColor(value: Double) = when {
    value > 70 -> Color(0xFF4CAF50)
    value > 50 -> Color(0xFF00D9FF)
    value > 30 -> Color(0xFFFF9800)
    else -> Color(0xFFE53935)
}

fun getSatisfactionText(value: Double) = when {
    value > 75 -> "Muito Satisfeito"
    value > 55 -> "Satisfeito"
    value > 35 -> "Insatisfeito"
    else -> "Muito Insatisfeito"
}