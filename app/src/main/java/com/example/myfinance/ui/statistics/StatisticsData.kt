package com.example.myfinance.ui.statistics

import com.example.myfinance.data.model.CategoryStat

data class StatisticsData(
    val income: Double = 0.0,
    val expense: Double = 0.0,
    val balance: Double = 0.0,
    val categories: List<CategoryStat> = emptyList()
)