package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AdhanAlertMode
import com.example.domain.AsrMadhhab
import com.example.domain.CalculationMethod
import com.example.domain.CityLocation
import com.example.domain.NightDivisionMethod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.meeqatDataStore: DataStore<Preferences> by preferencesDataStore(name = "meeqat_prefs")

data class UserAppSettings(
    val selectedCityId: String = "qalali",
    val customCityNameAr: String = "",
    val customCityLat: Double = 26.2606,
    val customCityLon: Double = 50.6328,
    val customCityTz: Double = 3.0,
    val useCustomGpsCity: Boolean = false,
    // Prayer calculation & alerts
    val calculationMethod: CalculationMethod = CalculationMethod.UMM_AL_QURA,
    val asrMadhhab: AsrMadhhab = AsrMadhhab.SHAFI,
    val nightDivision: NightDivisionMethod = NightDivisionMethod.MIDNIGHT,
    val adhanAlertMode: AdhanAlertMode = AdhanAlertMode.FULL_ADHAN,
    val adhanOffsetMinutes: Int = 0,
    val iqamahOffsetMinutes: Int = 15,
    val fajrAlertEnabled: Boolean = true,
    val dhuhrAlertEnabled: Boolean = true,
    val asrAlertEnabled: Boolean = true,
    val maghribAlertEnabled: Boolean = true,
    val ishaAlertEnabled: Boolean = true,
    val use24Hour: Boolean = false,
    val isArabic: Boolean = true,
    // Quran & Khatmah
    val lastReadSurahNumber: Int = 18,
    val lastReadAyahNumber: Int = 25,
    val selectedReciterId: String = "abdulbasit",
    val khatmahCurrentJuz: Int = 19,
    val khatmahTotalJuz: Int = 30,
    val khatmahTargetDays: Int = 30,
    val khatmahRemainingDays: Int = 11,
    val khatmahDailyPages: Int = 4,
    val khatmahStreakDays: Int = 7,
    val khatmahLoggedToday: Boolean = false,
    // Tasbih
    val tasbihSelectedPhraseId: String = "subhanallah",
    val tasbihCurrentCount: Int = 18,
    val tasbihTargetCycle: Int = 33, // 0 = infinity
    val tasbihTotalToday: Int = 165,
    val tasbihStreakDays: Int = 12,
    // Ramadan & Hijri Occasions
    val fastingAlertEnabled: Boolean = true,
    val iftarAlertEnabled: Boolean = true,
    val suhoorAlertEnabled: Boolean = true,
    val eidAlertEnabled: Boolean = true,
    val makeupFastingRemaining: Int = 3,
    val makeupFastingCompleted: Int = 4
) {
    fun resolveCity(): CityLocation {
        if (useCustomGpsCity && customCityNameAr.isNotBlank()) {
            return CityLocation(
                id = "gps",
                nameAr = customCityNameAr,
                regionAr = "موقعي الحالي",
                nameEn = customCityNameAr,
                regionEn = "Current GPS",
                latitude = customCityLat,
                longitude = customCityLon,
                timeZoneHours = customCityTz
            )
        }
        return IslamicCatalog.cities.find { it.id == selectedCityId } ?: IslamicCatalog.cities.first()
    }
}

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val CITY_ID = stringPreferencesKey("city_id")
        val USE_GPS_CITY = booleanPreferencesKey("use_gps_city")
        val GPS_CITY_NAME = stringPreferencesKey("gps_city_name")
        val GPS_LAT = doublePreferencesKey("gps_lat")
        val GPS_LON = doublePreferencesKey("gps_lon")
        val GPS_TZ = doublePreferencesKey("gps_tz")

        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_MADHHAB = stringPreferencesKey("asr_madhhab")
        val NIGHT_DIV = stringPreferencesKey("night_div")
        val ADHAN_MODE = stringPreferencesKey("adhan_mode")
        val ADHAN_OFFSET = intPreferencesKey("adhan_offset")
        val IQAMAH_OFFSET = intPreferencesKey("iqamah_offset")
        val FAJR_ALERT = booleanPreferencesKey("fajr_alert")
        val DHUHR_ALERT = booleanPreferencesKey("dhuhr_alert")
        val ASR_ALERT = booleanPreferencesKey("asr_alert")
        val MAGHRIB_ALERT = booleanPreferencesKey("maghrib_alert")
        val ISHA_ALERT = booleanPreferencesKey("isha_alert")
        val USE_24H = booleanPreferencesKey("use_24h")
        val IS_ARABIC = booleanPreferencesKey("is_arabic")

        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_AYAH = intPreferencesKey("last_ayah")
        val RECITER_ID = stringPreferencesKey("reciter_id")
        val KHATMAH_JUZ = intPreferencesKey("khatmah_juz")
        val KHATMAH_DAYS = intPreferencesKey("khatmah_days")
        val KHATMAH_REMAINING = intPreferencesKey("khatmah_remaining")
        val KHATMAH_DAILY_PAGES = intPreferencesKey("khatmah_daily_pages")
        val KHATMAH_STREAK = intPreferencesKey("khatmah_streak")
        val KHATMAH_LOGGED_TODAY = booleanPreferencesKey("khatmah_logged_today")

        val TASBIH_PHRASE = stringPreferencesKey("tasbih_phrase")
        val TASBIH_COUNT = intPreferencesKey("tasbih_count")
        val TASBIH_CYCLE = intPreferencesKey("tasbih_cycle")
        val TASBIH_TOTAL_TODAY = intPreferencesKey("tasbih_total_today")
        val TASBIH_STREAK = intPreferencesKey("tasbih_streak")

        val FASTING_ALERT = booleanPreferencesKey("fasting_alert")
        val IFTAR_ALERT = booleanPreferencesKey("iftar_alert")
        val SUHOOR_ALERT = booleanPreferencesKey("suhoor_alert")
        val EID_ALERT = booleanPreferencesKey("eid_alert")
        val MAKEUP_REMAINING = intPreferencesKey("makeup_remaining")
        val MAKEUP_COMPLETED = intPreferencesKey("makeup_completed")
    }

    val settingsFlow: Flow<UserAppSettings> = context.meeqatDataStore.data.map { prefs ->
        UserAppSettings(
            selectedCityId = prefs[Keys.CITY_ID] ?: "qalali",
            useCustomGpsCity = prefs[Keys.USE_GPS_CITY] ?: false,
            customCityNameAr = prefs[Keys.GPS_CITY_NAME] ?: "",
            customCityLat = prefs[Keys.GPS_LAT] ?: 26.2606,
            customCityLon = prefs[Keys.GPS_LON] ?: 50.6328,
            customCityTz = prefs[Keys.GPS_TZ] ?: 3.0,
            calculationMethod = CalculationMethod.entries.find { it.id == prefs[Keys.CALC_METHOD] }
                ?: CalculationMethod.UMM_AL_QURA,
            asrMadhhab = AsrMadhhab.entries.find { it.id == prefs[Keys.ASR_MADHHAB] }
                ?: AsrMadhhab.SHAFI,
            nightDivision = NightDivisionMethod.entries.find { it.id == prefs[Keys.NIGHT_DIV] }
                ?: NightDivisionMethod.MIDNIGHT,
            adhanAlertMode = AdhanAlertMode.entries.find { it.id == prefs[Keys.ADHAN_MODE] }
                ?: AdhanAlertMode.FULL_ADHAN,
            adhanOffsetMinutes = prefs[Keys.ADHAN_OFFSET] ?: 0,
            iqamahOffsetMinutes = prefs[Keys.IQAMAH_OFFSET] ?: 15,
            fajrAlertEnabled = prefs[Keys.FAJR_ALERT] ?: true,
            dhuhrAlertEnabled = prefs[Keys.DHUHR_ALERT] ?: true,
            asrAlertEnabled = prefs[Keys.ASR_ALERT] ?: true,
            maghribAlertEnabled = prefs[Keys.MAGHRIB_ALERT] ?: true,
            ishaAlertEnabled = prefs[Keys.ISHA_ALERT] ?: true,
            use24Hour = prefs[Keys.USE_24H] ?: false,
            isArabic = prefs[Keys.IS_ARABIC] ?: true,
            lastReadSurahNumber = prefs[Keys.LAST_SURAH] ?: 18,
            lastReadAyahNumber = prefs[Keys.LAST_AYAH] ?: 25,
            selectedReciterId = prefs[Keys.RECITER_ID] ?: "abdulbasit",
            khatmahCurrentJuz = prefs[Keys.KHATMAH_JUZ] ?: 19,
            khatmahTargetDays = prefs[Keys.KHATMAH_DAYS] ?: 30,
            khatmahRemainingDays = prefs[Keys.KHATMAH_REMAINING] ?: 11,
            khatmahDailyPages = prefs[Keys.KHATMAH_DAILY_PAGES] ?: 4,
            khatmahStreakDays = prefs[Keys.KHATMAH_STREAK] ?: 7,
            khatmahLoggedToday = prefs[Keys.KHATMAH_LOGGED_TODAY] ?: false,
            tasbihSelectedPhraseId = prefs[Keys.TASBIH_PHRASE] ?: "subhanallah",
            tasbihCurrentCount = prefs[Keys.TASBIH_COUNT] ?: 18,
            tasbihTargetCycle = prefs[Keys.TASBIH_CYCLE] ?: 33,
            tasbihTotalToday = prefs[Keys.TASBIH_TOTAL_TODAY] ?: 165,
            tasbihStreakDays = prefs[Keys.TASBIH_STREAK] ?: 12,
            fastingAlertEnabled = prefs[Keys.FASTING_ALERT] ?: true,
            iftarAlertEnabled = prefs[Keys.IFTAR_ALERT] ?: true,
            suhoorAlertEnabled = prefs[Keys.SUHOOR_ALERT] ?: true,
            eidAlertEnabled = prefs[Keys.EID_ALERT] ?: true,
            makeupFastingRemaining = prefs[Keys.MAKEUP_REMAINING] ?: 3,
            makeupFastingCompleted = prefs[Keys.MAKEUP_COMPLETED] ?: 4
        )
    }

    suspend fun selectCity(cityId: String) {
        context.meeqatDataStore.edit {
            it[Keys.CITY_ID] = cityId
            it[Keys.USE_GPS_CITY] = false
        }
    }

    suspend fun saveGpsCity(name: String, lat: Double, lon: Double, tzHours: Double) {
        context.meeqatDataStore.edit {
            it[Keys.USE_GPS_CITY] = true
            it[Keys.GPS_CITY_NAME] = name
            it[Keys.GPS_LAT] = lat
            it[Keys.GPS_LON] = lon
            it[Keys.GPS_TZ] = tzHours
        }
    }

    suspend fun updateBookmark(surahNumber: Int, ayahNumber: Int) {
        context.meeqatDataStore.edit {
            it[Keys.LAST_SURAH] = surahNumber
            it[Keys.LAST_AYAH] = ayahNumber
        }
    }

    suspend fun selectReciter(reciterId: String) {
        context.meeqatDataStore.edit { it[Keys.RECITER_ID] = reciterId }
    }

    suspend fun logKhatmahToday() {
        context.meeqatDataStore.edit { prefs ->
            val juz = prefs[Keys.KHATMAH_JUZ] ?: 19
            val rem = prefs[Keys.KHATMAH_REMAINING] ?: 11
            val streak = prefs[Keys.KHATMAH_STREAK] ?: 7
            val logged = prefs[Keys.KHATMAH_LOGGED_TODAY] ?: false
            if (!logged) {
                prefs[Keys.KHATMAH_JUZ] = (juz + 1).coerceAtMost(30)
                prefs[Keys.KHATMAH_REMAINING] = (rem - 1).coerceAtLeast(0)
                prefs[Keys.KHATMAH_STREAK] = streak + 1
                prefs[Keys.KHATMAH_LOGGED_TODAY] = true
            }
        }
    }

    suspend fun updateKhatmahPlan(targetDays: Int, currentJuz: Int, dailyPages: Int) {
        context.meeqatDataStore.edit { prefs ->
            prefs[Keys.KHATMAH_DAYS] = targetDays
            prefs[Keys.KHATMAH_JUZ] = currentJuz.coerceIn(1, 30)
            prefs[Keys.KHATMAH_DAILY_PAGES] = dailyPages.coerceIn(1, 40)
            val remainingJuz = (30 - currentJuz).coerceAtLeast(0)
            prefs[Keys.KHATMAH_REMAINING] = ((remainingJuz * targetDays) / 30).coerceAtLeast(if (remainingJuz > 0) 1 else 0)
        }
    }

    suspend fun incrementTasbih() {
        context.meeqatDataStore.edit { prefs ->
            val cycle = prefs[Keys.TASBIH_CYCLE] ?: 33
            val current = prefs[Keys.TASBIH_COUNT] ?: 0
            val next = if (cycle > 0 && current + 1 >= cycle) 0 else current + 1
            prefs[Keys.TASBIH_COUNT] = next
            prefs[Keys.TASBIH_TOTAL_TODAY] = (prefs[Keys.TASBIH_TOTAL_TODAY] ?: 165) + 1
        }
    }

    suspend fun resetTasbih() {
        context.meeqatDataStore.edit { it[Keys.TASBIH_COUNT] = 0 }
    }

    suspend fun setTasbihPhrase(phraseId: String) {
        context.meeqatDataStore.edit {
            it[Keys.TASBIH_PHRASE] = phraseId
            it[Keys.TASBIH_COUNT] = 0
        }
    }

    suspend fun setTasbihCycle(cycle: Int) {
        context.meeqatDataStore.edit {
            it[Keys.TASBIH_CYCLE] = cycle
            it[Keys.TASBIH_COUNT] = 0
        }
    }

    suspend fun updateRamadanAlerts(fasting: Boolean? = null, iftar: Boolean? = null, suhoor: Boolean? = null, eid: Boolean? = null) {
        context.meeqatDataStore.edit { prefs ->
            fasting?.let { prefs[Keys.FASTING_ALERT] = it }
            iftar?.let { prefs[Keys.IFTAR_ALERT] = it }
            suhoor?.let { prefs[Keys.SUHOOR_ALERT] = it }
            eid?.let { prefs[Keys.EID_ALERT] = it }
        }
    }

    suspend fun adjustMakeupFasting(remainingDelta: Int, completedDelta: Int) {
        context.meeqatDataStore.edit { prefs ->
            val rem = (prefs[Keys.MAKEUP_REMAINING] ?: 3) + remainingDelta
            val comp = (prefs[Keys.MAKEUP_COMPLETED] ?: 4) + completedDelta
            prefs[Keys.MAKEUP_REMAINING] = rem.coerceIn(0, 365)
            prefs[Keys.MAKEUP_COMPLETED] = comp.coerceIn(0, 365)
        }
    }

    suspend fun updatePrayerSettings(
        method: CalculationMethod? = null,
        madhhab: AsrMadhhab? = null,
        nightDivision: NightDivisionMethod? = null,
        adhanMode: AdhanAlertMode? = null,
        adhanOffset: Int? = null,
        iqamahOffset: Int? = null,
        fajrAlert: Boolean? = null,
        dhuhrAlert: Boolean? = null,
        asrAlert: Boolean? = null,
        maghribAlert: Boolean? = null,
        ishaAlert: Boolean? = null,
        use24Hour: Boolean? = null,
        isArabic: Boolean? = null
    ) {
        context.meeqatDataStore.edit { prefs ->
            method?.let { prefs[Keys.CALC_METHOD] = it.id }
            madhhab?.let { prefs[Keys.ASR_MADHHAB] = it.id }
            nightDivision?.let { prefs[Keys.NIGHT_DIV] = it.id }
            adhanMode?.let { prefs[Keys.ADHAN_MODE] = it.id }
            adhanOffset?.let { prefs[Keys.ADHAN_OFFSET] = it.coerceIn(-30, 30) }
            iqamahOffset?.let { prefs[Keys.IQAMAH_OFFSET] = it.coerceIn(0, 45) }
            fajrAlert?.let { prefs[Keys.FAJR_ALERT] = it }
            dhuhrAlert?.let { prefs[Keys.DHUHR_ALERT] = it }
            asrAlert?.let { prefs[Keys.ASR_ALERT] = it }
            maghribAlert?.let { prefs[Keys.MAGHRIB_ALERT] = it }
            ishaAlert?.let { prefs[Keys.ISHA_ALERT] = it }
            use24Hour?.let { prefs[Keys.USE_24H] = it }
            isArabic?.let { prefs[Keys.IS_ARABIC] = it }
        }
    }
}
