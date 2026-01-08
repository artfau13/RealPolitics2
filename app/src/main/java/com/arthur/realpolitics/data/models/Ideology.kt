package com.arthur.realpolitics.data.models

/**
 * Representa as ideologias políticas no jogo.
 *
 * Foi atualizada para ser uma classe com eixos, em vez de um enum simples.
 * Isso permite um cálculo de compatibilidade muito mais flexível e realista.
 *
 * @property economicAxis Posição no eixo econômico (-1.0 Esquerda, 1.0 Direita).
 * @property socialAxis Posição no eixo social (-1.0 Libertário/Progressista, 1.0 Autoritário/Conservador).
 */
data class Ideology(val name: String, val economicAxis: Double, val socialAxis: Double) {
    companion object {
        // --- Ideologias Tradicionais ---
        val LEFT_WING = Ideology("Esquerda", -0.8, -0.6)
        val CENTER_LEFT = Ideology("Centro-Esquerda", -0.4, -0.3)
        val CENTER = Ideology("Centro", 0.0, 0.0)
        val CENTER_RIGHT = Ideology("Centro-Direita", 0.4, 0.3)
        val RIGHT_WING = Ideology("Direita", 0.8, 0.6)
        val SOCIALIST = Ideology("Socialista", -0.9, -0.4)
        val CONSERVATIVE = Ideology("Conservador", 0.5, 0.8)
        val NATIONALIST = Ideology("Nacionalista", 0.2, 0.9)
        val COMMUNIST = Ideology("Comunista", -1.0, 0.5)

        // --- NOVAS IDEOLOGIAS (CORRIGINDO OS ERROS) ---
        val LIBERAL = Ideology("Liberal", 0.7, -0.2)
        val PROGRESSIVE = Ideology("Progressista", -0.5, -0.8)
        val LIBERTARIAN = Ideology("Libertário", 0.9, -0.9)
        val ECOLOGIST = Ideology("Ecologista", -0.3, -0.5) // Geralmente centro-esquerda com foco ambiental
    }
}
