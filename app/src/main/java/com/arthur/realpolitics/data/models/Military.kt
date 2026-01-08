package com.arthur.realpolitics.data.models

/**
 * Sistema militar.
 * Localização: data/models/Military.kt
 */
data class Military(
    var manpower: Long,
    var reservists: Long,
    var budget: Double,

    // Capacidades militares
    var landPower: Double,
    var airPower: Double,
    var navalPower: Double,
    var nuclearCapability: Double,

    // Tecnologia e qualidade
    var technologyLevel: Double,
    var training: Double,
    var morale: Double,

    // Logística
    var readiness: Double,
    var sustainability: Double,

    // Estados operacionais
    var isAtWar: Boolean = false,
    var isMobilized: Boolean = false,
    var warWeariness: Double = 0.0
)