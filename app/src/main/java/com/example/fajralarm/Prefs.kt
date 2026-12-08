package com.example.fajralarm

import android.content.Context

object Prefs {
    private fun sp(c: Context) = c.getSharedPreferences("fajr", Context.MODE_PRIVATE)

    fun enabled(c: Context): Boolean = sp(c).getBoolean("enabled", false)
    fun setEnabled(c: Context, v: Boolean) = sp(c).edit().putBoolean("enabled", v).apply()

    fun soundUri(c: Context): String? = sp(c).getString("sound", null)
    fun setSoundUri(c: Context, v: String?) = sp(c).edit().putString("sound", v).apply()

    /** الفرق بالدقائق على وقت الفجر (موجب = من بعد الفجر) */
    fun offsetMin(c: Context): Int = sp(c).getInt("offset", 0)
    fun setOffsetMin(c: Context, v: Int) = sp(c).edit().putInt("offset", v).apply()
}
