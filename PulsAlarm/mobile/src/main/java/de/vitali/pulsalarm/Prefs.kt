package de.vitali.pulsalarm

import android.content.Context

object Prefs {
    private fun sp(ctx: Context) = ctx.applicationContext.getSharedPreferences("puls", Context.MODE_PRIVATE)

    fun high(ctx: Context) = sp(ctx).getInt("high", 139)
    fun low(ctx: Context) = sp(ctx).getInt("low", 135)
    fun repeatSec(ctx: Context) = sp(ctx).getInt("repeat", 60)

    fun save(ctx: Context, high: Int, low: Int, repeat: Int) {
        sp(ctx).edit().putInt("high", high).putInt("low", low).putInt("repeat", repeat).apply()
    }
}
