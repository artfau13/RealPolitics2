package com.arthur.realpolitics.domain.engines

import com.arthur.realpolitics.data.models.Country
import com.arthur.realpolitics.data.models.getTotalMilitaryPower
import com.arthur.realpolitics.data.models.getGdpPerCapita
import kotlin.math.max
import kotlin.math.min

/**
 * Motor político baseado em teoria de escolha pública.
 * v1.1 - Ajustes na velocidade de mudança e lags realistas
 */
class PoliticalEngine {

    companion object {
        const val PROTEST_THRESHOLD = 65.0
        const val COUP_THRESHOLD = 75.0
        const val CIVIL_WAR_THRESHOLD = 85.0
    }

    fun tick(country: Country) {
        updatePopularSupport(country)
        updateStability(country)
        calculatePoliticalRisks(country)
        updateCorruption(country)
        updateRuleOfLaw(country)
        updateRegimeType(country)
        updateCivilLiberties(country)
        checkCriticalEvents(country)
    }

    private fun updatePopularSupport(country: Country) {
        val pol = country.politics
        val econ = country.economy
        val pop = country.population
        val mil = country.military

        // Fatores econômicos (peso 60%)
        val unemploymentPenalty = -econ.unemployment * 1.2
        val inflationPenalty = -max(0.0, econ.inflation - 3.0) * 0.7
        val growthBonus = econ.gdpGrowthRate * 1.8
        val economicScore = (unemploymentPenalty + inflationPenalty + growthBonus) * 0.60

        // Qualidade de vida (peso 20%)
        val qualityScore = (pop.qualityOfLife - 50.0) * 0.4 * 0.20

        // Liberdades civis (peso 15% em democracias)
        val freedomImportance = pol.democracyIndex / 100.0
        val freedomScore = (pol.civilLiberties - 50.0) * 0.25 * 0.15 * freedomImportance

        // Corrupção (peso 5%)
        val corruptionPenalty = -(pol.corruption - 50.0) * 0.08 * 0.05

        // Guerra (efeito especial)
        val warEffect = if (mil.isAtWar) {
            if (mil.morale > 65.0 && mil.warWeariness < 40.0) {
                4.0  // Rally around the flag
            } else {
                -8.0 - (mil.warWeariness * 0.15)
            }
        } else 0.0

        // Repressão (efeito temporário)
        val repressionBonus = if (pol.authoritarianism > 70.0) {
            (pol.authoritarianism - 70.0) * 0.15
        } else 0.0

        val totalChange = economicScore + qualityScore + freedomScore +
                corruptionPenalty + warEffect + repressionBonus

        // AJUSTE MUITO MAIS LENTO (lag 6-12 meses)
        val adjustmentSpeed = if (mil.isAtWar) 0.04 else 0.018
        pol.popularSupport += totalChange * adjustmentSpeed

        pol.popularSupport = max(10.0, min(90.0, pol.popularSupport))
    }

    private fun updateStability(country: Country) {
        val pol = country.politics
        val econ = country.economy
        val pop = country.population

        // Apoio popular
        val supportFactor = (pol.popularSupport - 50.0) * 0.018

        // Crescimento econômico
        val economicFactor = econ.gdpGrowthRate * 0.4

        // Desigualdade
        val inequalityPenalty = -(max(0.0, pop.giniCoefficient - 0.38)) * 18.0

        // Instituições
        val institutionalFactor = pol.ruleOfLaw * 0.008

        // Maturidade democrática
        val maturityBonus = if (pol.democracyIndex > 60.0) 8.0 else 0.0

        val targetStability = 50.0 + supportFactor + economicFactor +
                inequalityPenalty + institutionalFactor + maturityBonus

        // MUDANÇA MUITO LENTA (lag 12-24 meses)
        pol.stability += (targetStability - pol.stability) * 0.015
        pol.stability = max(5.0, min(100.0, pol.stability))
    }

