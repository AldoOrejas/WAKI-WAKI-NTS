package com.example.wakiwakints.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import com.example.wakiwakints.MainActivity
import com.example.wakiwakints.R
import com.example.wakiwakints.core.util.AlarmState

class AlarmService : Service() {

    private var ringtone: Ringtone? = null
    private var vibrator: Vibrator? = null

    companion object {
        const val CHANNEL_ID = "AlarmServiceChannel"
        const val ACTION_STOP_ALARM = "ACTION_STOP_ALARM"
        const val ACTION_START_ALARM_UI = "FROM_ALARM_SERVICE"
    }

    override fun onCreate() {
        super.onCreate()
        val alarmUri: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        ringtone = RingtoneManager.getRingtone(this, alarmUri)
        ringtone?.audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
            
        vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_ALARM) {
            stopForeground(true)
            AlarmState.setRinging(false)
            stopSelf()
            return START_NOT_STICKY
        }

        // Notificar al estado global que la alarma está sonando
        AlarmState.setRinging(true)

        createNotificationChannel()
        
        val notificationIntent = Intent(this, MainActivity::class.java).apply {
            action = ACTION_START_ALARM_UI
            // Usamos 'this.setFlags' o 'this.flags' para evitar conflicto con el parámetro 'flags' de onStartCommand
            this.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("TRYHARD ALARM ACTIVADA")
            .setContentText("¡DESPIERTA! El reto te espera.")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setFullScreenIntent(pendingIntent, true)
            .setOngoing(true)
            .setAutoCancel(false)
            .build()

        startForeground(1, notification)

        if (ringtone?.isPlaying == false) {
            ringtone?.play()
        }
        
        val pattern = longArrayOf(0, 500, 200, 500)
        vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))

        // Abrir la actividad de retos
        startActivity(notificationIntent)

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        ringtone?.stop()
        vibrator?.cancel()
        AlarmState.setRinging(false)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Alarm Service Channel",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setSound(null, null)
                enableVibration(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }
}
