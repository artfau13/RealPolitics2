package com.arthur.realpolitics.data.models

data class Congress(
    val parties: List<PoliticalParty>
) {
    val totalSeats: Int = parties.sumOf { it.seats }
}
