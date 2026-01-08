package com.arthur.realpolitics.data.models

import com.arthur.realpolitics.data.models.Ideology

data class PoliticalParty(
    val name: String,
    val ideology: Ideology,
    val seats: Int
)
