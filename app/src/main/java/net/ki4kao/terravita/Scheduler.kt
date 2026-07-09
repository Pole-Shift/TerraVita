package net.ki4kao.terravita

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object Scheduler {
    private fun netConstraints() = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    fun scheduleAlerts(ctx: Context) {
        val req = PeriodicWorkRequestBuilder<AlertWorker>(15, TimeUnit.MINUTES)
            .setConstraints(netConstraints())
            .build()
        WorkManager.getInstance(ctx)
            .enqueueUniquePeriodicWork(Const.WORK_ALERTS, ExistingPeriodicWorkPolicy.UPDATE, req)
    }

    fun cancelAlerts(ctx: Context) {
        WorkManager.getInstance(ctx).cancelUniqueWork(Const.WORK_ALERTS)
    }

    /** Periodic widget refresh (kept alive while at least one widget exists). */
    fun scheduleWidgetRefresh(ctx: Context) {
        val req = PeriodicWorkRequestBuilder<WidgetRefreshWorker>(30, TimeUnit.MINUTES)
            .setConstraints(netConstraints())
            .build()
        WorkManager.getInstance(ctx)
            .enqueueUniquePeriodicWork(Const.WORK_WIDGET, ExistingPeriodicWorkPolicy.KEEP, req)
    }

    fun cancelWidgetRefresh(ctx: Context) {
        WorkManager.getInstance(ctx).cancelUniqueWork(Const.WORK_WIDGET)
    }

    /** One-off immediate refresh (e.g. after config or manual update). */
    fun refreshWidgetsNow(ctx: Context) {
        val req = OneTimeWorkRequestBuilder<WidgetRefreshWorker>()
            .setConstraints(netConstraints())
            .build()
        WorkManager.getInstance(ctx)
            .enqueueUniqueWork(Const.WORK_WIDGET + "_once", ExistingWorkPolicy.REPLACE, req)
    }
}
