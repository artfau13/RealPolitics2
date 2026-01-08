package com.arthur.realpolitics.domain.engines

import com.arthur.realpolitics.data.models.Country
import com.arthur.realpolitics.data.models.getGdpPerCapita
import com.arthur.realpolitics.data.models.getWorkingAgePopulation
import kotlin.math.max
import kotlin.math.min

/**
 * Motor populacional baseado em modelo de transição demográfica.
 * v1.1 - Correção na estrutura etária e lags realistas
 */
class PopulationEngine {

    companion object {
        const val BASE_BIRTH_RATE = 15.0
        const val BASE_DEATH_RATE = 8.0
        const val URBANIZATION_EFFECT = 0.65
        const val EDUCATION_EFFECT = 0.75
    }

    fun tick(country: Country) {
        updateDemographicRates(country)
        updatePopulationSize(country)
        updateAgeStructure(country)
        updateUrbanization(country)
        updateEducation(country)
        updateHealth(country)
        updateQualityOfLife(country)
        updateInequality(country)
        updateLaborForce(country)
    }

    private fun updateDemographicRates(country: Country) {
        val pop = country.population
        val econ = country.economy
        val pol = country.politics

        val gdpPerCapita = econ.getGdpPerCapita(pop.total)

        // Transição demográfica
        val wealthFactor = 1.0 - min(0.85, gdpPerCapita / 60000.0)
        val urbanFactor = 1.0 - (pop.urbanizationRate / 100.0 * URBANIZATION_EFFECT)
        val educationFactor = 1.0 - (pop.educationIndex / 100.0 * EDUCATION_EFFECT)
        val healthFactor = 1.0 - (pop.healthIndex / 200.0)

        // Natalidade
        pop.birthRate = BASE_BIRTH_RATE * wealthFactor * urbanFactor * educationFactor
        pop.birthRate = max(6.0, min(45.0, pop.birthRate))

        // Mortalidade
        pop.deathRate = BASE_DEATH_RATE * healthFactor
        pop.deathRate = max(4.0, min(25.0, pop.deathRate))

        // Efeitos de crise
        if (country.military.isAtWar) {
            val warIntensity = if (country.military.isMobilized) 3.0 else 1.5
            pop.deathRate += warIntensity
        }

        if (pol.stability < 30.0) {
            pop.deathRate += (30.0 - pol.stability) * 0.08
        }

        // Fome/pobreza extrema
        if (pop.povertyRate > 50.0 && econ.gdpGrowthRate < -3.0) {
            pop.deathRate += (pop.povertyRate - 50.0) * 0.02
        }
    }

    private fun updatePopulationSize(country: Country) {
        val pop = country.population

        // Crescimento natural
        val naturalGrowth = (pop.birthRate - pop.deathRate) / 1000.0
        pop.growthRate = naturalGrowth * 12.0

        // Aplicar crescimento mensal
        val monthlyGrowth = naturalGrowth / 12.0
        pop.total = (pop.total.toDouble() * (1.0 + monthlyGrowth)).toLong()

        // Limites
        pop.total = max(100_000, min(2_000_000_000, pop.total))
    }

    private fun updateAgeStructure(country: Country) {
        val pop = country.population

        // Envelhecimento por coortes (mais realista)
        val birthEffect = (pop.birthRate - 15.0) / 600.0
        val mortalityEffect = (pop.deathRate - 8.0) / 1200.0

        // Fluxo entre grupos etários
        val agingFromYouth = pop.age0_14 * 0.00035  // ~0.42% ao ano
        val agingToElderly = pop.age15_64 * 0.00028 // ~0.34% ao ano

        // Atualizar estrutura
        pop.age0_14 += birthEffect - agingFromYouth
        pop.age15_64 += agingFromYouth - agingToElderly
        pop.age65Plus += agingToElderly - mortalityEffect

        // Normalizar para 100%
        val total = pop.age0_14 + pop.age15_64 + pop.age65Plus
        if (total > 0) {
            pop.age0_14 = (pop.age0_14 / total) * 100.0
            pop.age15_64 = (pop.age15_64 / total) * 100.0
            pop.age65Plus = (pop.age65Plus / total) * 100.0
        }

        // Hard limits
        pop.age0_14 = max(8.0, min(45.0, pop.age0_14))
        pop.age15_64 = max(50.0, min(72.0, pop.age15_64))
        pop.age65Plus = max(3.0, min(38.0, pop.age65Plus))
    }

    private fun updateUrbanization(country: Country) {
        val pop = country.population
        val econ = country.economy

        val gdpPerCapita = econ.getGdpPerCapita(pop.total)

        // Urbanização correlacionada com desenvolvimento
        val targetUrbanization = min(95.0, 35.0 + (gdpPerCapita / 800.0))

        // Mudança muito lenta (décadas)
        val monthlyChange = (targetUrbanization - pop.urbanizationRate) * 0.0008
        pop.urbanizationRate += monthlyChange

        pop.urbanizationRate = max(15.0, min(98.0, pop.urbanizationRate))
    }

