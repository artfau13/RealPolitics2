package com.arthur.realpolitics.domain.engines

import com.arthur.realpolitics.data.models.Country
import kotlin.math.max
import kotlin.math.min

/**
 * Motor militar baseado em teoria de dissuasão.
 * v1.1 - Correção nos custos de guerra e mobilização
 */
class MilitaryEngine {

    companion object {
        const val MIN_MILITARY_POWER = 5.0
        const val MAX_MILITARY_POWER = 100.0
        const val PEACETIME_MANPOWER_RATIO = 0.005
        const val WARTIME_MANPOWER_RATIO = 0.03
        const val CRITICAL_MORALE_THRESHOLD = 25.0
        const val WAR_WEARINESS_COLLAPSE = 92.0
    }

    fun tick(country: Country) {
        val militaryBudget = calculateMilitaryBudget(country)

        updateMilitaryCapabilities(country, militaryBudget)
        updateTraining(country, militaryBudget)
        updateMorale(country)
        updateReadiness(country, militaryBudget)

        if (country.military.isAtWar) {
            processWarEffects(country)
        }

        processMobilization(country)
        applyNaturalDecay(country, militaryBudget)
        updateNuclearCapability(country)
    }

    private fun calculateMilitaryBudget(country: Country): Double {
        val econ = country.economy
        val mil = country.military

        val absoluteBudget = econ.gdp * (mil.budget / 100.0)

        // Sanções reduzem capacidade de importar armas
        val sanctionsPenalty = if (econ.sanctionsImpact < -20.0) 0.75 else 1.0

        return absoluteBudget * sanctionsPenalty
    }

    private fun updateMilitaryCapabilities(country: Country, budget: Double) {
        val mil = country.military
        val econ = country.economy

        // Distribuição do orçamento
        val landInvestment = budget * 0.42
        val airInvestment = budget * 0.33
        val navalInvestment = budget * 0.25

        // Retornos decrescentes
        val landGrowth = landInvestment * (1.0 - mil.landPower / 120.0) * 0.08
        val airGrowth = airInvestment * (1.0 - mil.airPower / 120.0) * 0.08
        val navalGrowth = navalInvestment * (1.0 - mil.navalPower / 120.0) * 0.08

        mil.landPower += landGrowth
        mil.airPower += airGrowth
        mil.navalPower += navalGrowth

        mil.landPower = max(MIN_MILITARY_POWER, min(MAX_MILITARY_POWER, mil.landPower))
        mil.airPower = max(MIN_MILITARY_POWER, min(MAX_MILITARY_POWER, mil.airPower))
        mil.navalPower = max(MIN_MILITARY_POWER, min(MAX_MILITARY_POWER, mil.navalPower))

        updateMilitaryTechnology(country)
    }

    private fun updateMilitaryTechnology(country: Country) {
        val mil = country.military
        val econ = country.economy

        // Spillover tecnológico civil
        val civilianTechSpillover = econ.technologyLevel * 0.35

        // P&D militar
        val militaryRD = mil.budget * 0.12

        // Base industrial
        val industrialBase = (econ.industryShare / 100.0) * 15.0

        val targetTech = min(95.0, civilianTechSpillover + militaryRD * 3.5 + industrialBase)

        // Lag de 3-5 anos
        mil.technologyLevel += (targetTech - mil.technologyLevel) * 0.008
        mil.technologyLevel = max(10.0, min(100.0, mil.technologyLevel))
    }

    private fun updateTraining(country: Country, budget: Double) {
        val mil = country.military

        val trainingInvestment = budget * 0.22
        val targetTraining = min(92.0, trainingInvestment * 4.8)

        // Lag de 12-18 meses
        mil.training += (targetTraining - mil.training) * 0.04
        mil.training = max(25.0, min(95.0, mil.training))
    }

