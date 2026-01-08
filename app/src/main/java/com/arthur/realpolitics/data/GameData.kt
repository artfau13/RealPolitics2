package com.arthur.realpolitics.data

import com.arthur.realpolitics.data.models.*

fun createBrazil2026(): Country {
    // Define o Congresso Nacional para 2026
    val congress = Congress(
        parties = listOf(
            PoliticalParty(name = "Bloco de Esquerda", ideology = Ideology.LEFT_WING, seats = 140),
            PoliticalParty(name = "Bloco de Direita", ideology = Ideology.RIGHT_WING, seats = 160),
            PoliticalParty(name = "Centrão", ideology = Ideology.CENTER, seats = 150),
            PoliticalParty(name = "Centro-Esquerda", ideology = Ideology.CENTER_LEFT, seats = 63)
        )
    )

    // Define o Gabinete de Ministros inicial (com as novas pastas)
    val cabinet = Cabinet(
        ministers = mapOf(
            Ministry.ECONOMY to Minister("Fernando Haddad", Ideology.CENTER_LEFT, 75),
            Ministry.DEFENSE to Minister("José Múcio", Ideology.CENTER, 65),
            Ministry.HEALTH to Minister("Nísia Trindade", Ideology.CENTER_LEFT, 80),
            Ministry.FOREIGN_AFFAIRS to Minister("Mauro Vieira", Ideology.CENTER, 70),
            // --- Populando as novas pastas (pode usar nomes fictícios ou reais) ---
            Ministry.EDUCATION to Minister("Camilo Santana", Ideology.CENTER_LEFT, 72),
            Ministry.JUSTICE to Minister("Ricardo Lewandowski", Ideology.CENTER, 78),
            Ministry.INFRASTRUCTURE to Minister("Renan Filho", Ideology.CENTER, 68),
            Ministry.ENVIRONMENT to Minister("Marina Silva", Ideology.CENTER_LEFT, 82),
            Ministry.SCIENCE_AND_TECH to Minister("Luciana Santos", Ideology.LEFT_WING, 60),
            Ministry.SOCIAL_DEVELOPMENT to Minister("Wellington Dias", Ideology.CENTER_LEFT, 66)
        )
    )

    // --- NOVOS DADOS ---
    // Define as figuras influentes do país
    val influentialNpcs = listOf(
        InfluentialNPC("Roberto Campos Neto", "Economista (Ex-BC)", Ideology.LIBERAL, 85.0, -30.0),
        InfluentialNPC("Luiza Trajano", "Magnata do Varejo", Ideology.CENTER, 70.0, 20.0),
        InfluentialNPC("Guilherme Boulos", "Líder de Mov. Social", Ideology.LEFT_WING, 75.0, 15.0),
        InfluentialNPC("Silas Malafaia", "Líder Religioso", Ideology.RIGHT_WING, 68.0, -40.0),
        InfluentialNPC("Cacique Raoni", "Ativista Indígena", Ideology.ECOLOGIST, 80.0, 25.0)
    )

    // Define as principais organizações de mídia
    val mediaOutlets = listOf(
        MediaOutlet("Rede Povo", Ideology.CENTER_LEFT, 88.0, 30.0),
        MediaOutlet("Jornal da Nação", Ideology.RIGHT_WING, 82.0, -25.0),
        MediaOutlet("Canal Meio", Ideology.CENTER, 75.0, 5.0),
        MediaOutlet("Brasil 247", Ideology.LEFT_WING, 60.0, 45.0)
    )
    // --- FIM DOS NOVOS DADOS ---

    return Country(
        id = "BRA",
        name = "Brasil",
        flagEmoji = "🇧🇷",
        economy = Economy(2.40, 1.8, 4.16, 5.2, 80.1, 58.0, 4800.0, 53.0, 33.1, 38.5, 15.0, 38.0, 355.4, 289.3, 66.1, 360.0, 7.1, 19.2, 73.7, 4.0, 0.0, 0.0),
        population = Population(217_500_000, 0.48, 12.8, 7.3, 19.2, 69.9, 10.9, 56.0, 74.0, 93.5, 87.9, 110_200_000, 39.0, 28.4, 0.512, 66.0),
        politics = Politics(60.0, 47.0, 61.0, 56.0, 73.0, 27.0, 69.0, 26.0, 36.0, 40.0, 17.0, 11.0, 65.0, 79.0, 81.0),
        military = Military(365_000, 1_340_000, 1.2, 43.0, 39.0, 36.0, 0.0, 49.0, 59.0, 68.0, 63.0, 53.0),
        diplomacy = Diplomacy(
            softPower = 63.0,
            reputation = 64.0,
            diplomaticWeight = 59.0,
            relations = mutableMapOf("USA" to 56.0, "CHN" to 69.0, "ARG" to 76.0, "RUS" to 49.0),
            alliances = mutableSetOf(),
            rivals = mutableSetOf(),
            tradeAgreements = mutableSetOf("MERCOSUL", "BRICS"),
            sanctionsAgainst = mutableSetOf(),
            sanctionedBy = mutableSetOf(),
            memberships = mutableSetOf("ONU", "G20", "BRICS", "OMC"),
            treaties = mutableListOf()
        ),
        resources = Resources(13.0, 14.2, 1.1, 278.0, 22.0, 3.8, 1.4, 295.0, 34.4, 52.0, 86.0, 94.0, 58.0, 54.0, 67.0),
        congress = congress,
        cabinet = cabinet,
        // -- Adicionando as novas listas ao objeto Country --
        legislativeAgenda = mutableListOf(),
        influentialNpcs = influentialNpcs,
        mediaOutlets = mediaOutlets,
        // ------------------------------------------------
        monthsElapsed = 0,
        isPlayerControlled = true,
        aiPersonality = AIPersonality.BALANCED
    )
}
