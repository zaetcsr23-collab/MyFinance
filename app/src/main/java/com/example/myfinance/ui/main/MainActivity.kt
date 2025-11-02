package com.example.myfinance.ui.main

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myfinance.R
import com.example.myfinance.data.MyFinanceApplication
import com.example.myfinance.data.ViewModelFactory
import com.example.myfinance.data.model.Transaction
import com.example.myfinance.databinding.ActivityMainBinding
import com.example.myfinance.ui.add.AddTransactionActivity
import com.example.myfinance.ui.statistics.StatisticsActivity
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels {
        ViewModelFactory((application as MyFinanceApplication).repository)
    }
    private lateinit var adapter: TransactionAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        setupRecyclerView()
        setupClickListeners()
        observeData()
    }
    private fun setupRecyclerView() {
        adapter = TransactionAdapter(emptyList()) { transaction ->
            showDeleteConfirmationDialog(transaction)
        }
        binding.transactionsRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.transactionsRecyclerView.adapter = adapter
    }
    private fun setupClickListeners() {
        binding.fabAdd.setOnClickListener {
            startActivity(AddTransactionActivity.newIntent(this))
        }
    }
    private fun observeData() {
        lifecycleScope.launch {
            viewModel.transactions.collect { transactions ->
                adapter.updateData(transactions)
            }
        }
        lifecycleScope.launch {
            viewModel.balance.collect { balance ->
                binding.balanceText.text = String.format("%.2f ₽", balance)
            }
        }
    }
    private fun showDeleteConfirmationDialog(transaction: Transaction) {
        AlertDialog.Builder(this)
            .setTitle("Удаление операции")
            .setMessage("Вы уверены, что хотите удалить эту операцию?")
            .setPositiveButton("Удалить") { _, _ ->
                viewModel.deleteTransaction(transaction)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_statistics -> {
                startActivity(StatisticsActivity.newIntent(this))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}