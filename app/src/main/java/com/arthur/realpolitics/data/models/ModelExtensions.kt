
package com.arthur.realpolitics.data.models

fun Country.getGovernmentIdeology(): Ideology {
    // A ideologia do governo é a do ministro com a ideologia mais comum no gabinete.
    return cabinet.ministers.values
        .groupingBy { it.ideology }
        .eachCount()
        .maxByOrNull { it.value }?.key ?: Ideology.CENTER
}

fun Cabinet.getOverallSupport(governmentIdeology: Ideology): Double {
    // Placeholder para calcular o apoio do gabinete.
    // Você pode expandir isso para ser mais dinâmico.
    return 50.0
}

fun Congress.getTotalSeats(): Int {
    return parties.sumOf { it.seats }
}

fun Country.getGdpPerCapita(): Double {
    if (population.total == 0L) return 0.0
    // O PIB está em bilhões, então multiplicamos para obter o valor real.
    return (economy.gdp * 1_000_000_000) / population.total
}

fun Country.getWorkingAgePopulation(): Long {
    // Calcula o número de pessoas em idade de trabalhar.
    return (population.total * (population.age15_64 / 100.0)).toLong()
}

fun Country.getTotalMilitaryPower(): Double {
    // Média da força terrestre, aérea e naval.
    return (military.landPower + military.airPower + military.navalPower) / 3.0
}

fun Country.getBudgetBalance(): Double {
    // Calcula a diferença entre receita (impostos) e despesas do governo.
    val revenue = economy.gdp * (economy.taxRate / 100.0)
    val spending = economy.gdp * (economy.governmentSpending / 100.0)
    return revenue - spending
}
