package com.barakaplaza.rentmanager.activities

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.barakaplaza.rentmanager.R
import com.barakaplaza.rentmanager.database.DatabaseHelper
import com.barakaplaza.rentmanager.utils.SmsUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LandlordDashboardActivity : AppCompatActivity() {

    private lateinit var tvWelcome: TextView
    private lateinit var tvTotalTenants: TextView
    private lateinit var tvVacantHouses: TextView
    private lateinit var tvMonthlyCollection: TextView
    private lateinit var tvCurrentMonth: TextView
    private lateinit var cardTenants: CardView
    private lateinit var cardPayments: CardView
    private lateinit var cardHouses: CardView
    private lateinit var cardRegister: CardView
    private lateinit var cardReminders: CardView
    private lateinit var cardHistory: CardView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_landlord_dashboard)

        initViews()
        loadDashboardStats()
        setClickListeners()
    }

    override fun onResume() {
        super.onResume()
        loadDashboardStats()
    }

    private fun initViews() {
        tvWelcome = findViewById(R.id.tvWelcome)
        tvTotalTenants = findViewById(R.id.tvTotalTenants)
        tvVacantHouses = findViewById(R.id.tvVacantHouses)
        tvMonthlyCollection = findViewById(R.id.tvMonthlyCollection)
        tvCurrentMonth = findViewById(R.id.tvCurrentMonth)
        cardTenants = findViewById(R.id.cardTenants)
        cardPayments = findViewById(R.id.cardPayments)
        cardHouses = findViewById(R.id.cardHouses)
        cardRegister = findViewById(R.id.cardRegister)
        cardReminders = findViewById(R.id.cardReminders)
        cardHistory = findViewById(R.id.cardHistory)
    }

    private fun loadDashboardStats() {
        val db = DatabaseHelper.getInstance(this)
        val landlord = db.getLandlordInfo()
        tvWelcome.text = "Welcome, ${landlord.getAsString(DatabaseHelper.COL_LANDLORD_NAME)}"

        val currentMonth = SimpleDateFormat("MMMM", Locale.getDefault()).format(Date())
        val currentYear = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())
        val collected = db.getTotalCollectedThisMonth(currentMonth, currentYear)

        tvTotalTenants.text = db.getTotalActiveTenants().toString()
        tvVacantHouses.text = db.getVacantHousesCount().toString()
        tvMonthlyCollection.text = "KSh ${String.format("%,.0f", collected)}"
        tvCurrentMonth.text = "$currentMonth $currentYear Collections"
    }

    private fun setClickListeners() {
        cardRegister.setOnClickListener {
            startActivity(Intent(this, TenantRegistrationActivity::class.java))
        }
        cardTenants.setOnClickListener {
            startActivity(Intent(this, TenantListActivity::class.java))
        }
        cardPayments.setOnClickListener {
            startActivity(Intent(this, PaymentActivity::class.java))
        }
        cardHistory.setOnClickListener {
            startActivity(Intent(this, PaymentHistoryActivity::class.java))
        }
        cardHouses.setOnClickListener {
            startActivity(Intent(this, HouseManagementActivity::class.java))
        }
        cardReminders.setOnClickListener { sendManualReminders() }
        findViewById<androidx.appcompat.widget.AppCompatButton>(R.id.btnLogout).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finishAffinity()
        }
    }

    private fun sendManualReminders() {
        AlertDialog.Builder(this)
            .setTitle("Send Reminders")
            .setMessage("Send rent reminder SMS to all active tenants?")
            .setPositiveButton("Send") { _, _ ->
                val db = DatabaseHelper.getInstance(this)
                val deadline = "5th ${SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())}"
                var count = 0
                db.getAllActiveTenants().forEach { tenant ->
                    db.getHouseByNumber(tenant.houseNumber)?.let { house ->
                        SmsUtils.sendMonthlyReminder(this, tenant, house.monthlyRent, deadline)
                        count++
                    }
                }
                Toast.makeText(this, "Reminders sent to $count tenants", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
