package com.example.fajralarm

import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToLong
import kotlin.math.sin

/**
 * حساب وقت الفجر للدار البيضاء (بلا إنترنت).
 * زاوية الفجر 19° (المعتمدة فـ المغرب). ممكن يكون فرق دقيقة أو جوج مع التقويم الرسمي،
 * وتقدر تعدلو من الإعدادات (الفرق بالدقائق).
 */
object FajrCalculator {
    const val LAT = 33.5731
    const val LON = -7.5898
    const val FAJR_ANGLE = 19.0
    val ZONE: ZoneId = ZoneId.of("Africa/Casablanca")

    private fun rad(d: Double) = Math.toRadians(d)
    private fun deg(r: Double) = Math.toDegrees(r)
    private fun fix(a: Double, m: Double) = a - m * floor(a / m)

    fun fajr(date: LocalDate, zone: ZoneId = ZONE): ZonedDateTime {
        // عدد الأيام من J2000 (الزوال ديال UT)
        val d = date.toEpochDay() - 10957.0

        val g = fix(357.529 + 0.98560028 * d, 360.0)
        val q = fix(280.459 + 0.98564736 * d, 360.0)
        val l = fix(q + 1.915 * sin(rad(g)) + 0.020 * sin(rad(2 * g)), 360.0)
        val e = 23.439 - 0.00000036 * d

        val ra = fix(deg(atan2(cos(rad(e)) * sin(rad(l)), cos(rad(l)))) / 15.0, 24.0)
        val eqt = fix(q / 15.0 - ra + 12.0, 24.0) - 12.0   // معادلة الزمن بالساعات
        val decl = asin(sin(rad(e)) * sin(rad(l)))

        val transit = 12.0 - LON / 15.0 - eqt              // الزوال بتوقيت UT

        val cosH = (-sin(rad(FAJR_ANGLE)) - sin(rad(LAT)) * sin(decl)) /
            (cos(rad(LAT)) * cos(decl))
        val h = deg(acos(cosH.coerceIn(-1.0, 1.0))) / 15.0

        val seconds = ((transit - h) * 3600.0).roundToLong()
        val instant = date.atStartOfDay(ZoneOffset.UTC).toInstant().plusSeconds(seconds)
        return instant.atZone(zone)
    }
}
