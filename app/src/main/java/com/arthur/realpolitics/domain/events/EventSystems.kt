package com.arthur.realpolitics.domain.events

import com.arthur.realpolitics.data.models.Country
import kotlin.random.Random

/**
 * Sistema de eventos do jogo.
 * v1.1 - Eventos balanceados e probabilidades ajustadas
 */

data class GameEvent(
    val id: String,
    val title: String,
    val description: String,
    val type: EventType,
    val severity: EventSeverity,
    val monthTriggered: Int
)

enum class EventType {
    ECONOMIC_CRISIS,
    POLITICAL_CRISIS,
    SOCIAL_UNREST,
    MILITARY_CRISIS,
    POSITIVE_EVENT,
    DISCOVERY,
    NATURAL_DISASTER,
    DIPLOMATIC
}

enum class EventSeverity {
    INFO,      // Apenas informativo
    WARNING,   // Atenção necessária
    CRITICAL   // Crise grave
}

class EventSystem {

    private val triggeredEvents = mutableListOf<GameEvent>()
    private val eventHistory = mutableListOf<GameEvent>()
    private val eventCooldowns = mutableMapOf<String, Int>() // Evitar spam

    fun checkAndTriggerEvents(country: Country): List<GameEvent> {
        val newEvents = mutableListOf<GameEvent>()

        // Limpar cooldowns expirados
        cleanExpiredCooldowns(country.monthsElapsed)

        // Eventos econômicos
        newEvents.addAll(checkEconomicEvents(country))

        // Eventos políticos
        newEvents.addAll(checkPoliticalEvents(country))

        // Eventos sociais
        newEvents.addAll(checkSocialEvents(country))

        // Eventos militares
        newEvents.addAll(checkMilitaryEvents(country))

        // Eventos aleatórios positivos
        newEvents.addAll(checkRandomPositiveEvents(country))

        // Adicionar ao histórico
        newEvents.forEach { event ->
            triggeredEvents.add(event)
            eventHistory.add(event)
        }

        return newEvents
    }

    fun getRecentEvents(count: Int = 5): List<GameEvent> {
        return triggeredEvents.takeLast(count).reversed()
    }

    fun clearRecentEvents() {
        triggeredEvents.clear()
    }

    fun getEventHistory(): List<GameEvent> {
        return eventHistory.toList()
    }

    private fun cleanExpiredCooldowns(currentMonth: Int) {
        val expired = eventCooldowns.filter { (_, month) -> currentMonth - month > 12 }
        expired.keys.forEach { eventCooldowns.remove(it) }
    }

    private fun isOnCooldown(eventType: String, currentMonth: Int): Boolean {
        val lastTriggered = eventCooldowns[eventType] ?: return false
        return (currentMonth - lastTriggered) < 6 // 6 meses de cooldown
    }

    private fun setCooldown(eventType: String, currentMonth: Int) {
        eventCooldowns[eventType] = currentMonth
    }

    // ========== EVENTOS ECONÔMICOS ==========

    private fun checkEconomicEvents(country: Country): List<GameEvent> {
        val events = mutableListOf<GameEvent>()
        val econ = country.economy

        // Hiperinflação
        if (econ.inflation > 15.0 && !isOnCooldown("hyperinflation", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "hyperinflation_${country.monthsElapsed}",
                title = "🔥 HIPERINFLAÇÃO!",
                description = "Inflação disparou para ${String.format("%.1f", econ.inflation)}% ao ano! Preços dobram a cada poucos meses. População em desespero.",
                type = EventType.ECONOMIC_CRISIS,
                severity = EventSeverity.CRITICAL,
                monthTriggered = country.monthsElapsed
            ))
            setCooldown("hyperinflation", country.monthsElapsed)
        }

