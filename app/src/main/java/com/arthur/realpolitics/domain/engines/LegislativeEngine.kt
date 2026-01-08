
package com.arthur.realpolitics.domain.engines

import com.arthur.realpolitics.data.models.*

class LegislativeEngine {

    fun tick(country: Country, laws: List<Law>) {
        // Por enquanto, esta função pode não fazer nada ou pode limpar leis antigas.
        // A lógica principal está em `voteOnLaw`.
    }

    /**
     * Simula o processo de votação de uma lei no Congresso.
     * Retorna `true` se a lei for aprovada, `false` caso contrário.
     */
    fun voteOnLaw(law: Law, country: Country): Boolean {
        val congress = country.congress
        val governmentIdeology = country.getGovernmentIdeology()
        val requiredSupport = law.requiredSupport

        var totalSupport = 0.0

        // 1. Calcular o apoio base dos partidos no congresso
        congress.parties.forEach { party ->
            val ideologySimilarity = calculateIdeologySimilarity(party.ideology, governmentIdeology)

            // Partidos mais alinhados com o governo tendem a apoiar mais
            val partySupport = ideologySimilarity * party.seats

            // Fator de apoio/oposição inerente da lei (simplificado)
            // Leis podem ter um viés ideológico que influencia o voto
            // (Esta parte pode ser expandida com mais detalhes sobre a lei)

            totalSupport += partySupport
        }

        // 2. Influência do Gabinete
        val cabinetSupport = country.cabinet.getOverallSupport(governmentIdeology)
        totalSupport += cabinetSupport * 0.1 // O gabinete tem uma influência menor, mas direta

        // 3. Influência da Opinião Pública (simplificado)
        // A estabilidade e aprovação do governo podem influenciar votos indecisos
        val publicOpinionBonus = (country.politics.stability + country.politics.popularSupport) / 200 // Bônus de 0 a 1
        totalSupport *= (1 + publicOpinionBonus)

        // 4. Converter o apoio total para uma porcentagem do Congresso
        val totalSeats = congress.getTotalSeats().toDouble()
        if (totalSeats == 0.0) return false // Evitar divisão por zero
        val finalSupportPercentage = (totalSupport / totalSeats) * 100

        // 5. Verificar se a lei foi aprovada
        return finalSupportPercentage >= requiredSupport
    }

    /**
     * Calcula um fator de similaridade entre duas ideologias.
     * Retorna um valor entre 0.0 (totalmente opostas) e 1.0 (iguais).
     * Esta é uma simplificação e pode ser muito mais complexa.
     */
    private fun calculateIdeologySimilarity(ideology1: Ideology, ideology2: Ideology): Double {
        if (ideology1 == ideology2) return 1.0

        // Exemplo de matriz de similaridade simples
        val similarityMap = mapOf(
            (Ideology.LEFT_WING to Ideology.CENTER_LEFT) to 0.8,
            (Ideology.LEFT_WING to Ideology.CENTER) to 0.4,
            (Ideology.LEFT_WING to Ideology.CENTER_RIGHT) to 0.1,
            (Ideology.LEFT_WING to Ideology.RIGHT_WING) to 0.0,

            (Ideology.RIGHT_WING to Ideology.CENTER_RIGHT) to 0.8,
            (Ideology.RIGHT_WING to Ideology.CENTER) to 0.4,
            (Ideology.RIGHT_WING to Ideology.CENTER_LEFT) to 0.1,

            (Ideology.CENTER to Ideology.CENTER_LEFT) to 0.7,
            (Ideology.CENTER to Ideology.CENTER_RIGHT) to 0.7,

            (Ideology.CENTER_LEFT to Ideology.CENTER_RIGHT) to 0.3
        )

        return similarityMap[Pair(ideology1, ideology2)]
            ?: similarityMap[Pair(ideology2, ideology1)]
            ?: 0.0 // Se não encontrar, a similaridade é 0
    }
}
