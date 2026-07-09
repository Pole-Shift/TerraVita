package net.ki4kao.terravita

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class WidgetConfigActivity : AppCompatActivity() {

    private var widgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Default result: if the user backs out, the placement is cancelled.
        setResult(Activity.RESULT_CANCELED)

        widgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) { finish(); return }

        setContentView(R.layout.activity_widget_config)
        val list = findViewById<LinearLayout>(R.id.config_list)

        addHeader(list, "IMAGERY")
        Feeds.ALL.filter { it.type == FeedType.IMAGE }.forEach { addFeedButton(list, it) }
        addHeader(list, "DATA VALUES")
        Feeds.ALL.filter { it.type == FeedType.TEXT }.forEach { addFeedButton(list, it) }
    }

    private fun addHeader(parent: LinearLayout, text: String) {
        val tv = TextView(this)
        tv.text = text
        tv.setTextColor(0xFFFFB000.toInt())
        tv.textSize = 12f
        tv.setPadding(8, 24, 8, 6)
        parent.addView(tv)
    }

    private fun addFeedButton(parent: LinearLayout, feed: Feed) {
        val b = Button(this)
        b.text = feed.label
        b.isAllCaps = false
        b.gravity = Gravity.START or Gravity.CENTER_VERTICAL
        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        lp.setMargins(0, 4, 0, 4)
        b.layoutParams = lp
        b.setOnClickListener { choose(feed) }
        parent.addView(b)
    }

    private fun choose(feed: Feed) {
        WidgetStore.setFeed(this, widgetId, feed.id)
        val mgr = AppWidgetManager.getInstance(this)
        TerraVitaWidget.showLoading(this, mgr, widgetId)
        Scheduler.scheduleWidgetRefresh(this)
        Scheduler.refreshWidgetsNow(this)
        val result = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
        setResult(Activity.RESULT_OK, result)
        finish()
    }
}
