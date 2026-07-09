package net.ki4kao.terravita

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TerraVitaWidget : AppWidgetProvider() {

    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        // Paint a quick loading state (no network on main thread), then refresh in a worker.
        for (id in ids) showLoading(ctx, mgr, id)
        Scheduler.refreshWidgetsNow(ctx)
    }

    override fun onEnabled(ctx: Context) {
        Scheduler.scheduleWidgetRefresh(ctx)
    }

    override fun onDisabled(ctx: Context) {
        Scheduler.cancelWidgetRefresh(ctx)
    }

    override fun onDeleted(ctx: Context, ids: IntArray) {
        for (id in ids) WidgetStore.remove(ctx, id)
    }

    companion object {
        private fun clickIntent(ctx: Context, id: Int): PendingIntent {
            val i = Intent(ctx, SplashActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            return PendingIntent.getActivity(
                ctx, id, i,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun ts(): String =
            SimpleDateFormat("HH:mm", Locale.US).format(Date())

        fun showLoading(ctx: Context, mgr: AppWidgetManager, id: Int) {
            val feed = WidgetStore.getFeed(ctx, id)
            val v = RemoteViews(ctx.packageName, R.layout.widget_terravita)
            v.setTextViewText(R.id.w_label, feed.label)
            v.setTextViewText(R.id.w_updated, "")
            v.setViewVisibility(R.id.w_img, View.GONE)
            v.setViewVisibility(R.id.w_value, View.VISIBLE)
            v.setTextViewText(R.id.w_value, "…")
            v.setOnClickPendingIntent(R.id.w_root, clickIntent(ctx, id))
            mgr.updateAppWidget(id, v)
        }

        /** Fetches data and paints the widget. Must be called off the main thread. */
        fun render(ctx: Context, mgr: AppWidgetManager, id: Int) {
            val feed = WidgetStore.getFeed(ctx, id)
            val v = RemoteViews(ctx.packageName, R.layout.widget_terravita)
            v.setTextViewText(R.id.w_label, feed.label)
            v.setOnClickPendingIntent(R.id.w_root, clickIntent(ctx, id))

            if (feed.type == FeedType.IMAGE) {
                val bmp = Net.getBitmap(feed.url)
                if (bmp != null) {
                    v.setViewVisibility(R.id.w_value, View.GONE)
                    v.setViewVisibility(R.id.w_img, View.VISIBLE)
                    v.setImageViewBitmap(R.id.w_img, bmp)
                } else {
                    v.setViewVisibility(R.id.w_img, View.GONE)
                    v.setViewVisibility(R.id.w_value, View.VISIBLE)
                    v.setTextViewText(R.id.w_value, "unavailable")
                }
            } else {
                val value = Net.textValue(feed) ?: "unavailable"
                v.setViewVisibility(R.id.w_img, View.GONE)
                v.setViewVisibility(R.id.w_value, View.VISIBLE)
                v.setTextViewText(R.id.w_value, value)
            }
            v.setTextViewText(R.id.w_updated, ts())
            mgr.updateAppWidget(id, v)
        }
    }
}
