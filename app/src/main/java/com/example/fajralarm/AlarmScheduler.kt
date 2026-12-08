package com.example.fajralarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.time.ZonedDateTime

object AlarmScheduler {

    /** وقت المنبه الجاي (اليوم إلا باقي، وإلا غدا). */
    fun nextTrigger(ctx: Context): ZonedDateTime {
        val zone = FajrCalculator.ZONE
        val now = ZonedDateTime.now(zone)
        val off = Prefs.offsetMin(ctx).toLong()
        var day = now.toLocalDate()
        var t = FajrCalculator.fajr(day, zone).plusMinutes(off)
        if (t.isBefore(now.plusSeconds(60))) {
            day = day.plusDays(1)
            t = FajrCalculator.fajr(day, zone).plusMinutes(off)
        }
        return t
    }

    private fun alarmIntent(ctx: Context): PendingIntent = PendingIntent.getBroadcast(
        ctx, 100,
        Intent(ctx, AlarmReceiver::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    fun schedule(ctx: Context) {
        if (!Prefs.enabled(ctx)) {
            cancel(ctx)
            return
        }
        val am = ctx.getSystemService(AlarmManager::class.java)
        val showIntent = PendingIntent.getActivity(
            ctx, 101,
            Intent(ctx, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val triggerAt = nextTrigger(ctx).toInstant().toEpochMilli()
        // setAlarmClock هو الأدق وما كيحتاجش صلاحية SCHEDULE_EXACT_ALARM
        am.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAt, showIntent), alarmIntent(ctx))
    }

    fun cancel(ctx: Context) {
        ctx.getSystemService(AlarmManager::class.java).cancel(alarmIntent(ctx))
    }
}
