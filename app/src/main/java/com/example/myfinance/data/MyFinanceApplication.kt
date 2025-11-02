package com.example.myfinance.data

import android.app.Application
import com.example.myfinance.data.repository.FinanceRepository

class MyFinanceApplication : Application() {
    val repository by lazy { FinanceRepository() }
}