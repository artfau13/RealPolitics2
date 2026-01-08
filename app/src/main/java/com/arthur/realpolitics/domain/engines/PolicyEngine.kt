package com.arthur.realpolitics.domain.engines

import com.arthur.realpolitics.data.models.*
import kotlin.math.max
import kotlin.math.min

/**
 * Motor que processa efeitos das políticas públicas
 * Localização: domain/engines/PolicyEngine.kt
 */
class PolicyEngine {

    fun tick(country: Country, activePolicies: List<Policy>) {
        applyPolicyEffects(country, activePolicies)
        updatePolicyMaintenance(country, activePolicies)
    }

    /**
     * Aplica os efeitos de todas as políticas ativas
     */
    private fun applyPolicyEffects(country: Country, policies: List<Policy>) {
        policies.filter { it.isActive }.forEach { policy ->
            val effects = policy.effects
            val levelMultiplier = policy.currentLevel.value / 5.0 // 0.0 a 1.0

            // Efeitos econômicos
            country.economy.gdpGrowthRate += effects.gdpGrowth * levelMultiplier / 12.0
            country.economy.inflation += effects.inflation * levelMultiplier / 12.0
            country.economy.unemployment += effects.unemployment * levelMultiplier / 12.0
            country.economy.productivity += effects.productivity * levelMultiplier / 120.0
            country.economy.publicDebt += effects.publicDebt * levelMultiplier / 12.0

            // Efeitos sociais (mais lentos)
            country.population.educationIndex += effects.education * levelMultiplier / 240.0
            country.population.healthIndex += effects.health * levelMultiplier / 180.0
            country.population.povertyRate += effects.poverty * levelMultiplier / 36.0
            country.population.giniCoefficient += effects.inequality * levelMultiplier / 60.0

            // Efeitos políticos
            country.politics.stability += effects.stability * levelMultiplier / 24.0
            country.politics.corruption += effects.corruption * levelMultiplier / 120.0
            country.politics.democracyIndex += effects.democracyIndex * levelMultiplier / 120.0
        }
    }

    /**
     * Calcula custo mensal de manutenção das políticas
     */
    private fun updatePolicyMaintenance(country: Country, policies: List<Policy>) {
        var totalCost = 0.0

        policies.filter { it.isActive }.forEach { policy ->
            val levelMultiplier = policy.currentLevel.value / 5.0
            totalCost += policy.costPerLevel * levelMultiplier
        }

        // Aumenta gastos do governo
        country.economy.governmentSpending += totalCost * 0.01 // Ajuste gradual
    }

    /**
     * Ativa uma política ou aumenta seu nível
     */
    fun enactPolicy(
        country: Country,
        policy: Policy,
        voterGroups: List<VoterGroup>
    ): PolicyEnactmentResult {
        // Verificar pré-requisitos
        if (!checkPrerequisites(policy, country)) {
            return PolicyEnactmentResult(
                success = false,
                message = "Pré-requisitos não atendidos"
            )
        }

        // Verificar custo
        val cost = policy.costPerLevel * (policy.currentLevel.next()?.value ?: 0) / 5.0
        if (country.economy.publicDebt > 100.0 && cost > 1.0) {
            return PolicyEnactmentResult(
                success = false,
                message = "Dívida pública muito alta para novos gastos"
            )
        }

        // Ativar ou aumentar nível
        if (!policy.isActive) {
            policy.isActive = true
            policy.currentLevel = PolicyLevel.MINIMAL
        } else {
            policy.currentLevel = policy.currentLevel.next() ?: policy.currentLevel
        }

        // Aplicar reação dos grupos sociais
        applyGroupReactions(policy, voterGroups)

        return PolicyEnactmentResult(
            success = true,
            message = "Política ${policy.name} implementada no nível ${policy.currentLevel.displayName}"
        )
    }

    /**
     * Desativa uma política ou reduz seu nível
     */
    fun repealPolicy(
        policy: Policy,
        voterGroups: List<VoterGroup>
    ): PolicyEnactmentResult {
        if (!policy.isActive) {
            return PolicyEnactmentResult(
                success = false,
                message = "Política já está inativa"
            )
        }

        val previousLevel = policy.currentLevel
        policy.currentLevel = policy.currentLevel.previous() ?: PolicyLevel.NONE

        if (policy.currentLevel == PolicyLevel.NONE) {
            policy.isActive = false
        }

        // Aplicar reação dos grupos sociais (inversa)
        applyGroupReactions(policy, voterGroups, inverse = true)

        return PolicyEnactmentResult(
            success = true,
            message = if (policy.isActive) {
                "Política reduzida para nível ${policy.currentLevel.displayName}"
            } else {
                "Política desativada"
            }
        )
    }

    private fun checkPrerequisites(policy: Policy, country: Country): Boolean {
        // Implementar verificação de pré-requisitos
        // Por enquanto, sempre retorna true
        return true
    }

    private fun applyGroupReactions(
        policy: Policy,
        voterGroups: List<VoterGroup>,
        inverse: Boolean = false
    ) {
        val multiplier = if (inverse) -1.0 else 1.0
        val levelImpact = policy.currentLevel.value / 5.0

        voterGroups.forEach { group ->
            val baseImpact = if (policy.supportedBy.contains(group.id)) {
                policy.effects.groupSatisfaction[group.id] ?: 5.0
            } else if (policy.opposedBy.contains(group.id)) {
                -(policy.effects.groupSatisfaction[group.id] ?: 5.0)
            } else {
                0.0
            }

            group.satisfaction += baseImpact * multiplier * levelImpact
            group.satisfaction = max(0.0, min(100.0, group.satisfaction))
        }
    }
}

data class PolicyEnactmentResult(
    val success: Boolean,
    val message: String
)