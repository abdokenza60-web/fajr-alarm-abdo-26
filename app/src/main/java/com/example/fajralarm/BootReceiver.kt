package com.example.fajralarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** كيعاود يبرمج المنبه من بعد إعادة تشغيل التيليفون أو تبديل الساعة/التوقيت. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AlarmScheduler.schedule(context)
    }
}
