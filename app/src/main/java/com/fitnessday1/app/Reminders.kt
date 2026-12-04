package com.fitnessday1.app

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.util.Calendar

object Reminders {
    val NAMES = listOf("Breakfast", "Lunch", "Dinner", "Water")
    private val DEFAULTS = listOf(8 to 0, 12 to 0, 18 to 30, 10 to 0)
    private fun sp(c: Context) = c.getSharedPreferences("reminders", 0)
    fun on(c: Context, i: Int) = sp(c).getBoolean("on$i", false)
    fun hour(c: Context, i: Int) = sp(c).getInt("h$i", DEFAULTS[i].first)
    fun min(c: Context, i: Int) = sp(c).getInt("m$i", DEFAULTS[i].second)

    fun set(c: Context, i: Int, on: Boolean, h: Int, m: Int) {
        sp(c).edit().putBoolean("on$i", on).putInt("h$i", h).putInt("m$i", m).apply()
        if (on) schedule(c, i) else cancel(c, i)
    }

    private fun pi(c: Context, i: Int): PendingIntent =
        PendingIntent.getBroadcast(c, i, Intent(c, ReminderReceiver::class.java).putExtra("i", i), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    fun schedule(c: Context, i: Int) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour(c, i)); set(Calendar.MINUTE, min(c, i)); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        (c.getSystemService(Context.ALARM_SERVICE) as AlarmManager).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi(c, i))
    }

    fun cancel(c: Context, i: Int) { (c.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pi(c, i)) }
    fun rescheduleAll(c: Context) { for (i in 0..3) if (on(c, i)) schedule(c, i) }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, intent: Intent) {
        val i = intent.getIntExtra("i", 0).coerceIn(0, 3)
        if (!Reminders.on(c, i)) return
        val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel("reminders", "Reminders", NotificationManager.IMPORTANCE_DEFAULT))
        val msg = listOf("Time to log your breakfast 🌅", "Time to log your lunch ☀️", "Time to log your dinner 🌙", "Drink a glass of water 💧")[i]
        val open = PendingIntent.getActivity(c, 100 + i, Intent(c, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        nm.notify(i, Notification.Builder(c, "reminders").setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("FitnessDay1").setContentText(msg).setContentIntent(open).setAutoCancel(true).build())
        Reminders.schedule(c, i)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, intent: Intent) { Reminders.rescheduleAll(c) }
}

fun warnIfOver(c: Context, s: Store) {
    val sp = c.getSharedPreferences("reminders", 0)
    if (!sp.getBoolean("warn", true)) return
    val today = java.time.LocalDate.now().toString()
    if (today in s.specials) return
    val eaten = s.rows.filter { it.date == today }.sumOf { it.k }
    val burned = s.ex.filter { it.date == today }.sumOf { it.kcal }
    val over = (eaten - (s.goal + burned)).toInt()
    if (over <= 0 || sp.getString("warnDate", "") == today) return
    sp.edit().putString("warnDate", today).apply()
    val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    nm.createNotificationChannel(NotificationChannel("limit", "Calorie limit alerts", NotificationManager.IMPORTANCE_HIGH))
    val open = PendingIntent.getActivity(c, 200, Intent(c, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
    nm.notify(50, Notification.Builder(c, "limit").setSmallIcon(android.R.drawable.ic_dialog_alert)
        .setContentTitle("⚠️ Calorie limit passed").setContentText("You are $over kcal over your goal today.")
        .setContentIntent(open).setAutoCancel(true).build())
}
