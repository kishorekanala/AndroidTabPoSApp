package com.example.androidtabposapp

/**
 * Simple data class representing a single item in the POS cart.
 * Used only for UI display – no persistence or business logic.
 */
data class CartItem(
    val name: String,
    val quantity: Int,
    val unitPrice: Double,
    val discount: Double = 0.0   // percentage 0-100
) {
    /** Line total after discount. */
    val lineTotal: Double
        get() {
            val gross = quantity * unitPrice
            return gross - (gross * discount / 100.0)
        }
}
