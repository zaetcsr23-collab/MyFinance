package com.example.myfinance.data.repository

import com.example.myfinance.data.model.Category
import com.example.myfinance.data.model.Transaction
import com.example.myfinance.data.model.CategoryStat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FinanceRepository {

    private val transactions = mutableListOf<Transaction>()
    private val _transactionsFlow = MutableStateFlow(emptyList<Transaction>())

    private val categories = listOf(
        Category(1, "Зарплата", "income"),
        Category(2, "Стипендия", "income"),
        Category(3, "Прочее", "income"),
        Category(4, "Еда", "expense"),
        Category(5, "Транспорт", "expense"),
        Category(6, "Развлечения", "expense"),
        Category(7, "Оплата жилья", "expense"),
        Category(8, "Связь", "expense"),
        Category(9, "Здоровье", "expense"),
        Category(10, "Кредит", "expense")
    )

    init {
        _transactionsFlow.value = transactions.toList()
    }

    fun getAllTransactions(): Flow<List<Transaction>> = _transactionsFlow

    suspend fun insertTransaction(transaction: Transaction) {
        transactions.add(transaction)
        _transactionsFlow.value = transactions.toList()
    }

    suspend fun deleteTransaction(transaction: Transaction) {
        transactions.remove(transaction)
        _transactionsFlow.value = transactions.toList()
    }

    fun getCategoriesByType(type: String): List<Category> {
        return categories.filter { it.type == type }
    }

    fun getBalance(): Flow<Double> = _transactionsFlow.map { transactions ->
        val income = transactions.filter { it.type == "income" }.sumOf { it.amount }
        val expense = transactions.filter { it.type == "expense" }.sumOf { it.amount }
        income - expense
    }

    suspend fun getIncomeForPeriod(startTime: Long, endTime: Long): Double {
        return transactions
            .filter { it.type == "income" && it.date.time in startTime..endTime }
            .sumOf { it.amount }
    }

    suspend fun getExpenseForPeriod(startTime: Long, endTime: Long): Double {
        return transactions
            .filter { it.type == "expense" && it.date.time in startTime..endTime }
            .sumOf { it.amount }
    }

    suspend fun getCategoryStatsForPeriod(startTime: Long, endTime: Long): List<CategoryStat> {
        val expenses = transactions
            .filter { it.type == "expense" && it.date.time in startTime..endTime }

        val totalExpense = expenses.sumOf { it.amount }

        return expenses
            .groupBy { it.category }
            .map { (category, categoryTransactions) ->
                val amount = categoryTransactions.sumOf { it.amount }
                val percentage = if (totalExpense > 0) (amount * 100 / totalExpense).toInt() else 0
                CategoryStat(category, amount.toLong(), percentage)
            }
    }
}