    private fun calculatePoliticalRisks(country: Country) {
        val pol = country.politics
        val econ = country.economy
        val pop = country.population
        val mil = country.military

        // ===== RISCO DE PROTESTOS =====
        val unemploymentFactor = max(0.0, econ.unemployment - 8.0) * 2.5
        val supportFactor = max(0.0, 50.0 - pol.popularSupport) * 0.8
        val repressionFactor = -(pol.authoritarianism / 100.0) * 15.0
        val freedomFactor = (pol.civilLiberties / 100.0) * 12.0
        val povertyFactor = max(0.0, pop.povertyRate - 30.0) * 0.4

        pol.protestRisk = unemploymentFactor + supportFactor + repressionFactor +
                freedomFactor + povertyFactor
        pol.protestRisk = max(0.0, min(100.0, pol.protestRisk))

        // ===== RISCO DE GOLPE =====
        val militaryStrength = mil.getTotalMilitaryPower() / 8.0
        val governmentWeakness = max(0.0, 50.0 - pol.popularSupport) * 0.6
        val instabilityFactor = max(0.0, 50.0 - pol.stability) * 0.7

        // Democracias maduras resistem a golpes
        val democraticResistance = if (pol.democracyIndex > 65.0) {
            -((pol.democracyIndex - 65.0) / 3.5)
        } else 0.0

        // Autocracias frágeis
        val autocracyFactor = if (pol.democracyIndex < 35.0 && pol.popularSupport < 40.0) {
            (35.0 - pol.democracyIndex) / 4.0
        } else 0.0

        pol.coupRisk = (militaryStrength + governmentWeakness + instabilityFactor +
                democraticResistance + autocracyFactor) / 3.5
        pol.coupRisk = max(0.0, min(100.0, pol.coupRisk))

        // ===== RISCO DE GUERRA CIVIL =====
        val extremeInstability = if (pol.stability < 40.0) {
            (40.0 - pol.stability) * 1.8
        } else 0.0

        val extremeInequality = max(0.0, (pop.giniCoefficient - 0.45) * 120.0)
        val extremePoverty = if (pop.povertyRate > 35.0) (pop.povertyRate - 35.0) / 3.0 else 0.0
        val economicCollapse = if (econ.gdpGrowthRate < -4.0) -(econ.gdpGrowthRate + 4.0) * 3.0 else 0.0
        val ethnicTensions = 8.0  // Placeholder para futura implementação

        pol.civilWarRisk = (extremeInstability + extremeInequality + extremePoverty +
                economicCollapse + ethnicTensions) / 5.5
        pol.civilWarRisk = max(0.0, min(100.0, pol.civilWarRisk))
    }

    private fun updateCorruption(country: Country) {
        val pol = country.politics
        val econ = country.economy

        val weakInstitutions = (100.0 - pol.ruleOfLaw) * 0.28
        val stateControl = econ.stateControl * 0.18
        val lowDemocracy = (100.0 - pol.democracyIndex) * 0.22
        val lowPressFreedrom = (100.0 - pol.freedomOfPress) * 0.14
        val poorEducation = (100.0 - country.population.educationIndex) * 0.10

        val targetCorruption = min(92.0, weakInstitutions + stateControl +
                lowDemocracy + lowPressFreedrom + poorEducation + 8.0)

        // MUDANÇA MUITO LENTA (décadas)
        pol.corruption += (targetCorruption - pol.corruption) * 0.003
        pol.corruption = max(8.0, min(95.0, pol.corruption))
    }

    private fun updateRuleOfLaw(country: Country) {
        val pol = country.politics
        val econ = country.economy
        val pop = country.population

        val democracyFactor = pol.democracyIndex * 0.38
        val wealthFactor = min(25.0, econ.gdp / 80.0)
        val educationFactor = pop.educationIndex * 0.18
        val corruptionPenalty = -pol.corruption * 0.16

        val targetRuleOfLaw = 50.0 + democracyFactor + wealthFactor +
                educationFactor + corruptionPenalty

        // Mudança lenta (anos)
        pol.ruleOfLaw += (targetRuleOfLaw - pol.ruleOfLaw) * 0.008
        pol.ruleOfLaw = max(10.0, min(95.0, pol.ruleOfLaw))
    }

