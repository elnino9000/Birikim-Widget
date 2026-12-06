package com.birikim.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews

class WidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_NEXT = "com.birikim.widget.NEXT_QUOTE"

        fun updateAll(ctx: Context) {
            val mgr = AppWidgetManager.getInstance(ctx)
            val ids = mgr.getAppWidgetIds(ComponentName(ctx, WidgetProvider::class.java))
            for (id in ids) push(ctx, mgr, id)
        }

        private fun openMain(ctx: Context): PendingIntent =
            PendingIntent.getActivity(ctx, 1, Intent(ctx, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

        private fun openAmount(ctx: Context, add: Boolean): PendingIntent {
            val i = Intent(ctx, AmountActivity::class.java)
                .putExtra(AmountActivity.EXTRA_ADD, add)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            return PendingIntent.getActivity(ctx, if (add) 2 else 3, i,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }

        private fun nextQuote(ctx: Context): PendingIntent {
            val i = Intent(ctx, WidgetProvider::class.java).setAction(ACTION_NEXT)
            return PendingIntent.getBroadcast(ctx, 4, i,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }

        private fun push(ctx: Context, mgr: AppWidgetManager, id: Int) {
            val rv = RemoteViews(ctx.packageName, R.layout.widget)
            val target = Store.target(ctx)
            rv.setImageViewBitmap(R.id.ring, Ring.make(Store.percent(ctx), 300))
            rv.setTextViewText(R.id.title, Store.name(ctx).uppercase(Store.TR))
            rv.setTextViewText(R.id.saved, Store.money(Store.saved(ctx)))
            rv.setTextViewText(R.id.target,
                if (target > 0) "/ ${Store.money(target)} hedef" else "Hedef koymak için dokun")
            val q = Quotes.today(ctx)
            rv.setTextViewText(R.id.quote, q.text)
            rv.setImageViewBitmap(R.id.bar, Bar.make(Store.percent(ctx), 1000, 84))

            rv.setOnClickPendingIntent(R.id.ring, openMain(ctx))
            rv.setOnClickPendingIntent(R.id.title, openMain(ctx))
            rv.setOnClickPendingIntent(R.id.saved, openMain(ctx))
            rv.setOnClickPendingIntent(R.id.target, openMain(ctx))
            rv.setOnClickPendingIntent(R.id.btnAdd, openAmount(ctx, true))
            rv.setOnClickPendingIntent(R.id.btnSub, openAmount(ctx, false))
            rv.setOnClickPendingIntent(R.id.quoteBox, nextQuote(ctx))
            mgr.updateAppWidget(id, rv)
        }
    }

    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action == ACTION_NEXT) {
            Store.nextQuote(ctx)
            updateAll(ctx)
            return
        }
        super.onReceive(ctx, intent)
    }

    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        for (id in ids) push(ctx, mgr, id)
    }

    override fun onAppWidgetOptionsChanged(ctx: Context, mgr: AppWidgetManager, id: Int, newOptions: Bundle) {
        push(ctx, mgr, id)
    }
}
