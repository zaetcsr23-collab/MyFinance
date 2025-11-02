package com.example.myfinance.ui.add

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.*
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.myfinance.R
import com.example.myfinance.data.MyFinanceApplication
import com.example.myfinance.data.ViewModelFactory
import com.example.myfinance.data.model.Transaction
import kotlinx.coroutines.launch
import java.util.*

class AddTransactionActivity : AppCompatActivity() {
    private lateinit var amountEditText: EditText
    private lateinit var categorySpinner: Spinner
    private lateinit var commentEditText: EditText
    private lateinit var typeRadioGroup: RadioGroup
    private lateinit var incomeRadio: RadioButton
    private lateinit var expenseRadio: RadioButton
    private lateinit var saveButton: Button
    private lateinit var cancelButton: Button
    private val viewModel: AddTransactionViewModel by viewModels {
        ViewModelFactory((application as MyFinanceApplication).repository)
    }
    private var selectedType = "expense"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_transaction)
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        initViews()
        setupClickListeners()
        observeData()
    }
    private fun initViews() {
        amountEditText = findViewById(R.id.amountEditText)
        categorySpinner = findViewById(R.id.categorySpinner)
        commentEditText = findViewById(R.id.commentEditText)
        typeRadioGroup = findViewById(R.id.typeRadioGroup)
        incomeRadio = findViewById(R.id.incomeRadio)
        expenseRadio = findViewById(R.id.expenseRadio)
        saveButton = findViewById(R.id.saveButton)
        cancelButton = findViewById(R.id.cancelButton)
        expenseRadio.isChecked = true
    }
    private fun setupClickListeners() {
        typeRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.incomeRadio -> {
                    selectedType = "income"
                    loadCategories()
                }
                R.id.expenseRadio -> {
                    selectedType = "expense"
                    loadCategories()
                }
            }
        }
        saveButton.setOnClickListener {
            saveTransaction()
        }
        cancelButton.setOnClickListener {
            finish()
        }
    }
    private fun observeData() {
        lifecycleScope.launch {
            viewModel.categories.collect { categories ->
                val categoryNames = categories
                val adapter = ArrayAdapter(
                    this@AddTransactionActivity,
                    android.R.layout.simple_spinner_item,
                    categoryNames
                )
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                categorySpinner.adapter = adapter
            }
        }
        loadCategories()
    }
    private fun loadCategories() {
        viewModel.loadCategories(selectedType)
    }

    private fun saveTransaction() {
        val amountText = amountEditText.text.toString()
        if (amountText.isEmpty()) {
            Toast.makeText(this, "Введите сумму", Toast.LENGTH_SHORT).show()
            return
        }
        val amount = amountText.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            Toast.makeText(this, "Введите корректную сумму", Toast.LENGTH_SHORT).show()
            return
        }
        val selectedCategory = categorySpinner.selectedItem?.toString() ?: ""
        if (selectedCategory.isEmpty()) {
            Toast.makeText(this, "Выберите категорию", Toast.LENGTH_SHORT).show()
            return
        }
        val comment = commentEditText.text.toString()

        val transaction = Transaction(
            type = selectedType,
            category = selectedCategory,
            amount = amount,
            date = Date(),
            comment = comment
        )
        viewModel.saveTransaction(transaction)
        finish()
    }
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
    companion object {
        fun newIntent(context: android.content.Context): android.content.Intent {
            return android.content.Intent(context, AddTransactionActivity::class.java)
        }
    }
}