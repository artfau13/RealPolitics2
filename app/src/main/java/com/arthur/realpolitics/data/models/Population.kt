package com.arthur.realpolitics.data.models

/**
 * Sistema populacional com demografia realista.
 * Localização: data/models/Population.kt
 */
data class Population(
    var total: Long,
    var growthRate: Double,
    var birthRate: Double,
    var deathRate: Double,

    // Estrutura etária (%)
    var age0_14: Double,
    var age15_64: Double,
    var age65Plus: Double,

    // Capital humano
    var educationIndex: Double,
    var healthIndex: Double,
    var literacyRate: Double,

    // Urbanização e emprego
    var urbanizationRate: Double,
    var laborForce: Long,
    var skilledWorkersRatio: Double,

    // Bem-estar social
    var povertyRate: Double,
    var giniCoefficient: Double,
    var qualityOfLife: Double
)
