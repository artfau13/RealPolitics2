package com.arthur.realpolitics.domain.legislative

import com.arthur.realpolitics.data.models.Country
import com.arthur.realpolitics.data.models.Ideology
import com.arthur.realpolitics.data.models.Law
import com.arthur.realpolitics.data.models.PoliticalParty
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

class LegislativeEngine {

    /**
     * Calcula o apoio total para uma lei no congresso.
     * @return A porcentagem de apoio (0.0 a 100.0).
     */
    fun calculateSupportForLaw(country: Country, law: Law): Double {
        val congress = country.congress
        val totalSeats = congress.parties.sumOf { it.seats }.toDouble()
        if (totalSeats == 0.0) return 0.0

        var weightedSupport = 0.0

        congress.parties.forEach { party: PoliticalParty ->
            // Calcula a compatibilidade ideológica entre o partido e a lei
            val ideologicalCompatibility = calculateIdeologicalCompatibility(party.ideology, law)

            // O apoio de um partido é o número de seus assentos multiplicado pela sua compatibilidade
            weightedSupport += party.seats * ideologicalCompatibility
        }

        return (weightedSupport / totalSeats) * 100
    }

    /**
     * Calcula a compatibilidade ideológica entre um partido e uma lei (0.0 a 1.0).
     */
    private fun calculateIdeologicalCompatibility(partyIdeology: Ideology, law: Law): Double {
        // Simplificação: A ideologia da lei é representada pela média dos seus efeitos.
        val lawEconomicEffect = law.effects.sumOf { it.second } / law.effects.size.coerceAtLeast(1)
        val lawSocialEffect = 0.0 // Simplificação: a lei não afeta o eixo social

        val economicDistance = abs(partyIdeology.economicAxis - lawEconomicEffect)
        val socialDistance = abs(partyIdeology.socialAxis - lawSocialEffect)

        val ideologicalDifference = sqrt(economicDistance.pow(2) + socialDistance.pow(2))

        val compatibility = 1.0 - (ideologicalDifference / 1.5)

        return compatibility.coerceIn(0.0, 1.0)
    }

    fun tick(country: Country, activeLaws: List<Law>) {
        //TODO("Not yet implemented")
    }

    fun voteOnLaw(law: Law, country: Country): Boolean {
        val support = calculateSupportForLaw(country, law)
        return support >= law.requiredSupport
    }
}