    private fun updateMorale(country: Country) {
        val mil = country.military
        val pol = country.politics
        val econ = country.economy

        val economicFactor = max(-10.0, min(10.0, (econ.gdpGrowthRate + 1.0) * 1.8))
        val politicalFactor = pol.stability * 0.28
        val supportFactor = pol.popularSupport * 0.18
        val budgetFactor = min(18.0, mil.budget * 2.8)
        val trainingFactor = mil.training * 0.12

        // Fadiga de guerra
        val warFatigue = if (mil.isAtWar) -mil.warWeariness * 0.25 else 0.0

        val targetMorale = 48.0 + economicFactor + politicalFactor +
                supportFactor + budgetFactor + trainingFactor + warFatigue

        mil.morale += (targetMorale - mil.morale) * 0.06

        // Decaimento adicional em guerra
        if (mil.isAtWar) {
            mil.morale -= 0.4 * (1.0 + mil.warWeariness / 150.0)
        }

        mil.morale = max(8.0, min(100.0, mil.morale))

        // Deserção
        if (mil.morale < CRITICAL_MORALE_THRESHOLD) {
            val desertionRate = (CRITICAL_MORALE_THRESHOLD - mil.morale) / 800.0
            mil.manpower = (mil.manpower * (1.0 - desertionRate)).toLong()
        }
    }

    private fun updateReadiness(country: Country, budget: Double) {
        val mil = country.military

        val budgetFactor = min(45.0, budget * 8.5)
        val trainingFactor = mil.training * 0.38
        val techFactor = mil.technologyLevel * 0.12

        mil.readiness = (budgetFactor + trainingFactor + techFactor) / 2.2

        // Guerra desgasta prontidão
        if (mil.isAtWar) {
            mil.readiness *= 0.982
        }

        mil.readiness = max(22.0, min(100.0, mil.readiness))
    }

    private fun processWarEffects(country: Country) {
        val mil = country.military
        val econ = country.economy
        val pol = country.politics
        val pop = country.population

        // ===== CUSTOS ECONÔMICOS =====
        // Reduz PRODUTIVIDADE, não PIB diretamente
        val baseProductivityLoss = 0.04  // 0.04% ao mês
        val intensityMultiplier = if (mil.isMobilized) 2.2 else 1.0

        econ.productivity -= baseProductivityLoss * intensityMultiplier

        // Investimento desviado
        econ.investmentBacklog += 0.3

        // Destruição de capital (se guerra no território)
        econ.capitalStock *= 0.9985
        country.resources.infrastructureQuality *= 0.9992

        // ===== BAIXAS MILITARES E CIVIS =====
        val baseCasualtyRate = 0.0004  // 0.04% ao mês
        val moraleModifier = if (mil.morale < 50.0) 1.4 else 0.8
        val techModifier = 1.0 - (mil.technologyLevel / 300.0)  // Melhor tech = menos baixas

        val effectiveCasualtyRate = baseCasualtyRate * moraleModifier * techModifier

        val militaryCasualties = (mil.manpower * effectiveCasualtyRate).toLong()
        val civilianCasualties = (pop.total * effectiveCasualtyRate * 0.3).toLong()

        mil.manpower = max(10000, mil.manpower - militaryCasualties)
        pop.total = max(100_000, pop.total - militaryCasualties - civilianCasualties)
        pop.deathRate += 0.4

        // ===== FADIGA DE GUERRA =====
        val moraleModifierWeariness = if (mil.morale < 55.0) 1.25 else 0.75
        val supportModifier = if (pol.popularSupport < 45.0) 1.3 else 0.85

        mil.warWeariness += (0.55 * moraleModifierWeariness * supportModifier)

        // ===== EFEITOS POLÍTICOS =====
        if (mil.warWeariness > 45.0) {
            pol.popularSupport -= 0.18
        }

        if (mil.warWeariness > 65.0) {
            pol.protestRisk += 0.6
            pol.stability -= 0.25
        }

        if (mil.warWeariness > 80.0) {
            pol.coupRisk += 0.4
        }

        // ===== COLAPSO MILITAR =====
        if (mil.warWeariness > WAR_WEARINESS_COLLAPSE || mil.morale < 12.0) {
            triggerMilitaryCollapse(country)
        }

        mil.warWeariness = max(0.0, min(100.0, mil.warWeariness))
    }

