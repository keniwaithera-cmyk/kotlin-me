package com.barakaplaza.rentmanager.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.barakaplaza.rentmanager.models.House
import com.barakaplaza.rentmanager.models.Payment
import com.barakaplaza.rentmanager.models.Tenant

class DatabaseHelper private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "BarakaPlaza.db"
        private const val DATABASE_VERSION = 1

        // Tables
        const val TABLE_TENANTS = "tenants"
        const val TABLE_HOUSES = "houses"
        const val TABLE_PAYMENTS = "payments"
        const val TABLE_LANDLORD = "landlord"

        // Tenant columns
        const val COL_TENANT_ID = "id"
        const val COL_TENANT_NAME = "name"
        const val COL_TENANT_PHONE = "phone"
        const val COL_TENANT_EMAIL = "email"
        const val COL_TENANT_ID_NUMBER = "id_number"
        const val COL_TENANT_HOUSE_NUMBER = "house_number"
        const val COL_TENANT_MOVE_IN_DATE = "move_in_date"
        const val COL_TENANT_EMERGENCY_CONTACT = "emergency_contact"
        const val COL_TENANT_ACTIVE = "is_active"
        const val COL_TENANT_BALANCE = "balance"

        // House columns
        const val COL_HOUSE_ID = "id"
        const val COL_HOUSE_NUMBER = "house_number"
        const val COL_HOUSE_FLOOR = "floor"
        const val COL_HOUSE_TYPE = "type"
        const val COL_HOUSE_RENT = "monthly_rent"
        const val COL_HOUSE_OCCUPIED = "is_occupied"
        const val COL_HOUSE_DESCRIPTION = "description"

        // Payment columns
        const val COL_PAY_ID = "id"
        const val COL_PAY_TENANT_ID = "tenant_id"
        const val COL_PAY_TENANT_NAME = "tenant_name"
        const val COL_PAY_HOUSE_NUMBER = "house_number"
        const val COL_PAY_AMOUNT = "amount"
        const val COL_PAY_METHOD = "payment_method"
        const val COL_PAY_DATE = "payment_date"
        const val COL_PAY_MONTH = "payment_month"
        const val COL_PAY_YEAR = "payment_year"
        const val COL_PAY_REFERENCE = "reference_number"
        const val COL_PAY_MPESA_CODE = "mpesa_code"
        const val COL_PAY_STATUS = "status"
        const val COL_PAY_RECEIPT_PATH = "receipt_path"
        const val COL_PAY_NOTES = "notes"

        // Landlord columns
        const val COL_LANDLORD_ID = "id"
        const val COL_LANDLORD_NAME = "name"
        const val COL_LANDLORD_PHONE = "phone"
        const val COL_LANDLORD_EMAIL = "email"
        const val COL_LANDLORD_PASSWORD = "password"
        const val COL_LANDLORD_PAYBILL = "paybill_number"
        const val COL_LANDLORD_ACCOUNT = "account_number"
        const val COL_LANDLORD_MPESA = "mpesa_number"

        @Volatile
        private var instance: DatabaseHelper? = null

        @Synchronized
        fun getInstance(context: Context): DatabaseHelper =
            instance ?: DatabaseHelper(context).also { instance = it }
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTenants = """
            CREATE TABLE $TABLE_TENANTS (
                $COL_TENANT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TENANT_NAME TEXT NOT NULL,
                $COL_TENANT_PHONE TEXT NOT NULL,
                $COL_TENANT_EMAIL TEXT,
                $COL_TENANT_ID_NUMBER TEXT NOT NULL,
                $COL_TENANT_HOUSE_NUMBER TEXT NOT NULL,
                $COL_TENANT_MOVE_IN_DATE TEXT NOT NULL,
                $COL_TENANT_EMERGENCY_CONTACT TEXT,
                $COL_TENANT_ACTIVE INTEGER DEFAULT 1,
                $COL_TENANT_BALANCE REAL DEFAULT 0
            )
        """.trimIndent()

        val createHouses = """
            CREATE TABLE $TABLE_HOUSES (
                $COL_HOUSE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_HOUSE_NUMBER TEXT NOT NULL UNIQUE,
                $COL_HOUSE_FLOOR TEXT,
                $COL_HOUSE_TYPE TEXT,
                $COL_HOUSE_RENT REAL NOT NULL,
                $COL_HOUSE_OCCUPIED INTEGER DEFAULT 0,
                $COL_HOUSE_DESCRIPTION TEXT
            )
        """.trimIndent()

        val createPayments = """
            CREATE TABLE $TABLE_PAYMENTS (
                $COL_PAY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_PAY_TENANT_ID INTEGER,
                $COL_PAY_TENANT_NAME TEXT,
                $COL_PAY_HOUSE_NUMBER TEXT,
                $COL_PAY_AMOUNT REAL NOT NULL,
                $COL_PAY_METHOD TEXT NOT NULL,
                $COL_PAY_DATE TEXT NOT NULL,
                $COL_PAY_MONTH TEXT,
                $COL_PAY_YEAR TEXT,
                $COL_PAY_REFERENCE TEXT,
                $COL_PAY_MPESA_CODE TEXT,
                $COL_PAY_STATUS TEXT DEFAULT 'PENDING',
                $COL_PAY_RECEIPT_PATH TEXT,
                $COL_PAY_NOTES TEXT
            )
        """.trimIndent()

        val createLandlord = """
            CREATE TABLE $TABLE_LANDLORD (
                $COL_LANDLORD_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_LANDLORD_NAME TEXT NOT NULL,
                $COL_LANDLORD_PHONE TEXT NOT NULL,
                $COL_LANDLORD_EMAIL TEXT,
                $COL_LANDLORD_PASSWORD TEXT NOT NULL,
                $COL_LANDLORD_PAYBILL TEXT,
                $COL_LANDLORD_ACCOUNT TEXT,
                $COL_LANDLORD_MPESA TEXT
            )
        """.trimIndent()

        db.execSQL(createTenants)
        db.execSQL(createHouses)
        db.execSQL(createPayments)
        db.execSQL(createLandlord)
        insertDefaultLandlord(db)
        insertDefaultHouses(db)
    }

    private fun insertDefaultLandlord(db: SQLiteDatabase) {
        db.insert(TABLE_LANDLORD, null, ContentValues().apply {
            put(COL_LANDLORD_NAME, "Baraka Plaza Manager")
            put(COL_LANDLORD_PHONE, "0700000000")
            put(COL_LANDLORD_EMAIL, "manager@barakaplaza.co.ke")
            put(COL_LANDLORD_PASSWORD, "admin1234")
            put(COL_LANDLORD_PAYBILL, "247247")
            put(COL_LANDLORD_ACCOUNT, "BARAKA")
            put(COL_LANDLORD_MPESA, "0700000000")
        })
    }

    private fun insertDefaultHouses(db: SQLiteDatabase) {
        val houses = listOf(
            Triple("A1", "Ground Floor", "Bedsitter" to 5000.0),
            Triple("A2", "Ground Floor", "Bedsitter" to 5000.0),
            Triple("A3", "Ground Floor", "1 Bedroom" to 8000.0),
            Triple("B1", "1st Floor", "1 Bedroom" to 8000.0),
            Triple("B2", "1st Floor", "2 Bedroom" to 12000.0),
            Triple("B3", "1st Floor", "2 Bedroom" to 12000.0),
            Triple("C1", "2nd Floor", "2 Bedroom" to 13000.0),
            Triple("C2", "2nd Floor", "3 Bedroom" to 18000.0),
            Triple("C3", "2nd Floor", "3 Bedroom" to 18000.0),
            Triple("D1", "3rd Floor", "Penthouse" to 25000.0)
        )
        for ((number, floor, typeRent) in houses) {
            db.insert(TABLE_HOUSES, null, ContentValues().apply {
                put(COL_HOUSE_NUMBER, number)
                put(COL_HOUSE_FLOOR, floor)
                put(COL_HOUSE_TYPE, typeRent.first)
                put(COL_HOUSE_RENT, typeRent.second)
                put(COL_HOUSE_OCCUPIED, 0)
            })
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        listOf(TABLE_TENANTS, TABLE_HOUSES, TABLE_PAYMENTS, TABLE_LANDLORD)
            .forEach { db.execSQL("DROP TABLE IF EXISTS $it") }
        onCreate(db)
    }

    // ===================== TENANT OPERATIONS =====================

    fun addTenant(tenant: Tenant): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_TENANT_NAME, tenant.name)
            put(COL_TENANT_PHONE, tenant.phone)
            put(COL_TENANT_EMAIL, tenant.email)
            put(COL_TENANT_ID_NUMBER, tenant.idNumber)
            put(COL_TENANT_HOUSE_NUMBER, tenant.houseNumber)
            put(COL_TENANT_MOVE_IN_DATE, tenant.moveInDate)
            put(COL_TENANT_EMERGENCY_CONTACT, tenant.emergencyContact)
            put(COL_TENANT_ACTIVE, 1)
            put(COL_TENANT_BALANCE, 0)
        }
        val id = db.insert(TABLE_TENANTS, null, cv)
        if (id > 0) {
            db.update(TABLE_HOUSES, ContentValues().apply { put(COL_HOUSE_OCCUPIED, 1) },
                "$COL_HOUSE_NUMBER=?", arrayOf(tenant.houseNumber))
        }
        return id
    }

    fun getAllActiveTenants(): List<Tenant> =
        readableDatabase.query(TABLE_TENANTS, null, "$COL_TENANT_ACTIVE=1",
            null, null, null, COL_TENANT_NAME).use { it.mapAll { c -> c.toTenant() } }

    fun getAllTenants(): List<Tenant> =
        readableDatabase.query(TABLE_TENANTS, null, null,
            null, null, null, COL_TENANT_NAME).use { it.mapAll { c -> c.toTenant() } }

    fun getTenantById(id: Int): Tenant? =
        readableDatabase.query(TABLE_TENANTS, null, "$COL_TENANT_ID=?",
            arrayOf(id.toString()), null, null, null).use {
            if (it.moveToFirst()) it.toTenant() else null
        }

    fun getTenantByPhone(phone: String): Tenant? =
        readableDatabase.query(TABLE_TENANTS, null, "$COL_TENANT_PHONE=?",
            arrayOf(phone), null, null, null).use {
            if (it.moveToFirst()) it.toTenant() else null
        }

    fun updateTenant(tenant: Tenant): Boolean {
        val cv = ContentValues().apply {
            put(COL_TENANT_NAME, tenant.name)
            put(COL_TENANT_PHONE, tenant.phone)
            put(COL_TENANT_EMAIL, tenant.email)
            put(COL_TENANT_ID_NUMBER, tenant.idNumber)
            put(COL_TENANT_EMERGENCY_CONTACT, tenant.emergencyContact)
        }
        return writableDatabase.update(TABLE_TENANTS, cv, "$COL_TENANT_ID=?",
            arrayOf(tenant.id.toString())) > 0
    }

    fun deactivateTenant(tenantId: Int, houseNumber: String): Boolean {
        val rows = writableDatabase.update(TABLE_TENANTS,
            ContentValues().apply { put(COL_TENANT_ACTIVE, 0) },
            "$COL_TENANT_ID=?", arrayOf(tenantId.toString()))
        if (rows > 0) {
            writableDatabase.update(TABLE_HOUSES,
                ContentValues().apply { put(COL_HOUSE_OCCUPIED, 0) },
                "$COL_HOUSE_NUMBER=?", arrayOf(houseNumber))
        }
        return rows > 0
    }

    private fun Cursor.toTenant() = Tenant(
        id = getInt(getColumnIndexOrThrow(COL_TENANT_ID)),
        name = getString(getColumnIndexOrThrow(COL_TENANT_NAME)),
        phone = getString(getColumnIndexOrThrow(COL_TENANT_PHONE)),
        email = getString(getColumnIndexOrThrow(COL_TENANT_EMAIL)) ?: "",
        idNumber = getString(getColumnIndexOrThrow(COL_TENANT_ID_NUMBER)),
        houseNumber = getString(getColumnIndexOrThrow(COL_TENANT_HOUSE_NUMBER)),
        moveInDate = getString(getColumnIndexOrThrow(COL_TENANT_MOVE_IN_DATE)),
        emergencyContact = getString(getColumnIndexOrThrow(COL_TENANT_EMERGENCY_CONTACT)) ?: "",
        isActive = getInt(getColumnIndexOrThrow(COL_TENANT_ACTIVE)) == 1,
        balance = getDouble(getColumnIndexOrThrow(COL_TENANT_BALANCE))
    )

    // ===================== HOUSE OPERATIONS =====================

    fun getAllHouses(): List<House> =
        readableDatabase.query(TABLE_HOUSES, null, null, null, null, null, COL_HOUSE_NUMBER)
            .use { it.mapAll { c -> c.toHouse() } }

    fun getAvailableHouses(): List<House> =
        readableDatabase.query(TABLE_HOUSES, null, "$COL_HOUSE_OCCUPIED=0",
            null, null, null, COL_HOUSE_NUMBER).use { it.mapAll { c -> c.toHouse() } }

    fun getHouseByNumber(number: String): House? =
        readableDatabase.query(TABLE_HOUSES, null, "$COL_HOUSE_NUMBER=?",
            arrayOf(number), null, null, null).use {
            if (it.moveToFirst()) it.toHouse() else null
        }

    fun addHouse(house: House): Long {
        val cv = ContentValues().apply {
            put(COL_HOUSE_NUMBER, house.houseNumber)
            put(COL_HOUSE_FLOOR, house.floor)
            put(COL_HOUSE_TYPE, house.type)
            put(COL_HOUSE_RENT, house.monthlyRent)
            put(COL_HOUSE_OCCUPIED, 0)
            put(COL_HOUSE_DESCRIPTION, house.description)
        }
        return writableDatabase.insert(TABLE_HOUSES, null, cv)
    }

    fun updateHouseRent(houseNumber: String, newRent: Double): Boolean =
        writableDatabase.update(TABLE_HOUSES,
            ContentValues().apply { put(COL_HOUSE_RENT, newRent) },
            "$COL_HOUSE_NUMBER=?", arrayOf(houseNumber)) > 0

    private fun Cursor.toHouse() = House(
        id = getInt(getColumnIndexOrThrow(COL_HOUSE_ID)),
        houseNumber = getString(getColumnIndexOrThrow(COL_HOUSE_NUMBER)),
        floor = getString(getColumnIndexOrThrow(COL_HOUSE_FLOOR)) ?: "",
        type = getString(getColumnIndexOrThrow(COL_HOUSE_TYPE)) ?: "",
        monthlyRent = getDouble(getColumnIndexOrThrow(COL_HOUSE_RENT)),
        isOccupied = getInt(getColumnIndexOrThrow(COL_HOUSE_OCCUPIED)) == 1,
        description = getString(getColumnIndexOrThrow(COL_HOUSE_DESCRIPTION)) ?: ""
    )

    // ===================== PAYMENT OPERATIONS =====================

    fun addPayment(payment: Payment): Long {
        val cv = ContentValues().apply {
            put(COL_PAY_TENANT_ID, payment.tenantId)
            put(COL_PAY_TENANT_NAME, payment.tenantName)
            put(COL_PAY_HOUSE_NUMBER, payment.houseNumber)
            put(COL_PAY_AMOUNT, payment.amount)
            put(COL_PAY_METHOD, payment.paymentMethod)
            put(COL_PAY_DATE, payment.paymentDate)
            put(COL_PAY_MONTH, payment.paymentMonth)
            put(COL_PAY_YEAR, payment.paymentYear)
            put(COL_PAY_REFERENCE, payment.referenceNumber)
            put(COL_PAY_MPESA_CODE, payment.mpesaCode)
            put(COL_PAY_STATUS, payment.status)
            put(COL_PAY_RECEIPT_PATH, payment.receiptPath)
            put(COL_PAY_NOTES, payment.notes)
        }
        return writableDatabase.insert(TABLE_PAYMENTS, null, cv)
    }

    fun updatePaymentReceipt(paymentId: Long, receiptPath: String): Boolean {
        val cv = ContentValues().apply {
            put(COL_PAY_RECEIPT_PATH, receiptPath)
            put(COL_PAY_STATUS, "CONFIRMED")
        }
        return writableDatabase.update(TABLE_PAYMENTS, cv, "$COL_PAY_ID=?",
            arrayOf(paymentId.toString())) > 0
    }

    fun getAllPayments(): List<Payment> =
        readableDatabase.query(TABLE_PAYMENTS, null, null, null, null, null,
            "$COL_PAY_DATE DESC").use { it.mapAll { c -> c.toPayment() } }

    fun getPaymentsByTenant(tenantId: Int): List<Payment> =
        readableDatabase.query(TABLE_PAYMENTS, null, "$COL_PAY_TENANT_ID=?",
            arrayOf(tenantId.toString()), null, null, "$COL_PAY_DATE DESC")
            .use { it.mapAll { c -> c.toPayment() } }

    fun getPaymentsByMonth(month: String, year: String): List<Payment> =
        readableDatabase.query(TABLE_PAYMENTS, null,
            "$COL_PAY_MONTH=? AND $COL_PAY_YEAR=?",
            arrayOf(month, year), null, null, "$COL_PAY_DATE DESC")
            .use { it.mapAll { c -> c.toPayment() } }

    fun getTotalCollectedThisMonth(month: String, year: String): Double {
        return readableDatabase.rawQuery(
            "SELECT SUM($COL_PAY_AMOUNT) FROM $TABLE_PAYMENTS " +
                    "WHERE $COL_PAY_MONTH=? AND $COL_PAY_YEAR=? AND $COL_PAY_STATUS='CONFIRMED'",
            arrayOf(month, year)
        ).use { if (it.moveToFirst()) it.getDouble(0) else 0.0 }
    }

    private fun Cursor.toPayment() = Payment(
        id = getInt(getColumnIndexOrThrow(COL_PAY_ID)),
        tenantId = getInt(getColumnIndexOrThrow(COL_PAY_TENANT_ID)),
        tenantName = getString(getColumnIndexOrThrow(COL_PAY_TENANT_NAME)) ?: "",
        houseNumber = getString(getColumnIndexOrThrow(COL_PAY_HOUSE_NUMBER)) ?: "",
        amount = getDouble(getColumnIndexOrThrow(COL_PAY_AMOUNT)),
        paymentMethod = getString(getColumnIndexOrThrow(COL_PAY_METHOD)) ?: "",
        paymentDate = getString(getColumnIndexOrThrow(COL_PAY_DATE)) ?: "",
        paymentMonth = getString(getColumnIndexOrThrow(COL_PAY_MONTH)) ?: "",
        paymentYear = getString(getColumnIndexOrThrow(COL_PAY_YEAR)) ?: "",
        referenceNumber = getString(getColumnIndexOrThrow(COL_PAY_REFERENCE)) ?: "",
        mpesaCode = getString(getColumnIndexOrThrow(COL_PAY_MPESA_CODE)) ?: "",
        status = getString(getColumnIndexOrThrow(COL_PAY_STATUS)) ?: Payment.STATUS_PENDING,
        receiptPath = getString(getColumnIndexOrThrow(COL_PAY_RECEIPT_PATH)),
        notes = getString(getColumnIndexOrThrow(COL_PAY_NOTES)) ?: ""
    )

    // ===================== LANDLORD OPERATIONS =====================

    fun getLandlordInfo(): ContentValues {
        return readableDatabase.query(TABLE_LANDLORD, null, null, null, null, null, null).use { cursor ->
            ContentValues().apply {
                if (cursor.moveToFirst()) {
                    put(COL_LANDLORD_NAME, cursor.getString(cursor.getColumnIndexOrThrow(COL_LANDLORD_NAME)))
                    put(COL_LANDLORD_PHONE, cursor.getString(cursor.getColumnIndexOrThrow(COL_LANDLORD_PHONE)))
                    put(COL_LANDLORD_EMAIL, cursor.getString(cursor.getColumnIndexOrThrow(COL_LANDLORD_EMAIL)))
                    put(COL_LANDLORD_PAYBILL, cursor.getString(cursor.getColumnIndexOrThrow(COL_LANDLORD_PAYBILL)))
                    put(COL_LANDLORD_ACCOUNT, cursor.getString(cursor.getColumnIndexOrThrow(COL_LANDLORD_ACCOUNT)))
                    put(COL_LANDLORD_MPESA, cursor.getString(cursor.getColumnIndexOrThrow(COL_LANDLORD_MPESA)))
                }
            }
        }
    }

    fun validateLandlordLogin(phone: String, password: String): Boolean =
        readableDatabase.query(TABLE_LANDLORD, null,
            "$COL_LANDLORD_PHONE=? AND $COL_LANDLORD_PASSWORD=?",
            arrayOf(phone, password), null, null, null).use { it.count > 0 }

    fun updateLandlordInfo(name: String, phone: String, email: String,
                           paybill: String, account: String, mpesa: String): Boolean {
        val cv = ContentValues().apply {
            put(COL_LANDLORD_NAME, name)
            put(COL_LANDLORD_PHONE, phone)
            put(COL_LANDLORD_EMAIL, email)
            put(COL_LANDLORD_PAYBILL, paybill)
            put(COL_LANDLORD_ACCOUNT, account)
            put(COL_LANDLORD_MPESA, mpesa)
        }
        return writableDatabase.update(TABLE_LANDLORD, cv, null, null) > 0
    }

    fun getTotalActiveTenants(): Int =
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_TENANTS WHERE $COL_TENANT_ACTIVE=1", null)
            .use { if (it.moveToFirst()) it.getInt(0) else 0 }

    fun getVacantHousesCount(): Int =
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_HOUSES WHERE $COL_HOUSE_OCCUPIED=0", null)
            .use { if (it.moveToFirst()) it.getInt(0) else 0 }

    // ===================== EXTENSIONS =====================

    private fun <T> Cursor.mapAll(transform: (Cursor) -> T): List<T> {
        val result = mutableListOf<T>()
        if (moveToFirst()) {
            do { result.add(transform(this)) } while (moveToNext())
        }
        return result
    }
}
