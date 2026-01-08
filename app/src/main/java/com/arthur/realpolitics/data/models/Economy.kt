package com.arthur.realpolitics.data.models

/**
 * Sistema econômico com variáveis macroeconômicas reais.
 * Localização: data/models/Economy.kt
 */
data class Economy(
    // Indicadores principais
    var gdp: Double,              // PIB em bilhões (USD PPP)
    var gdpGrowthRate: Double,    // Taxa de crescimento anual (%)
    var inflation: Double,        // Taxa de inflação anual (%)
    var unemployment: Double,     // Taxa de desemprego (%)
    var publicDebt: Double,       // Dívida pública (% do PIB)

    // Parâmetros estruturais
    var productivity: Double,     // Produtividade total dos fatores (0-100)
    var capitalStock: Double,     // Estoque de capital físico
    var technologyLevel: Double,  // Nível tecnológico (0-100)

    // Políticas econômicas (sliders do jogador)
    var taxRate: Double,          // Carga tributária (20-60%)
    var governmentSpending: Double, // Gastos do governo (% do PIB)
    var interestRate: Double,     // Taxa de juros básica (0-25%)
    var stateControl: Double,     // Controle estatal da economia (0-100)

    // Comércio internacional
    var exportsValue: Double,     // Exportações anuais
    var importsValue: Double,     // Importações anuais
    var tradeBalance: Double,     // Balança comercial
    var foreignReserves: Double,  // Reservas internacionais

    // Setores econômicos (% do PIB)
    var agricultureShare: Double,
    var industryShare: Double,
    var servicesShare: Double,

    // Variáveis de lag (efeitos atrasados)
    var inflationExpectations: Double,
    var investmentBacklog: Double,
    var sanctionsImpact: Double
)