    private fun triggerMilitaryCollapse(country: Country) {
        val mil = country.military
        val pol = country.politics

        // Fim da guerra
        mil.isAtWar = false
        mil.isMobilized = false

        // Deserção em massa
        mil.morale = 8.0
        mil.manpower = (mil.manpower * 0.35).toLong()
        mil.warWeariness = 100.0

        // Crise política
        pol.stability -= 35.0
        pol.popularSupport -= 45.0
        pol.coupRisk += 25.0

        // Colapso econômico parcial
        country.economy.gdp *= 0.94
    }

    private fun processMobilization(country: Country) {
        val mil = country.military
        val econ = country.economy
        val pop = country.population
        val pol = country.politics

        if (mil.isMobilized) {
            // Custo econômico direto
            val mobilizationCost = 0.35  // 0.35% PIB por mês (~4.2% ao ano)
            econ.productivity -= mobilizationCost / 100.0

            // Recrutamento
            val targetManpower = (pop.total * WARTIME_MANPOWER_RATIO).toLong()
            if (mil.manpower < targetManpower) {
                val recruitment = ((targetManpower - mil.manpower) * 0.06).toLong()
                mil.manpower += recruitment
            }

            // Qualidade cai com mobilização em massa
            mil.readiness *= 0.985
            mil.training *= 0.992

            // Insatisfação popular
            if (!mil.isAtWar) {
                pol.popularSupport -= 0.12
            }

        } else {
            // Desmobilização gradual
            val peacetimeTarget = (pop.total * PEACETIME_MANPOWER_RATIO).toLong()

            if (mil.manpower > peacetimeTarget) {
                val demobilization = ((mil.manpower - peacetimeTarget) * 0.08).toLong()
                mil.manpower -= demobilization

                // Veteranos retornam à economia
                econ.productivity += 0.008
            }
        }

        // Hard limits
        val absoluteMinimum = (pop.total * 0.0008).toLong()
        val absoluteMaximum = (pop.total * 0.06).toLong()

        mil.manpower = max(absoluteMinimum, min(absoluteMaximum, mil.manpower))
    }

    private fun applyNaturalDecay(country: Country, budget: Double) {
        val mil = country.military

        // Equipamento envelhece
        if (budget < 25.0) {
            mil.landPower *= 0.994
            mil.airPower *= 0.993
            mil.navalPower *= 0.992
        }

        // Treinamento precisa ser mantido
        mil.training *= 0.985
    }

    private fun updateNuclearCapability(country: Country) {
        val mil = country.military
        val econ = country.economy

        val hasTechnology = econ.technologyLevel > 72.0 && mil.technologyLevel > 72.0
        val hasIndustry = econ.industryShare > 18.0
        val hasInvestment = mil.budget > 2.8
        val hasResources = country.resources.uranium > 50.0

        if (hasTechnology && hasIndustry && hasInvestment && hasResources) {
            mil.nuclearCapability += 0.18

            // Sanções internacionais
            if (mil.nuclearCapability > 10.0) {
                country.diplomacy.reputation -= 0.15
            }
        } else {
            mil.nuclearCapability *= 0.992
        }

        mil.nuclearCapability = max(0.0, min(100.0, mil.nuclearCapability))
    }

    fun declareMobilization(country: Country) {
        if (!country.military.isMobilized) {
            country.military.isMobilized = true

            if (!country.military.isAtWar) {
                country.politics.popularSupport -= 12.0
                country.diplomacy.reputation -= 8.0
            } else {
                country.politics.popularSupport -= 4.0
            }
        }
    }

    fun declareDemobilization(country: Country) {
        country.military.isMobilized = false
        country.military.morale += 8.0
        country.politics.popularSupport += 5.0
    }
}