        // Recessão profunda
        if (econ.gdpGrowthRate < -4.0 && !isOnCooldown("recession", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "recession_${country.monthsElapsed}",
                title = "📉 RECESSÃO SEVERA",
                description = "Economia encolhendo ${String.format("%.1f", -econ.gdpGrowthRate)}% ao ano! Desemprego em alta, empresas fechando.",
                type = EventType.ECONOMIC_CRISIS,
                severity = EventSeverity.CRITICAL,
                monthTriggered = country.monthsElapsed
            ))
            setCooldown("recession", country.monthsElapsed)
        }

        // Crise de dívida
        if (econ.publicDebt > 110.0 && !isOnCooldown("debt_crisis", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "debt_crisis_${country.monthsElapsed}",
                title = "💸 CRISE DE DÍVIDA PÚBLICA",
                description = "Dívida atingiu ${String.format("%.1f", econ.publicDebt)}% do PIB! Agências rebaixam classificação de risco. Juros disparam.",
                type = EventType.ECONOMIC_CRISIS,
                severity = EventSeverity.CRITICAL,
                monthTriggered = country.monthsElapsed
            ))
            setCooldown("debt_crisis", country.monthsElapsed)
        }

        // Crescimento forte (positivo)
        if (econ.gdpGrowthRate > 6.0 && !isOnCooldown("boom", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "boom_${country.monthsElapsed}",
                title = "📈 BOOM ECONÔMICO!",
                description = "Economia crescendo ${String.format("%.1f", econ.gdpGrowthRate)}% ao ano! Investidores estrangeiros apostam no país.",
                type = EventType.POSITIVE_EVENT,
                severity = EventSeverity.INFO,
                monthTriggered = country.monthsElapsed
            ))
            setCooldown("boom", country.monthsElapsed)
        }

        // Inflação sob controle
        if (econ.inflation < 3.5 && econ.inflation > 1.5 && !isOnCooldown("inflation_controlled", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "inflation_controlled_${country.monthsElapsed}",
                title = "✅ INFLAÇÃO CONTROLADA",
                description = "IPCA em ${String.format("%.2f", econ.inflation)}%. Banco Central cumpre meta!",
                type = EventType.POSITIVE_EVENT,
                severity = EventSeverity.INFO,
                monthTriggered = country.monthsElapsed
            ))
            setCooldown("inflation_controlled", country.monthsElapsed)
        }

        // Desemprego baixo
        if (econ.unemployment < 4.0 && !isOnCooldown("low_unemployment", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "low_unemployment_${country.monthsElapsed}",
                title = "💼 PLENO EMPREGO",
                description = "Taxa de desemprego em apenas ${String.format("%.1f", econ.unemployment)}%! Mercado de trabalho aquecido.",
                type = EventType.POSITIVE_EVENT,
                severity = EventSeverity.INFO,
                monthTriggered = country.monthsElapsed
            ))
            setCooldown("low_unemployment", country.monthsElapsed)
        }

        return events
    }

    // ========== EVENTOS POLÍTICOS ==========

    private fun checkPoliticalEvents(country: Country): List<GameEvent> {
        val events = mutableListOf<GameEvent>()
        val pol = country.politics

        // Protestos em massa (probabilístico)
        if (pol.protestRisk > 70.0 && Random.nextFloat() < 0.25 && !isOnCooldown("protests", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "protests_${country.monthsElapsed}",
                title = "✊ PROTESTOS EM MASSA",
                description = "Centenas de milhares nas ruas! Rodovias bloqueadas, comércio paralisado. População exige mudanças.",
                type = EventType.SOCIAL_UNREST,
                severity = EventSeverity.WARNING,
                monthTriggered = country.monthsElapsed
            ))

            // Aplicar efeitos
            pol.stability -= 8.0
            country.economy.gdp *= 0.987
            setCooldown("protests", country.monthsElapsed)
        }

        // Tentativa de golpe (RARO)
        if (pol.coupRisk > 80.0 && Random.nextFloat() < 0.12 && !isOnCooldown("coup", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "coup_attempt_${country.monthsElapsed}",
                title = "⚔️ TENTATIVA DE GOLPE!",
                description = "Generais tentam tomar o poder! Tanques cercam o Palácio. Situação extremamente tensa.",
                type = EventType.POLITICAL_CRISIS,
                severity = EventSeverity.CRITICAL,
                monthTriggered = country.monthsElapsed
            ))

            // Golpe pode ter sucesso ou falhar
            val successChance = (pol.coupRisk / 150.0) + ((100.0 - pol.popularSupport) / 300.0)
            if (Random.nextFloat() < successChance) {
                pol.democracyIndex *= 0.40
                pol.authoritarianism = 100.0 - pol.democracyIndex
                pol.stability = 28.0
                pol.civilLiberties *= 0.50
                pol.freedomOfPress *= 0.45
                events.add(GameEvent(
                    id = "coup_success_${country.monthsElapsed}",
                    title = "🔴 GOLPE BEM-SUCEDIDO",
                    description = "Junta militar assume o controle. Constituição suspensa. Toque de recolher decretado.",
                    type = EventType.POLITICAL_CRISIS,
                    severity = EventSeverity.CRITICAL,
                    monthTriggered = country.monthsElapsed
                ))
            } else {
                pol.stability -= 16.0
                country.military.morale -= 20.0
                country.military.manpower = (country.military.manpower * 0.93).toLong()
                events.add(GameEvent(
                    id = "coup_failed_${country.monthsElapsed}",
                    title = "✅ GOLPE FRACASSOU",
                    description = "Tentativa de golpe foi contida! Generais rebeldes presos. Democracia sobrevive.",
                    type = EventType.POSITIVE_EVENT,
                    severity = EventSeverity.WARNING,
                    monthTriggered = country.monthsElapsed
                ))
            }
            setCooldown("coup", country.monthsElapsed)
        }

        // Escândalo de corrupção
        if (pol.corruption > 75.0 && Random.nextFloat() < 0.15 && !isOnCooldown("corruption_scandal", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "corruption_scandal_${country.monthsElapsed}",
                title = "🕵️ MEGAESCÂNDALO DE CORRUPÇÃO",
                description = "Polícia Federal deflagra operação! Esquema de propina bilionário descoberto. Ministros afastados.",
                type = EventType.POLITICAL_CRISIS,
                severity = EventSeverity.WARNING,
                monthTriggered = country.monthsElapsed
            ))

            pol.popularSupport -= 12.0
            pol.stability -= 6.0
            setCooldown("corruption_scandal", country.monthsElapsed)
        }

        // Aprovação histórica
        if (pol.popularSupport > 78.0 && !isOnCooldown("approval_high", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "approval_high_${country.monthsElapsed}",
                title = "⭐ APROVAÇÃO RECORDE",
                description = "Governo atinge ${pol.popularSupport.toInt()}% de aprovação! Maior índice da história recente.",
                type = EventType.POSITIVE_EVENT,
                severity = EventSeverity.INFO,
                monthTriggered = country.monthsElapsed
            ))
            setCooldown("approval_high", country.monthsElapsed)
        }

        return events
    }

    // ========== EVENTOS SOCIAIS ==========

    private fun checkSocialEvents(country: Country): List<GameEvent> {
        val events = mutableListOf<GameEvent>()
        val pop = country.population

        // Crise de emprego
        if (country.economy.unemployment > 18.0 && !isOnCooldown("unemployment_crisis", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "unemployment_crisis_${country.monthsElapsed}",
                title = "💼 CRISE DE DESEMPREGO",
                description = "${String.format("%.1f", country.economy.unemployment)}% sem trabalho! Filas quilométricas em agências de emprego.",
                type = EventType.SOCIAL_UNREST,
                severity = EventSeverity.CRITICAL,
                monthTriggered = country.monthsElapsed
            ))
            setCooldown("unemployment_crisis", country.monthsElapsed)
        }

        // Pobreza extrema
        if (pop.povertyRate > 45.0 && !isOnCooldown("poverty_crisis", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "poverty_crisis_${country.monthsElapsed}",
                title = "🆘 CRISE HUMANITÁRIA",
                description = "${String.format("%.1f", pop.povertyRate)}% em situação de pobreza. ONU oferece ajuda humanitária.",
                type = EventType.SOCIAL_UNREST,
                severity = EventSeverity.CRITICAL,
                monthTriggered = country.monthsElapsed
            ))
            setCooldown("poverty_crisis", country.monthsElapsed)
        }

        // Melhoria na educação
        if (pop.educationIndex > 75.0 && !isOnCooldown("education_improved", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "education_improved_${country.monthsElapsed}",
                title = "🎓 AVANÇO NA EDUCAÇÃO",
                description = "Índice educacional atinge ${pop.educationIndex.toInt()}/100! PISA reconhece progresso significativo.",
                type = EventType.POSITIVE_EVENT,
                severity = EventSeverity.INFO,
                monthTriggered = country.monthsElapsed
            ))
            setCooldown("education_improved", country.monthsElapsed)
        }

        // Saúde melhorou
        if (pop.healthIndex > 82.0 && !isOnCooldown("health_improved", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "health_improved_${country.monthsElapsed}",
                title = "🏥 SISTEMA DE SAÚDE AVANÇA",
                description = "Expectativa de vida aumenta! OMS elogia investimentos em saúde pública.",
                type = EventType.POSITIVE_EVENT,
                severity = EventSeverity.INFO,
                monthTriggered = country.monthsElapsed
            ))
            setCooldown("health_improved", country.monthsElapsed)
        }

        return events
    }

    // ========== EVENTOS MILITARES ==========

    private fun checkMilitaryEvents(country: Country): List<GameEvent> {
        val events = mutableListOf<GameEvent>()
        val mil = country.military

        // Fadiga de guerra extrema
        if (mil.isAtWar && mil.warWeariness > 82.0 && !isOnCooldown("war_weariness", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "war_weariness_${country.monthsElapsed}",
                title = "🕊️ POPULAÇÃO EXIGE PAZ",
                description = "Fadiga de guerra em ${mil.warWeariness.toInt()}%. Manifestações pacifistas em todas as capitais.",
                type = EventType.MILITARY_CRISIS,
                severity = EventSeverity.CRITICAL,
                monthTriggered = country.monthsElapsed
            ))
            setCooldown("war_weariness", country.monthsElapsed)
        }

        // Moral baixo
        if (mil.morale < 28.0 && !isOnCooldown("low_morale", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "low_morale_${country.monthsElapsed}",
                title = "⚠️ MORAL DAS TROPAS CRÍTICO",
                description = "Soldados desmoralizados! Deserção em massa pode ocorrer a qualquer momento.",
                type = EventType.MILITARY_CRISIS,
                severity = EventSeverity.WARNING,
                monthTriggered = country.monthsElapsed
            ))
            setCooldown("low_morale", country.monthsElapsed)
        }

        // Modernização militar
        if (mil.technologyLevel > 80.0 && !isOnCooldown("military_modernized", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "military_modernized_${country.monthsElapsed}",
                title = "🎖️ FORÇAS ARMADAS MODERNIZADAS",
                description = "Investimento em tecnologia militar dá frutos! Capacidade bélica aumenta significativamente.",
                type = EventType.POSITIVE_EVENT,
                severity = EventSeverity.INFO,
                monthTriggered = country.monthsElapsed
            ))
            setCooldown("military_modernized", country.monthsElapsed)
        }

        return events
    }

    // ========== EVENTOS ALEATÓRIOS POSITIVOS ==========

    private fun checkRandomPositiveEvents(country: Country): List<GameEvent> {
        val events = mutableListOf<GameEvent>()

        // Descoberta de petróleo (0.3% chance ao mês)
        if (Random.nextFloat() < 0.003 && !isOnCooldown("oil_discovery", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "oil_discovery_${country.monthsElapsed}",
                title = "🛢️ MEGACAMPO DE PETRÓLEO!",
                description = "Petrobras anuncia descoberta histórica! Reservas estimadas em 18 bilhões de barris. PIB deve crescer 5%.",
                type = EventType.DISCOVERY,
                severity = EventSeverity.INFO,
                monthTriggered = country.monthsElapsed
            ))

            country.resources.oil += 18.0
            country.economy.gdp *= 1.05
            country.diplomacy.diplomaticWeight += 3.0
            setCooldown("oil_discovery", country.monthsElapsed)
        }

        // Recorde de exportações (0.8% chance)
        if (Random.nextFloat() < 0.008 && !isOnCooldown("export_boom", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "export_boom_${country.monthsElapsed}",
                title = "🚢 EXPORTAÇÕES BATEM RECORDE",
                description = "Superávit comercial explode! Agronegócio e indústria em alta. Reservas internacionais crescem.",
                type = EventType.POSITIVE_EVENT,
                severity = EventSeverity.INFO,
                monthTriggered = country.monthsElapsed
            ))

            country.economy.exportsValue *= 1.08
            country.economy.foreignReserves += 25.0
            setCooldown("export_boom", country.monthsElapsed)
        }

        // Investimento estrangeiro (1.2% chance)
        if (Random.nextFloat() < 0.012 && country.politics.stability > 55.0 && !isOnCooldown("foreign_investment", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "foreign_investment_${country.monthsElapsed}",
                title = "💰 GRANDE INVESTIMENTO ESTRANGEIRO",
                description = "Multinacionais anunciam US\$ 45 bilhões em novos projetos! Confiança no país aumenta.",
                type = EventType.POSITIVE_EVENT,
                severity = EventSeverity.INFO,
                monthTriggered = country.monthsElapsed
            ))

            country.economy.foreignReserves += 45.0
            country.economy.gdp *= 1.018
            country.economy.capitalStock *= 1.03
            setCooldown("foreign_investment", country.monthsElapsed)
        }

        // Avanço tecnológico (0.5% chance se investindo em P&D)
        if (Random.nextFloat() < 0.005 && country.economy.technologyLevel > 60.0 && !isOnCooldown("tech_breakthrough", country.monthsElapsed)) {
            events.add(GameEvent(
                id = "tech_breakthrough_${country.monthsElapsed}",
                title = "🔬 AVANÇO TECNOLÓGICO",
                description = "Universidades desenvolvem tecnologia inovadora! Produtividade industrial aumenta.",
                type = EventType.POSITIVE_EVENT,
                severity = EventSeverity.INFO,
                monthTriggered = country.monthsElapsed
            ))

            country.economy.technologyLevel += 3.0
            country.economy.productivity += 2.0
            setCooldown("tech_breakthrough", country.monthsElapsed)
        }

        return events
    }
}