    private fun updateEducation(country: Country) {
        val pop = country.population
        val econ = country.economy
        val pol = country.politics

        // Gastos em educação
        val educationSpending = econ.governmentSpending * 0.18

        // Qualidade institucional
        val institutionalQuality = pol.ruleOfLaw / 100.0

        // Riqueza facilita educação
        val gdpPerCapita = econ.getGdpPerCapita(pop.total)
        val wealthBonus = min(15.0, gdpPerCapita / 3000.0)

        val targetEducation = min(95.0, 25.0 + (educationSpending * 4.5 * institutionalQuality) + wealthBonus)

        // LAG DE 10+ ANOS (120 meses)
        pop.educationIndex += (targetEducation - pop.educationIndex) * 0.0012
        pop.educationIndex = max(15.0, min(100.0, pop.educationIndex))

        pop.literacyRate = min(100.0, pop.educationIndex * 0.92 + 5.0)
    }

    private fun updateHealth(country: Country) {
        val pop = country.population
        val econ = country.economy
        val pol = country.politics

        // Gastos em saúde
        val healthSpending = econ.governmentSpending * 0.14

        val gdpPerCapita = econ.getGdpPerCapita(pop.total)
        val wealthBonus = min(20.0, gdpPerCapita / 2500.0)

        // Infraestrutura de saúde
        val infraBonus = country.resources.infrastructureQuality / 10.0

        val targetHealth = min(95.0, 35.0 + (healthSpending * 4.0) + wealthBonus + infraBonus)

        // LAG DE 3-5 ANOS (36-60 meses)
        pop.healthIndex += (targetHealth - pop.healthIndex) * 0.0035
        pop.healthIndex = max(25.0, min(100.0, pop.healthIndex))
    }

    private fun updateQualityOfLife(country: Country) {
        val pop = country.population
        val econ = country.economy
        val pol = country.politics

        val gdpPerCapita = econ.getGdpPerCapita(pop.total)

        // Componentes do IDH
        val economicComponent = min(30.0, gdpPerCapita / 1500.0)
        val healthComponent = pop.healthIndex * 0.28
        val educationComponent = pop.educationIndex * 0.22
        val stabilityComponent = pol.stability * 0.12
        val freedomComponent = pol.civilLiberties * 0.08

        pop.qualityOfLife = economicComponent + healthComponent +
                educationComponent + stabilityComponent + freedomComponent

        pop.qualityOfLife = max(15.0, min(100.0, pop.qualityOfLife))
    }

    private fun updateInequality(country: Country) {
        val pop = country.population
        val econ = country.economy
        val pol = country.politics

        // Gini de mercado (antes de redistribuição)
        val baseGini = 0.48
        val stateControlEffect = -(econ.stateControl / 100.0) * 0.10
        val educationEffect = -((pop.educationIndex - 50.0) / 100.0) * 0.08

        val marketGini = baseGini + stateControlEffect + educationEffect

        // Redistribuição fiscal
        val redistributionEffect = (econ.taxRate - 25.0) / 400.0

        // Corrupção aumenta desigualdade
        val corruptionEffect = (pol.corruption / 100.0) * 0.12

        val targetGini = marketGini - redistributionEffect + corruptionEffect

        // Mudança lenta (anos)
        pop.giniCoefficient += (targetGini - pop.giniCoefficient) * 0.015
        pop.giniCoefficient = max(0.22, min(0.75, pop.giniCoefficient))

        // Pobreza
        val gdpPerCapita = econ.getGdpPerCapita(pop.total)
        val basePoverty = max(0.0, 65.0 - (gdpPerCapita / 500.0))

        // Desigualdade amplifica pobreza
        val inequalityMultiplier = 0.5 + pop.giniCoefficient
        pop.povertyRate = basePoverty * inequalityMultiplier

        // Desemprego aumenta pobreza
        if (econ.unemployment > 10.0) {
            pop.povertyRate += (econ.unemployment - 10.0) * 0.8
        }

        pop.povertyRate = max(0.5, min(85.0, pop.povertyRate))
    }

    private fun updateLaborForce(country: Country) {
        val pop = country.population

        val workingAge = pop.getWorkingAgePopulation()

        // Taxa de participação
        val baseParticipation = 0.62
        val educationBonus = (pop.educationIndex / 100.0) * 0.08
        val urbanizationBonus = (pop.urbanizationRate / 100.0) * 0.05

        val participationRate = baseParticipation + educationBonus + urbanizationBonus

        pop.laborForce = (workingAge.toDouble() * participationRate).toLong()
        pop.skilledWorkersRatio = pop.educationIndex * 0.65
    }
}