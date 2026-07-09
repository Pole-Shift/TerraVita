package net.ki4kao.terravita

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class WidgetRefreshWorker(ctx: Context, params: WorkerParameters) :
    CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        val ctx = applicationContext
        val mgr = AppWidgetManager.getInstance(ctx)
        val ids = mgr.getAppWidgetIds(ComponentName(ctx, TerraVitaWidget::class.java))
        for (id in ids) {
            try { TerraVitaWidget.render(ctx, mgr, id) } catch (e: Exception) { /* ignore */ }
        }
        return Result.success()
    }
}
