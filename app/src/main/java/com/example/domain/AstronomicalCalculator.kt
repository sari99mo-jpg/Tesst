package com.example.domain

import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

object AstronomicalCalculator {

    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206

    private val hijriMonthsAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val hijriMonthsEn = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    private val weekdaysAr = listOf(
        "الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"
    )

    private val weekdaysEn = listOf(
        "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
    )

    private val gregorianMonthsAr = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    fun computeDailySchedule(
        city: CityLocation,
        calendar: Calendar,
        method: CalculationMethod,
        madhhab: AsrMadhhab,
        nightDivision: NightDivisionMethod,
        adhanOffsetMinutes: Int,
        iqamahOffsetMinutes: Int,
        use24Hour: Boolean,
        isArabic: Boolean
    ): DailyPrayerSchedule {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) // 1 = Sun, 6 = Fri

        val jd = julianDay(year, month, day) - city.longitude / (15.0 * 24.0)
        val sunPos = sunPosition(jd + 0.5)
        val decl = sunPos.first
        val eqt = sunPos.second

        val dhuhrHours = 12.0 + city.timeZoneHours - city.longitude / 15.0 - eqt
        val sunriseHours = dhuhrHours - hourAngle(city.latitude, decl, -0.8333) / 15.0
        val sunsetHours = dhuhrHours + hourAngle(city.latitude, decl, -0.8333) / 15.0
        val fajrHours = dhuhrHours - hourAngle(city.latitude, decl, -method.fajrAngle) / 15.0

        val asrAltDeg = Math.toDegrees(
            atan(1.0 / (madhhab.shadowFactor.toDouble() + tan(Math.toRadians(kotlin.math.abs(city.latitude - decl)))))
        )
        val asrHours = dhuhrHours + hourAngle(city.latitude, decl, asrAltDeg) / 15.0

        val ishaHours = if (method.ishaMinutesAfterMaghrib != null) {
            sunsetHours + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            dhuhrHours + hourAngle(city.latitude, decl, -method.ishaAngle) / 15.0
        }

        val duhaHours = sunriseHours + 15.0 / 60.0

        // Night duration from Maghrib to next Fajr
        val nightDurationHours = (fajrHours + 24.0) - sunsetHours
        val midnightHours = (sunsetHours + nightDurationHours / 2.0) % 24.0
        val lastThirdHours = (sunsetHours + nightDurationHours * 2.0 / 3.0) % 24.0

        val offsetHours = adhanOffsetMinutes / 60.0

        val fajrMin = toMinutes(fajrHours + offsetHours)
        val sunriseMin = toMinutes(sunriseHours)
        val duhaMin = toMinutes(duhaHours)
        val dhuhrMin = toMinutes(dhuhrHours + offsetHours)
        val asrMin = toMinutes(asrHours + offsetHours)
        val maghribMin = toMinutes(sunsetHours + offsetHours)
        val ishaMin = toMinutes(ishaHours + offsetHours)
        val midnightMin = toMinutes(midnightHours)
        val lastThirdMin = toMinutes(lastThirdHours)

        val nowSeconds = calendar.get(Calendar.HOUR_OF_DAY) * 3600L +
            calendar.get(Calendar.MINUTE) * 60L +
            calendar.get(Calendar.SECOND)

        val isFriday = dayOfWeek == Calendar.FRIDAY

        val rawList = mutableListOf(
            PrayerDef(PrayerType.FAJR, "الفجر", "Fajr", fajrMin, false),
            PrayerDef(PrayerType.SUNRISE, "الشروق", "Sunrise", sunriseMin, false),
            PrayerDef(PrayerType.DUHA, "الضحى", "Duha", duhaMin, true),
            PrayerDef(
                PrayerType.DHUHR,
                if (isFriday) "الجمعة" else "الظهر",
                if (isFriday) "Jummah" else "Dhuhr",
                dhuhrMin,
                false
            ),
            PrayerDef(PrayerType.ASR, "العصر", "Asr", asrMin, false),
            PrayerDef(PrayerType.MAGHRIB, "المغرب", "Maghrib", maghribMin, false),
            PrayerDef(PrayerType.ISHA, "العشاء", "Isha", ishaMin, false),
            if (nightDivision == NightDivisionMethod.LAST_THIRD) {
                PrayerDef(PrayerType.LAST_THIRD, "الثلث الأخير", "Last Third", lastThirdMin, true)
            } else {
                PrayerDef(PrayerType.MIDNIGHT, "منتصف الليل", "Midnight", midnightMin, true)
            }
        )

