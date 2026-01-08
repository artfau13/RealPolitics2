
package com.arthur.realpolitics.data

import com.arthur.realpolitics.data.models.Country
import com.arthur.realpolitics.data.models.Law
import com.arthur.realpolitics.data.models.Policy
import com.arthur.realpolitics.data.models.PolicyDatabase
import java.time.LocalDate

data class GameUiState(
    val country: Country = DataInitializer.createInitialState().country,
    val policies: List<Policy> = DataInitializer.createInitialState().policies,
    val activeLaws: List<Law> = emptyList(),
    val gameDate: LocalDate = LocalDate.of(2026, 1, 1),
    val selectedTab: GameTab = GameTab.OVERVIEW
)

object DataInitializer {
    fun createInitialState(): GameUiState {
        val initialCountry = createBrazil2026()
        return GameUiState(
            country = initialCountry,
            policies = PolicyDatabase.getAllPolicies(),
            gameDate = LocalDate.of(2026, 1, 1)
        )
    }
}

enum class GameTab {
    OVERVIEW,
    POLITICS,
    ECONOMY,
    SOCIAL,
    MILITARY,
    FOREIGN,
    LEGISLATURE
}
