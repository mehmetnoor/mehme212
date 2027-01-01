package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AstronomicalPrayerCalculator
import com.example.data.LocationHelper
import com.example.data.MeeqatRepository
import com.example.data.PreferencesStore
import com.example.model.AppTab
import com.example.model.AsrMadhab
import com.example.model.CityLocation
import com.example.model.ClockStyle
import com.example.model.DailyPrayerSchedule
import com.example.model.PopularCities
import com.example.model.PrayerMethod
import com.example.model.PrayerOffsets
import com.example.model.PrayerProgressInfo
import com.example.model.PrayerType
import com.example.model.QiblaInfo
import com.example.model.SyncStatus
import com.example.model.TempUnit
import com.example.model.ThemePreference
import com.example.model.UserPreferences
import com.example.model.WeatherSnapshot
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

data class MeeqatUiState(
    val selectedTab: AppTab = AppTab.HOME,
    val preferences: UserPreferences = UserPreferences(),
    val nowEpochMillis: Long = System.currentTimeMillis(),
    val prayerSchedule: DailyPrayerSchedule? = null,
    val prayerProgress: PrayerProgressInfo? = null,
    val weather: WeatherSnapshot? = null,
    val weatherError: String? = null,
    val syncStatus: SyncStatus = SyncStatus.IDLE,
    val qiblaInfo: QiblaInfo = AstronomicalPrayerCalculator.calculateQibla(
        PopularCities.Kirkuk.latitude,
        PopularCities.Kirkuk.longitude
    ),
    val isAmbientClockOpen: Boolean = false,
    val isLocationSheetOpen: Boolean = false,
    val citySearchQuery: String = "",
    val citySearchResults: List<CityLocation> = emptyList(),
    val isSearchingCities: Boolean = false,
    val isDetectingGps: Boolean = false,
    val locationMessage: String? = null
)

class MeeqatViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MeeqatRepository(PreferencesStore(application.applicationContext))

    private var rawPrayerSchedule: DailyPrayerSchedule = AstronomicalPrayerCalculator.calculateSchedule(
        PopularCities.Kirkuk,
        PrayerMethod.MWL,
        AsrMadhab.SHAFI
    )

    private val _uiState = MutableStateFlow(
        MeeqatUiState().let { initial ->
            val (decorated, progress) = decorateSchedule(
                rawPrayerSchedule,
                initial.preferences.offsets,
                initial.preferences.city.timezoneId,
                initial.nowEpochMillis
            )
            initial.copy(
                prayerSchedule = decorated,
                prayerProgress = progress
            )
        }
    )
    val uiState: StateFlow<MeeqatUiState> = _uiState.asStateFlow()

    private var lastFetchKey: String? = null
    private var searchJob: Job? = null
    private var refreshJob: Job? = null

    init {
        startClockTicker()
        observePreferences()
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (true) {
                val now = System.currentTimeMillis()
                _uiState.update { state ->
                    val (decorated, progress) = decorateSchedule(
                        rawPrayerSchedule,
                        state.preferences.offsets,
                        state.preferences.city.timezoneId,
                        now
                    )
                    state.copy(
                        nowEpochMillis = now,
                        prayerSchedule = decorated,
                        prayerProgress = progress
                    )
                }
                delay(1000L)
            }
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            repository.preferencesStore.preferencesFlow.collect { prefs ->
                val fetchKey = "${prefs.city.latitude},${prefs.city.longitude},${prefs.city.timezoneId},${prefs.method.aladhanId},${prefs.madhab.aladhanSchool}"
                val qibla = AstronomicalPrayerCalculator.calculateQibla(
                    prefs.city.latitude,
                    prefs.city.longitude
                )

                val shouldRecalcOffline = fetchKey != lastFetchKey
                if (shouldRecalcOffline) {
                    rawPrayerSchedule = AstronomicalPrayerCalculator.calculateSchedule(
                        prefs.city,
                        prefs.method,
                        prefs.madhab
                    )
                }

                _uiState.update { state ->
                    val (decorated, progress) = decorateSchedule(
                        rawPrayerSchedule,
                        prefs.offsets,
                        prefs.city.timezoneId,
                        state.nowEpochMillis
                    )
                    state.copy(
                        preferences = prefs,
                        qiblaInfo = qibla,
                        prayerSchedule = decorated,
                        prayerProgress = progress
                    )
                }

                if (shouldRecalcOffline) {
                    lastFetchKey = fetchKey
                    refreshData()
                }
            }
        }
    }

    fun refreshData() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            val prefs = _uiState.value.preferences
            _uiState.update { it.copy(syncStatus = SyncStatus.LOADING, weatherError = null) }

            val prayerResult = repository.fetchPrayerSchedule(prefs.city, prefs.method, prefs.madhab)
            val weatherResult = repository.fetchWeather(prefs.city, prefs.is24Hour, prefs.useArabicNumerals)

            prayerResult.getOrNull()?.let { rawPrayerSchedule = it }

            _uiState.update { state ->
                val (decorated, progress) = decorateSchedule(
                    rawPrayerSchedule,
                    state.preferences.offsets,
                    state.preferences.city.timezoneId,
                    System.currentTimeMillis()
                )
                val newWeather = weatherResult.getOrNull() ?: state.weather
                val wError = if (weatherResult.isFailure && newWeather == null) {
                    "تعذر تحميل بيانات الطقس. تحقق من اتصالك بالإنترنت."
                } else null
                val status = when {
                    prayerResult.isSuccess || weatherResult.isSuccess -> SyncStatus.LIVE
                    else -> SyncStatus.OFFLINE_FALLBACK
                }
                state.copy(
                    prayerSchedule = decorated,
                    prayerProgress = progress,
                    weather = newWeather,
                    weatherError = wError,
                    syncStatus = status
                )
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun setClockStyle(style: ClockStyle) {
        viewModelScope.launch { repository.preferencesStore.saveClockStyle(style) }
    }

    fun set24Hour(enabled: Boolean) {
        viewModelScope.launch {
            repository.preferencesStore.save24Hour(enabled)
            refreshData()
        }
    }

    fun setArabicNumerals(enabled: Boolean) {
        viewModelScope.launch { repository.preferencesStore.saveArabicNumerals(enabled) }
    }

    fun setTempUnit(unit: TempUnit) {
        viewModelScope.launch { repository.preferencesStore.saveTempUnit(unit) }
    }

    fun setMethod(method: PrayerMethod) {
        viewModelScope.launch { repository.preferencesStore.saveMethod(method) }
    }

    fun setMadhab(madhab: AsrMadhab) {
        viewModelScope.launch { repository.preferencesStore.saveMadhab(madhab) }
    }

    fun adjustPrayerOffset(type: PrayerType, deltaMinutes: Int) {
        val currentOffsets = _uiState.value.preferences.offsets
        val nextValue = currentOffsets.forType(type) + deltaMinutes
        val updated = currentOffsets.withType(type, nextValue)
        viewModelScope.launch { repository.preferencesStore.saveOffsets(updated) }
    }

    fun resetPrayerOffsets() {
        viewModelScope.launch { repository.preferencesStore.saveOffsets(PrayerOffsets()) }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch { repository.preferencesStore.saveTheme(theme) }
    }

    fun openAmbientClock(open: Boolean) {
        _uiState.update { it.copy(isAmbientClockOpen = open) }
    }

    fun openLocationSheet(open: Boolean) {
        _uiState.update {
            it.copy(
                isLocationSheetOpen = open,
                locationMessage = if (!open) null else it.locationMessage,
                citySearchQuery = if (!open) "" else it.citySearchQuery,
                citySearchResults = if (!open) emptyList() else it.citySearchResults
            )
        }
    }

    fun updateCitySearch(query: String) {
        _uiState.update { it.copy(citySearchQuery = query, locationMessage = null) }
        searchJob?.cancel()
        if (query.trim().length < 2) {
            _uiState.update { it.copy(citySearchResults = emptyList(), isSearchingCities = false) }
            return
        }
        searchJob = viewModelScope.launch {
            delay(350L)
            _uiState.update { it.copy(isSearchingCities = true) }
            val result = repository.searchCities(query)
            _uiState.update {
                it.copy(
                    citySearchResults = result.getOrDefault(emptyList()),
                    isSearchingCities = false
                )
            }
        }
    }

    fun selectCity(city: CityLocation) {
        viewModelScope.launch {
            repository.preferencesStore.saveCity(city)
            // When selecting an Iraqi city, auto-align to Diwan al-Waqf al-Sunni / MWL (18° / 17°)
            if (city.timezoneId == "Asia/Baghdad" || city.countryAr.contains("العراق")) {
                repository.preferencesStore.saveMethod(PrayerMethod.MWL)
            }
            _uiState.update {
                it.copy(
                    isLocationSheetOpen = false,
                    citySearchQuery = "",
                    citySearchResults = emptyList(),
                    locationMessage = null
                )
            }
        }
    }

    fun detectGpsCity() {
        viewModelScope.launch {
            _uiState.update { it.copy(isDetectingGps = true, locationMessage = null) }
            val result = LocationHelper.detectCurrentCity(getApplication())
            result.onSuccess { city ->
                repository.preferencesStore.saveCity(city)
                _uiState.update {
                    it.copy(
                        isDetectingGps = false,
                        isLocationSheetOpen = false,
                        locationMessage = null
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        isDetectingGps = false,
                        locationMessage = "تعذر تحديد موقعك تلقائياً. يرجى تفعيل الموقع أو اختيار مدينة من القائمة."
                    )
                }
            }
        }
    }

    fun showLocationMessage(msg: String) {
        _uiState.update { it.copy(locationMessage = msg) }
    }

    private fun decorateSchedule(
        rawSchedule: DailyPrayerSchedule,
        offsets: PrayerOffsets,
        timezoneId: String,
        nowMillis: Long
    ): Pair<DailyPrayerSchedule, PrayerProgressInfo> {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timezoneId)).apply {
            timeInMillis = nowMillis
        }
        val nowSeconds = cal.get(Calendar.HOUR_OF_DAY) * 3600L +
            cal.get(Calendar.MINUTE) * 60L +
            cal.get(Calendar.SECOND)

        val adjusted = rawSchedule.prayers.map { item ->
            val offset = offsets.forType(item.type)
            val adjMin = ((item.minutesFromMidnight + offset) % 1440 + 1440) % 1440
            item.copy(minutesFromMidnight = adjMin)
        }

        val fajrMin = adjusted.firstOrNull { it.type == PrayerType.FAJR }?.minutesFromMidnight ?: 0
        val maghribMin = adjusted.firstOrNull { it.type == PrayerType.MAGHRIB }?.minutesFromMidnight ?: 0
        val nightDuration = ((fajrMin + 1440) - maghribMin) % 1440
        val midnightMin = (maghribMin + nightDuration / 2) % 1440
        val lastThirdMin = (fajrMin + 1440 - nightDuration / 3) % 1440

        var nextIndex = -1
        for (i in adjusted.indices) {
            if (adjusted[i].minutesFromMidnight * 60L > nowSeconds) {
                nextIndex = i
                break
            }
        }

        val currentIndex: Int
        val remainingSec: Long
        val elapsedFraction: Float

        if (nextIndex != -1) {
            currentIndex = if (nextIndex == 0) adjusted.lastIndex else nextIndex - 1
            val targetSec = adjusted[nextIndex].minutesFromMidnight * 60L
            remainingSec = (targetSec - nowSeconds).coerceAtLeast(0L)
            val prevSec = adjusted[currentIndex].minutesFromMidnight * 60L
            val windowSec = if (nextIndex == 0) {
                (targetSec + 86400L) - prevSec
            } else {
                targetSec - prevSec
            }.coerceAtLeast(60L)
            val elapsedSec = if (nextIndex == 0) {
                (nowSeconds + 86400L) - prevSec
            } else {
                nowSeconds - prevSec
            }.coerceIn(0L, windowSec)
            elapsedFraction = (elapsedSec.toFloat() / windowSec.toFloat()).coerceIn(0f, 1f)
        } else {
            nextIndex = 0
            currentIndex = adjusted.lastIndex
            val targetSec = adjusted[0].minutesFromMidnight * 60L + 86400L
            val prevSec = adjusted[currentIndex].minutesFromMidnight * 60L
            remainingSec = (targetSec - nowSeconds).coerceAtLeast(0L)
            val windowSec = (targetSec - prevSec).coerceAtLeast(60L)
            val elapsedSec = (nowSeconds - prevSec).coerceIn(0L, windowSec)
            elapsedFraction = (elapsedSec.toFloat() / windowSec.toFloat()).coerceIn(0f, 1f)
        }

        val updatedItems = adjusted.mapIndexed { idx, item ->
            item.copy(
                isNext = idx == nextIndex,
                isCurrent = idx == currentIndex
            )
        }

        val progress = PrayerProgressInfo(
            currentPeriod = adjusted[currentIndex].type,
            nextPrayer = adjusted[nextIndex].type,
            nextPrayerMinutes = adjusted[nextIndex].minutesFromMidnight,
            remainingSeconds = remainingSec,
            elapsedFraction = elapsedFraction
        )

        return rawSchedule.copy(
            prayers = updatedItems,
            midnightMinutes = midnightMin,
            lastThirdMinutes = lastThirdMin
        ) to progress
    }
}
