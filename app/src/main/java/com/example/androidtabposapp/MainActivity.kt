package com.example.androidtabposapp

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Main POS terminal Activity.
 *
 * All button handlers are **stubs** that:
 *   1. Print a message to the on-screen Event Log panel.
 *   2. Print a message to Logcat (tag POS_UI).
 *   3. Show a Toast.
 *
 * Designed for a 10.05″ tablet at 2560×1600 (landscape).
 */
class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "POS_UI"
        private const val TAX_RATE = 0.08          // 8 %
    }

    // ── Views ────────────────────────────────────────────
    private lateinit var tvDateTime: TextView
    private lateinit var etItemName: TextInputEditText
    private lateinit var etQuantity: TextInputEditText
    private lateinit var etPrice: TextInputEditText
    private lateinit var etDiscount: TextInputEditText
    private lateinit var etAmountTendered: TextInputEditText

    private lateinit var tvSubtotal: TextView
    private lateinit var tvTax: TextView
    private lateinit var tvTotal: TextView
    private lateinit var tvChange: TextView
    private lateinit var tvLog: TextView
    private lateinit var svLog: ScrollView
    private lateinit var tvCartEmpty: TextView

    private lateinit var rvCartItems: RecyclerView
    private lateinit var cartAdapter: CartAdapter

    // ── Lifecycle ────────────────────────────────────────
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bindViews()
        setupRecyclerView()
        setupButtonListeners()
        setupTextWatchers()
        updateDateTime()
    }

    // ── View binding ─────────────────────────────────────
    private fun bindViews() {
        tvDateTime       = findViewById(R.id.tvDateTime)
        etItemName       = findViewById(R.id.etItemName)
        etQuantity       = findViewById(R.id.etQuantity)
        etPrice          = findViewById(R.id.etPrice)
        etDiscount       = findViewById(R.id.etDiscount)
        etAmountTendered = findViewById(R.id.etAmountTendered)

        tvSubtotal  = findViewById(R.id.tvSubtotal)
        tvTax       = findViewById(R.id.tvTax)
        tvTotal     = findViewById(R.id.tvTotal)
        tvChange    = findViewById(R.id.tvChange)
        tvLog       = findViewById(R.id.tvLog)
        svLog       = findViewById(R.id.svLog)
        tvCartEmpty = findViewById(R.id.tvCartEmpty)
    }

    // ── RecyclerView ─────────────────────────────────────
    private fun setupRecyclerView() {
        rvCartItems = findViewById(R.id.rvCartItems)
        cartAdapter = CartAdapter()
        rvCartItems.layoutManager = LinearLayoutManager(this)
        rvCartItems.adapter = cartAdapter
        refreshCartVisibility()
    }

    // ── Button click stubs ───────────────────────────────
    private fun setupButtonListeners() {
        findViewById<MaterialButton>(R.id.btnAddItem).setOnClickListener       { onAddItem() }
        findViewById<MaterialButton>(R.id.btnClearFields).setOnClickListener    { onClearFields() }
        findViewById<MaterialButton>(R.id.btnVoidLast).setOnClickListener       { onVoidLastItem() }
        findViewById<MaterialButton>(R.id.btnPayCash).setOnClickListener        { onPayCash() }
        findViewById<MaterialButton>(R.id.btnPayCard).setOnClickListener        { onPayCard() }
        findViewById<MaterialButton>(R.id.btnPrintReceipt).setOnClickListener   { onPrintReceipt() }
        findViewById<MaterialButton>(R.id.btnNewTransaction).setOnClickListener { onNewTransaction() }
        findViewById<MaterialButton>(R.id.btnCancel).setOnClickListener         { onCancel() }
    }

    // ── TextWatchers for live logging ────────────────────
    private fun setupTextWatchers() {
        addLogWatcher(etItemName, "ItemName")
        addLogWatcher(etQuantity, "Quantity")
        addLogWatcher(etPrice, "Price")
        addLogWatcher(etDiscount, "Discount")
        addLogWatcher(etAmountTendered, "AmountTendered")
    }

    private fun addLogWatcher(editText: TextInputEditText, fieldLabel: String) {
        editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val value = s?.toString().orEmpty()
                Log.d(TAG, "TextChanged [$fieldLabel]: $value")
            }
        })
    }

    // ────────────────── STUB HANDLERS ────────────────────

    /** Add item to cart (stub – reads fields, adds row, refreshes totals). */
    private fun onAddItem() {
        val name     = etItemName.text.toString().trim()
        val qty      = etQuantity.text.toString().trim().toIntOrNull() ?: 0
        val price    = etPrice.text.toString().trim().toDoubleOrNull() ?: 0.0
        val discount = etDiscount.text.toString().trim().toDoubleOrNull() ?: 0.0

        if (name.isEmpty() || qty <= 0 || price <= 0.0) {
            toast("Please fill Item name, Quantity and Price")
            return
        }

        val item = CartItem(name, qty, price, discount)
        cartAdapter.addItem(item)
        refreshTotals()
        refreshCartVisibility()

        val msg = "ADD ITEM → $name  qty=$qty  price=$${"%.2f".format(price)}  disc=${discount}%  lineTotal=$${"%.2f".format(item.lineTotal)}"
        appendLog(msg)
        toast("Added: $name")
    }

    /** Clear all entry fields. */
    private fun onClearFields() {
        etItemName.text?.clear()
        etQuantity.text?.clear()
        etPrice.text?.clear()
        etDiscount.text?.clear()
        etAmountTendered.text?.clear()
        appendLog("CLEAR FIELDS tapped – all inputs cleared")
        toast("Fields cleared")
    }

    /** Void (remove) the last cart item. */
    private fun onVoidLastItem() {
        val removed = cartAdapter.removeLastItem()
        if (removed != null) {
            refreshTotals()
            refreshCartVisibility()
            appendLog("VOID LAST ITEM → removed '${removed.name}'")
            toast("Voided: ${removed.name}")
        } else {
            appendLog("VOID LAST ITEM → cart already empty")
            toast("Cart is empty")
        }
    }

    /** Stub: Pay with cash. */
    private fun onPayCash() {
        val tendered = etAmountTendered.text.toString().trim().toDoubleOrNull() ?: 0.0
        val total = computeTotal()
        val change = tendered - total
        tvChange.text = String.format(Locale.US, "$%.2f", if (change > 0) change else 0.0)
        appendLog("PAY CASH tapped → tendered=$${"%.2f".format(tendered)}  total=$${"%.2f".format(total)}  change=$${"%.2f".format(change)}")
        toast("Cash payment stub – change $${"%.2f".format(change)}")
    }

    /** Stub: Pay with card. */
    private fun onPayCard() {
        val total = computeTotal()
        appendLog("PAY CARD tapped → total=$${"%.2f".format(total)}  (card reader stub)")
        toast("Card payment stub")
    }

    /** Stub: Print receipt. */
    private fun onPrintReceipt() {
        appendLog("PRINT RECEIPT tapped → sending to printer (stub)")
        toast("Print receipt stub")
    }

    /** Stub: Start a new transaction – clears cart & totals. */
    private fun onNewTransaction() {
        cartAdapter.clearAll()
        refreshTotals()
        refreshCartVisibility()
        etAmountTendered.text?.clear()
        tvChange.text = "$0.00"
        appendLog("NEW TRANSACTION → cart cleared, totals reset")
        toast("New transaction started")
    }

    /** Stub: Cancel current transaction. */
    private fun onCancel() {
        cartAdapter.clearAll()
        refreshTotals()
        refreshCartVisibility()
        onClearFields()
        tvChange.text = "$0.00"
        appendLog("CANCEL tapped → transaction cancelled, everything reset")
        toast("Transaction cancelled")
    }

    // ────────────────── HELPERS ──────────────────────────

    private fun computeTotal(): Double {
        val sub = cartAdapter.subtotal()
        return sub + (sub * TAX_RATE)
    }

    private fun refreshTotals() {
        val sub = cartAdapter.subtotal()
        val tax = sub * TAX_RATE
        val total = sub + tax
        tvSubtotal.text = String.format(Locale.US, "$%.2f", sub)
        tvTax.text      = String.format(Locale.US, "$%.2f", tax)
        tvTotal.text    = String.format(Locale.US, "$%.2f", total)
    }

    private fun refreshCartVisibility() {
        val empty = cartAdapter.itemCount == 0
        tvCartEmpty.visibility = if (empty) android.view.View.VISIBLE else android.view.View.GONE
        rvCartItems.visibility = if (empty) android.view.View.GONE else android.view.View.VISIBLE
    }

    private fun updateDateTime() {
        val sdf = SimpleDateFormat("dd MMM yyyy  hh:mm a", Locale.US)
        tvDateTime.text = sdf.format(Date())
    }

    /** Append a timestamped line to the on-screen Event Log and Logcat. */
    private fun appendLog(message: String) {
        val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val line = "[$ts] $message"
        Log.d(TAG, line)

        tvLog.apply {
            val current = text.toString()
            text = if (current == getString(R.string.log_placeholder)) line
            else "$current\n$line"
        }
        // Auto-scroll to bottom
        svLog.post { svLog.fullScroll(ScrollView.FOCUS_DOWN) }
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
