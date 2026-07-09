package net.ki4kao.terravita

import android.content.Context

object WidgetStore {
    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(Const.WIDGET_PREFS, Context.MODE_PRIVATE)

    fun setFeed(ctx: Context, widgetId: Int, feedId: String) {
        prefs(ctx).edit().putString("w_$widgetId", feedId).apply()
    }

    fun getFeed(ctx: Context, widgetId: Int): Feed {
        val id = prefs(ctx).getString("w_$widgetId", Feeds.DEFAULT_ID)
        return Feeds.byId(id)
    }

    fun remove(ctx: Context, widgetId: Int) {
        prefs(ctx).edit().remove("w_$widgetId").apply()
    }
}
