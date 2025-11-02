package com.example.myfinance.data.model

import java.util.Date

data class Transaction(
    val id: Long = System.currentTimeMillis(),
    val type: String,
    val category: String,
    val amount: Double,
    val date: Date = Date(),
    val comment: String = ""
)