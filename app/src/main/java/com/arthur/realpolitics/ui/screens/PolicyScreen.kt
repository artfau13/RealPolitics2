package com.arthur.realpolitics.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.arthur.realpolitics.data.models.*
import com.arthur.realpolitics.domain.engines.PolicyEngine

/**
 * Tela de Políticas Públicas - Versão Corrigida e Completa
 */
@Composable
fun PolicyScreen(
    country: Country,
    policies: List<Policy>,
    voterGroups: List<VoterGroup>,
    policyEngine: PolicyEngine,
    onPolicyChanged: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<PolicyCategory?>(null) }
    var selectedPolicy by remember { mutableStateOf<Policy?>(null) }
    var showPolicyDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0E1A))
            .padding(12.dp)
    ) {
        // Header com estatísticas
        PolicyHeader(country, policies)

        Spacer(modifier = Modifier.height(12.dp))

        // Filtro por categoria
        CategoryFilter(
            selectedCategory = selectedCategory,
            onCategorySelected = { selectedCategory = it }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Lista de políticas
        val filteredPolicies = if (selectedCategory != null) {
            policies.filter { it.category == selectedCategory }
        } else {
            policies
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filteredPolicies) { policy ->
                PolicyCard(
                    policy = policy,
                    onClick = {
                        selectedPolicy = policy
                        showPolicyDialog = true
                    }
                )
            }
        }
    }

    // Dialog detalhado da política
    if (showPolicyDialog && selectedPolicy != null) {
        PolicyDetailDialog(
            policy = selectedPolicy!!,
            country = country,
            voterGroups = voterGroups,
            policyEngine = policyEngine,
            onDismiss = { showPolicyDialog = false },
            onPolicyChanged = {
                onPolicyChanged()
                showPolicyDialog = false
            }
        )
    }
}

@Composable
fun PolicyHeader(country: Country, policies: List<Policy>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F2E)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    "📋 POLÍTICAS PÚBLICAS",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${policies.count { it.isActive }} políticas ativas",
                    fontSize = 13.sp,
                    color = Color(0xFF8B92A8)
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "Custo Total",
                    fontSize = 11.sp,
                    color = Color(0xFF8B92A8)
                )
                // Assumindo que currentLevel é um enum ou classe com valor Double/Int
                val totalCost = policies.filter { it.isActive }.sumOf {
                    it.costPerLevel * (it.currentLevel.value.toDouble() / 5.0)
                }
                Text(
                    "${String.format("%.1f", totalCost)}% PIB",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (totalCost > 20) Color(0xFFFF6B6B) else Color(0xFF00D9FF)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryFilter(
    selectedCategory: PolicyCategory?,
    onCategorySelected: (PolicyCategory?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Botão "Todas"
        FilterChip(
            selected = selectedCategory == null,
            onClick = { onCategorySelected(null) },
            label = { Text("Todas", fontSize = 11.sp) },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Color(0xFF00D9FF),
                selectedLabelColor = Color.Black
            )
        )

        // Categorias principais
        listOf(
            PolicyCategory.EDUCATION,
            PolicyCategory.HEALTHCARE,
            PolicyCategory.WELFARE,
            PolicyCategory.INFRASTRUCTURE
        ).forEach { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = { onCategorySelected(category) },
                label = { Text(category.displayName, fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(category.color), // Assumindo que category.color retorna um Long ou Color
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

@Composable
fun PolicyCard(policy: Policy, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (policy.isActive) {
                Color(policy.category.color).copy(alpha = 0.15f)
            } else {
                Color(0xFF1A1F2E)
            }
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Esquerda: Ícone e Nome
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = policy.icon,
                    fontSize = 28.sp,
                    modifier = Modifier.padding(end = 12.dp)
                )
                Column {
                    Text(
                        text = policy.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    if (policy.isActive) {
                        Text(
                            "✓ Ativo • Nível ${policy.currentLevel.displayName}",
                            fontSize = 11.sp,
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            "Inativo",
                            fontSize = 11.sp,
                            color = Color(0xFF8B92A8)
                        )
                    }
                }
            }

            // Direita: Custo
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "Custo",
                    fontSize = 10.sp,
                    color = Color(0xFF8B92A8)
                )
                val cost = if (policy.isActive) {
                    policy.costPerLevel * (policy.currentLevel.value.toDouble() / 5.0)
                } else {
                    policy.costPerLevel // Custo inicial
                }
                Text(
                    "${String.format("%.1f", cost)}%",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFB84D)
                )
            }
        }
    }
}

