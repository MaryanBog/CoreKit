package com.lockrion.corekit.tools.clock

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import java.util.Calendar

object AndroidAppContextHolder {
    var appContext: Context? = null
    var currentActivity: java.lang.ref.WeakReference<android.app.Activity>? = null
}

object ActiveAlarmRinger {
    @Volatile var active: Boolean = false
        private set
    private var ringtone: Ringtone? = null
    private var vibrator: Vibrator? = null

    fun start(context: Context, sound: Boolean = true, vibration: Boolean = true) {
        stop()
        active = true
        if (sound) try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ringtone = RingtoneManager.getRingtone(context.applicationContext, uri)?.apply {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    audioAttributes = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    isLooping = true
                }
                play()
            }
        } catch (_: Exception) { }

        if (vibration) try {
            @Suppress("DEPRECATION")
            vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            val pattern = longArrayOf(0, 600, 400, 600)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, 0)
            }
        } catch (_: Exception) { }
    }

    fun stop() {
        active = false
        try {
            ringtone?.stop()
        } catch (_: Exception) { }
        ringtone = null
        try {
            vibrator?.cancel()
        } catch (_: Exception) { }
        vibrator = null
    }
}

class CoreAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AndroidAppContextHolder.appContext = context.applicationContext
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            loadClockAlarms().filter { it.isEnabled }.forEach { scheduleSystemAlarm(it) }
            return
        }
        if (intent.action == "com.lockrion.corekit.SNOOZE") {
            ActiveAlarmRinger.stop()
            (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(9001)
            val copy = Intent(intent).apply { action = "com.lockrion.corekit.SNOOZED" }
            scheduleIntent(context, copy, -3, System.currentTimeMillis() + intent.getIntExtra("minutes", 5) * 60000L)
            return
        }
        if (intent.action == "com.lockrion.corekit.STOP_ALARM") {
            ActiveAlarmRinger.stop()
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.cancel(9001)
            return
        }

        val label = intent.getStringExtra("alarm_label") ?: "COREKIT ALARM"
        val timeText = intent.getStringExtra("alarm_time") ?: ""

        val id = intent.getIntExtra("alarm_id", -1)
        if (intent.action == null && id >= 0) {
            val alarms = loadClockAlarms()
            val alarm = alarms.firstOrNull { it.id == id && it.isEnabled } ?: return
            if (alarm.days == 0) saveClockAlarms(alarms.map { if (it.id == id) it.copy(isEnabled = false) else it })
            else scheduleSystemAlarm(alarm)
        }
        ActiveAlarmRinger.start(context, intent.getBooleanExtra("sound", true), intent.getBooleanExtra("vibration", true))

        val channelId = "corekit_alarm_silent_v2"
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                channelId,
                "CoreKit Alarms",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                enableVibration(false)
                setSound(null, null)
            }
            nm.createNotificationChannel(ch)
        }

        val stopIntent = Intent(context, CoreAlarmReceiver::class.java).apply {
            action = "com.lockrion.corekit.STOP_ALARM"
        }
        val stopPending = PendingIntent.getBroadcast(
            context,
            9002,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val openIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            9003,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        fun snooze(minutes: Int): PendingIntent = PendingIntent.getBroadcast(context, -10 - minutes,
            Intent(intent).apply { action = "com.lockrion.corekit.SNOOZE"; putExtra("minutes", minutes) },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("COREKIT • $timeText")
            .setContentText(label.ifBlank { "Alarm!" })
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .setContentIntent(openPending)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "STOP", stopPending)
            .addAction(android.R.drawable.ic_lock_idle_alarm, "5 min", snooze(5))
            .addAction(android.R.drawable.ic_lock_idle_alarm, "10 min", snooze(10))
            .build()

        nm.notify(9001, notification)
    }
}

actual fun scheduleSystemAlarm(alarm: CoreAlarm) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        AndroidAppContextHolder.currentActivity?.get()?.let {
            androidx.core.app.ActivityCompat.requestPermissions(it, arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
        }
    }
    val context = AndroidAppContextHolder.appContext ?: return
    val cal = nextAlarmCalendar(alarm)

    val intent = Intent(context, CoreAlarmReceiver::class.java).apply {
        putExtra("sound", alarm.sound)
        putExtra("vibration", alarm.vibration)
        putExtra("alarm_id", alarm.id)
        putExtra("alarm_label", alarm.label)
        putExtra("alarm_time", alarm.formattedTime())
    }
    scheduleIntent(context, intent, alarm.id, cal.timeInMillis)
}

internal fun nextAlarmCalendar(alarm: CoreAlarm, reference: Calendar = Calendar.getInstance()): Calendar {
    val now = reference.timeInMillis
    return (reference.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, alarm.hour)
        set(Calendar.MINUTE, alarm.minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        while (timeInMillis <= now || (alarm.days != 0 && alarm.days and (1 shl ((get(Calendar.DAY_OF_WEEK) + 5) % 7)) == 0)) add(Calendar.DAY_OF_YEAR, 1)
    }
}

actual fun nextAlarmMinutes(alarm: CoreAlarm): Int = ((nextAlarmCalendar(alarm).timeInMillis - System.currentTimeMillis()) / 60000L).toInt()

private fun scheduleIntent(context: Context, intent: Intent, id: Int, whenMillis: Long) {
    val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val pending = PendingIntent.getBroadcast(context, id, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !manager.canScheduleExactAlarms()) manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, whenMillis, pending)
        else manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, whenMillis, pending)
    } catch (_: SecurityException) { manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, whenMillis, pending) }
}

actual fun scheduleTimer(seconds: Int) {
    val context = AndroidAppContextHolder.appContext ?: return
    scheduleIntent(context, Intent(context, CoreAlarmReceiver::class.java).apply {
        putExtra("alarm_label", "Timer")
        putExtra("alarm_time", "00:00")
    }, -2, System.currentTimeMillis() + seconds * 1000L)
}
actual fun cancelTimer() = cancelSystemAlarm(-2)

actual fun cancelSystemAlarm(alarmId: Int) {
    val context = AndroidAppContextHolder.appContext ?: return
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(context, CoreAlarmReceiver::class.java)
    val pending = PendingIntent.getBroadcast(
        context,
        alarmId,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    alarmManager.cancel(pending)
}

actual fun stopRingingAlarm() {
    ActiveAlarmRinger.stop()
    val context = AndroidAppContextHolder.appContext ?: return
    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    nm.cancel(9001)
}

actual fun worldClockTime(zone: String): String = worldClockTimeAt(zone, System.currentTimeMillis())

internal fun worldClockTimeAt(zone: String, millis: Long): String = java.text.SimpleDateFormat("HH:mm", java.util.Locale.ROOT).apply { timeZone = java.util.TimeZone.getTimeZone(zone) }.format(java.util.Date(millis))

actual fun isClockRinging(): Boolean = ActiveAlarmRinger.active
