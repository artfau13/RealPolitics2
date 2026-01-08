package com.arthur.realpolitics.domain.balancing

import com.arthur.realpolitics.data.models.Country
import kotlin.math.max
import kotlin.math.min
import kotlin.math.abs

/**
 * Sistema de balanceamento para evitar números explosivos.
 * v1.1 - Limites ajustados e validação aprimorada
 */
class BalancingSystem {

    companion object {
        // Limites absolutos para economia
        const val MIN_GDP = 0.05
        const val MAX_GDP = 80.0  // 80 trilhões (USA + China + EU)
        const val MIN_GDP_GROWTH = -18.0  // Grande Depressão
        const val MAX_GDP_GROWTH = 18.0   // Boom insustentável
        const val MIN_INFLATION = -4.0    // Deflação severa
        const val MAX_INFLATION = 150.0   // Hiperinflação controlada
        const val MIN_UNEMPLOYMENT = 1.5
        const val MAX_UNEMPLOYMENT = 45.0
        const val MIN_DEBT = 0.0
        const val MAX_DEBT = 280.0  // Japão atual ~250%

        // Taxa máxima de mudança por mês
        const val MAX_GDP_CHANGE_PER_MONTH = 0.04      // 4% ao mês
        const val MAX_INFLATION_CHANGE = 2.5           // 2.5 pontos ao mês
        const val MAX_UNEMPLOYMENT_CHANGE = 0.8        // 0.8 pontos ao mês
        const val MAX_DEBT_CHANGE = 4.0                // 4 pontos ao mês

        // Limites para população
        const val MIN_POPULATION = 50_000L
        const val MAX_POPULATION = 2_000_000_000L
        const val MAX_POPULATION_GROWTH = 4.5      // 4.5% ao ano
        const val MIN_POPULATION_GROWTH = -4.0     // -4% ao ano (guerra)
        const val MAX_POVERTY_CHANGE = 1.8         // 1.8 pontos ao mês

        // Limites para política
        const val MAX_STABILITY_CHANGE = 4.0       // 4 pontos ao mês
        const val MAX_SUPPORT_CHANGE = 8.0         // 8 pontos ao mês
        const val MAX_CORRUPTION_CHANGE = 1.5      // 1.5 pontos ao mês
    }

    /**
     * Aplica todos os limites e taxas máximas de mudança
     */
    fun applyBalancing(country: Country, previousCountry: Country) {
        balanceEconomy(country, previousCountry)
        balancePopulation(country, previousCountry)
        balancePolitics(country, previousCountry)
        balanceMilitary(country)
        balanceDiplomacy(country)
        balanceResources(country)
    }

