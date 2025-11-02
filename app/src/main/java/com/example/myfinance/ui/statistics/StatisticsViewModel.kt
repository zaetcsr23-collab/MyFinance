package com.example.myfinance.ui.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfinance.data.repository.FinanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.*

class StatisticsViewModel(private val repository: FinanceRepository) : ViewModel() {
    private val _statistics = MutableStateFlow(StatisticsData())
    val statistics: StateFlow<StatisticsData> = _statistics

    fun loadStatistics(period: String) {
        viewModelScope.launch {
            val calendar = Calendar.getInstance()
            val endTime = calendar.timeInMillis

            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)

            val startTime = when (period) {
                "week" -> {
                    calendar.add(Calendar.DAY_OF_YEAR, -7)
                    calendar.timeInMillis
                }
                "month" -> {
                    calendar.add(Calendar.MONTH, -1)
                    calendar.timeInMillis
                }
                "year" -> {
                    calendar.add(Calendar.YEAR, -1)
                    calendar.timeInMillis
                }
                else -> calendar.timeInMillis
            }

            val income = repository.getIncomeForPeriod(startTime, endTime)
            val expense = repository.getExpenseForPeriod(startTime, endTime)
            val categories = repository.getCategoryStatsForPeriod(startTime, endTime)

            _statistics.value = StatisticsData(
                income = income,
                expense = expense,
                balance = income - expense,
                categories = categories
            )
        }
    }
}