        // Next prayer calculation among primary prayers + sunrise
        val mainPrayers = rawList.filter { !it.isNightOrVoluntary }
        val nextDef = mainPrayers.firstOrNull { it.minuteOfDay * 60L > nowSeconds } ?: mainPrayers.first()
        val prevDef = mainPrayers.lastOrNull { it.minuteOfDay * 60L <= nowSeconds } ?: mainPrayers.last()

        val countdownSec = if (nextDef.minuteOfDay * 60L > nowSeconds) {
            nextDef.minuteOfDay * 60L - nowSeconds
        } else {
            (24L * 3600L - nowSeconds) + nextDef.minuteOfDay * 60L
        }

        val spanSec = if (nextDef.minuteOfDay > prevDef.minuteOfDay) {
            (nextDef.minuteOfDay - prevDef.minuteOfDay) * 60L
        } else {
            (24 * 60 - prevDef.minuteOfDay + nextDef.minuteOfDay) * 60L
        }.coerceAtLeast(1L)

        val elapsedSec = (spanSec - countdownSec).coerceIn(0L, spanSec)
        val progress = (elapsedSec.toFloat() / spanSec.toFloat()).coerceIn(0.04f, 1f)

        val entries = rawList.map { def ->
            PrayerTimeEntry(
                type = def.type,
                nameAr = def.nameAr,
                nameEn = def.nameEn,
                minuteOfDay = def.minuteOfDay,
                formattedTime = formatMinute(def.minuteOfDay, use24Hour, isArabic),
                isNext = def.type == nextDef.type,
                isNightOrVoluntary = def.isNightOrVoluntary
            )
        }

        val nextEntry = entries.first { it.type == nextDef.type }
        val hijri = gregorianToHijri(calendar)
        val gregMonthAr = gregorianMonthsAr[(month - 1).coerceIn(0, 11)]
        val gregText = if (isArabic) {
            "$day $gregMonthAr $year م"
        } else {
            String.format(Locale.US, "%02d/%02d/%04d", day, month, year)
        }

        // Suhoor ends 10 min before Fajr (Imsak)
        val imsakMin = (fajrMin - 10 + 1440) % 1440

