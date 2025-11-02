package com.example.myfinance.ui.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfinance.data.repository.FinanceRepository
import com.example.myfinance.data.model.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AddTransactionViewModel(private val repository: FinanceRepository) : ViewModel() {
    private val _categories = MutableStateFlow<List<String>>(emptyList())
    val categories: StateFlow<List<String>> = _categories
    fun loadCategories(type: String) {
        viewModelScope.launch {
            val categoryList = repository.getCategoriesByType(type).map { it.name }
            _categories.value = categoryList
        }
    }
    fun saveTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.insertTransaction(transaction)
        }
    }
}