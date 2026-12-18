package com.example

import com.example.data.IslamicCatalog
import com.example.domain.AsrMadhhab
import com.example.domain.AstronomicalCalculator
import com.example.domain.CalculationMethod
import com.example.domain.NightDivisionMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.GregorianCalendar

class ExampleUnitTest {
    @Test
    fun qiblaBearingForBahrainIsWestSouthWest() {
        val qalali = IslamicCatalog.cities.first { it.id == "qalali" }
        val bearing = AstronomicalCalculator.computeQiblaBearing(qalali.latitude, qalali.longitude)
        assertTrue("Expected bearing around 246 deg, got $bearing", bearing in 240.0..252.0)
    }

    @Test
    fun dailyPrayerScheduleOrdersPrayersChronologically() {
        val qalali = IslamicCatalog.cities.first { it.id == "qalali" }
        val cal = GregorianCalendar(2026, Calendar.DECEMBER, 18, 4, 20, 0)
        val schedule = AstronomicalCalculator.computeDailySchedule(
            city = qalali,
            calendar = cal,
            method = CalculationMethod.UMM_AL_QURA,
            madhhab = AsrMadhhab.SHAFI,
            nightDivision = NightDivisionMethod.MIDNIGHT,
            adhanOffsetMinutes = 0,
            iqamahOffsetMinutes = 15,
            use24Hour = false,
            isArabic = true
        )
        assertEquals(8, schedule.entries.size)
        val fajr = schedule.entries[0].minuteOfDay
        val sunrise = schedule.entries[1].minuteOfDay
        val dhuhr = schedule.entries[3].minuteOfDay
        val asr = schedule.entries[4].minuteOfDay
        val maghrib = schedule.entries[5].minuteOfDay
        val isha = schedule.entries[6].minuteOfDay
        assertTrue(fajr < sunrise && sunrise < dhuhr && dhuhr < asr && asr < maghrib && maghrib < isha)
    }
}
