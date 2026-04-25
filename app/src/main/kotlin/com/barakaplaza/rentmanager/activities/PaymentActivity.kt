package com.barakaplaza.rentmanager.activities

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.barakaplaza.rentmanager.R
import com.barakaplaza.rentmanager.database.DatabaseHelper
import com.barakaplaza.rentmanager.models.Payment
import com.barakaplaza.rentmanager.models.Tenant
import com.barakaplaza.rentmanager.utils.ReceiptGenerator
import com.barakaplaza.rentmanager.utils.SmsUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PaymentActivity : AppCompatActivity() {

    private lateinit var spinnerTenant: Spinner
    private lateinit var tvHouseNo: TextView
    private lateinit var tvRentDue: TextView
    private lateinit var tvLandlordMpesa: TextView
    private lateinit var tvPaybillNo: TextView
    private lateinit var tvAccountNo: TextView
    private lateinit var etAmount: EditText
    private lateinit var etMpesaCode: EditText
    private lateinit var etNotes: EditText
    private lateinit var cardMpesa: CardView
    private lateinit var cardCash: CardView
    private lateinit var cardPaybill: CardView
    private lateinit var btnConfirmPayment: Button
    private lateinit var layoutMpesaDetails: LinearLayout
    private lateinit var layoutPaybillDetails: LinearLayout
    private lateinit var rbMpesa: RadioButton
    private lateinit var rbCash: RadioButton
    private lateinit var rbPaybill: RadioButton

    private val tenants = mutableListOf<Tenant>()
    private var selectedTenant: Tenant? = null
    private var paymentMethod = Payment.METHOD_MPESA
    private var mpesaReceiver: BroadcastReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        initViews()
        loadLandlordPaymentInfo()
        loadTenants()
        setupPaymentMethodToggle()
        setupMpesaReceiver()

        btnConfirmPayment.setOnClickListener { confirmPayment() }
    }

    private fun initViews() {
        spinnerTenant = findViewById(R.id.spinnerTenant)
        tvHouseNo = findViewById(R.id.tvHouseNo)
        tvRentDue = findViewById(R.id.tvRentDue)
        tvLandlordMpesa = findViewById(R.id.tvLandlordMpesa)
        tvPaybillNo = findViewById(R.id.tvPaybillNo)
        tvAccountNo = findViewById(R.id.tvAccountNo)
        etAmount = findViewById(R.id.etAmount)
        etMpesaCode = findViewById(R.id.etMpesaCode)
        etNotes = findViewById(R.id.etNotes)
        cardMpesa = findViewById(R.id.cardMpesa)
        cardCash = findViewById(R.id.cardCash)
        cardPaybill = findViewById(R.id.cardPaybill)
        btnConfirmPayment = findViewById(R.id.btnConfirmPayment)
        layoutMpesaDetails = findViewById(R.id.layoutMpesaDetails)
        layoutPaybillDetails = findViewById(R.id.layoutPaybillDetails)
        rbMpesa = findViewById(R.id.rbMpesa)
        rbCash = findViewById(R.id.rbCash)
        rbPaybill = findViewById(R.id.rbPaybill)
    }

    private fun loadLandlordPaymentInfo() {
        val landlord = DatabaseHelper.getInstance(this).getLandlordInfo()
        tvLandlordMpesa.text = "M-Pesa No: ${landlord.getAsString(DatabaseHelper.COL_LANDLORD_MPESA) ?: "N/A"}"
        tvPaybillNo.text = "Paybill: ${landlord.getAsString(DatabaseHelper.COL_LANDLORD_PAYBILL) ?: "N/A"}"
        tvAccountNo.text = "Account: ${landlord.getAsString(DatabaseHelper.COL_LANDLORD_ACCOUNT) ?: "N/A"}"
    }

    private fun loadTenants() {
        val db = DatabaseHelper.getInstance(this)
        tenants.clear()
        tenants.addAll(db.getAllActiveTenants())

        if (tenants.isEmpty()) {
            Toast.makeText(this, "No active tenants found", Toast.LENGTH_SHORT).show()
            btnConfirmPayment.isEnabled = false
            return
        }

        val tenantNames = tenants.map { "${it.name} - House ${it.houseNumber}" }
        spinnerTenant.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_item, tenantNames).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        spinnerTenant.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                selectedTenant = tenants[position]
                updateTenantDetails()
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        selectedTenant = tenants[0]
        updateTenantDetails()

        // Pre-select tenant if passed via intent
        val intentTenantId = intent.getIntExtra("tenant_id", -1)
        if (intentTenantId > 0) {
            val idx = tenants.indexOfFirst { it.id == intentTenantId }
            if (idx >= 0) spinnerTenant.setSelection(idx)
        }
    }

    private fun updateTenantDetails() {
        val tenant = selectedTenant ?: return
        val house = DatabaseHelper.getInstance(this).getHouseByNumber(tenant.houseNumber)
        tvHouseNo.text = "House: ${tenant.houseNumber}"
        house?.let {
            tvRentDue.text = "Rent Due: KSh ${String.format("%,.0f", it.monthlyRent)}"
            etAmount.setText(it.monthlyRent.toInt().toString())
        }
    }

    private fun setupPaymentMethodToggle() {
        rbMpesa.setOnClickListener { paymentMethod = Payment.METHOD_MPESA; updatePaymentUI() }
        rbCash.setOnClickListener { paymentMethod = Payment.METHOD_CASH; updatePaymentUI() }
        rbPaybill.setOnClickListener { paymentMethod = Payment.METHOD_PAYBILL; updatePaymentUI() }
        updatePaymentUI()
    }

    private fun updatePaymentUI() {
        layoutMpesaDetails.visibility =
            if (paymentMethod == Payment.METHOD_MPESA) View.VISIBLE else View.GONE
        layoutPaybillDetails.visibility =
            if (paymentMethod == Payment.METHOD_PAYBILL) View.VISIBLE else View.GONE

        cardMpesa.setCardBackgroundColor(getColor(
            if (paymentMethod == Payment.METHOD_MPESA) R.color.primary_green else R.color.card_background))
        cardCash.setCardBackgroundColor(getColor(
            if (paymentMethod == Payment.METHOD_CASH) R.color.primary_green else R.color.card_background))
        cardPaybill.setCardBackgroundColor(getColor(
            if (paymentMethod == Payment.METHOD_PAYBILL) R.color.primary_green else R.color.card_background))
    }

    private fun confirmPayment() {
        val tenant = selectedTenant ?: run {
            Toast.makeText(this, "Please select a tenant", Toast.LENGTH_SHORT).show(); return
        }

        val amountStr = etAmount.text.toString().trim()
        if (amountStr.isEmpty()) { etAmount.error = "Enter payment amount"; return }

        val amount = amountStr.toDoubleOrNull() ?: run {
            etAmount.error = "Invalid amount"; return
        }
        if (amount <= 0) { etAmount.error = "Amount must be greater than 0"; return }

        val mpesaCode = etMpesaCode.text.toString().trim()
        if (paymentMethod == Payment.METHOD_MPESA && mpesaCode.isEmpty()) {
            etMpesaCode.error = "M-Pesa code is required"; return
        }

        val house = DatabaseHelper.getInstance(this).getHouseByNumber(tenant.houseNumber)
        val rentDue = house?.monthlyRent ?: 0.0
        val mpesaLine = if (mpesaCode.isNotEmpty()) "M-Pesa Code: $mpesaCode\n" else ""

        AlertDialog.Builder(this)
            .setTitle("Confirm Payment")
            .setMessage("Confirm Payment:\n\n" +
                    "Tenant: ${tenant.name}\n" +
                    "House: ${tenant.houseNumber}\n" +
                    "Amount: KSh ${String.format("%,.0f", amount)}\n" +
                    "Method: $paymentMethod\n" +
                    "${mpesaLine}\nRent Due: KSh ${String.format("%,.0f", rentDue)}")
            .setPositiveButton("Confirm") { _, _ -> processPayment(amount, mpesaCode, rentDue) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun processPayment(amount: Double, mpesaCode: String, rentDue: Double) {
        val tenant = selectedTenant ?: return
        val db = DatabaseHelper.getInstance(this)
        val landlord = db.getLandlordInfo()

        val payment = Payment(
            tenantId = tenant.id,
            tenantName = tenant.name,
            houseNumber = tenant.houseNumber,
            amount = amount,
            paymentMethod = paymentMethod,
            paymentDate = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date()),
            paymentMonth = SimpleDateFormat("MMMM", Locale.getDefault()).format(Date()),
            paymentYear = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date()),
            referenceNumber = ReceiptGenerator.generateReferenceNumber(tenant.houseNumber),
            mpesaCode = mpesaCode,
            status = Payment.STATUS_CONFIRMED,
            notes = etNotes.text.toString().trim()
        )

        val paymentId = db.addPayment(payment)
        if (paymentId > 0) {
            payment.id = paymentId.toInt()
            val receiptPath = ReceiptGenerator.generateReceipt(this, tenant, payment, rentDue)
            receiptPath?.let {
                db.updatePaymentReceipt(paymentId, it)
                payment.receiptPath = it
            }

            SmsUtils.sendPaymentConfirmationToTenant(this, tenant, payment)
            SmsUtils.sendPaymentNotificationToLandlord(this,
                landlord.getAsString(DatabaseHelper.COL_LANDLORD_PHONE), tenant, payment)

            startActivity(Intent(this, ReceiptViewActivity::class.java).apply {
                putExtra("payment_id", paymentId.toInt())
                putExtra("receipt_path", receiptPath)
                putExtra("tenant_name", tenant.name)
                putExtra("amount", amount)
                putExtra("reference", payment.referenceNumber)
            })
            finish()
        } else {
            Toast.makeText(this, "Payment failed. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupMpesaReceiver() {
        mpesaReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                val code = intent.getStringExtra("mpesa_code") ?: return
                val amount = intent.getDoubleExtra("amount", 0.0)
                if (code.isNotEmpty()) {
                    etMpesaCode.setText(code)
                    if (amount > 0) etAmount.setText(amount.toInt().toString())
                    rbMpesa.isChecked = true
                    paymentMethod = Payment.METHOD_MPESA
                    updatePaymentUI()
                    Toast.makeText(context, "M-Pesa code auto-filled: $code", Toast.LENGTH_SHORT).show()
                }
            }
        }
        registerReceiver(mpesaReceiver, IntentFilter("com.barakaplaza.MPESA_RECEIVED"))
    }

    override fun onDestroy() {
        super.onDestroy()
        mpesaReceiver?.let { unregisterReceiver(it) }
    }
}
