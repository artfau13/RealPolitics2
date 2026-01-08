package com.arthur.realpolitics.data.models

/**
 * Sistema de Políticas Públicas
 * Localização: data/models/Policy.kt
 */

data class Policy(
    val id: String,
    val name: String,
    val description: String,
    val category: PolicyCategory,
    var currentLevel: PolicyLevel,
    val maxLevel: PolicyLevel,
    val costPerLevel: Double, // % do PIB
    val effects: PolicyEffects,
    val supportedBy: List<String>, // IDs de grupos que apoiam
    val opposedBy: List<String>, // IDs de grupos que se opõem
    val ideology: Ideology, // Ideologia central da política
    var isActive: Boolean = false,
    val prerequisites: List<String> = emptyList(), // IDs de políticas necessárias
    val icon: String = "📋"
)

enum class PolicyCategory(val displayName: String, val color: Long) {
    EDUCATION("Educação", 0xFF4CAF50),
    HEALTHCARE("Saúde", 0xFFE53935),
    WELFARE("Assistência Social", 0xFF2196F3),
    LABOR("Trabalho", 0xFFFF9800),
    ECONOMY("Economia", 0xFF9C27B0),
    INFRASTRUCTURE("Infraestrutura", 0xFF607D8B),
    SECURITY("Segurança", 0xFF000000),
    ENVIRONMENT("Meio Ambiente", 0xFF4CAF50),
    JUSTICE("Justiça", 0xFF795548),
    CULTURE("Cultura", 0xFFE91E63)
}

enum class PolicyLevel(val displayName: String, val value: Int) {
    NONE("Inexistente", 0),
    MINIMAL("Mínimo", 1),
    LOW("Baixo", 2),
    MEDIUM("Médio", 3),
    HIGH("Alto", 4),
    MAXIMUM("Máximo", 5);

    fun next(): PolicyLevel? = values().getOrNull(ordinal + 1)
    fun previous(): PolicyLevel? = values().getOrNull(ordinal - 1)

    companion object {
        fun fromValue(value: Int): PolicyLevel? = values().find { it.value == value }
    }
}

data class PolicyEffects(
    // Efeitos econômicos
    val gdpGrowth: Double = 0.0,
    val inflation: Double = 0.0,
    val unemployment: Double = 0.0,
    val productivity: Double = 0.0,
    val publicDebt: Double = 0.0,

    // Efeitos sociais
    val education: Double = 0.0,
    val health: Double = 0.0,
    val poverty: Double = 0.0,
    val inequality: Double = 0.0, // Impacto no Gini

    // Efeitos políticos
    val stability: Double = 0.0,
    val corruption: Double = 0.0,
    val democracyIndex: Double = 0.0,

    // Efeitos por grupo social (multiplicadores)
    val groupSatisfaction: Map<String, Double> = emptyMap()
)

/**
 * Políticas pré-definidas do jogo
 */
object PolicyDatabase {

