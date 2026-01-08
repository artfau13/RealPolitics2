package com.arthur.realpolitics.data.models

/**
 * Sistema de Grupos Sociais e Eleitorado
 * Localização: data/models/VoterGroup.kt
 */

data class VoterGroup(
    val id: String,
    val name: String,
    val icon: String,
    var size: Double, // % da população
    var satisfaction: Double, // 0-100
    val baseIncome: Double, // Renda média relativa (1.0 = média nacional)
    val politicalWeight: Double, // Influência política (0-1)
    val priorities: List<PolicyPriority>,
    val ideology: Ideology
)

data class PolicyPriority(
    val policyId: String,
    val importance: Double // 0-1 (quanto mais alto, mais importante)
)

/**
 * Grupos sociais pré-definidos do Brasil
 */
object VoterGroupDatabase {

    fun getAllGroups(): List<VoterGroup> = listOf(
        VoterGroup(
            id = "poor",
            name = "Classe Baixa",
            icon = "👷",
            size = 30.0,
            satisfaction = 45.0,
            baseIncome = 0.3,
            politicalWeight = 0.25,
            priorities = listOf(
                PolicyPriority("basic_income", 1.0),
                PolicyPriority("food_assistance", 0.95),
                PolicyPriority("social_housing", 0.9),
                PolicyPriority("universal_healthcare", 0.85),
                PolicyPriority("public_transport", 0.8),
                PolicyPriority("minimum_wage", 0.75)
            ),
            ideology = Ideology.SOCIALIST
        ),

        VoterGroup(
            id = "workers",
            name = "Trabalhadores Formais",
            icon = "👔",
            size = 25.0,
            satisfaction = 50.0,
            baseIncome = 0.7,
            politicalWeight = 0.40,
            priorities = listOf(
                PolicyPriority("minimum_wage", 1.0),
                PolicyPriority("work_hours", 0.9),
                PolicyPriority("unemployment_insurance", 0.85),
                PolicyPriority("union_support", 0.8),
                PolicyPriority("maternity_leave", 0.75),
                PolicyPriority("technical_education", 0.7)
            ),
            ideology = Ideology.CENTER_LEFT
        ),

        VoterGroup(
            id = "middle_class",
            name = "Classe Média",
            icon = "🏘️",
            size = 20.0,
            satisfaction = 55.0,
            baseIncome = 1.0,
            politicalWeight = 0.50,
            priorities = listOf(
                PolicyPriority("free_university", 0.9),
                PolicyPriority("universal_primary", 0.85),
                PolicyPriority("public_transport", 0.8),
                PolicyPriority("digital_infrastructure", 0.75),
                PolicyPriority("police_force", 0.7)
            ),
            ideology = Ideology.CENTER
        ),

        VoterGroup(
            id = "entrepreneurs",
            name = "Empresários",
            icon = "💼",
            size = 10.0,
            satisfaction = 50.0,
            baseIncome = 2.5,
            politicalWeight = 0.80,
            priorities = listOf(
                PolicyPriority("road_investment", 0.9),
                PolicyPriority("digital_infrastructure", 0.85),
                PolicyPriority("technical_education", 0.8)
            ),
            ideology = Ideology.RIGHT_WING
        ),

        VoterGroup(
            id = "ultra_rich",
            name = "Super Ricos",
            icon = "💎",
            size = 2.0,
            satisfaction = 60.0,
            baseIncome = 10.0,
            politicalWeight = 0.95,
            priorities = listOf(),
            ideology = Ideology.LIBERTARIAN
        ),

        VoterGroup(
            id = "public_servants",
            name = "Servidores Públicos",
            icon = "🏛️",
            size = 8.0,
            satisfaction = 55.0,
            baseIncome = 1.2,
            politicalWeight = 0.60,
            priorities = listOf(
                PolicyPriority("teacher_salaries", 1.0),
                PolicyPriority("universal_healthcare", 0.8)
            ),
            ideology = Ideology.CENTER_LEFT
        ),

        VoterGroup(
            id = "rural",
            name = "Setor Rural",
            icon = "🌾",
            size = 12.0,
            satisfaction = 50.0,
            baseIncome = 0.6,
            politicalWeight = 0.55,
            priorities = listOf(
                PolicyPriority("road_investment", 0.95)
            ),
            ideology = Ideology.NATIONALIST
        ),

        VoterGroup(
            id = "youth",
            name = "Jovens (18-30)",
            icon = "🧑",
            size = 18.0,
            satisfaction = 45.0,
            baseIncome = 0.5,
            politicalWeight = 0.30,
            priorities = listOf(
                PolicyPriority("free_university", 1.0),
                PolicyPriority("digital_infrastructure", 0.9),
                PolicyPriority("renewable_energy", 0.85),
                PolicyPriority("carbon_tax", 0.8)
            ),
            ideology = Ideology.PROGRESSIVE
        ),

        VoterGroup(
            id = "elderly",
            name = "Idosos (65+)",
            icon = "👴",
            size = 10.0,
            satisfaction = 52.0,
            baseIncome = 0.8,
            politicalWeight = 0.70,
            priorities = listOf(
                PolicyPriority("universal_healthcare", 1.0),
                PolicyPriority("popular_pharmacy", 0.95),
                PolicyPriority("public_hospitals", 0.9)
            ),
            ideology = Ideology.CONSERVATIVE
        ),

        VoterGroup(
            id = "intellectuals",
            name = "Acadêmicos",
            icon = "📚",
            size = 5.0,
            satisfaction = 50.0,
            baseIncome = 1.1,
            politicalWeight = 0.65,
            priorities = listOf(
                PolicyPriority("free_university", 1.0),
                PolicyPriority("teacher_salaries", 0.9),
                PolicyPriority("carbon_tax", 0.85),
                PolicyPriority("gun_control", 0.8)
            ),
            ideology = Ideology.PROGRESSIVE
        ),

        VoterGroup(
            id = "environmentalists",
            name = "Ambientalistas",
            icon = "🌿",
            size = 8.0,
            satisfaction = 40.0,
            baseIncome = 0.9,
            politicalWeight = 0.50,
            priorities = listOf(
                PolicyPriority("carbon_tax", 1.0),
                PolicyPriority("protected_areas", 0.95),
                PolicyPriority("deforestation_control", 0.95),
                PolicyPriority("renewable_energy", 0.9),
                PolicyPriority("recycling_program", 0.85)
            ),
            ideology = Ideology.ECOLOGIST
        ),

        VoterGroup(
            id = "religious_conservatives",
            name = "Religiosos Conservadores",
            icon = "⛪",
            size = 15.0,
            satisfaction = 55.0,
            baseIncome = 0.8,
            politicalWeight = 0.60,
            priorities = listOf(
                PolicyPriority("police_force", 0.8)
            ),
            ideology = Ideology.CONSERVATIVE
        ),

        VoterGroup(
            id = "progressives",
            name = "Progressistas",
            icon = "🏳️‍🌈",
            size = 12.0,
            satisfaction = 48.0,
            baseIncome = 0.95,
            politicalWeight = 0.45,
            priorities = listOf(
                PolicyPriority("gun_control", 0.9),
                PolicyPriority("prison_reform", 0.85),
                PolicyPriority("maternity_leave", 0.8)
            ),
            ideology = Ideology.PROGRESSIVE
        ),

        VoterGroup(
            id = "military",
            name = "Militares",
            icon = "🎖️",
            size = 3.0,
            satisfaction = 58.0,
            baseIncome = 1.3,
            politicalWeight = 0.75,
            priorities = listOf(),
            ideology = Ideology.NATIONALIST
        )
    )
}
