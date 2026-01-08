package com.arthur.realpolitics.data.models

/**
 * Representa um Personagem Não-Jogável (NPC) influente no país.
 *
 * @property name O nome do NPC.
 * @property role A profissão ou área de influência (ex: "Magnata da Indústria", "Líder Sindical").
 * @property ideology A ideologia do NPC.
 * @property influence O poder de influência do NPC na sociedade (0-100).
 * @property relationshipWithPlayer A relação do NPC com o governo do jogador (-100 a 100).
 *                                  Positivo significa apoio, negativo significa oposição.
 */
data class InfluentialNPC(
    val name: String,
    val role: String,
    val ideology: Ideology,
    val influence: Double,
    var relationshipWithPlayer: Double
)
