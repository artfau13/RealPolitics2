
package com.arthur.realpolitics.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arthur.realpolitics.data.DataInitializer
import com.arthur.realpolitics.data.GameTab
import com.arthur.realpolitics.data.GameUiState
import com.arthur.realpolitics.data.models.Country
import com.arthur.realpolitics.data.models.Law
import com.arthur.realpolitics.data.models.Policy
import com.arthur.realpolitics.data.models.PolicyLevel
import com.arthur.realpolitics.domain.engines.EconomyEngine
import com.arthur.realpolitics.domain.engines.LegislativeEngine
import com.arthur.realpolitics.domain.engines.MilitaryEngine
import com.arthur.realpolitics.domain.engines.PoliticalEngine
import com.arthur.realpolitics.domain.engines.PolicyEngine
import com.arthur.realpolitics.domain.engines.PopulationEngine
import com.arthur.realpolitics.domain.engines.VoterEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var gameLoopJob: Job? = null

    // Motores do Jogo
    private val economyEngine = EconomyEngine()
    private val populationEngine = PopulationEngine()
    private val politicalEngine = PoliticalEngine()
    private val militaryEngine = MilitaryEngine()
    private val policyEngine = PolicyEngine()
    private val voterEngine = VoterEngine()
    private val legislativeEngine = LegislativeEngine()

    init {
        initializeGame()
    }

    private fun initializeGame() {
        val initialState = DataInitializer.createInitialState()
        _uiState.value = initialState
        startGameLoop()
    }

    private fun startGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            while (true) {
                delay(3000) // Pausa de 3 segundos para cada "mês"
                advanceMonth()
            }
        }
    }

    private fun advanceMonth() {
        _uiState.update { currentState ->
            val currentCountry = currentState.country.copy()

            val (updatedPolicies, remainingLaws) = processLaws(currentState.activeLaws, currentState.policies, currentCountry)

            economyEngine.tick(currentCountry)
            populationEngine.tick(currentCountry)
            politicalEngine.tick(currentCountry)
            militaryEngine.tick(currentCountry)
            policyEngine.tick(currentCountry, updatedPolicies)
            voterEngine.tick(currentCountry, emptyList(), updatedPolicies)
            legislativeEngine.tick(currentCountry, remainingLaws)

            currentState.copy(
                country = currentCountry,
                policies = updatedPolicies,
                activeLaws = remainingLaws,
                gameDate = currentState.gameDate.plusMonths(1)
            )
        }
    }

    fun proposeLaw(policy: Policy, newLevelValue: Int) {
        if (newLevelValue < 0 || newLevelValue >= PolicyLevel.values().size) return

        _uiState.update { currentState ->
            if (currentState.activeLaws.any { it.policyId == policy.id }) {
                return@update currentState
            }

            val newLaw = Law(
                name = "Lei de ${policy.name}",
                description = "Altera o nível da política '${policy.name}' de '${policy.currentLevel.displayName}' para '${PolicyLevel.fromValue(newLevelValue)?.displayName}'.",
                policyId = policy.id,
                newLevelValue = newLevelValue,
                effects = emptyList(),
                requiredSupport = 50.1
            )

            currentState.copy(activeLaws = currentState.activeLaws + newLaw)
        }
    }

    private fun processLaws(laws: List<Law>, policies: List<Policy>, country: Country): Pair<List<Policy>, List<Law>> {
        if (laws.isEmpty()) return Pair(policies, laws)

        val remainingLaws = laws.toMutableList()
        val updatedPolicies = policies.toMutableList()

        laws.forEach { law ->
            val approved = legislativeEngine.voteOnLaw(law, country)

            if (approved) {
                val policyIndex = updatedPolicies.indexOfFirst { it.id == law.policyId }
                if (policyIndex != -1) {
                    val oldPolicy = updatedPolicies[policyIndex]
                    val newPolicyLevel = PolicyLevel.fromValue(law.newLevelValue)

                    if (newPolicyLevel != null) {
                        updatedPolicies[policyIndex] = oldPolicy.copy(currentLevel = newPolicyLevel)
                    }
                }
            }
            remainingLaws.remove(law)
        }

        return Pair(updatedPolicies, remainingLaws)
    }

    fun onTabSelected(tab: GameTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }
}
