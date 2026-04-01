package com.example.androidtabposapp

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

/**
 * RecyclerView adapter for the cart item list.
 * Alternates row background for readability on the large tablet display.
 */
class CartAdapter(
    private val items: MutableList<CartItem> = mutableListOf()
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    inner class CartViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvItem: TextView = view.findViewById(R.id.tvRowItem)
        val tvQty: TextView = view.findViewById(R.id.tvRowQty)
        val tvPrice: TextView = view.findViewById(R.id.tvRowPrice)
        val tvTotal: TextView = view.findViewById(R.id.tvRowTotal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart_row, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = items[position]
        holder.tvItem.text = item.name
        holder.tvQty.text = item.quantity.toString()
        holder.tvPrice.text = String.format(Locale.US, "$%.2f", item.unitPrice)
        holder.tvTotal.text = String.format(Locale.US, "$%.2f", item.lineTotal)

        // Alternate row colour
        if (position % 2 == 1) {
            holder.itemView.setBackgroundColor(Color.parseColor("#F1F8E9"))
        } else {
            holder.itemView.setBackgroundColor(Color.TRANSPARENT)
        }
    }

    override fun getItemCount(): Int = items.size

    /** Add a new item and refresh the list. */
    @SuppressLint("NotifyDataSetChanged")
    fun addItem(item: CartItem) {
        items.add(item)
        notifyDataSetChanged()
    }

    /** Remove the last item (void). Returns removed item or null. */
    fun removeLastItem(): CartItem? {
        if (items.isEmpty()) return null
        val removed = items.removeAt(items.lastIndex)
        notifyItemRemoved(items.size)
        return removed
    }

    /** Clear all items (new transaction). */
    @SuppressLint("NotifyDataSetChanged")
    fun clearAll() {
        items.clear()
        notifyDataSetChanged()
    }

    /** Calculate subtotal across all items. */
    fun subtotal(): Double = items.sumOf { it.lineTotal }
}
