package com.barakaplaza.rentmanager.activities

import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.barakaplaza.rentmanager.R
import com.barakaplaza.rentmanager.adapters.HouseAdapter
import com.barakaplaza.rentmanager.database.DatabaseHelper
import com.barakaplaza.rentmanager.models.House

class HouseManagementActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvOccupied: TextView
    private lateinit var tvVacant: TextView
    private lateinit var tvTotal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_house_management)

        recyclerView = findViewById(R.id.recyclerHouses)
        tvOccupied = findViewById(R.id.tvOccupied)
        tvVacant = findViewById(R.id.tvVacant)
        tvTotal = findViewById(R.id.tvTotal)
        recyclerView.layoutManager = LinearLayoutManager(this)

        loadHouses()

        findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fabAddHouse)
            .setOnClickListener { showAddHouseDialog() }
    }

    override fun onResume() {
        super.onResume()
        loadHouses()
    }

    private fun loadHouses() {
        val db = DatabaseHelper.getInstance(this)
        val houses = db.getAllHouses()
        val occupied = houses.count { it.isOccupied }

        tvOccupied.text = "Occupied: $occupied"
        tvVacant.text = "Vacant: ${houses.size - occupied}"
        tvTotal.text = "Total: ${houses.size}"

        recyclerView.adapter = HouseAdapter(houses) { house -> showEditRentDialog(house) }
    }

    private fun showAddHouseDialog() {
        val view = layoutInflater.inflate(R.layout.dialog_add_house, null)
        val etHouseNo = view.findViewById<EditText>(R.id.etHouseNo)
        val etFloor = view.findViewById<EditText>(R.id.etFloor)
        val etType = view.findViewById<EditText>(R.id.etType)
        val etRent = view.findViewById<EditText>(R.id.etRent)
        val etDesc = view.findViewById<EditText>(R.id.etDesc)

        AlertDialog.Builder(this)
            .setTitle("Add New House")
            .setView(view)
            .setPositiveButton("Add") { _, _ ->
                val houseNo = etHouseNo.text.toString().trim()
                val rentStr = etRent.text.toString().trim()
                if (houseNo.isEmpty() || rentStr.isEmpty()) {
                    Toast.makeText(this, "House number and rent are required", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val rent = rentStr.toDoubleOrNull() ?: run {
                    Toast.makeText(this, "Invalid rent amount", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val house = House(houseNo.uppercase(), etFloor.text.toString().trim(),
                    etType.text.toString().trim(), rent, etDesc.text.toString().trim())
                val id = DatabaseHelper.getInstance(this).addHouse(house)
                if (id > 0) {
                    Toast.makeText(this, "House $houseNo added!", Toast.LENGTH_SHORT).show()
                    loadHouses()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditRentDialog(house: House) {
        val etNewRent = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(house.monthlyRent.toInt().toString())
            hint = "New monthly rent (KSh)"
        }

        AlertDialog.Builder(this)
            .setTitle("Update Rent - House ${house.houseNumber}")
            .setMessage("Current Rent: KSh ${String.format("%,.0f", house.monthlyRent)}")
            .setView(etNewRent)
            .setPositiveButton("Update") { _, _ ->
                val newRent = etNewRent.text.toString().trim().toDoubleOrNull() ?: run {
                    Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (DatabaseHelper.getInstance(this).updateHouseRent(house.houseNumber, newRent)) {
                    Toast.makeText(this, "Rent updated to KSh ${String.format("%,.0f", newRent)}",
                        Toast.LENGTH_SHORT).show()
                    loadHouses()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
