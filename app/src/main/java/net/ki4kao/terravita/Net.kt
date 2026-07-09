package net.ki4kao.terravita

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object Net {
    private const val UA =
        "Mozilla/5.0 (Linux; Android) TerraVita/1.0"

    private fun open(url: String): HttpURLConnection {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15000
        c.readTimeout = 20000
        c.instanceFollowRedirects = true
        c.setRequestProperty("User-Agent", UA)
        c.setRequestProperty("Accept", "*/*")
        return c
    }

    fun getString(url: String): String? = try {
        val c = open(url)
        c.inputStream.use { it.readBytes().toString(Charsets.UTF_8) }
    } catch (e: Exception) { null }

    fun getBitmap(url: String): Bitmap? = try {
        val c = open(url)
        c.inputStream.use { BitmapFactory.decodeStream(it) }
    } catch (e: Exception) { null }

    /** Returns a short display string for a TEXT feed, or null on failure. */
    fun textValue(feed: Feed): String? {
        val body = getString(feed.url) ?: return null
        return try {
            when (feed.id) {
                "kp" -> {
                    val a = JSONArray(body)
                    val row = a.getJSONArray(a.length() - 1)
                    "Kp " + trimNum(row.getString(1))
                }
                "wind_speed" -> {
                    val a = JSONArray(body)
                    val row = a.getJSONArray(a.length() - 1)
                    Math.round(row.getString(2).toDouble()).toString() + " km/s"
                }
                "imf_bz" -> {
                    val a = JSONArray(body)
                    val row = a.getJSONArray(a.length() - 1)
                    "Bz " + trimNum(row.getString(3)) + " nT"
                }
                "xray_class" -> {
                    val o = JSONObject(body)
                    val cls = optStr(o, "current_class") ?: optStr(o, "max_class") ?: "—"
                    "X-ray $cls"
                }
                "quake" -> {
                    val o = JSONObject(body)
                    val feats = o.getJSONArray("features")
                    if (feats.length() == 0) return "No recent M4.5+"
                    val p = feats.getJSONObject(0).getJSONObject("properties")
                    "M" + trimNum(p.get("mag").toString()) + " · " + p.getString("place")
                }
                else -> null
            }
        } catch (e: Exception) { null }
    }

    private fun optStr(o: JSONObject, k: String): String? {
        return if (o.has(k) && !o.isNull(k)) o.getString(k) else null
    }

    private fun trimNum(s: String): String {
        return try {
            val d = s.toDouble()
            if (d == Math.floor(d)) d.toInt().toString() else String.format("%.2f", d)
        } catch (e: Exception) { s }
    }
}
