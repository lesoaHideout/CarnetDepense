package com.example.carnet.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val dao: TransactionDao
) {
    val latestTransactions: Flow<List<TransactionEntity>> = dao.observeLatest()
    val totalIncome: Flow<Long> = dao.observeTotalIncome()
    val totalExpense: Flow<Long> = dao.observeTotalExpense()

    suspend fun add(transaction: TransactionEntity) = dao.insert(transaction)

    suspend fun count(): Int = dao.count()
}