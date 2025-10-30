package com.proyecto.nutriapp.workers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.proyecto.nutriapp.R
import kotlin.random.Random

class ReminderWorker(context: Context, workerParams: WorkerParameters) :
    Worker(context, workerParams) {

    private val messages = listOf(
        "💧 ¡Recuerda tomar agua!",
        "🍎 Come una fruta para mantenerte saludable.",
        "🏃‍♂️ Da un pequeño paseo y estírate.",
        "😌 Tómate un respiro y relaja tu mente.",
        "🥗 Incluye vegetales en tus comidas de hoy.",
        "🕒 Es hora de moverte un poco.",
        "💤 Dormir bien también es parte de una buena salud.",
        "🌞 Sal a tomar un poco de aire fresco.",
        "📵 Desconéctate unos minutos de la pantalla.",
        "🍋 Un vaso de agua con limón ayuda a empezar bien el día."
    )

    override fun doWork(): Result {
        val randomMessage = messages[Random.nextInt(messages.size)]
        showNotification("NutriApp te cuida 💚", randomMessage)
        return Result.success()
    }

    private fun showNotification(title: String, message: String) {
        val channelId = "nutriapp_reminder_channel"
        val notificationId = Random.nextInt(1000, 9999) // ID aleatorio para no reemplazar

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Recordatorios NutriApp",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notificaciones de bienestar y salud de NutriApp"
            }

            val manager =
                applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_heart)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        with(NotificationManagerCompat.from(applicationContext)) {
            notify(notificationId, notification)
        }
    }
}
