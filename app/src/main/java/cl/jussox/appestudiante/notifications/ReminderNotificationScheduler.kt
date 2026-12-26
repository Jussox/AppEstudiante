package cl.jussox.appestudiante.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import cl.jussox.appestudiante.data.local.entity.AcademicEventEntity
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object ReminderNotificationScheduler {
    private const val CHANNEL_ID = "academic_reminders"

    fun schedule(context: Context, event: AcademicEventEntity) {
        cancel(context, event.id)
        val triggerAt = runCatching {
            val date = java.time.LocalDate.parse(event.date)
            val time = if (event.time.isBlank()) java.time.LocalTime.of(9, 0) else java.time.LocalTime.parse(event.time)
            LocalDateTime.of(date, time).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }.getOrNull() ?: return
        if (triggerAt <= System.currentTimeMillis()) return
        val title = event.title
        val message = if (event.type == "Recordatorio") "Tienes un recordatorio pendiente" else event.type + ": " + event.title
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra("notification_title", title)
            putExtra("notification_text", message)
            putExtra("event_id", event.id.toInt())
        }
        val pending = PendingIntent.getBroadcast(context, event.id.toInt(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
    }

    fun cancel(context: Context, eventId: Long) {
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
        val pending = PendingIntent.getBroadcast(context, eventId.toInt(), intent, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
        if (pending != null) {
            (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending)
            pending.cancel()
        }
    }

    fun showNotification(context: Context, title: String, message: String, eventId: Int) {
        createChannel(context)
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) return
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(eventId, notification)
    }

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Recordatorios académicos", NotificationManager.IMPORTANCE_HIGH)
            channel.description = "Avisos de pruebas, trabajos, entregas y recordatorios"
            (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
        }
    }
}

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ReminderNotificationScheduler.showNotification(
            context,
            intent.getStringExtra("notification_title") ?: "Recordatorio",
            intent.getStringExtra("notification_text") ?: "Tienes una actividad pendiente",
            intent.getIntExtra("event_id", 0)
        )
    }
}

class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val result = goAsync()
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                val db = cl.jussox.appestudiante.data.local.AppDatabase.getInstance(context)
                db.academicEventDao().observeAll().first().forEach { ReminderNotificationScheduler.schedule(context, it) }
            } finally {
                result.finish()
            }
        }
    }
}