    /**
     * Balanceamento econômico
     */
    private fun balanceEconomy(country: Country, previous: Country) {
        val econ = country.economy
        val prevEcon = previous.economy

        // PIB: limitar mudança mensal
        if (prevEcon.gdp > 0.1) {
            val gdpChange = (econ.gdp - prevEcon.gdp) / prevEcon.gdp
            if (abs(gdpChange) > MAX_GDP_CHANGE_PER_MONTH) {
                if (gdpChange > 0) {
                    econ.gdp = prevEcon.gdp * (1.0 + MAX_GDP_CHANGE_PER_MONTH)
                } else {
                    econ.gdp = prevEcon.gdp * (1.0 - MAX_GDP_CHANGE_PER_MONTH)
                }
            }
        }
        econ.gdp = max(MIN_GDP, min(MAX_GDP, econ.gdp))

        // Crescimento
        econ.gdpGrowthRate = max(MIN_GDP_GROWTH, min(MAX_GDP_GROWTH, econ.gdpGrowthRate))

        // Inflação: limitar mudança mensal
        val inflationChange = abs(econ.inflation - prevEcon.inflation)
        if (inflationChange > MAX_INFLATION_CHANGE) {
            if (econ.inflation > prevEcon.inflation) {
                econ.inflation = prevEcon.inflation + MAX_INFLATION_CHANGE
            } else {
                econ.inflation = prevEcon.inflation - MAX_INFLATION_CHANGE
            }
        }
        econ.inflation = max(MIN_INFLATION, min(MAX_INFLATION, econ.inflation))

        // Desemprego: limitar mudança mensal
        val unemploymentChange = abs(econ.unemployment - prevEcon.unemployment)
        if (unemploymentChange > MAX_UNEMPLOYMENT_CHANGE) {
            if (econ.unemployment > prevEcon.unemployment) {
                econ.unemployment = prevEcon.unemployment + MAX_UNEMPLOYMENT_CHANGE
            } else {
                econ.unemployment = prevEcon.unemployment - MAX_UNEMPLOYMENT_CHANGE
            }
        }
        econ.unemployment = max(MIN_UNEMPLOYMENT, min(MAX_UNEMPLOYMENT, econ.unemployment))

        // Dívida: limitar mudança mensal
        val debtChange = abs(econ.publicDebt - prevEcon.publicDebt)
        if (debtChange > MAX_DEBT_CHANGE) {
            if (econ.publicDebt > prevEcon.publicDebt) {
                econ.publicDebt = prevEcon.publicDebt + MAX_DEBT_CHANGE
            } else {
                econ.publicDebt = prevEcon.publicDebt - MAX_DEBT_CHANGE
            }
        }
        econ.publicDebt = max(MIN_DEBT, min(MAX_DEBT, econ.publicDebt))

        // Outros limites
        econ.productivity = max(10.0, min(100.0, econ.productivity))
        econ.technologyLevel = max(0.0, min(100.0, econ.technologyLevel))
        econ.stateControl = max(0.0, min(100.0, econ.stateControl))
        econ.interestRate = max(0.0, min(28.0, econ.interestRate))
        econ.taxRate = max(15.0, min(65.0, econ.taxRate))
        econ.governmentSpending = max(12.0, min(55.0, econ.governmentSpending))

        // Capital stock
        econ.capitalStock = max(econ.gdp * 1.2 * 1_000_000_000.0, econ.capitalStock)
        econ.capitalStock = min(econ.gdp * 7.0 * 1_000_000_000.0, econ.capitalStock)

        // Expectativas seguem realidade
        econ.inflationExpectations = max(MIN_INFLATION, min(MAX_INFLATION, econ.inflationExpectations))

        // Sanções
        econ.sanctionsImpact = max(-85.0, min(0.0, econ.sanctionsImpact))

        // Comércio
        econ.exportsValue = max(0.0, min(econ.gdp * 0.8, econ.exportsValue))
        econ.importsValue = max(0.0, min(econ.gdp * 0.7, econ.importsValue))
        econ.foreignReserves = max(0.0, min(8000.0, econ.foreignReserves))

        // Setores devem somar ~100%
        val sectorSum = econ.agricultureShare + econ.industryShare + econ.servicesShare
        if (sectorSum > 0 && abs(sectorSum - 100.0) > 5.0) {
            val normFactor = 100.0 / sectorSum
            econ.agricultureShare *= normFactor
            econ.industryShare *= normFactor
            econ.servicesShare *= normFactor
        }
    }

    /**
     * Balanceamento populacional
     */
    private fun balancePopulation(country: Country, previous: Country) {
        val pop = country.population
        val prevPop = previous.population

        // População total
        pop.total = max(MIN_POPULATION, min(MAX_POPULATION, pop.total))

        // Crescimento populacional
        pop.growthRate = max(MIN_POPULATION_GROWTH, min(MAX_POPULATION_GROWTH, pop.growthRate))

        // Taxas demográficas
        pop.birthRate = max(5.0, min(48.0, pop.birthRate))
        pop.deathRate = max(3.5, min(28.0, pop.deathRate))

        // Taxa de pobreza: limitar mudança
        val povertyChange = abs(pop.povertyRate - prevPop.povertyRate)
        if (povertyChange > MAX_POVERTY_CHANGE) {
            if (pop.povertyRate > prevPop.povertyRate) {
                pop.povertyRate = prevPop.povertyRate + MAX_POVERTY_CHANGE
            } else {
                pop.povertyRate = prevPop.povertyRate - MAX_POVERTY_CHANGE
            }
        }
        pop.povertyRate = max(0.5, min(88.0, pop.povertyRate))

        // Índices
        pop.educationIndex = max(12.0, min(100.0, pop.educationIndex))
        pop.healthIndex = max(22.0, min(100.0, pop.healthIndex))
        pop.literacyRate = max(20.0, min(100.0, pop.literacyRate))
        pop.qualityOfLife = max(10.0, min(100.0, pop.qualityOfLife))

        // Gini
        pop.giniCoefficient = max(0.20, min(0.78, pop.giniCoefficient))

        // Urbanização
        pop.urbanizationRate = max(12.0, min(98.0, pop.urbanizationRate))

        // Estrutura etária: normalizar
        val totalAge = pop.age0_14 + pop.age15_64 + pop.age65Plus
        if (totalAge > 0) {
            pop.age0_14 = (pop.age0_14 / totalAge) * 100.0
            pop.age15_64 = (pop.age15_64 / totalAge) * 100.0
            pop.age65Plus = (pop.age65Plus / totalAge) * 100.0
        }

        pop.age0_14 = max(7.0, min(48.0, pop.age0_14))
        pop.age15_64 = max(48.0, min(74.0, pop.age15_64))
        pop.age65Plus = max(2.5, min(42.0, pop.age65Plus))

        // Força de trabalho
        pop.laborForce = max(
            (pop.total * 0.25).toLong(),
            min((pop.total * 0.75).toLong(), pop.laborForce)
        )

        pop.skilledWorkersRatio = max(10.0, min(95.0, pop.skilledWorkersRatio))
    }

