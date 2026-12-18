package com.example.domain

enum class CalculationMethod(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int? = null
) {
    UMM_AL_QURA("umm_al_qura", "تقويم أم القرى", "Umm al-Qura", 18.5, 0.0, 90),
    MWL("mwl", "رابطة العالم الإسلامي", "Muslim World League", 18.0, 17.0, null),
    EGYPT("egypt", "الهيئة المصرية للمساحة", "Egyptian Authority", 19.5, 17.5, null),
    KARACHI("karachi", "جامعة العلوم الإسلامية بكراتشي", "Karachi", 18.0, 18.0, null),
    ISNA("isna", "الجمعية الإسلامية بأمريكا الشمالية", "ISNA", 15.0, 15.0, null)
}

enum class AsrMadhhab(val id: String, val nameAr: String, val nameEn: String, val shadowFactor: Int) {
    SHAFI("shafi", "الجمهور (الشافعي والمالكي والحنبلي)", "Standard (Shafi'i / Maliki / Hanbali)", 1),
    HANAFI("hanafi", "المذهب الحنفي", "Hanafi", 2)
}

enum class NightDivisionMethod(val id: String, val nameAr: String, val nameEn: String) {
    MIDNIGHT("midnight", "منتصف الليل", "Middle of the Night"),
    LAST_THIRD("last_third", "الثلث الأخير من الليل", "Last Third of the Night")
}

enum class AdhanAlertMode(val id: String, val nameAr: String, val nameEn: String) {
    FULL_ADHAN("full", "الأذان الكامل", "Full Adhan"),
    TAKBIR_ONLY("takbir", "تكبير فقط", "Takbir Only"),
    SILENT("silent", "صامت", "Silent")
}

enum class PrayerType(val key: String, val isPrimaryDaily: Boolean) {
    FAJR("fajr", true),
    SUNRISE("sunrise", false),
    DUHA("duha", false),
    DHUHR("dhuhr", true),
    ASR("asr", true),
    MAGHRIB("maghrib", true),
    ISHA("isha", true),
    MIDNIGHT("midnight", false),
    LAST_THIRD("last_third", false)
}

data class CityLocation(
    val id: String,
    val nameAr: String,
    val regionAr: String,
    val nameEn: String,
    val regionEn: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneHours: Double
) {
    fun displayLabel(isArabic: Boolean): String =
        if (isArabic) "$nameAr، $regionAr" else "$nameEn, $regionEn"
}

data class PrayerTimeEntry(
    val type: PrayerType,
    val nameAr: String,
    val nameEn: String,
    val minuteOfDay: Int,
    val formattedTime: String,
    val isNext: Boolean,
    val isNightOrVoluntary: Boolean = false
)

data class HijriDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val monthNameAr: String,
    val monthNameEn: String,
    val weekdayAr: String,
    val weekdayEn: String
) {
    fun formatFull(isArabic: Boolean): String = if (isArabic) {
        "$weekdayAr، $day $monthNameAr $year هـ"
    } else {
        "$weekdayEn, $day $monthNameEn $year AH"
    }
}

data class DailyPrayerSchedule(
    val city: CityLocation,
    val hijriDate: HijriDate,
    val gregorianDateText: String,
    val entries: List<PrayerTimeEntry>,
    val nextPrayer: PrayerTimeEntry,
    val countdownSeconds: Long,
    val progressFraction: Float,
    val suhoorEndsFormatted: String,
    val iftarFormatted: String
)

data class HijriOccasion(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val hijriLabelAr: String,
    val hijriLabelEn: String,
    val remainingDays: Int,
    val descriptionAr: String,
    val badgeTag: String
)

data class AyahItem(
    val numberInSurah: Int,
    val arabicText: String,
    val tafsirHintAr: String
)

data class SurahInfo(
    val number: Int,
    val nameAr: String,
    val nameEn: String,
    val revelationTypeAr: String,
    val ayahCount: Int,
    val startPage: Int,
    val juzNumber: Int,
    val sampleAyahs: List<AyahItem>
)

data class ReciterInfo(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val styleAr: String,
    val audioSampleUrl: String
)

data class MosquePlace(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val distanceMeters: Int,
    val walkMinutes: Int,
    val driveMinutes: Int,
    val latitude: Double,
    val longitude: Double,
    val mapPinX: Float,
    val mapPinY: Float
)

data class AthkarCategory(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val itemCount: Int
)

data class DhikrItem(
    val id: String,
    val categoryId: String,
    val titleAr: String,
    val arabicText: String,
    val referenceAr: String,
    val targetCount: Int
)

data class TasbihPhrase(
    val id: String,
    val arabicText: String,
    val virtueAr: String
)
