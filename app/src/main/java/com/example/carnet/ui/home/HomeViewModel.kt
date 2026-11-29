package com.example.carnet.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carnet.data.TransactionEntity
import com.example.carnet.data.TransactionRepository
import com.example.carnet.data.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {

    // Combine les 3 flux de Room en un seul état.
    // Le solde est calculé ICI (exigence du sujet : calculs dans le ViewModel).
    val uiState: StateFlow<HomeUiState> = combine(
        repository.latestTransactions,
        repository.totalIncome,
        repository.totalExpense
    ) { transactions, income, expense ->
        HomeUiState(
            balance = income - expense,
            totalIncome = income,
            totalExpense = expense,
            transactions = transactions
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    init {
        if (SEED_TEST_DATA) seedTestData()
    }

    // TEMPORAIRE : à supprimer au jour 5.
    private fun seedTestData() {
        viewModelScope.launch {
            if (repository.count() > 0) return@launch
            val now = System.currentTimeMillis()
            fun hoursAgo(hours: Long) = now - hours * 3_600_000L

            listOf(
                TransactionEntity(type = TransactionType.ENTREE, amount = 150_000, label = "Envoi maman", createdAt = hoursAgo(170)),
                TransactionEntity(type = TransactionType.DEPENSE, amount = 25_000, label = "Riz et provisions", createdAt = hoursAgo(150)),
                TransactionEntity(type = TransactionType.DEPENSE, amount = 4_500, label = "Savon et lessive", createdAt = hoursAgo(125)),
                TransactionEntity(type = TransactionType.ENTREE, amount = 40_000, label = "Cours particulier", createdAt = hoursAgo(100)),
                TransactionEntity(type = TransactionType.DEPENSE, amount = 1_500, label = "Photocopies", createdAt = hoursAgo(40)),
                TransactionEntity(type = TransactionType.DEPENSE, amount = 2_000, label = "Crédit téléphone", createdAt = hoursAgo(30)),
                TransactionEntity(type = TransactionType.DEPENSE, amount = 1_200, label = "Taxi-be", createdAt = hoursAgo(8)),
                TransactionEntity(type = TransactionType.DEPENSE, amount = 3_000, label = "Repas cantine", createdAt = hoursAgo(2))
            ).forEach { repository.add(it) }
        }
    }

    private companion object {
        const val SEED_TEST_DATA = true // passe à false pour tester l'écran vide
    }
}