    /**
     * Balanceamento político
     */
    private fun balancePolitics(country: Country, previous: Country) {
        val pol = country.politics
        val prevPol = previous.politics

        // Estabilidade: limitar mudança
        val stabilityChange = abs(pol.stability - prevPol.stability)
        if (stabilityChange > MAX_STABILITY_CHANGE) {
            if (pol.stability > prevPol.stability) {
                pol.stability = prevPol.stability + MAX_STABILITY_CHANGE
            } else {
                pol.stability = prevPol.stability - MAX_STABILITY_CHANGE
            }
        }
        pol.stability = max(3.0, min(100.0, pol.stability))

        // Apoio popular: limitar mudança
        val supportChange = abs(pol.popularSupport - prevPol.popularSupport)
        if (supportChange > MAX_SUPPORT_CHANGE) {
            if (pol.popularSupport > prevPol.popularSupport) {
                pol.popularSupport = prevPol.popularSupport + MAX_SUPPORT_CHANGE
            } else {
                pol.popularSupport = prevPol.popularSupport - MAX_SUPPORT_CHANGE
            }
        }
        pol.popularSupport = max(8.0, min(92.0, pol.popularSupport))

        // Corrupção: limitar mudança
        val corruptionChange = abs(pol.corruption - prevPol.corruption)
        if (corruptionChange > MAX_CORRUPTION_CHANGE) {
            if (pol.corruption > prevPol.corruption) {
                pol.corruption = prevPol.corruption + MAX_CORRUPTION_CHANGE
            } else {
                pol.corruption = prevPol.corruption - MAX_CORRUPTION_CHANGE
            }
        }
        pol.corruption = max(6.0, min(96.0, pol.corruption))

        // Outros limites 0-100
        pol.ruleOfLaw = max(8.0, min(96.0, pol.ruleOfLaw))
        pol.democracyIndex = max(0.0, min(100.0, pol.democracyIndex))
        pol.authoritarianism = max(0.0, min(100.0, pol.authoritarianism))
        pol.civilLiberties = max(3.0, min(100.0, pol.civilLiberties))
        pol.protestRisk = max(0.0, min(100.0, pol.protestRisk))
        pol.coupRisk = max(0.0, min(100.0, pol.coupRisk))
        pol.civilWarRisk = max(0.0, min(100.0, pol.civilWarRisk))
        pol.freedomOfPress = max(0.0, min(100.0, pol.freedomOfPress))
        pol.electionFairness = max(0.0, min(100.0, pol.electionFairness))
        pol.politicalPluralismo = max(0.0, min(100.0, pol.politicalPluralismo))

        // Eixos ideológicos
        pol.economicAxis = max(-100.0, min(100.0, pol.economicAxis))
        pol.socialAxis = max(-100.0, min(100.0, pol.socialAxis))
    }

