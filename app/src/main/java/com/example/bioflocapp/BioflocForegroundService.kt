package com.example.bioflocapp

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.google.firebase.database.*

class BioflocForegroundService : Service() {

    private lateinit var database: DatabaseReference
    private val CHANNEL_ID = "biofloc_service_channel"
    private val ALERT_CHANNEL_ID = "biofloc_alerts"

    // Flags to prevent continuous notifications
    private var warningSent = false
    private var lethalSent = false

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        startForegroundService()

        // Updated to use the 'latest' node as per dashboard requirement
        database = FirebaseDatabase.getInstance().reference.child("biofloc/latest")
        setupFirebaseListener()
    }

    private fun startForegroundService() {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Biofloc Monitoring Active")
            .setContentText("Monitoring water quality in background...")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setOngoing(true)
            .build()

        startForeground(1, notification)
    }

    private fun setupFirebaseListener() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val value = snapshot.getValue(BioflocData::class.java)
                if (value != null) {
                    checkAlertLogic(value)
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun checkAlertLogic(data: BioflocData) {
        // Define Lethal Limits (Approximate to fish death)
        val isLethal = data.ph > 9.2 || data.ammonia > 5.0 || data.turbidity > 800.0 || data.ph < 6.0
        
        // Define Warning Limits
        val isWarning = data.ph > 8.5 || data.ammonia > 3.0 || data.turbidity > 500.0

        if (isLethal) {
            if (!lethalSent) {
                sendNotification("CRITICAL: Fish Survival at Risk!", "Water quality has reached LETHAL levels. Immediate action required!")
                lethalSent = true
                warningSent = true // Mark warning as sent too
            }
        } else if (isWarning) {
            if (!warningSent) {
                sendNotification("⚠ Water Quality Warning", "Parameters are shifting outside safe limits.")
                warningSent = true
            }
            lethalSent = false // Reset lethal if it drops back to warning levels
        } else {
            // Reset everything once water is safe again
            warningSent = false
            lethalSent = false
        }
    }

    private fun sendNotification(title: String, message: String) {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, ALERT_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(2, builder.build())
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID, "Monitoring Service", NotificationManager.IMPORTANCE_LOW
            )
            val alertChannel = NotificationChannel(
                ALERT_CHANNEL_ID, "Biofloc Alerts", NotificationManager.IMPORTANCE_HIGH
            ).apply {
                enableVibration(true)
                setVibrationPattern(longArrayOf(100, 200, 300, 400, 500, 400, 300, 200, 400))
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
            manager.createNotificationChannel(alertChannel)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY
    override fun onBind(intent: Intent?): IBinder? = null
}
