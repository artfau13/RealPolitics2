package com.arthur.realpolitics.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.arthur.realpolitics.data.models.Law
import com.arthur.realpolitics.data.models.Policy
import com.arthur.realpolitics.data.models.PolicyLevel

@Composable
fun PoliciesScreen(
    policies: List<Policy>,
    activeLaws: List<Law>,
    onProposeLaw: (policy: Policy, newLevelValue: Int) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(policies) { policy ->
            val isLawProposedForThisPolicy = activeLaws.any { it.policyId == policy.id }
            PolicyCard(
                policy = policy,
                isInteractionEnabled = !isLawProposedForThisPolicy,
                onLevelChange = { newLevel ->
                    onProposeLaw(policy, newLevel)
                }
            )
        }
    }
}

@Composable
fun PolicyCard(
    policy: Policy,
    isInteractionEnabled: Boolean,
    onLevelChange: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = policy.name,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = policy.description,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Seção para alterar nível da política
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Botão para diminuir o nível
                Button(
                    onClick = { onLevelChange(policy.currentLevel.value - 1) },
                    enabled = isInteractionEnabled && policy.currentLevel.value > 0,
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    Text("-")
                }

                // Texto do nível atual
                Text(
                    text = "Nível: ${policy.currentLevel.displayName}",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )

                // Botão para aumentar o nível
                val maxLevel = PolicyLevel.values().size - 1
                Button(
                    onClick = { onLevelChange(policy.currentLevel.value + 1) },
                    enabled = isInteractionEnabled && policy.currentLevel.value < maxLevel,
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    Text("+")
                }
            }

            if (!isInteractionEnabled) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Uma lei para esta política já está em votação.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}