    /**
     * Balanceamento militar
     */
    private fun balanceMilitary(country: Country) {
        val mil = country.military

        // Efetivos: 0.05% - 8% da população
        val minManpower = (country.population.total * 0.0005).toLong()
        val maxManpower = (country.population.total * 0.08).toLong()
        mil.manpower = max(minManpower, min(maxManpower, mil.manpower))

        // Reservistas
        mil.reservists = max(0, min((country.population.total * 0.15).toLong(), mil.reservists))

        // Orçamento: 0.1% - 18% do PIB
        mil.budget = max(0.1, min(18.0, mil.budget))

        // Poder militar: 5-100
        mil.landPower = max(5.0, min(100.0, mil.landPower))
        mil.airPower = max(5.0, min(100.0, mil.airPower))
        mil.navalPower = max(5.0, min(100.0, mil.navalPower))

        // Atributos: 0-100
        mil.technologyLevel = max(5.0, min(100.0, mil.technologyLevel))
        mil.training = max(15.0, min(100.0, mil.training))
        mil.morale = max(5.0, min(100.0, mil.morale))
        mil.readiness = max(12.0, min(100.0, mil.readiness))
        mil.sustainability = max(10.0, min(100.0, mil.sustainability))
        mil.nuclearCapability = max(0.0, min(100.0, mil.nuclearCapability))
        mil.warWeariness = max(0.0, min(100.0, mil.warWeariness))
    }

    /**
     * Balanceamento diplomático
     */
    private fun balanceDiplomacy(country: Country) {
        val dip = country.diplomacy

        dip.softPower = max(0.0, min(100.0, dip.softPower))
        dip.reputation = max(-50.0, min(100.0, dip.reputation))
        dip.diplomaticWeight = max(0.0, min(100.0, dip.diplomaticWeight))

        // Relações bilaterais: -100 a 100
        dip.relations.forEach { (key, value) ->
            dip.relations[key] = max(-100.0, min(100.0, value))
        }
    }

    /**
     * Balanceamento de recursos
     */
    private fun balanceResources(country: Country) {
        val res = country.resources

        // Reservas
        res.oil = max(0.0, min(5000.0, res.oil))
        res.gas = max(0.0, min(3000.0, res.gas))
        res.coal = max(0.0, min(2000.0, res.coal))
        res.uranium = max(0.0, min(500.0, res.uranium))
        res.rareEarths = max(0.0, min(200.0, res.rareEarths))

        // Produção
        res.oilProduction = max(0.0, min(500.0, res.oilProduction))
        res.gasProduction = max(0.0, min(400.0, res.gasProduction))
        res.foodProduction = max(0.0, min(1000.0, res.foodProduction))
        res.steelProduction = max(0.0, min(2000.0, res.steelProduction))

        // Índices
        res.manufacturingCapacity = max(0.0, min(100.0, res.manufacturingCapacity))
        res.energyIndependence = max(0.0, min(100.0, res.energyIndependence))
        res.foodSecurity = max(0.0, min(100.0, res.foodSecurity))
        res.infrastructureQuality = max(5.0, min(100.0, res.infrastructureQuality))
        res.transportNetwork = max(0.0, min(100.0, res.transportNetwork))
        res.digitalInfrastructure = max(0.0, min(100.0, res.digitalInfrastructure))
    }

    /**
     * Verificação de sanidade dos dados
     */
    fun sanityCheck(country: Country): List<String> {
        val issues = mutableListOf<String>()

        // Verificar NaN e infinitos em economia
        if (country.economy.gdp.isNaN() || country.economy.gdp.isInfinite()) {
            issues.add("PIB inválido: ${country.economy.gdp}")
        }

        if (country.economy.inflation.isNaN() || country.economy.inflation.isInfinite()) {
            issues.add("Inflação inválida: ${country.economy.inflation}")
        }

        if (country.economy.unemployment.isNaN() || country.economy.unemployment.isInfinite()) {
            issues.add("Desemprego inválido: ${country.economy.unemployment}")
        }

        // Verificar população
        if (country.population.total < MIN_POPULATION) {
            issues.add("População muito baixa: ${country.population.total}")
        }

        // Verificar soma de setores econômicos
        val sectorSum = country.economy.agricultureShare +
                country.economy.industryShare +
                country.economy.servicesShare
        if (abs(sectorSum - 100.0) > 2.0) {
            issues.add("Setores econômicos não somam 100%: ${sectorSum}")
        }

        // Verificar estrutura etária
        val ageSum = country.population.age0_14 +
                country.population.age15_64 +
                country.population.age65Plus
        if (abs(ageSum - 100.0) > 2.0) {
            issues.add("Estrutura etária não soma 100%: ${ageSum}")
        }

        // Verificar coerência democracia/autoritarismo
        if (abs(country.politics.democracyIndex + country.politics.authoritarianism - 100.0) > 1.0) {
            issues.add("Democracia + Autoritarismo ≠ 100%")
        }

        return issues
    }
}