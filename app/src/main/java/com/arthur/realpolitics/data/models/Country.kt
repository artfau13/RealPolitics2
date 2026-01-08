package com.arthur.realpolitics.data.models

/**
 * Estrutura principal que contém todos os dados de um país.
 */
data class Country(
    val id: String,
    val name: String,
    val flagEmoji: String,
    var economy: Economy,
    var population: Population,
    var politics: Politics,
    var military: Military,
    var diplomacy: Diplomacy,
    var resources: Resources,
    val congress: Congress,
    var cabinet: Cabinet,

    // --- NOVAS PROPRIEDADES ---
    /**
     * Lista de leis atualmente em votação ou que foram recentemente votadas.
     */
    var legislativeAgenda: MutableList<Law> = mutableListOf(),

    /**
     * NPCs influentes que existem no país.
     */
    var influentialNpcs: List<InfluentialNPC> = listOf(),

    /**
     * Organizações de mídia que atuam no país.
     */
    var mediaOutlets: List<MediaOutlet> = listOf(),
    // --- FIM DAS NOVAS PROPRIEDADES ---

    var monthsElapsed: Int,
    var isPlayerControlled: Boolean,
    var aiPersonality: AIPersonality
)
