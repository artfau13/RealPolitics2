package com.arthur.realpolitics.domain.engines

import com.arthur.realpolitics.data.models.*
import kotlin.math.max
import kotlin.math.min

/**
 * Motor que processa satisfação e reações dos grupos sociais
 * Localização: domain/engines/VoterEngine.kt
 */
class VoterEngine {

    fun tick(country: Country, voterGroups: List<VoterGroup>, policies: List<Policy>) {
        updateGroupSatisfaction(country, voterGroups, policies)
        updatePopularSupport(country, voterGroups)
        updateGroupSizes(country, voterGroups)
    }

    /**
     * Atualiza satisfação de cada grupo baseado na situação do país
     */
    private fun updateGroupSatisfaction(
        country: Country,
        groups: List<VoterGroup>,
        policies: List<Policy>
    ) {
        groups.forEach { group ->
            var satisfactionChange = 0.0

            // Fatores econômicos
            satisfactionChange += calculateEconomicSatisfaction(country, group)

            // Fatores sociais
            satisfactionChange += calculateSocialSatisfaction(country, group)

            // Políticas que o grupo prioriza
            satisfactionChange += calculatePolicyAlignment(group, policies)

            // Aplicar mudança gradual
            group.satisfaction += satisfactionChange * 0.08
            group.satisfaction = max(0.0, min(100.0, group.satisfaction))
        }
    }

    private fun calculateEconomicSatisfaction(country: Country, group: VoterGroup): Double {
        val econ = country.economy
        var score = 0.0

        // Desemprego afeta mais grupos de baixa renda
        val unemploymentImpact = -econ.unemployment * (2.0 - group.baseIncome)
        score += unemploymentImpact * 0.5

        // Inflação afeta todos, mas mais os pobres
        val inflationImpact = -(econ.inflation - 3.0) * (2.0 - group.baseIncome)
        score += inflationImpact * 0.3

        // Crescimento beneficia todos
        val growthImpact = econ.gdpGrowthRate * 0.8
        score += growthImpact * 0.4

        // Ricos se importam mais com dívida pública
        if (group.baseIncome > 2.0) {
            val debtImpact = -(max(0.0, econ.publicDebt - 60.0)) * 0.1
            score += debtImpact * 0.3
        }

        return score
    }

    private fun calculateSocialSatisfaction(country: Country, group: VoterGroup): Double {
        val pop = country.population
        val pol = country.politics
        var score = 0.0

        // Educação importa para classe média e intelectuais
        if (group.id in listOf("middle_class", "intellectuals", "youth")) {
            score += (pop.educationIndex - 50.0) * 0.05
        }

        // Saúde importa para todos, especialmente idosos
        val healthWeight = if (group.id == "elderly") 0.10 else 0.05
        score += (pop.healthIndex - 50.0) * healthWeight

        // Pobreza afeta grupos de baixa renda
        if (group.baseIncome < 1.0) {
            score += -(pop.povertyRate - 30.0) * 0.08
        }

        // Desigualdade importa para progressistas
        if (group.ideology.economicAxis < -0.3) {
            score += -(pop.giniCoefficient - 0.45) * 40.0
        }

        // Estabilidade importa para todos
        score += (pol.stability - 50.0) * 0.03

        // Liberdades civis para progressistas
        if (group.ideology.socialAxis < -0.3) {
            score += (pol.civilLiberties - 50.0) * 0.04
        }

        // Ordem para conservadores
        if (group.ideology.socialAxis > 0.3) {
            score += (pol.stability - 50.0) * 0.05
        }

        return score
    }

    private fun calculatePolicyAlignment(group: VoterGroup, policies: List<Policy>): Double {
        var score = 0.0

        group.priorities.forEach { priority ->
            val policy = policies.find { it.id == priority.policyId }
            if (policy != null && policy.isActive) {
                val policyStrength = policy.currentLevel.value / 5.0
                score += priority.importance * policyStrength * 10.0
            } else if (policy != null && !policy.isActive) {
                // Penalidade por política prioritária não implementada
                score -= priority.importance * 3.0
            }
        }

        return score
    }

    /**
     * Calcula apoio popular geral baseado em todos os grupos
     */
    private fun updatePopularSupport(country: Country, groups: List<VoterGroup>) {
        var weightedSatisfaction = 0.0
        var totalWeight = 0.0

        groups.forEach { group ->
            val weight = group.size * group.politicalWeight
            weightedSatisfaction += group.satisfaction * weight
            totalWeight += weight
        }

        val targetSupport = if (totalWeight > 0) {
            weightedSatisfaction / totalWeight
        } else 50.0

        // Atualizar apoio popular gradualmente
        country.politics.popularSupport += (targetSupport - country.politics.popularSupport) * 0.05
        country.politics.popularSupport = max(10.0, min(90.0, country.politics.popularSupport))
    }

    /**
     * Atualiza tamanho dos grupos baseado em mudanças econômicas
     */
    private fun updateGroupSizes(country: Country, groups: List<VoterGroup>) {
        val econ = country.economy
        val pop = country.population

        // Mobilidade social baseada em crescimento e desigualdade
        if (econ.gdpGrowthRate > 3.0 && pop.giniCoefficient < 0.50) {
            // Crescimento inclusivo: classe baixa diminui, média cresce
            adjustGroupSize(groups, "poor", -0.02)
            adjustGroupSize(groups, "middle_class", 0.02)
        } else if (econ.gdpGrowthRate < 0.0 || pop.povertyRate > 40.0) {
            // Recessão: classe média cai, pobres aumentam
            adjustGroupSize(groups, "middle_class", -0.02)
            adjustGroupSize(groups, "poor", 0.02)
        }

        // Normalizar para garantir que soma seja 100%
        val totalSize = groups.sumOf { it.size }
        groups.forEach { it.size = (it.size / totalSize) * 100.0 }
    }

    private fun adjustGroupSize(groups: List<VoterGroup>, groupId: String, change: Double) {
        groups.find { it.id == groupId }?.let { group ->
            group.size += change
            group.size = max(1.0, min(50.0, group.size))
        }
    }

    /**
     * Retorna satisfação média ponderada de todos os grupos
     */
    fun getAverageSatisfaction(groups: List<VoterGroup>): Double {
        var weightedSum = 0.0
        var totalWeight = 0.0

        groups.forEach { group ->
            val weight = group.size
            weightedSum += group.satisfaction * weight
            totalWeight += weight
        }

        return if (totalWeight > 0) weightedSum / totalWeight else 50.0
    }

    /**
     * Retorna os grupos mais insatisfeitos
     */
    fun getMostUnsatisfiedGroups(groups: List<VoterGroup>, count: Int = 3): List<VoterGroup> {
        return groups.sortedBy { it.satisfaction }.take(count)
    }

    /**
     * Retorna os grupos mais satisfeitos
     */
    fun getMostSatisfiedGroups(groups: List<VoterGroup>, count: Int = 3): List<VoterGroup> {
        return groups.sortedByDescending { it.satisfaction }.take(count)
    }
}