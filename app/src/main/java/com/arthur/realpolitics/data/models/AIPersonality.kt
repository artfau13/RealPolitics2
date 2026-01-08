package com.arthur.realpolitics.data.models

/**
 * Define o comportamento da IA para países não controlados pelo jogador.
 */
enum class AIPersonality {
    AGGRESSIVE,     // Foco em expansão militar e confrontos.
    DIPLOMATIC,     // Foco em alianças, comércio e soft power.
    EXPANSIONIST,   // Foco em crescimento econômico e influência global.
    ISOLATIONIST,   // Evita relações internacionais, foca em problemas internos.
    BALANCED        // Uma abordagem mista e reativa.
}
