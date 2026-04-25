package com.barakaplaza.rentmanager.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.barakaplaza.rentmanager.R
import com.barakaplaza.rentmanager.utils.ReceiptGenerator

class ReceiptViewActivity : AppCompatActivity() {

    private lateinit var tvReceiptContent: TextView
    private lateinit var tvReceiptTitle: TextView
    private lateinit var btnShare: Button
    private lateinit var btnDone: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_receipt_view)

        tvReceiptContent = findViewById(R.id.tvReceiptContent)
        tvReceiptTitle = findViewById(R.id.tvReceiptTitle)
        btnShare = findViewById(R.id.btnShare)
        btnDone = findViewById(R.id.btnDone)

        val receiptPath = intent.getStringExtra("receipt_path")
        val tenantName = intent.getStringExtra("tenant_name") ?: ""
        val amount = intent.getDoubleExtra("amount", 0.0)
        val reference = intent.getStringExtra("reference") ?: ""

        tvReceiptTitle.text = "Receipt - $reference"

        tvReceiptContent.text = receiptPath?.let { ReceiptGenerator.readReceipt(it) }
            ?: "Receipt generated successfully!\n\n" +
            "Tenant: $tenantName\n" +
            "Amount: KSh ${String.format("%,.0f", amount)}\n" +
            "Reference: $reference"

        btnShare.setOnClickListener { shareReceipt(tenantName, amount, reference) }
        btnDone.setOnClickListener {
            startActivity(Intent(this, LandlordDashboardActivity::class.java))
            finishAffinity()
        }
    }

    private fun shareReceipt(tenant: String, amount: Double, ref: String) {
        val shareText = "BARAKA PLAZA Payment Receipt\n" +
                "Tenant: $tenant\n" +
                "Amount: KSh ${String.format("%,.0f", amount)}\n" +
                "Reference: $ref\n" +
                "Thank you!"
        startActivity(Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }, "Share Receipt"))
    }
}
