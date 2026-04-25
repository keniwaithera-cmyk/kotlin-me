package com.barakaplaza.rentmanager.utils

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.barakaplaza.rentmanager.database.DatabaseHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ReminderReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "ReminderReceiver"
        const val ACTION_SEND_REMINDER = "com.barakaplaza.SEND_REMINDER"

        fun scheduleMonthlyReminders(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, ReminderReceiver::class.java).apply {
                action = ACTION_SEND_REMINDER
            }

            fun pendingIntent(requestCode: Int) = PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            fun calendarFor(day: Int, hour: Int): Calendar = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, 0)
                if (before(Calendar.getInstance())) add(Calendar.MONTH, 1)
            }

            alarmManager.setRepeating(AlarmManager.RTC_WAKEUP,
                calendarFor(28, 9).timeInMillis, AlarmManager.INTERVAL_DAY * 30, pendingIntent(1001))
            alarmManager.setRepeating(AlarmManager.RTC_WAKEUP,
                calendarFor(1, 8).timeInMillis, AlarmManager.INTERVAL_DAY * 30, pendingIntent(1002))
            alarmManager.setRepeating(AlarmManager.RTC_WAKEUP,
                calendarFor(5, 8).timeInMillis, AlarmManager.INTERVAL_DAY * 30, pendingIntent(1003))

            Log.d(TAG, "Reminders scheduled for 28th, 1st and 5th of each month")
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == ACTION_SEND_REMINDER || action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d(TAG, "Sending monthly reminders...")
            sendMonthlyReminders(context)
            if (action == Intent.ACTION_BOOT_COMPLETED) {
                scheduleMonthlyReminders(context)
            }
        }
    }

    private fun sendMonthlyReminders(context: Context) {
        val db = DatabaseHelper.getInstance(context)
        val calendar = Calendar.getInstance()
        val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
        val deadline = "5th ${SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(calendar.time)}"

        db.getAllActiveTenants().forEach { tenant ->
            val house = db.getHouseByNumber(tenant.houseNumber) ?: return@forEach
            val rent = house.monthlyRent
            when {
                dayOfMonth >= 28 || dayOfMonth <= 2 ->
                    SmsUtils.sendMonthlyReminder(context, tenant, rent, deadline)
                dayOfMonth in 6..10 ->
                    SmsUtils.sendOverdueReminder(context, tenant, rent, dayOfMonth - 5)
                dayOfMonth in 3..5 ->
                    SmsUtils.sendMonthlyReminder(context, tenant, rent, "TODAY (5th)!")
            }
        }
    }
}
