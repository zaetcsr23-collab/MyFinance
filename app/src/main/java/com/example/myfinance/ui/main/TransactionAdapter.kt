package com.example.myfinance.ui.main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.myfinance.R
import com.example.myfinance.data.model.Transaction
import java.text.SimpleDateFormat
import java.util.Locale

class TransactionAdapter(
    private var transactions: List<Transaction>,
    private val onLongClick: (Transaction) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val categoryText: TextView = itemView.findViewById(R.id.categoryText)
        val commentText: TextView = itemView.findViewById(R.id.commentText)
        val dateText: TextView = itemView.findViewById(R.id.dateText)
        val amountText: TextView = itemView.findViewById(R.id.amountText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val transaction = transactions[position]

        holder.categoryText.text = transaction.category
        holder.commentText.text = transaction.comment
        holder.dateText.text = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
            .format(transaction.date)

        val amountText = when (transaction.type) {
            "income" -> "+${transaction.amount} ₽"
            "expense" -> "-${transaction.amount} ₽"
            else -> "${transaction.amount} ₽"
        }

        holder.amountText.text = amountText

        val colorRes = when (transaction.type) {
            "income" -> R.color.green
            "expense" -> R.color.red
            else -> R.color.black
        }
        holder.amountText.setTextColor(ContextCompat.getColor(holder.itemView.context, colorRes))

        holder.itemView.setOnLongClickListener {
            onLongClick(transaction)
            true
        }
    }

    override fun getItemCount() = transactions.size

    fun updateData(newTransactions: List<Transaction>) {
        transactions = newTransactions
        notifyDataSetChanged()
    }
}