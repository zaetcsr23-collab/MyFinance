package com.example.myfinance.data.model

data class CategoryStat(
    val category: String,
    val amount: Long,
    val percentage: Int = 0
)
{
    val name: String
        get() = category
}