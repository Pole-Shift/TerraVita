package net.ki4kao.terravita

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import org.json.JSONArray
import org.json.JSONObject

class AlertWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        val ctx = applicationContext
        if (!Settings.alertsEnabled(ctx)) return Result.success()
        try { checkFlare(ctx) } catch (e: Exception) { /* ignore */ }
        try { checkQuake(ctx) } catch (e: Exception) { /* ignore */ }
        return Result.success()
    }

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(Const.PREFS, Context.MODE_PRIVATE)

    private fun checkFlare(ctx: Context) {
        val body = Net.getString(
            "https://services.swpc.noaa.gov/json/goes/primary/xray-flares-latest.json"
        ) ?: return
        val o = JSONObject(body)
        val cls = (if (o.has("max_class") && !o.isNull("max_class")) o.getString("max_class") else "")
        if (cls.isEmpty()) return
        val level = cls.first().uppercaseChar()
        if (level != 'M' && level != 'X') return
        val key = (if (o.has("max_time") && !o.isNull("max_time")) o.getString("max_time") else "") + "_" + cls
        val last = prefs(ctx).getString(Const.KEY_LAST_FLARE, "")
        if (key == last) return
        prefs(ctx).edit().putString(Const.KEY_LAST_FLARE, key).apply()
        Notifier.notify(ctx, 1001, "Solar flare: $cls", "A class $cls X-ray flare has been detected.")
    }

    private fun checkQuake(ctx: Context) {
        val body = Net.getString(
            "https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/4.5_hour.geojson"
        ) ?: return
        val feats: JSONArray = JSONObject(body).getJSONArray("features")
        if (feats.length() == 0) return
        // pick the largest in the window
        var best: JSONObject? = null
        var bestMag = -1.0
        for (i in 0 until feats.length()) {
            val f = feats.getJSONObject(i)
            val m = f.getJSONObject("properties").optDouble("mag", 0.0)
            if (m > bestMag) { bestMag = m; best = f }
        }
        val f = best ?: return
        val id = f.getString("id")
        val last = prefs(ctx).getString(Const.KEY_LAST_QUAKE, "")
        if (id == last) return
        prefs(ctx).edit().putString(Const.KEY_LAST_QUAKE, id).apply()
        val p = f.getJSONObject("properties")
        val mag = String.format("%.1f", p.optDouble("mag", 0.0))
        Notifier.notify(ctx, 1002, "Earthquake M$mag", p.optString("place", "Significant earthquake"))
    }
}
