package net.ki4kao.terravita

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

object Notifier {

    fun ensureChannel(ctx: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                Const.CH_ALERTS,
                "Space Weather Alerts",
                NotificationManager.IMPORTANCE_HIGH
            )
            ch.description = "Solar flares, geomagnetic storms and significant earthquakes."
            val nm = ctx.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(ch)
        }
    }

    fun notify(ctx: Context, id: Int, title: String, text: String) {
        ensureChannel(ctx)
        val open = Intent(ctx, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pi = PendingIntent.getActivity(
            ctx, id, open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = NotificationCompat.Builder(ctx, Const.CH_ALERTS)
            .setSmallIcon(R.drawable.ic_stat)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pi)
            .build()
        try {
            NotificationManagerCompat.from(ctx).notify(id, n)
        } catch (e: SecurityException) {
            // POST_NOTIFICATIONS not granted; ignore.
        }
    }
}

object Settings {
    fun alertsEnabled(ctx: Context): Boolean =
        ctx.getSharedPreferences(Const.PREFS, Context.MODE_PRIVATE)
            .getBoolean(Const.KEY_ALERTS_ENABLED, false)

    fun setAlertsEnabled(ctx: Context, v: Boolean) {
        ctx.getSharedPreferences(Const.PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(Const.KEY_ALERTS_ENABLED, v).apply()
    }
}
