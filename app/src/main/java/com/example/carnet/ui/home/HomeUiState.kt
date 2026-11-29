package com.example.carnet.ui.home

import com.example.carnet.data.TransactionEntity

data class HomeUiState(
    val balance: Long = 0,
    val totalIncome: Long = 0,
    val totalExpense: Long = 0,
    val transactions: List<TransactionEntity> = emptyList()
)