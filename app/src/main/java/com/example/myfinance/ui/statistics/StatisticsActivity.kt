package com.example.myfinance.ui.statistics

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myfinance.R
import com.example.myfinance.data.MyFinanceApplication
import com.example.myfinance.data.ViewModelFactory
import com.example.myfinance.databinding.ActivityStatisticsBinding
import kotlinx.coroutines.launch

class StatisticsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityStatisticsBinding
    private val viewModel: StatisticsViewModel by viewModels {
        ViewModelFactory((application as MyFinanceApplication).repository)
    }
    private lateinit var adapter: CategoriesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStatisticsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        setupRecyclerView()
        setupClickListeners()
        observeData()
        viewModel.loadStatistics("month")
        updatePeriodButtons(binding.monthButton)
    }

    private fun setupRecyclerView() {
        adapter = CategoriesAdapter(emptyList())
        binding.categoriesRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.categoriesRecyclerView.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.weekButton.setOnClickListener {
            updatePeriodButtons(binding.weekButton)
            viewModel.loadStatistics("week")
        }
        binding.monthButton.setOnClickListener {
            updatePeriodButtons(binding.monthButton)
            viewModel.loadStatistics("month")
        }
        binding.yearButton.setOnClickListener {
            updatePeriodButtons(binding.yearButton)
            viewModel.loadStatistics("year")
        }
    }

    private fun updatePeriodButtons(selectedButton: Button) {
        val buttons = listOf(binding.weekButton, binding.monthButton, binding.yearButton)
        buttons.forEach { button ->
            if (button == selectedButton) {
                button.backgroundTintList = ContextCompat.getColorStateList(this, R.color.white)
                button.setTextColor(ContextCompat.getColor(this, R.color.black))
            } else {
                button.backgroundTintList = ContextCompat.getColorStateList(this, R.color.pink_background)
                button.setTextColor(ContextCompat.getColor(this, R.color.black))
            }
        }
    }

    private fun observeData() {
        lifecycleScope.launch {
            viewModel.statistics.collect { statistics ->
                binding.incomeValue.text = String.format("%.2f ₽", statistics.income)
                binding.expenseValue.text = String.format("%.2f ₽", statistics.expense)
                binding.balanceValue.text = String.format("%.2f ₽", statistics.balance)

                val balanceColor = when {
                    statistics.balance > 0 -> R.color.green
                    statistics.balance < 0 -> R.color.red
                    else -> R.color.black
                }
                binding.balanceValue.setTextColor(ContextCompat.getColor(this@StatisticsActivity, balanceColor))

                adapter.updateData(statistics.categories)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        fun newIntent(context: android.content.Context): android.content.Intent {
            return android.content.Intent(context, StatisticsActivity::class.java)
        }
    }
}