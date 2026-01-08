package com.arthur.realpolitics.data.models

/**
 * Representa uma organização de mídia no jogo.
 *
 * @property name O nome da organização (ex: "Jornal do Povo", "TV Nação").
 * @property ideology O viés ideológico da organização de mídia.
 * @property influence O alcance e a influência desta mídia sobre a população (0-100).
 * @property governmentStance A postura atual da mídia em relação ao governo do jogador (-100 a 100).
 *                          Valores positivos indicam apoio, negativos indicam oposição.
 */
data class MediaOutlet(
    val name: String,
    val ideology: Ideology,
    val influence: Double,
    var governmentStance: Double
)

/**
 * Representa um evento de mídia ou um escândalo.
 *
 * @property title O título da notícia ou escândalo.
 * @property description A descrição do evento.
 * @property impactOnPopularity O efeito direto na popularidade do governo.
 * @property sourceOutlet O nome da mídia que publicou a notícia (opcional).
 */
data class MediaEvent(
    val title: String,
    val description: String,
    val impactOnPopularity: Double,
    val sourceOutlet: String? = null
)
