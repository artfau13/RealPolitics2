package com.arthur.realpolitics.domain.engines

import com.arthur.realpolitics.data.models.Country
import com.arthur.realpolitics.data.models.getBudgetBalance
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class EconomyEngine {

    companion object {
        const val ALPHA_CAPITAL = 0.35
        const val DEPRECIATION_RATE = 0.05
        const val PHILLIPS_COEFFICIENT = 0.4
        const val NATURAL_UNEMPLOYMENT = 5.5
        const val TARGET_INFLATION = 3.0
        const val MAX_INFLATION = 50.0
    }

    fun tick(country: Country) {
        updateProductivity(country)
        calculateGDP(country)
        updateInflation(country)
        updateUnemployment(country)
        updatePublicDebt(country)
        updateTrade(country)
        applySanctionsImpact(country)
        updateCapitalStock(country)
        updateTechnology(country)
    }

    private fun updateProductivity(country: Country) {
        val econ = country.economy
        val pop = country.population

        val educationFactor = pop.educationIndex / 100.0
        val techFactor = econ.technologyLevel / 100.0
        val institutionalFactor = country.politics.ruleOfLaw / 100.0

        val targetProductivity = 40.0 + (educationFactor * 25.0) +
                (techFactor * 20.0) +
                (institutionalFactor * 15.0)

        econ.productivity += (targetProductivity - econ.productivity) * 0.015
        econ.productivity = max(10.0, min(100.0, econ.productivity))
    }

    private fun calculateGDP(country: Country) {
        val econ = country.economy
        val pop = country.population
        val pol = country.politics

        val effectiveLabor = pop.laborForce * (1.0 - econ.unemployment / 100.0)
        val capitalPerWorker = if (effectiveLabor > 0) {
            (econ.capitalStock * 1_000_000_000.0) / effectiveLabor.toDouble()
        } else 1000.0

        val tfp = econ.productivity / 50.0
        val outputPerWorker = tfp * capitalPerWorker.pow(ALPHA_CAPITAL)
        val potentialGDP = (outputPerWorker * effectiveLabor) / 1_000_000_000.0

        val stabilityMultiplier = 0.70 + (pol.stability / 100.0) * 0.30
        val sanctionsMultiplier = 1.0 + (econ.sanctionsImpact / 100.0)
        val warMultiplier = if (country.military.isAtWar) 0.96 else 1.0

        val actualGDP = potentialGDP * stabilityMultiplier * sanctionsMultiplier * warMultiplier

        if (econ.gdp > 0.1) {
            val monthlyChange = ((actualGDP - econ.gdp) / econ.gdp) * 0.4
            econ.gdpGrowthRate = monthlyChange * 12.0
            econ.gdp *= (1.0 + monthlyChange)
        } else {
            econ.gdp = actualGDP
            econ.gdpGrowthRate = 0.0
        }
    }

    private fun updateInflation(country: Country) {
        val econ = country.economy
        val pol = country.politics

        val unemploymentGap = econ.unemployment - NATURAL_UNEMPLOYMENT
        val phillipsEffect = -PHILLIPS_COEFFICIENT * unemploymentGap

        econ.inflationExpectations = 0.85 * econ.inflationExpectations + 0.15 * econ.inflation

        val inflationGap = econ.inflation - TARGET_INFLATION
        val outputGap = econ.gdpGrowthRate - 2.5
        val monetaryEffect = -0.20 * (econ.interestRate - TARGET_INFLATION - 0.5 * inflationGap - 0.5 * outputGap)

        val budgetDeficit = -country.getBudgetBalance()
        val monetizationRisk = if (econ.publicDebt > 90.0 && budgetDeficit > 3.0) {
            ((econ.publicDebt - 90.0) / 100.0) * (budgetDeficit / 10.0) * 2.0
        } else 0.0

        val instabilityEffect = max(0.0, (100.0 - pol.stability) / 100.0) * 0.8
        val supplyShock = if (econ.sanctionsImpact < -20.0) (-econ.sanctionsImpact / 100.0) * 1.5 else 0.0
        val tradeEffect = if (econ.tradeBalance < -50.0) 0.3 else 0.0

        val targetInflation = econ.inflationExpectations + phillipsEffect + monetaryEffect + monetizationRisk + instabilityEffect + supplyShock + tradeEffect

        econ.inflation += (targetInflation - econ.inflation) * 0.10
        econ.inflation = max(-3.0, min(MAX_INFLATION, econ.inflation))

        if (econ.inflation > MAX_INFLATION) {
            econ.inflation *= 1.25
            econ.inflationExpectations *= 1.20
        }
    }

    private fun updateUnemployment(country: Country) {
        val econ = country.economy
        val pop = country.population
        val pol = country.politics

        val growthGap = econ.gdpGrowthRate - 2.5
        val okunEffect = -0.4 * (growthGap / 12.0)

        val structuralEffect = -((pop.educationIndex - 50.0) / 10000.0)
        val automationEffect = ((econ.technologyLevel - 50.0) / 100.0) * 0.004
        val laborRigidity = (econ.stateControl / 100.0) * 0.002
        val instabilityEffect = if (pol.stability < 50.0) ((50.0 - pol.stability) / 1000.0) else 0.0

        econ.unemployment += okunEffect + structuralEffect + automationEffect + laborRigidity + instabilityEffect
        econ.unemployment = max(1.5, min(35.0, econ.unemployment))
    }

    private fun updatePublicDebt(country: Country) {
        val econ = country.economy
        val pol = country.politics

        val budgetBalance = country.getBudgetBalance()
        val realInterestRate = (econ.interestRate - econ.inflation) / 100.0
        val riskPremium = if (econ.publicDebt > 60.0) ((econ.publicDebt - 60.0) / 100.0) * 0.02 else 0.0
        val effectiveRate = realInterestRate + riskPremium
        val interestPayments = econ.publicDebt * effectiveRate / 12.0
        val primaryDeficit = -budgetBalance / 12.0
        val nominalGrowth = (econ.gdpGrowthRate + econ.inflation) / 100.0
        val growthEffect = -econ.publicDebt * (nominalGrowth / 12.0)

        econ.publicDebt += primaryDeficit + interestPayments + growthEffect

        if (econ.publicDebt > 130.0) {
            pol.stability -= 0.3
            econ.interestRate += 0.08
        }

        if (econ.publicDebt > 200.0 && effectiveRate > 0.15) {
            triggerDebtDefault(country)
        }

        econ.publicDebt = max(0.0, min(300.0, econ.publicDebt))
    }

    private fun triggerDebtDefault(country: Country) {
        val econ = country.economy
        val pol = country.politics

        econ.publicDebt *= 0.60
        econ.interestRate = 25.0
        country.diplomacy.reputation -= 30.0
        pol.stability -= 25.0
        pol.popularSupport -= 20.0
        econ.foreignReserves *= 0.50
        econ.gdp *= 0.92
    }

    private fun updateTrade(country: Country) {
        val econ = country.economy
        val resources = country.resources
        val diplomacy = country.diplomacy

        val competitiveness = (econ.productivity + resources.manufacturingCapacity) / 2.0
        val techBonus = econ.technologyLevel / 100.0
        val diplomacyBonus = diplomacy.softPower / 200.0
        val baseExports = econ.gdp * 0.25
        val competitivenessMultiplier = (competitiveness / 50.0)
        econ.exportsValue = baseExports * competitivenessMultiplier * (1.0 + techBonus * 0.3) * (1.0 + diplomacyBonus)

        val demandFactor = 1.0 + (econ.gdpGrowthRate / 100.0)
        val baseImports = econ.gdp * 0.23
        econ.importsValue = baseImports * demandFactor

        if (diplomacy.sanctionedBy.isNotEmpty()) {
            val sanctionImpact = 1.0 - (diplomacy.sanctionedBy.size * 0.15)
            econ.exportsValue *= max(0.3, sanctionImpact)
            econ.importsValue *= max(0.5, sanctionImpact)
        }

        econ.tradeBalance = econ.exportsValue - econ.importsValue
        econ.foreignReserves += econ.tradeBalance / 12.0
        econ.foreignReserves = max(0.0, min(5000.0, econ.foreignReserves))
    }

    private fun applySanctionsImpact(country: Country) {
        val econ = country.economy
        val diplomacy = country.diplomacy

        val sanctionsCount = diplomacy.sanctionedBy.size
        if (sanctionsCount > 0) {
            val targetImpact = -4.0 * sanctionsCount
            econ.sanctionsImpact += (targetImpact - econ.sanctionsImpact) * 0.08
        } else {
            econ.sanctionsImpact *= 0.96
        }

        econ.sanctionsImpact = max(-80.0, min(0.0, econ.sanctionsImpact))
    }

    private fun updateCapitalStock(country: Country) {
        val econ = country.economy
        val pol = country.politics

        val baseSavingsRate = 0.22
        val stateControlPenalty = (econ.stateControl / 100.0) * 0.08
        val savingsRate = baseSavingsRate - stateControlPenalty
        val stabilityMultiplier = (pol.stability / 100.0)
        val investmentRate = savingsRate * stabilityMultiplier
        val grossInvestment = econ.gdp * investmentRate * 1_000_000_000.0 / 12.0

        val depreciation = econ.capitalStock * DEPRECIATION_RATE / 12.0

        econ.capitalStock += grossInvestment - depreciation
        econ.capitalStock = max(econ.gdp * 1.5 * 1_000_000_000.0, econ.capitalStock)
        econ.capitalStock = min(econ.gdp * 6.0 * 1_000_000_000.0, econ.capitalStock)
    }

    private fun updateTechnology(country: Country) {
        val econ = country.economy
        val pop = country.population

        val rdSpending = econ.governmentSpending * 0.08
        val privateRD = (100.0 - econ.stateControl) / 100.0 * 0.05
        val absorptionCapacity = pop.educationIndex / 100.0
        val monthlyGrowth = (rdSpending + privateRD) * absorptionCapacity / 100.0

        econ.technologyLevel += monthlyGrowth
        econ.technologyLevel = max(0.0, min(100.0, econ.technologyLevel))
    }

    fun printMoney(country: Country, amount: Double) {
        val econ = country.economy
        val pol = country.politics

        econ.publicDebt -= amount
        econ.inflation += amount * 3.0
        econ.inflationExpectations += amount * 2.5
        country.diplomacy.reputation -= amount * 8.0
        pol.stability -= amount * 1.5
    }
}