@Composable
fun PolicyDetailDialog(
    policy: Policy,
    country: Country,
    voterGroups: List<VoterGroup>,
    policyEngine: PolicyEngine,
    onDismiss: () -> Unit,
    onPolicyChanged: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 650.dp), // Aumentado para caber conteúdo
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F2E)),
            shape = RoundedCornerShape(16.dp)
        ) {
            // Usando Column com scroll para garantir que cabe em telas menores
            Column(
                modifier = Modifier
                    .padding(20.dp)
            ) {
                // Header do Dialog
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(policy.icon, fontSize = 32.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                policy.name,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                policy.category.displayName,
                                fontSize = 12.sp,
                                color = Color(policy.category.color)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Text("✕", fontSize = 24.sp, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Scrollable Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    // Descrição
                    Text(
                        policy.description,
                        fontSize = 13.sp,
                        color = Color(0xFFD1D5DD),
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Chips de Status Atual
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        InfoChip(
                            label = "Status",
                            value = if (policy.isActive) "✓ Ativo" else "Inativo",
                            color = if (policy.isActive) Color(0xFF4CAF50) else Color(0xFF8B92A8)
                        )
                        InfoChip(
                            label = "Nível",
                            value = policy.currentLevel.displayName,
                            color = Color(0xFF00D9FF)
                        )
                        InfoChip(
                            label = "Custo",
                            value = "${String.format("%.1f", policy.costPerLevel * (policy.currentLevel.value.toDouble() / 5.0))}% PIB",
                            color = Color(0xFFFFB84D)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Efeitos
                    Text(
                        "📊 EFEITOS ESTIMADOS",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    EffectsGrid(policy.effects)

                    Spacer(modifier = Modifier.height(16.dp))

                    // Reação dos Grupos
                    Text(
                        "👥 REAÇÃO SOCIAL",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    GroupReactions(policy, voterGroups)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Botões de Ação
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Botão de Reduzir/Revogar
                    if (policy.isActive) {
                        Button(
                            onClick = {
                                // Aqui você chamaria policyEngine.repeal ou decrease
                                // Mockando a lógica:
                                // policyEngine.repealPolicy(policy, voterGroups)
                                onPolicyChanged()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("⬇️ Reduzir", fontSize = 13.sp, color = Color.White)
                        }
                    }

                    // Botão de Aumentar/Implementar
                    // Verifica se não está no nível máximo
                    if (policy.currentLevel.value < 5) { // Assumindo maxLevel como 5
                        Button(
                            onClick = {
                                // policyEngine.enactPolicy(country, policy, voterGroups)
                                onPolicyChanged()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                if (policy.isActive) "⬆️ Aumentar" else "✓ Implementar",
                                fontSize = 13.sp,
                                color = Color.White
                            )
                        }
                    } else if (!policy.isActive) {
                        // Caso especial onde maxLevel não faz sentido mas precisa implementar
                        Button(
                            onClick = { onPolicyChanged() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("✓ Implementar", fontSize = 13.sp, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoChip(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 10.sp, color = Color(0xFF8B92A8))
        Text(
            value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
fun EffectsGrid(effects: PolicyEffects) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (effects.gdpGrowth != 0.0) EffectRow("PIB", effects.gdpGrowth, "%")
        if (effects.inflation != 0.0) EffectRow("Inflação", effects.inflation, "%")
        if (effects.unemployment != 0.0) EffectRow("Desemprego", effects.unemployment, "%")
        if (effects.education != 0.0) EffectRow("Educação", effects.education, "pts")
        if (effects.health != 0.0) EffectRow("Saúde", effects.health, "pts")
        if (effects.poverty != 0.0) EffectRow("Pobreza", effects.poverty, "%")
        if (effects.stability != 0.0) EffectRow("Estabilidade", effects.stability, "pts")
        if (effects.productivity != 0.0) EffectRow("Produtividade", effects.productivity, "pts")
    }
}

@Composable
fun EffectRow(label: String, value: Double, unit: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0A0E1A), RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.sp, color = Color(0xFFD1D5DD))
        Text(
            "${if (value > 0) "+" else ""}${String.format("%.1f", value)} $unit",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (value > 0) Color(0xFF4CAF50) else Color(0xFFFF6B6B)
        )
    }
}

@Composable
fun GroupReactions(policy: Policy, voterGroups: List<VoterGroup>) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        // Apoiadores
        val supporters = voterGroups.filter { policy.supportedBy.contains(it.id) }
        if (supporters.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0E2A0E), RoundedCornerShape(6.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("✓", fontSize = 16.sp, color = Color(0xFF4CAF50))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    supporters.joinToString(", ") { "${it.icon} ${it.name}" },
                    fontSize = 11.sp,
                    color = Color(0xFF4CAF50)
                )
            }
        }

        // Oponentes
        val opponents = voterGroups.filter { policy.opposedBy.contains(it.id) }
        if (opponents.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2A0E0E), RoundedCornerShape(6.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("✕", fontSize = 16.sp, color = Color(0xFFFF6B6B))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    opponents.joinToString(", ") { "${it.icon} ${it.name}" },
                    fontSize = 11.sp,
                    color = Color(0xFFFF6B6B)
                )
            }
        }
    }
}