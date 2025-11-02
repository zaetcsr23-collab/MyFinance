package com.example.myfinance.ui.statistics

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myfinance.R
import com.example.myfinance.data.model.CategoryStat

class CategoriesAdapter(
    private var categories: List<CategoryStat>
) : RecyclerView.Adapter<CategoriesAdapter.CategoryViewHolder>() {

    inner class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val categoryName: TextView = itemView.findViewById(R.id.categoryName)
        val categoryAmount: TextView = itemView.findViewById(R.id.categoryAmount)
        val categoryPercentage: TextView = itemView.findViewById(R.id.categoryPercentage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category_stat, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = categories[position]

        holder.categoryName.text = category.name
        holder.categoryAmount.text = "${category.amount} ₽"
        holder.categoryPercentage.text = "${category.percentage}%"
    }

    override fun getItemCount(): Int = categories.size

    fun updateData(newCategories: List<CategoryStat>) {
        categories = newCategories
        notifyDataSetChanged()
    }
}