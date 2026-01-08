package com.arthur.realpolitics.data.models

/**
 * Sistema de recursos naturais e indústria.
 * Localização: data/models/Resources.kt
 */
data class Resources(
    // Recursos naturais
    var oil: Double,
    var gas: Double,
    var coal: Double,
    var uranium: Double,
    var rareEarths: Double,

    // Produção anual
    var oilProduction: Double,
    var gasProduction: Double,
    var foodProduction: Double,
    var steelProduction: Double,

    // Indústria estratégica
    var manufacturingCapacity: Double,
    var energyIndependence: Double,
    var foodSecurity: Double,

    // Infraestrutura
    var infrastructureQuality: Double,
    var transportNetwork: Double,
    var digitalInfrastructure: Double
)