        return DailyPrayerSchedule(
            city = city,
            hijriDate = hijri,
            gregorianDateText = gregText,
            entries = entries,
            nextPrayer = nextEntry,
            countdownSeconds = countdownSec,
            progressFraction = progress,
            suhoorEndsFormatted = formatMinute(imsakMin, use24Hour, isArabic),
            iftarFormatted = formatMinute(maghribMin, use24Hour, isArabic)
        )
    }

    private data class PrayerDef(
        val type: PrayerType,
        val nameAr: String,
        val nameEn: String,
        val minuteOfDay: Int,
        val isNightOrVoluntary: Boolean
    )

    private fun toMinutes(hours: Double): Int {
        val wrapped = ((hours % 24.0) + 24.0) % 24.0
        return (wrapped * 60.0).roundToInt() % 1440
    }

    fun formatMinute(minuteOfDay: Int, use24Hour: Boolean, isArabic: Boolean): String {
        val h24 = (minuteOfDay / 60) % 24
        val m = minuteOfDay % 60
        if (use24Hour) {
            return String.format(Locale.US, "%02d:%02d", h24, m)
        }
        val isPm = h24 >= 12
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        val suffix = if (isArabic) {
            if (isPm) "م" else "ص"
        } else {
            if (isPm) "PM" else "AM"
        }
        return String.format(Locale.US, "%d:%02d %s", h12, m, suffix)
    }

    fun formatCountdown(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val h = safe / 3600
        val m = (safe % 3600) / 60
        val s = safe % 60
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    fun computeQiblaBearing(latDeg: Double, lonDeg: Double): Double {
        val phi1 = Math.toRadians(latDeg)
        val phi2 = Math.toRadians(KAABA_LAT)
        val deltaLambda = Math.toRadians(KAABA_LON - lonDeg)
        val y = sin(deltaLambda)
        val x = cos(phi1) * tan(phi2) - sin(phi1) * cos(deltaLambda)
        val bearing = Math.toDegrees(atan2(y, x))
        return (bearing + 360.0) % 360.0
    }

    fun computeDistanceToKaabaKm(latDeg: Double, lonDeg: Double): Int {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(KAABA_LAT - latDeg)
        val dLon = Math.toRadians(KAABA_LON - lonDeg)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(latDeg)) * cos(Math.toRadians(KAABA_LAT)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
        return (earthRadiusKm * c).roundToInt()
    }

    fun bearingDirectionLabel(bearingDeg: Double, isArabic: Boolean): String {
        val idx = (((bearingDeg + 22.5) % 360.0) / 45.0).toInt()
        return if (isArabic) {
            listOf("شمال", "شمال شرق", "شرق", "جنوب شرق", "جنوب", "جنوب غرب", "غرب", "شمال غرب")[idx]
        } else {
            listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")[idx]
        }
    }

    fun gregorianToHijri(calendar: Calendar): HijriDate {
        val y = calendar.get(Calendar.YEAR)
        val m = calendar.get(Calendar.MONTH) + 1
        val d = calendar.get(Calendar.DAY_OF_MONTH)
        val wdIdx = (calendar.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)

        val jd = floor(julianDay(y, m, d) + 0.5).toLong()
        val l0 = jd - 1948440L + 10632L
        val n = (l0 - 1L) / 10631L
        val l1 = l0 - 10631L * n + 354L
        val j = ((10985L - l1) / 5316L) * ((50L * l1) / 17719L) +
            (l1 / 5670L) * ((43L * l1) / 15238L)
        val l2 = l1 - ((30L - j) / 15L) * ((17719L * j) / 50L) -
            (j / 16L) * ((15238L * j) / 43L) + 29L
        val hMonth = ((24L * l2) / 709L).toInt()
        val hDay = (l2 - (709L * hMonth) / 24L).toInt()
        val hYear = (30L * n + j - 30L).toInt()

        val safeMonth = hMonth.coerceIn(1, 12)
        return HijriDate(
            day = hDay.coerceIn(1, 30),
            month = safeMonth,
            year = hYear,
            monthNameAr = hijriMonthsAr[safeMonth - 1],
            monthNameEn = hijriMonthsEn[safeMonth - 1],
            weekdayAr = weekdaysAr[wdIdx],
            weekdayEn = weekdaysEn[wdIdx]
        )
    }

    fun buildUpcomingOccasions(currentHijri: HijriDate): List<HijriOccasion> {
        fun daysUntil(targetMonth: Int, targetDay: Int): Int {
            val curTotal = (currentHijri.month - 1) * 29.53 + currentHijri.day
            var tgtTotal = (targetMonth - 1) * 29.53 + targetDay
            if (tgtTotal < curTotal) tgtTotal += 354.37
            return (tgtTotal - curTotal).roundToInt().coerceAtLeast(0)
        }

        val nextYear = if (currentHijri.month > 1) currentHijri.year + 1 else currentHijri.year

        val raw = listOf(
            HijriOccasion(
                id = "ramadan",
                titleAr = "شهر رمضان المبارك",
                titleEn = "Ramadan",
                hijriLabelAr = "1 رمضان ${if (currentHijri.month > 9) currentHijri.year + 1 else currentHijri.year} هـ",
                hijriLabelEn = "1 Ramadan",
                remainingDays = daysUntil(9, 1),
                descriptionAr = "شهر الصيام والقيام وتلاوة القرآن الكريم.",
                badgeTag = "صيام"
            ),
            HijriOccasion(
                id = "laylat_qadr",
                titleAr = "ليلة القدر المباركة",
                titleEn = "Laylat al-Qadr",
                hijriLabelAr = "27 رمضان",
                hijriLabelEn = "27 Ramadan",
                remainingDays = daysUntil(9, 27),
                descriptionAr = "ليلة خير من ألف شهر، في العشر الأواخر من رمضان.",
                badgeTag = "قيام"
            ),
            HijriOccasion(
                id = "eid_fitr",
                titleAr = "عيد الفطر السعيد",
                titleEn = "Eid al-Fitr",
                hijriLabelAr = "1 شوال",
                hijriLabelEn = "1 Shawwal",
                remainingDays = daysUntil(10, 1),
                descriptionAr = "فرحة إتمام الصيام وزكاة الفطر وصلة الأرحام.",
                badgeTag = "عيد"
            ),
            HijriOccasion(
                id = "arafah",
                titleAr = "يوم عرفة",
                titleEn = "Day of Arafah",
                hijriLabelAr = "9 ذو الحجة",
                hijriLabelEn = "9 Dhu al-Hijjah",
                remainingDays = daysUntil(12, 9),
                descriptionAr = "صيامه يكفّر سنتين، وأعظم أيام الدعاء والذكر.",
                badgeTag = "صيام مستحب"
            ),
            HijriOccasion(
                id = "eid_adha",
                titleAr = "عيد الأضحى المبارك",
                titleEn = "Eid al-Adha",
                hijriLabelAr = "10 ذو الحجة",
                hijriLabelEn = "10 Dhu al-Hijjah",
                remainingDays = daysUntil(12, 10),
                descriptionAr = "يوم النحر والأضاحي وتكبيرات العيد.",
                badgeTag = "عيد"
            ),
            HijriOccasion(
                id = "hijri_new_year",
                titleAr = "رأس السنة الهجرية",
                titleEn = "Islamic New Year",
                hijriLabelAr = "1 محرم $nextYear هـ",
                hijriLabelEn = "1 Muharram $nextYear AH",
                remainingDays = daysUntil(1, 1),
                descriptionAr = "بداية العام الهجري الجديد وتجديد النية والطاعة.",
                badgeTag = "مناسبة"
            ),
            HijriOccasion(
                id = "ashura",
                titleAr = "يوم عاشوراء",
                titleEn = "Day of Ashura",
                hijriLabelAr = "10 محرم",
                hijriLabelEn = "10 Muharram",
                remainingDays = daysUntil(1, 10),
                descriptionAr = "صيامه يكفّر السنة الماضية، ويُستحب صيام تاسوعاء معه.",
                badgeTag = "صيام مستحب"
            ),
            HijriOccasion(
                id = "mawlid",
                titleAr = "ذكرى المولد النبوي",
                titleEn = "Prophetic Birthday",
                hijriLabelAr = "12 ربيع الأول",
                hijriLabelEn = "12 Rabi' al-Awwal",
                remainingDays = daysUntil(3, 12),
                descriptionAr = "الإكثار من الصلاة على النبي محمد ﷺ ودراسة سيرته.",
                badgeTag = "سيرة"
            )
        )
        return raw.sortedBy { it.remainingDays }
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(Math.toRadians(g)) + 0.020 * sin(Math.toRadians(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(atan2(cos(Math.toRadians(e)) * sin(Math.toRadians(l)), cos(Math.toRadians(l)))) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = Math.toDegrees(asin(sin(Math.toRadians(e)) * sin(Math.toRadians(l))))
        return decl to eqt
    }

    private fun hourAngle(latDeg: Double, declDeg: Double, angleDeg: Double): Double {
        val latRad = Math.toRadians(latDeg)
        val declRad = Math.toRadians(declDeg)
        val angRad = Math.toRadians(angleDeg)
        val cosH = (sin(angRad) - sin(latRad) * sin(declRad)) / (cos(latRad) * cos(declRad))
        val clamped = cosH.coerceIn(-0.9999, 0.9999)
        return Math.toDegrees(acos(clamped))
    }

    private fun fixAngle(a: Double): Double {
        val res = a % 360.0
        return if (res < 0) res + 360.0 else res
    }

    private fun fixHour(a: Double): Double {
        val res = a % 24.0
        return if (res < 0) res + 24.0 else res
    }
}
