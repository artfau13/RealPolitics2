package com.arthur.realpolitics.data.models

data class Minister(
    val name: String,
    val ideology: Ideology,
    val competence: Int // 0-100
)

data class Cabinet(
    val ministers: Map<Ministry, Minister>
)
