package com.example.carnet.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert
    suspend fun insert(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC, id DESC LIMIT 20")
    fun observeLatest(): Flow<List<TransactionEntity>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE type = 'ENTREE'")
    fun observeTotalIncome(): Flow<Long>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE type = 'DEPENSE'")
    fun observeTotalExpense(): Flow<Long>

    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun count(): Int
}