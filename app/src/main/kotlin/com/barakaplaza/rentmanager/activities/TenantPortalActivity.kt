package com.barakaplaza.rentmanager.activities

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.barakaplaza.rentmanager.R
import com.barakaplaza.rentmanager.adapters.PaymentAdapter
import com.barakaplaza.rentmanager.database.DatabaseHelper

class TenantPortalActivity : AppCompatActivity() {

    private lateinit var etPhone: EditText
    private lateinit var btnLookup: Button
    private lateinit var layoutTenantInfo: LinearLayout
    private lateinit var tvTenantName: TextView
    private lateinit var tvHouseNo: TextView
    private lateinit var tvRentAmount: TextView
    private lateinit var tvPaybill: TextView
    private lateinit var tvMpesaNo: TextView
    private lateinit var tvAccountNo: TextView
    private lateinit var tvPaymentCount: TextView
    private lateinit var recyclerPayments: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tenant_portal)

        etPhone = findViewById(R.id.etPhone)
        btnLookup = findViewById(R.id.btnLookup)
        layoutTenantInfo = findViewById(R.id.layoutTenantInfo)
        tvTenantName = findViewById(R.id.tvTenantName)
        tvHouseNo = findViewById(R.id.tvHouseNo)
        tvRentAmount = findViewById(R.id.tvRentAmount)
        tvPaybill = findViewById(R.id.tvPaybill)
        tvMpesaNo = findViewById(R.id.tvMpesaNo)
        tvAccountNo = findViewById(R.id.tvAccountNo)
        tvPaymentCount = findViewById(R.id.tvPaymentCount)
        recyclerPayments = findViewById(R.id.recyclerPayments)
        recyclerPayments.layoutManager = LinearLayoutManager(this)
        layoutTenantInfo.visibility = View.GONE

        btnLookup.setOnClickListener { lookupTenant() }
    }

    private fun lookupTenant() {
        val phone = etPhone.text.toString().trim()
        if (phone.isEmpty()) { etPhone.error = "Enter your phone number"; return }

        val db = DatabaseHelper.getInstance(this)
        val tenant = db.getTenantByPhone(phone)

        if (tenant == null) {
            Toast.makeText(this, "No tenant found with this phone number", Toast.LENGTH_SHORT).show()
            layoutTenantInfo.visibility = View.GONE
            return
        }

        val house = db.getHouseByNumber(tenant.houseNumber)
        val landlord = db.getLandlordInfo()
        val payments = db.getPaymentsByTenant(tenant.id)

        tvTenantName.text = "Welcome, ${tenant.name}!"
        tvHouseNo.text = "House: ${tenant.houseNumber}"
        tvRentAmount.text = "Monthly Rent: KSh ${house?.let { String.format("%,.0f", it.monthlyRent) } ?: "N/A"}"
        tvPaybill.text = "Paybill: ${landlord.getAsString(DatabaseHelper.COL_LANDLORD_PAYBILL)}"
        tvAccountNo.text = "Account: ${landlord.getAsString(DatabaseHelper.COL_LANDLORD_ACCOUNT)}"
        tvMpesaNo.text = "M-Pesa No: ${landlord.getAsString(DatabaseHelper.COL_LANDLORD_MPESA)}"
        tvPaymentCount.text = "Payment Records: ${payments.size}"

        recyclerPayments.adapter = PaymentAdapter(payments) { payment ->
            AlertDialog.Builder(this)
                .setTitle("Payment Details")
                .setMessage("Amount: ${payment.amountDisplay}\n" +
                        "Date: ${payment.paymentDate}\n" +
                        "Method: ${payment.paymentMethod}\n" +
                        "Ref: ${payment.referenceNumber}\n" +
                        "Status: ${payment.status}")
                .setPositiveButton("OK", null)
                .show()
        }
        layoutTenantInfo.visibility = View.VISIBLE
    }
}
