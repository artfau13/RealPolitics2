package com.arthur.realpolitics.data.models

/**
 * Representa uma lei que pode ser proposta e votada no Congresso.
 *
 * @property name O nome da lei (ex: "Reforma Tributária").
 * @property description Uma breve descrição do que a lei faz.
 * @property policyId O ID da política que esta lei pretende alterar.
 * @property newLevelValue O novo nível (como um Int) que a política terá se a lei for aprovada.
 * @property effects Uma lista de modificadores que serão aplicados se a lei for aprovada.
 *                   O efeito é um par contendo o nome do atributo a ser modificado
 *                   (ex: "economy.taxRevenue") e o valor da modificação.
 * @property requiredSupport A porcentagem de apoio necessária no Congresso para aprovação (ex: 50.1).
 * @property status O estado atual da lei (Proposta, Aprovada, Rejeitada).
 * @property monthsToImplement O tempo em meses para que os efeitos da lei entrem em vigor após a aprovação.
 */
data class Law(
    val name: String,
    val description: String,
    // CAMPOS ADICIONADOS:
    val policyId: String,
    val newLevelValue: Int,
    // CAMPOS EXISTENTES:
    val effects: List<Pair<String, Double>>,
    val requiredSupport: Double,
    var status: LawStatus = LawStatus.PROPOSED,
    val monthsToImplement: Int = 6 // Você pode remover isso se a lógica for imediata
)

enum class LawStatus {
    PROPOSED, // A lei está em votação
    PASSED,   // A lei foi aprovada, aguardando para se tornar ativa
    REJECTED, // A lei foi rejeitada
    ACTIVE    // A lei está em vigor e seus efeitos foram aplicados (se houver delay)
}

