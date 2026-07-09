package net.ki4kao.terravita

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.Switch
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val sw = findViewById<Switch>(R.id.sw_alerts)
        val test = findViewById<Button>(R.id.btn_test)

        sw.isChecked = Settings.alertsEnabled(this)
        sw.setOnCheckedChangeListener { _, checked ->
            Settings.setAlertsEnabled(this, checked)
            if (checked) {
                ensureNotifPermission()
                Scheduler.scheduleAlerts(this)
                Toast.makeText(this, "Alerts enabled", Toast.LENGTH_SHORT).show()
            } else {
                Scheduler.cancelAlerts(this)
                Toast.makeText(this, "Alerts disabled", Toast.LENGTH_SHORT).show()
            }
        }

        test.setOnClickListener {
            ensureNotifPermission()
            Notifier.notify(
                this, 9001,
                "TerraVita test notification",
                "Notifications are working. Space-weather and seismic alerts will arrive here."
            )
        }
    }

    private fun ensureNotifPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 43)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