    fun getAllPolicies(): List<Policy> = listOf(
        // ========== EDUCAÇÃO ==========
        Policy(
            id = "universal_primary",
            name = "Ensino Fundamental Universal",
            description = "Garantir acesso gratuito e obrigatório ao ensino fundamental para todas as crianças.",
            category = PolicyCategory.EDUCATION,
            currentLevel = PolicyLevel.HIGH,
            maxLevel = PolicyLevel.MAXIMUM,
            costPerLevel = 1.2,
            effects = PolicyEffects(
                education = 15.0,
                productivity = 5.0,
                unemployment = -2.0,
                poverty = -8.0,
                groupSatisfaction = mapOf("poor" to 25.0, "middle_class" to 15.0)
            ),
            supportedBy = listOf("poor", "middle_class", "intellectuals"),
            opposedBy = listOf("ultra_rich"),
            ideology = Ideology.CENTER_LEFT,
            icon = "🎓"
        ),

        Policy(
            id = "technical_education",
            name = "Ensino Técnico Profissionalizante",
            description = "Expandir escolas técnicas e cursos profissionalizantes integrados ao ensino médio.",
            category = PolicyCategory.EDUCATION,
            currentLevel = PolicyLevel.LOW,
            maxLevel = PolicyLevel.MAXIMUM,
            costPerLevel = 0.8,
            effects = PolicyEffects(
                education = 10.0,
                productivity = 8.0,
                unemployment = -3.0,
                gdpGrowth = 0.3,
                groupSatisfaction = mapOf("workers" to 20.0, "entrepreneurs" to 15.0)
            ),
            supportedBy = listOf("workers", "entrepreneurs", "middle_class"),
            opposedBy = emptyList(),
            ideology = Ideology.CENTER,
            icon = "🔧"
        ),

        Policy(
            id = "free_university",
            name = "Universidade Pública Gratuita",
            description = "Oferecer ensino superior gratuito em universidades públicas de qualidade.",
            category = PolicyCategory.EDUCATION,
            currentLevel = PolicyLevel.MEDIUM,
            maxLevel = PolicyLevel.MAXIMUM,
            costPerLevel = 1.5,
            effects = PolicyEffects(
                education = 18.0,
                productivity = 10.0,
                publicDebt = 2.0,
                groupSatisfaction = mapOf("youth" to 30.0, "intellectuals" to 25.0, "middle_class" to 15.0)
            ),
            supportedBy = listOf("youth", "intellectuals", "middle_class", "poor"),
            opposedBy = listOf("ultra_rich", "religious_conservatives"),
            ideology = Ideology.CENTER_LEFT,
            icon = "🏛️"
        ),

        Policy(
            id = "school_meals",
            name = "Merenda Escolar Universal",
            description = "Fornecer alimentação nutritiva gratuita para todos os estudantes da rede pública.",
            category = PolicyCategory.EDUCATION,
            currentLevel = PolicyLevel.MEDIUM,
            maxLevel = PolicyLevel.HIGH,
            costPerLevel = 0.4,
            effects = PolicyEffects(
                health = 8.0,
                education = 5.0,
                poverty = -5.0,
                groupSatisfaction = mapOf("poor" to 20.0)
            ),
            supportedBy = listOf("poor", "middle_class"),
            opposedBy = emptyList(),
            ideology = Ideology.CENTER_LEFT,
            icon = "🍽️"
        ),

        Policy(
            id = "teacher_salaries",
            name = "Valorização Salarial dos Professores",
            description = "Aumentar salários e melhorar condições de trabalho dos professores.",
            category = PolicyCategory.EDUCATION,
            currentLevel = PolicyLevel.LOW,
            maxLevel = PolicyLevel.HIGH,
            costPerLevel = 0.6,
            effects = PolicyEffects(
                education = 12.0,
                publicDebt = 1.5,
                groupSatisfaction = mapOf("public_servants" to 30.0, "intellectuals" to 15.0)
            ),
            supportedBy = listOf("public_servants", "intellectuals", "middle_class"),
            opposedBy = listOf("ultra_rich"),
            ideology = Ideology.CENTER_LEFT,
            icon = "👨‍🏫"
        ),

        // ========== SAÚDE ==========
        Policy(
            id = "universal_healthcare",
            name = "Sistema de Saúde Universal (SUS)",
            description = "Garantir atendimento médico gratuito e de qualidade para toda população.",
            category = PolicyCategory.HEALTHCARE,
            currentLevel = PolicyLevel.MEDIUM,
            maxLevel = PolicyLevel.MAXIMUM,
            costPerLevel = 2.0,
            effects = PolicyEffects(
                health = 20.0,
                poverty = -6.0,
                publicDebt = 3.0,
                groupSatisfaction = mapOf("poor" to 35.0, "middle_class" to 20.0)
            ),
            supportedBy = listOf("poor", "middle_class", "elderly"),
            opposedBy = listOf("ultra_rich", "entrepreneurs"),
            ideology = Ideology.CENTER_LEFT,
            icon = "🏥"
        ),

        Policy(
            id = "public_hospitals",
            name = "Expansão de Hospitais Públicos",
            description = "Construir e equipar novos hospitais públicos em regiões carentes.",
            category = PolicyCategory.HEALTHCARE,
            currentLevel = PolicyLevel.LOW,
            maxLevel = PolicyLevel.HIGH,
            costPerLevel = 1.2,
            effects = PolicyEffects(
                health = 15.0,
                unemployment = -1.0,
                publicDebt = 2.0,
                groupSatisfaction = mapOf("poor" to 25.0, "workers" to 10.0)
            ),
            supportedBy = listOf("poor", "workers", "middle_class"),
            opposedBy = emptyList(),
            ideology = Ideology.CENTER_LEFT,
            icon = "🏗️"
        ),

        Policy(
            id = "popular_pharmacy",
            name = "Farmácia Popular",
            description = "Subsidiar medicamentos essenciais para população de baixa renda.",
            category = PolicyCategory.HEALTHCARE,
            currentLevel = PolicyLevel.MEDIUM,
            maxLevel = PolicyLevel.HIGH,
            costPerLevel = 0.3,
            effects = PolicyEffects(
                health = 8.0,
                poverty = -4.0,
                groupSatisfaction = mapOf("poor" to 20.0, "elderly" to 25.0)
            ),
            supportedBy = listOf("poor", "elderly", "middle_class"),
            opposedBy = emptyList(),
            ideology = Ideology.CENTER_LEFT,
            icon = "💊"
        ),

        Policy(
            id = "vaccination_program",
            name = "Programa Nacional de Vacinação",
            description = "Campanhas massivas de vacinação gratuita contra doenças preveníveis.",
            category = PolicyCategory.HEALTHCARE,
            currentLevel = PolicyLevel.HIGH,
            maxLevel = PolicyLevel.MAXIMUM,
            costPerLevel = 0.2,
            effects = PolicyEffects(
                health = 12.0,
                productivity = 3.0,
                groupSatisfaction = mapOf("poor" to 15.0, "middle_class" to 10.0)
            ),
            supportedBy = listOf("poor", "middle_class", "intellectuals"),
            opposedBy = listOf("religious_conservatives"),
            ideology = Ideology.CENTER_LEFT,
            icon = "💉"
        ),

        // ========== ASSISTÊNCIA SOCIAL ==========
        Policy(
            id = "basic_income",
            name = "Renda Básica Universal",
            description = "Transferência mensal de renda para famílias em situação de pobreza.",
            category = PolicyCategory.WELFARE,
            currentLevel = PolicyLevel.LOW,
            maxLevel = PolicyLevel.HIGH,
            costPerLevel = 1.5,
            effects = PolicyEffects(
                poverty = -15.0,
                inequality = -0.05,
                publicDebt = 2.5,
                stability = 8.0,
                groupSatisfaction = mapOf("poor" to 40.0)
            ),
            supportedBy = listOf("poor", "progressives"),
            opposedBy = listOf("ultra_rich", "entrepreneurs", "conservatives"),
            ideology = Ideology.LEFT_WING,
            icon = "💰"
        ),

        Policy(
            id = "unemployment_insurance",
            name = "Seguro-Desemprego",
            description = "Auxílio financeiro temporário para trabalhadores desempregados.",
            category = PolicyCategory.WELFARE,
            currentLevel = PolicyLevel.MEDIUM,
            maxLevel = PolicyLevel.HIGH,
            costPerLevel = 0.8,
            effects = PolicyEffects(
                poverty = -5.0,
                stability = 5.0,
                publicDebt = 1.0,
                groupSatisfaction = mapOf("workers" to 25.0, "poor" to 15.0)
            ),
            supportedBy = listOf("workers", "poor"),
            opposedBy = listOf("entrepreneurs"),
            ideology = Ideology.LEFT_WING,
            icon = "🛡️"
        ),

        Policy(
            id = "social_housing",
            name = "Habitação Social",
            description = "Construir moradias populares e subsidiar financiamento habitacional.",
            category = PolicyCategory.WELFARE,
            currentLevel = PolicyLevel.LOW,
            maxLevel = PolicyLevel.HIGH,
            costPerLevel = 1.0,
            effects = PolicyEffects(
                poverty = -8.0,
                unemployment = -1.5,
                publicDebt = 1.5,
                groupSatisfaction = mapOf("poor" to 30.0, "workers" to 15.0)
            ),
            supportedBy = listOf("poor", "workers", "middle_class"),
            opposedBy = listOf("ultra_rich"),
            ideology = Ideology.LEFT_WING,
            icon = "🏠"
        ),

        Policy(
            id = "food_assistance",
            name = "Programa de Segurança Alimentar",
            description = "Distribuir cestas básicas e vale-refeição para famílias vulneráveis.",
            category = PolicyCategory.WELFARE,
            currentLevel = PolicyLevel.MEDIUM,
            maxLevel = PolicyLevel.HIGH,
            costPerLevel = 0.5,
            effects = PolicyEffects(
                poverty = -6.0,
                health = 5.0,
                stability = 3.0,
                groupSatisfaction = mapOf("poor" to 25.0)
            ),
            supportedBy = listOf("poor", "religious_progressives"),
            opposedBy = emptyList(),
            ideology = Ideology.LEFT_WING,
            icon = "🍞"
        ),

        // ========== TRABALHO ==========
        Policy(
            id = "minimum_wage",
            name = "Salário Mínimo Nacional",
            description = "Estabelecer piso salarial obrigatório para todos os trabalhadores.",
            category = PolicyCategory.LABOR,
            currentLevel = PolicyLevel.MEDIUM,
            maxLevel = PolicyLevel.HIGH,
            costPerLevel = 0.5,
            effects = PolicyEffects(
                poverty = -8.0,
                inequality = -0.03,
                unemployment = 1.5,
                inflation = 0.5,
                groupSatisfaction = mapOf("workers" to 30.0, "poor" to 25.0)
            ),
            supportedBy = listOf("workers", "poor"),
            opposedBy = listOf("entrepreneurs", "ultra_rich"),
            ideology = Ideology.LEFT_WING,
            icon = "💵"
        ),

        Policy(
            id = "work_hours",
            name = "Jornada de Trabalho Reduzida",
            description = "Reduzir carga horária semanal de trabalho (de 44h para 40h).",
            category = PolicyCategory.LABOR,
            currentLevel = PolicyLevel.LOW,
            maxLevel = PolicyLevel.MEDIUM,
            costPerLevel = 0.3,
            effects = PolicyEffects(
                unemployment = -2.0,
                productivity = -1.0,
                groupSatisfaction = mapOf("workers" to 20.0)
            ),
            supportedBy = listOf("workers", "progressives"),
            opposedBy = listOf("entrepreneurs", "ultra_rich"),
            ideology = Ideology.LEFT_WING,
            icon = "⏰"
        ),

        Policy(
            id = "maternity_leave",
            name = "Licença Maternidade Estendida",
            description = "Aumentar duração da licença maternidade remunerada.",
            category = PolicyCategory.LABOR,
            currentLevel = PolicyLevel.MEDIUM,
            maxLevel = PolicyLevel.HIGH,
            costPerLevel = 0.2,
            effects = PolicyEffects(
                health = 5.0,
                groupSatisfaction = mapOf("workers" to 15.0, "women" to 30.0)
            ),
            supportedBy = listOf("workers", "progressives"),
            opposedBy = listOf("entrepreneurs"),
            ideology = Ideology.LEFT_WING,
            icon = "👶"
        ),

        Policy(
            id = "union_support",
            name = "Fortalecimento dos Sindicatos",
            description = "Facilitar organização sindical e negociação coletiva.",
            category = PolicyCategory.LABOR,
            currentLevel = PolicyLevel.LOW,
            maxLevel = PolicyLevel.HIGH,
            costPerLevel = 0.1,
            effects = PolicyEffects(
                inequality = -0.02,
                groupSatisfaction = mapOf("workers" to 25.0)
            ),
            supportedBy = listOf("workers", "progressives"),
            opposedBy = listOf("entrepreneurs", "ultra_rich", "conservatives"),
            ideology = Ideology.LEFT_WING,
            icon = "✊"
        ),

        // ========== INFRAESTRUTURA ==========
        Policy(
            id = "road_investment",
            name = "Expansão Rodoviária",
            description = "Construir e manter rodovias federais e estaduais.",
            category = PolicyCategory.INFRASTRUCTURE,
            currentLevel = PolicyLevel.LOW,
            maxLevel = PolicyLevel.HIGH,
            costPerLevel = 1.5,
            effects = PolicyEffects(
                gdpGrowth = 0.5,
                unemployment = -2.0,
                productivity = 5.0,
                publicDebt = 2.0,
                groupSatisfaction = mapOf("entrepreneurs" to 20.0, "rural" to 15.0)
            ),
            supportedBy = listOf("entrepreneurs", "rural", "workers"),
            opposedBy = listOf("environmentalists"),
            ideology = Ideology.CENTER_RIGHT,
            icon = "🛣️"
        ),

        Policy(
            id = "public_transport",
            name = "Transporte Público de Massa",
            description = "Construir metrôs, trens urbanos e BRTs em grandes cidades.",
            category = PolicyCategory.INFRASTRUCTURE,
            currentLevel = PolicyLevel.LOW,
            maxLevel = PolicyLevel.HIGH,
            costPerLevel = 2.0,
            effects = PolicyEffects(
                gdpGrowth = 0.3,
                unemployment = -1.5,
                groupSatisfaction = mapOf("poor" to 25.0, "middle_class" to 20.0, "workers" to 15.0)
            ),
            supportedBy = listOf("poor", "middle_class", "workers", "environmentalists"),
            opposedBy = emptyList(),
            ideology = Ideology.CENTER_LEFT,
            icon = "🚇"
        ),

        Policy(
            id = "renewable_energy",
            name = "Energia Renovável",
            description = "Investir em energia solar, eólica e biomassa.",
            category = PolicyCategory.INFRASTRUCTURE,
            currentLevel = PolicyLevel.LOW,
            maxLevel = PolicyLevel.HIGH,
            costPerLevel = 1.8,
            effects = PolicyEffects(
                gdpGrowth = 0.4,
                productivity = 3.0,
                groupSatisfaction = mapOf("environmentalists" to 35.0, "youth" to 20.0)
            ),
            supportedBy = listOf("environmentalists", "youth", "intellectuals"),
            opposedBy = listOf("oil_industry"),
            ideology = Ideology.CENTER_LEFT,
            icon = "☀️"
        ),

        Policy(
            id = "digital_infrastructure",
            name = "Banda Larga Universal",
            description = "Levar internet de alta velocidade para todo território nacional.",
            category = PolicyCategory.INFRASTRUCTURE,
            currentLevel = PolicyLevel.LOW,
            maxLevel = PolicyLevel.HIGH,
            costPerLevel = 1.0,
            effects = PolicyEffects(
                gdpGrowth = 0.6,
                productivity = 8.0,
                education = 5.0,
                groupSatisfaction = mapOf("youth" to 25.0, "entrepreneurs" to 20.0, "middle_class" to 15.0)
            ),
            supportedBy = listOf("youth", "entrepreneurs", "intellectuals"),
            opposedBy = emptyList(),
            ideology = Ideology.CENTER,
            icon = "📡"
        ),

        // ========== SEGURANÇA ==========
        Policy(
            id = "police_force",
            name = "Expansão das Forças Policiais",
            description = "Aumentar efetivo, salários e equipamentos da polícia.",
            category = PolicyCategory.SECURITY,
            currentLevel = PolicyLevel.MEDIUM,
            maxLevel = PolicyLevel.HIGH,
            costPerLevel = 0.8,
            effects = PolicyEffects(
                stability = 5.0,
                publicDebt = 1.0,
                groupSatisfaction = mapOf("conservatives" to 20.0, "middle_class" to 15.0)
            ),
            supportedBy = listOf("conservatives", "middle_class", "religious_conservatives"),
            opposedBy = listOf("progressives", "poor"),
            ideology = Ideology.RIGHT_WING,
            icon = "👮"
        ),

        Policy(
            id = "prison_reform",
            name = "Reforma do Sistema Prisional",
            description = "Humanizar presídios e investir em ressocialização.",
            category = PolicyCategory.SECURITY,
            currentLevel = PolicyLevel.LOW,
            maxLevel = PolicyLevel.MEDIUM,
            costPerLevel = 0.4,
            effects = PolicyEffects(
                stability = 3.0,
                corruption = -2.0,
                groupSatisfaction = mapOf("progressives" to 20.0, "intellectuals" to 15.0)
            ),
            supportedBy = listOf("progressives", "intellectuals", "religious_progressives"),
            opposedBy = listOf("conservatives"),
            ideology = Ideology.LEFT_WING,
            icon = "⚖️"
        ),

        Policy(
            id = "gun_control",
            name = "Controle de Armas de Fogo",
            description = "Restringir porte e posse de armas pela população civil.",
            category = PolicyCategory.SECURITY,
            currentLevel = PolicyLevel.MEDIUM,
            maxLevel = PolicyLevel.HIGH,
            costPerLevel = 0.1,
            effects = PolicyEffects(
                stability = 4.0,
                groupSatisfaction = mapOf("progressives" to 25.0, "intellectuals" to 20.0)
            ),
            supportedBy = listOf("progressives", "intellectuals"),
            opposedBy = listOf("conservatives", "military", "rural"),
            ideology = Ideology.LEFT_WING,
            icon = "🔫"
        ),

        // ========== MEIO AMBIENTE ==========
        Policy(
            id = "carbon_tax",
            name = "Taxa sobre Carbono",
            description = "Taxar emissões de CO2 para incentivar economia verde.",
            category = PolicyCategory.ENVIRONMENT,
            currentLevel = PolicyLevel.NONE,
            maxLevel = PolicyLevel.HIGH,
            costPerLevel = 0.2,
            effects = PolicyEffects(
                inflation = 0.5,
                groupSatisfaction = mapOf("environmentalists" to 30.0, "youth" to 20.0)
            ),
            supportedBy = listOf("environmentalists", "youth", "intellectuals"),
            opposedBy = listOf("entrepreneurs", "rural", "ultra_rich"),
            ideology = Ideology.LEFT_WING,
            icon = "🌍"
        ),

        Policy(
            id = "protected_areas",
            name = "Áreas de Proteção Ambiental",
            description = "Criar e fiscalizar parques nacionais e reservas ecológicas.",
            category = PolicyCategory.ENVIRONMENT,
            currentLevel = PolicyLevel.MEDIUM,
            maxLevel = PolicyLevel.HIGH,
            costPerLevel = 0.3,
            effects = PolicyEffects(
                groupSatisfaction = mapOf("environmentalists" to 35.0, "youth" to 15.0)
            ),
            supportedBy = listOf("environmentalists", "youth", "intellectuals"),
            opposedBy = listOf("rural", "entrepreneurs"),
            ideology = Ideology.LEFT_WING,
            icon = "🌳"
        ),

        Policy(
            id = "deforestation_control",
            name = "Combate ao Desmatamento",
            description = "Fiscalização rigorosa e multas pesadas para desmatamento ilegal.",
            category = PolicyCategory.ENVIRONMENT,
            currentLevel = PolicyLevel.LOW,
            maxLevel = PolicyLevel.HIGH,
            costPerLevel = 0.2,
            effects = PolicyEffects(
                groupSatisfaction = mapOf("environmentalists" to 40.0, "youth" to 20.0)
            ),
            supportedBy = listOf("environmentalists", "youth", "intellectuals"),
            opposedBy = listOf("rural", "agribusiness"),
            ideology = Ideology.LEFT_WING,
            icon = "🌲"
        ),

        Policy(
            id = "recycling_program",
            name = "Programa Nacional de Reciclagem",
            description = "Coleta seletiva e incentivos para reciclagem de resíduos.",
            category = PolicyCategory.ENVIRONMENT,
            currentLevel = PolicyLevel.LOW,
            maxLevel = PolicyLevel.MEDIUM,
            costPerLevel = 0.3,
            effects = PolicyEffects(
                unemployment = -0.5,
                groupSatisfaction = mapOf("environmentalists" to 20.0, "youth" to 15.0)
            ),
            supportedBy = listOf("environmentalists", "youth", "progressives"),
            opposedBy = emptyList(),
            ideology = Ideology.CENTER_LEFT,
            icon = "♻️"
        )
    )
}