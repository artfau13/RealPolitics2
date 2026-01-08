package com.arthur.realpolitics.data.models

/**
 * Sistema político com estabilidade e legitimidade.
 * Localização: data/models/Politics.kt
 */
data class Politics(
    // Estabilidade e legitimidade
    var stability: Double,
    var popularSupport: Double,
    var corruption: Double,
    var ruleOfLaw: Double,

    // Sistema de governo
    var democracyIndex: Double,
    var authoritarianism: Double,
    var civilLiberties: Double,

    // Ideologia dominante
    var economicAxis: Double, // Esquerda (-100) a Direita (100)
    var socialAxis: Double,   // Libertário (-100) a Autoritário (100)

    // Tensões internas
    var protestRisk: Double,
    var coupRisk: Double,
    var civilWarRisk: Double,

    // Políticas ativas
    var freedomOfPress: Double,
    var electionFairness: Double,
    var politicalPluralismo: Double
)

/**
 * Define as principais ideologias políticas do jogo.
 */
enum class PoliticalIdeology(val displayName: String) {
    COMMUNISM("Comunismo"),
    SOCIALISM("Socialismo"),
    SOCIAL_DEMOCRACY("Social-Democracia"),
    LIBERAL_DEMOCRACY("Democracia Liberal"),
    CONSERVATISM("Conservadorismo"),
    AUTHORITARIANISM("Autoritarismo"),
    FASCISM("Fascismo")
}