    private fun updateRegimeType(country: Country) {
        val pol = country.politics
        val econ = country.economy
        val pop = country.population
        val mil = country.military

        // ===== PRESSÕES DEMOCRATIZANTES =====
        val gdpPerCapita = econ.getGdpPerCapita(pop.total)
        val wealthPressure = min(12.0, gdpPerCapita / 3500.0)
        val educationPressure = (pop.educationIndex / 100.0) * 6.0
        val protestPressure = if (pol.protestRisk > 60.0) (pol.protestRisk / 100.0) * 4.0 else 0.0
        val middleClassPressure = (pop.urbanizationRate / 100.0) * 2.5

        // ===== PRESSÕES AUTORITÁRIAS =====
        val instabilityPressure = if (pol.stability < 40.0) -((40.0 - pol.stability) / 10.0) else 0.0
        val economicCrisis = if (econ.gdpGrowthRate < -2.5) -((-econ.gdpGrowthRate - 2.5) * 1.5) else 0.0
        val warPressure = if (mil.isAtWar && mil.warWeariness < 60.0) -2.5 else 0.0
        val revolutionThreat = if (pol.civilWarRisk > 70.0) -5.0 else 0.0

        val netPressure = wealthPressure + educationPressure + protestPressure +
                middleClassPressure + instabilityPressure +
                economicCrisis + warPressure + revolutionThreat

        // MUDANÇA MUITO LENTA (décadas)
        pol.democracyIndex += netPressure * 0.012
        pol.democracyIndex = max(0.0, min(100.0, pol.democracyIndex))
        pol.authoritarianism = 100.0 - pol.democracyIndex
    }

    private fun updateCivilLiberties(country: Country) {
        val pol = country.politics

        val targetLiberties = pol.democracyIndex * 0.9

        // Repressão pode reduzir liberdades rapidamente
        val repressionEffect = if (pol.authoritarianism > 70.0 && pol.protestRisk > 60.0) {
            -0.8
        } else 0.0

        pol.civilLiberties += (targetLiberties - pol.civilLiberties) * 0.04 + repressionEffect
        pol.civilLiberties = max(5.0, min(100.0, pol.civilLiberties))
    }

    private fun checkCriticalEvents(country: Country) {
        val pol = country.politics

        // Protestos (5% de chance por mês se risco > threshold)
        if (pol.protestRisk > PROTEST_THRESHOLD && Math.random() < 0.05) {
            triggerProtests(country)
        }

        // Golpe (2% de chance se risco > threshold)
        if (pol.coupRisk > COUP_THRESHOLD && Math.random() < 0.02) {
            triggerCoupAttempt(country)
        }

        // Guerra civil (1% de chance se risco > threshold)
        if (pol.civilWarRisk > CIVIL_WAR_THRESHOLD && Math.random() < 0.01) {
            triggerCivilWar(country)
        }
    }

    private fun triggerProtests(country: Country) {
        country.politics.stability -= 8.0
        country.economy.gdp *= 0.985  // -1.5% PIB

        // Repressão violenta
        if (country.politics.authoritarianism > 60.0) {
            country.politics.popularSupport -= 12.0
            country.population.total = (country.population.total * 0.9995).toLong()
            country.politics.civilLiberties -= 5.0
        } else {
            country.politics.popularSupport -= 5.0
        }
    }

    private fun triggerCoupAttempt(country: Country) {
        val pol = country.politics
        val mil = country.military

        val successProbability = min(0.75,
            (mil.getTotalMilitaryPower() / 150.0 +
                    (100.0 - pol.popularSupport) / 200.0 +
                    (100.0 - pol.stability) / 300.0))

        if (Math.random() < successProbability) {
            // Golpe bem-sucedido
            pol.democracyIndex *= 0.35
            pol.authoritarianism = 100.0 - pol.democracyIndex
            pol.stability = 25.0
            pol.civilLiberties *= 0.45
            pol.freedomOfPress *= 0.40
            pol.popularSupport = 30.0
        } else {
            // Golpe fracassado
            pol.stability -= 18.0
            mil.morale -= 22.0
            mil.manpower = (mil.manpower * 0.92).toLong()
            pol.democracyIndex += 5.0
        }
    }

    private fun triggerCivilWar(country: Country) {
        country.economy.gdp *= 0.55
        country.population.total = (country.population.total * 0.96).toLong()
        country.politics.stability = 12.0
        country.politics.popularSupport = 25.0
        country.military.isAtWar = true
        country.military.morale = 40.0
        country.politics.ruleOfLaw *= 0.35
        country.resources.infrastructureQuality *= 0.65
        country.economy.capitalStock *= 0.75
    }
}