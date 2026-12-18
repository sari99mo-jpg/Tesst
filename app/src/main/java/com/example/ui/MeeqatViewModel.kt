package com.example.ui

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.content.Intent
import android.location.Geocoder
import android.location.LocationManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.IslamicCatalog
import com.example.data.UserAppSettings
import com.example.data.UserPreferencesRepository
import com.example.domain.AdhanAlertMode
import com.example.domain.AsrMadhhab
import com.example.domain.AstronomicalCalculator
import com.example.domain.CalculationMethod
import com.example.domain.CityLocation
import com.example.domain.DailyPrayerSchedule
import com.example.domain.HijriOccasion
import com.example.domain.MosquePlace
import com.example.domain.NightDivisionMethod
import com.example.domain.ReciterInfo
import com.example.domain.SurahInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

data class AudioPlayerUiState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val activeSurahNameAr: String = "سورة الكهف",
    val activeAyahNumber: Int = 25,
    val activeReciter: ReciterInfo = IslamicCatalog.reciters.first(),
    val statusMessage: String? = null
)

data class MeeqatUiState(
    val settings: UserAppSettings = UserAppSettings(),
    val schedule: DailyPrayerSchedule = AstronomicalCalculator.computeDailySchedule(
        city = IslamicCatalog.cities.first(),
        calendar = Calendar.getInstance(),
        method = CalculationMethod.UMM_AL_QURA,
        madhhab = AsrMadhhab.SHAFI,
        nightDivision = NightDivisionMethod.MIDNIGHT,
        adhanOffsetMinutes = 0,
        iqamahOffsetMinutes = 15,
        use24Hour = false,
        isArabic = true
    ),
    val occasions: List<HijriOccasion> = emptyList(),
    val nearbyMosques: List<MosquePlace> = emptyList(),
    val selectedMosqueId: String = "m1",
    val qiblaBearingDeg: Double = 246.0,
    val distanceToKaabaKm: Int = 1150,
    val audioState: AudioPlayerUiState = AudioPlayerUiState(),
    val dhikrRemainingCounts: Map<String, Int> = emptyMap(),
    val snackbarMessage: String? = null
)

class MeeqatViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = UserPreferencesRepository(application.applicationContext)

    private val _tickerFlow = MutableStateFlow(System.currentTimeMillis())
    private val _selectedMosqueId = MutableStateFlow("m1")
    private val _audioState = MutableStateFlow(AudioPlayerUiState())
    private val _dhikrCounts = MutableStateFlow<Map<String, Int>>(
        IslamicCatalog.dhikrItems.associate { it.id to it.targetCount }
    )
    private val _snackbarMessage = MutableStateFlow<String?>(null)

    private var mediaPlayer: MediaPlayer? = null

    val uiState: StateFlow<MeeqatUiState> = combine(
        repo.settingsFlow,
        _tickerFlow,
        _selectedMosqueId,
        _audioState,
        _dhikrCounts
    ) { settings, _, selectedMosque, audio, dhikrCounts ->
        val city = settings.resolveCity()
        val calendar = Calendar.getInstance()
        val schedule = AstronomicalCalculator.computeDailySchedule(
            city = city,
            calendar = calendar,
            method = settings.calculationMethod,
            madhhab = settings.asrMadhhab,
            nightDivision = settings.nightDivision,
            adhanOffsetMinutes = settings.adhanOffsetMinutes,
            iqamahOffsetMinutes = settings.iqamahOffsetMinutes,
            use24Hour = settings.use24Hour,
            isArabic = settings.isArabic
        )
        val occasions = AstronomicalCalculator.buildUpcomingOccasions(schedule.hijriDate)
        val mosques = IslamicCatalog.mosquesForCity(city)
        val qibla = AstronomicalCalculator.computeQiblaBearing(city.latitude, city.longitude)
        val distKm = AstronomicalCalculator.computeDistanceToKaabaKm(city.latitude, city.longitude)
        val activeReciter = IslamicCatalog.reciters.find { it.id == settings.selectedReciterId }
            ?: IslamicCatalog.reciters.first()
        val activeSurah = IslamicCatalog.surahs.find { it.number == settings.lastReadSurahNumber }
            ?: IslamicCatalog.surahs.first()

        MeeqatUiState(
            settings = settings,
            schedule = schedule,
            occasions = occasions,
            nearbyMosques = mosques,
            selectedMosqueId = selectedMosque,
            qiblaBearingDeg = qibla,
            distanceToKaabaKm = distKm,
            audioState = audio.copy(
                activeReciter = activeReciter,
                activeSurahNameAr = activeSurah.nameAr,
                activeAyahNumber = settings.lastReadAyahNumber
            ),
            dhikrRemainingCounts = dhikrCounts,
            snackbarMessage = _snackbarMessage.value
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MeeqatUiState()
    )

    init {
        viewModelScope.launch {
            while (true) {
                _tickerFlow.value = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun selectCity(cityId: String) {
        viewModelScope.launch {
            repo.selectCity(cityId)
            _selectedMosqueId.value = "m1"
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshGpsLocation() {
        viewModelScope.launch {
            val ctx = getApplication<Application>().applicationContext
            val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            if (lm == null) {
                _snackbarMessage.value = "خدمة الموقع غير متوفرة على هذا الجهاز"
                return@launch
            }
            val providers = lm.getProviders(true)
            var bestLocation: android.location.Location? = null
            for (provider in providers) {
                val loc = try {
                    lm.getLastKnownLocation(provider)
                } catch (_: SecurityException) {
                    null
                }
                if (loc != null && (bestLocation == null || loc.accuracy < bestLocation.accuracy)) {
                    bestLocation = loc
                }
            }
            if (bestLocation == null) {
                _snackbarMessage.value = "تعذر تحديد الإحداثيات الحالية، اختر مدينتك من القائمة"
                return@launch
            }
            val cityName = withContext(Dispatchers.IO) {
                try {
                    @Suppress("DEPRECATION")
                    val list = Geocoder(ctx, Locale("ar")).getFromLocation(
                        bestLocation.latitude,
                        bestLocation.longitude,
                        1
                    )
                    list?.firstOrNull()?.locality
                        ?: list?.firstOrNull()?.subAdminArea
                        ?: list?.firstOrNull()?.adminArea
                        ?: "موقعي الحالي"
                } catch (_: Exception) {
                    "موقعي الحالي"
                }
            }
            val tzHours = TimeZone.getDefault().rawOffset / 3600000.0
            repo.saveGpsCity(
                name = cityName,
                lat = (bestLocation.latitude * 1000.0).roundToInt() / 1000.0,
                lon = (bestLocation.longitude * 1000.0).roundToInt() / 1000.0,
                tzHours = tzHours
            )
            _snackbarMessage.value = "تم تحديث الموقع: $cityName"
        }
    }

    fun selectMosque(mosqueId: String) {
        _selectedMosqueId.value = mosqueId
    }

    fun openMosqueInGoogleMaps(mosque: MosquePlace) {
        val ctx = getApplication<Application>().applicationContext
        val uri = Uri.parse(
            "geo:${mosque.latitude},${mosque.longitude}?q=${mosque.latitude},${mosque.longitude}(${Uri.encode(mosque.nameAr)})"
        )
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            ctx.startActivity(intent)
        } catch (_: Exception) {
            val webUri = Uri.parse(
                "https://www.google.com/maps/search/?api=1&query=${mosque.latitude},${mosque.longitude}"
            )
            val webIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { ctx.startActivity(webIntent) }
                .onFailure { _snackbarMessage.value = "لا يوجد تطبيق خرائط متاح لفتح الاتجاهات" }
        }
    }

    fun toggleAudioPlayback() {
        val current = _audioState.value
        if (current.isPlaying || current.isBuffering) {
            stopMediaPlayer()
            _audioState.update { it.copy(isPlaying = false, isBuffering = false, statusMessage = null) }
        } else {
            startRecitationPlayback(uiState.value.audioState.activeReciter)
        }
    }

    fun selectReciter(reciter: ReciterInfo, autoPlay: Boolean = false) {
        viewModelScope.launch {
            repo.selectReciter(reciter.id)
            if (autoPlay || _audioState.value.isPlaying) {
                startRecitationPlayback(reciter)
            }
        }
    }

    private fun startRecitationPlayback(reciter: ReciterInfo) {
        stopMediaPlayer()
        _audioState.update { it.copy(isBuffering = true, isPlaying = false, statusMessage = "جارٍ تحميل التلاوة...") }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val mp = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    setDataSource(reciter.audioSampleUrl)
                    setOnPreparedListener { player ->
                        player.start()
                        _audioState.update {
                            it.copy(isPlaying = true, isBuffering = false, statusMessage = null)
                        }
                    }
                    setOnCompletionListener {
                        _audioState.update { it.copy(isPlaying = false, isBuffering = false) }
                    }
                    setOnErrorListener { _, _, _ ->
                        _audioState.update {
                            it.copy(
                                isPlaying = false,
                                isBuffering = false,
                                statusMessage = "تعذر البث الصوتي دون اتصال بالإنترنت"
                            )
                        }
                        true
                    }
                    prepareAsync()
                }
                mediaPlayer = mp
            } catch (_: Exception) {
                _audioState.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        statusMessage = "تعذر تشغيل الصوت حالياً"
                    )
                }
            }
        }
    }

    private fun stopMediaPlayer() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    fun updateBookmark(surah: SurahInfo, ayahNumber: Int) {
        viewModelScope.launch {
            repo.updateBookmark(surah.number, ayahNumber)
            _snackbarMessage.value = "تم حفظ العلامة عند ${surah.nameAr} • آية $ayahNumber"
        }
    }

    fun logKhatmahToday() {
        viewModelScope.launch {
            if (uiState.value.settings.khatmahLoggedToday) {
                _snackbarMessage.value = "تم تسجيل ورد اليوم مسبقاً"
            } else {
                repo.logKhatmahToday()
                _snackbarMessage.value = "بارك الله فيك! تم تسجيل ورد اليوم بنجاح"
            }
        }
    }

    fun updateKhatmahPlan(targetDays: Int, currentJuz: Int, dailyPages: Int) {
        viewModelScope.launch {
            repo.updateKhatmahPlan(targetDays, currentJuz, dailyPages)
            _snackbarMessage.value = "تم تحديث خطة الختمة القرآنية"
        }
    }

    fun decrementDhikr(dhikrId: String) {
        _dhikrCounts.update { map ->
            val current = map[dhikrId] ?: 0
            if (current > 0) map + (dhikrId to current - 1) else map
        }
    }

    fun resetDhikr(dhikrId: String, target: Int) {
        _dhikrCounts.update { map -> map + (dhikrId to target) }
    }

    fun incrementTasbih() {
        viewModelScope.launch { repo.incrementTasbih() }
    }

    fun resetTasbih() {
        viewModelScope.launch { repo.resetTasbih() }
    }

    fun setTasbihPhrase(phraseId: String) {
        viewModelScope.launch { repo.setTasbihPhrase(phraseId) }
    }

    fun setTasbihCycle(cycle: Int) {
        viewModelScope.launch { repo.setTasbihCycle(cycle) }
    }

    fun updateRamadanAlerts(fasting: Boolean? = null, iftar: Boolean? = null, suhoor: Boolean? = null, eid: Boolean? = null) {
        viewModelScope.launch { repo.updateRamadanAlerts(fasting, iftar, suhoor, eid) }
    }

    fun adjustMakeupFasting(remainingDelta: Int, completedDelta: Int) {
        viewModelScope.launch { repo.adjustMakeupFasting(remainingDelta, completedDelta) }
    }

    fun updatePrayerSettings(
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
        viewModelScope.launch {
            repo.updatePrayerSettings(
                method, madhhab, nightDivision, adhanMode, adhanOffset, iqamahOffset,
                fajrAlert, dhuhrAlert, asrAlert, maghribAlert, ishaAlert, use24Hour, isArabic
            )
        }
    }

    fun computeScheduleForCity(city: CityLocation): DailyPrayerSchedule {
        val s = uiState.value.settings
        return AstronomicalCalculator.computeDailySchedule(
            city = city,
            calendar = Calendar.getInstance(),
            method = s.calculationMethod,
            madhhab = s.asrMadhhab,
            nightDivision = s.nightDivision,
            adhanOffsetMinutes = s.adhanOffsetMinutes,
            iqamahOffsetMinutes = s.iqamahOffsetMinutes,
            use24Hour = s.use24Hour,
            isArabic = s.isArabic
        )
    }

    override fun onCleared() {
        super.onCleared()
        stopMediaPlayer()
    }
}
