package com.barakaplaza.rentmanager.activities

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.barakaplaza.rentmanager.R
import com.barakaplaza.rentmanager.adapters.PaymentAdapter
import com.barakaplaza.rentmanager.database.DatabaseHelper

class PaymentHistoryActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvTitle: TextView
    private lateinit var tvTotal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment_history)

        recyclerView = findViewById(R.id.recyclerPayments)
        tvTitle = findViewById(R.id.tvTitle)
        tvTotal = findViewById(R.id.tvTotal)
        recyclerView.layoutManager = LinearLayoutManager(this)

        loadPayments(intent.getIntExtra("tenant_id", -1))
    }

    private fun loadPayments(tenantId: Int) {
        val db = DatabaseHelper.getInstance(this)
        val payments = if (tenantId > 0) {
            tvTitle.text = "Payment History"
            db.getPaymentsByTenant(tenantId)
        } else {
            tvTitle.text = "All Payments - BARAKA PLAZA"
            db.getAllPayments()
        }

        val total = payments.sumOf { it.amount }
        tvTotal.text = "Total: KSh ${String.format("%,.0f", total)} | Records: ${payments.size}"

        recyclerView.adapter = PaymentAdapter(payments) { payment ->
            startActivity(Intent(this, ReceiptViewActivity::class.java).apply {
                putExtra("receipt_path", payment.receiptPath)
                putExtra("tenant_name", payment.tenantName)
                putExtra("amount", payment.amount)
                putExtra("reference", payment.referenceNumber)
            })
        }
    }
}
