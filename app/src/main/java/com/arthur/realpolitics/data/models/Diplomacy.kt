package com.arthur.realpolitics.data.models

import androidx.compose.ui.graphics.Color

/**
 * Armazena o estado diplomático de um país.
 */
data class Diplomacy(
    var softPower: Double,
    var reputation: Double,
    var diplomaticWeight: Double,
    var relations: MutableMap<String, Double>, // Relações com outras nações (ID do país -> Valor da Relação)
    var alliances: MutableSet<String>, // IDs dos países aliados
    var rivals: MutableSet<String>, // IDs dos países rivais
    var tradeAgreements: MutableSet<String>, // Nomes dos acordos comerciais
    var sanctionsAgainst: MutableSet<String>, // IDs dos países que este país sanciona
    var sanctionedBy: MutableSet<String>, // IDs dos países que sancionam este país
    var memberships: MutableSet<String>, // Organizações internacionais (ex: "ONU", "OTAN")
    var treaties: MutableList<String> // Tratados assinados
)

/**
 * Representa um país controlado pela IA no cenário global.
 *
 * @param name O nome do país.
 * @param flagEmoji O emoji da bandeira do país.
 * @param ideology A ideologia política dominante no país.
 * @param economicStrength Força econômica relativa (ex: 1.0 = igual ao jogador).
 * @param militaryStrength Força militar relativa (ex: 1.0 = igual ao jogador).
 * @param worldView A postura geral do país em relação à política externa.
 */
data class AiCountry(
    val id: Int,
    val name: String,
    val flagEmoji: String,
    val ideology: PoliticalIdeology,
    val economicStrength: Float,
    val militaryStrength: Float,
    val worldView: WorldView
)

/**
 * Representa o estado das relações diplomáticas entre o jogador e um AiCountry.
 *
 * @param countryId O ID do AiCountry com o qual a relação existe.
 * @param relationValue Um valor numérico que representa a qualidade da relação (-100 a 100).
 * @param status O status descritivo atual da relação (Aliado, Hostil, etc.).
 */
data class DiplomaticRelation(
    val countryId: Int,
    var relationValue: Float = 0f,
    var status: DiplomaticStatus = DiplomaticStatus.NEUTRAL
)

/**
 * Define a postura geral de um país na política externa.
 */
enum class WorldView {
    EXPANSIONIST, // Tende a ser agressivo e a expandir sua influência.
    COOPERATIVE,  // Busca alianças e cooperação internacional.
    ISOLATIONIST  // Prefere focar em assuntos internos e evitar envolvimento externo.
}

/**
 * Enumera os diferentes status diplomáticos possíveis entre dois países.
 */
enum class DiplomaticStatus(val displayName: String, val color: Color) {
    ALLY("Aliado", Color(0xFF4CAF50)),
    FRIENDLY("Amigável", Color(0xFF81C784)),
    NEUTRAL("Neutro", Color(0xFF9E9E9E)),
    HOSTILE("Hostil", Color(0xFFE57373)),
    AT_WAR("Em Guerra", Color(0xFFD32F2F))
}

/**
 * Define um banco de dados estático de países controlados pela IA para o jogo.
 */
object AiCountryDatabase {
    fun getInitialAiCountries(): List<AiCountry> = listOf(
        AiCountry(1, "Estados Unidos", "🇺🇸", PoliticalIdeology.LIBERAL_DEMOCRACY, 8.5f, 9.2f, WorldView.COOPERATIVE),
        AiCountry(2, "China", "🇨🇳", PoliticalIdeology.COMMUNISM, 7.8f, 7.5f, WorldView.EXPANSIONIST),
        AiCountry(3, "Rússia", "🇷🇺", PoliticalIdeology.AUTHORITARIANISM, 4.2f, 8.0f, WorldView.EXPANSIONIST),
        AiCountry(4, "Argentina", "🇦🇷", PoliticalIdeology.SOCIAL_DEMOCRACY, 0.9f, 0.8f, WorldView.COOPERATIVE),
        AiCountry(5, "Reino Unido", "🇬🇧", PoliticalIdeology.LIBERAL_DEMOCRACY, 3.5f, 4.0f, WorldView.COOPERATIVE),
        AiCountry(6, "Venezuela", "🇻🇪", PoliticalIdeology.SOCIALISM, 0.2f, 0.4f, WorldView.ISOLATIONIST)
    )
}
