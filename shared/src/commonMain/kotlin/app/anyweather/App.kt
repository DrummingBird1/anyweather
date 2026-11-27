package app.anyweather

import app.anyweather.ui.LocalTexts
import app.anyweather.i18n.textsFor
import app.anyweather.i18n.HebrewTexts
import app.anyweather.i18n.Language
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.anyweather.data.Report
import app.anyweather.data.Repository
import app.anyweather.data.WarningsRepository
import app.anyweather.data.coarse
import app.anyweather.domain.City
import app.anyweather.domain.Day
import app.anyweather.domain.SkyKind
import app.anyweather.domain.SkyPhase
import app.anyweather.domain.dateOf
import app.anyweather.domain.inImsArea
import app.anyweather.domain.localIso
import app.anyweather.domain.skyPhase
import app.anyweather.domain.warningsState
import app.anyweather.ui.AboutScreen
import app.anyweather.ui.CitiesScreen
import app.anyweather.ui.CompareScreen
import app.anyweather.ui.DayScreen
import app.anyweather.ui.HomeActions
import app.anyweather.ui.HomeScreen
import app.anyweather.ui.LivingSky
import app.anyweather.ui.WarningsSection
import app.anyweather.ui.nowConditions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Clock

private sealed interface Screen {
    data object Home : Screen
    data object Cities : Screen
    data object Compare : Screen
    data object About : Screen
    data class DayDetail(val day: Day) : Screen
}

private fun epochSeconds() = Clock.System.now().epochSeconds

private const val WARNINGS_REFRESH_MILLIS = 10 * 60_000L

@Composable
fun App(platform: Platform) {
    var choice by remember { mutableStateOf(platform.store.get("language")) }
    val language = Language.resolve(choice, platform.systemLanguage)
    val texts = textsFor(language)
    LaunchedEffect(language) { platform.onLanguage(language) }

    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFFFD35C), onPrimary = Color(0xFF231A00)), typography = appTypography()) {
        val direction = if (language.rightToLeft) LayoutDirection.Rtl else LayoutDirection.Ltr
        CompositionLocalProvider(LocalLayoutDirection provides direction, LocalTexts provides texts) {
            Content(platform) { choice = it.code }
        }
    }
}

@Composable
private fun Content(platform: Platform, onChooseLanguage: (Language) -> Unit) {
    val texts = LocalTexts.current
    val language = texts.language
    val repository = remember { Repository(platform.store, ::epochSeconds) }
    fun chooseLanguage(value: Language) {
        repository.language = value.code
        onChooseLanguage(value)
    }
    val geocoding = remember { GeocodingClient() }
    val warningsRepository = remember {
        platform.warningsUrl.takeIf { it.isNotBlank() }?.let { WarningsRepository(it, platform.store) }
    }
    DisposableEffect(Unit) {
        onDispose {
            warningsRepository?.close()
            repository.close()
            geocoding.close()
        }
    }
    val scope = rememberCoroutineScope()

    var city by remember { mutableStateOf(repository.selected) }
    var saved by remember { mutableStateOf(repository.savedCities) }
    var screen by remember { mutableStateOf(if (city == null) Screen.Cities else Screen.Home) }
    var report by remember { mutableStateOf<Report?>(city?.let(repository::cached)) }
    var loading by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var refreshCount by remember { mutableIntStateOf(0) }
    var seconds by remember { mutableStateOf(epochSeconds()) }
    var reduceMotion by remember { mutableStateOf(repository.reduceMotion) }
    var locating by remember { mutableStateOf(false) }
    var locationMissing by remember { mutableStateOf(false) }
    var handledRefresh by remember { mutableIntStateOf(0) }
    var warningsSnapshot by remember(language) { mutableStateOf(warningsRepository?.cached(language)) }
    var warningsFailed by remember(language) { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            seconds = epochSeconds()
        }
    }

    LaunchedEffect(city, refreshCount) {
        val target = city ?: return@LaunchedEffect
        val force = refreshCount != handledRefresh
        handledRefresh = refreshCount
        loading = true
        failed = false
        try {
            report = repository.load(target, force)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            failed = true
        }
        seconds = epochSeconds()
        loading = false
    }

    val warningsApply = warningsRepository != null && city?.let { inImsArea(it.latitude, it.longitude) } == true

    // Warnings refresh on their own schedule, and with the refresh button.
    LaunchedEffect(warningsApply, refreshCount, language) {
        if (!warningsApply) return@LaunchedEffect
        while (true) {
            val fresh = warningsRepository?.fetch(language)
            if (fresh != null) warningsSnapshot = fresh
            warningsFailed = fresh == null
            seconds = epochSeconds()
            delay(WARNINGS_REFRESH_MILLIS)
        }
    }

    fun pick(value: City) {
        if (value != city) report = repository.cached(value)
        city = value
        repository.selected = value
        // "My location" keeps a single entry that follows the latest fix. Searched places are
        // matched in full, because different places can share a name and a district.
        fun sameEntry(other: City) =
            if (value.region.isEmpty()) other.region.isEmpty() && other.name == value.name else other == value
        saved = if (saved.any(::sameEntry)) saved.map { if (sameEntry(it)) value else it } else saved + value
        repository.savedCities = saved
        locationMissing = false
        screen = Screen.Home
    }

    fun useLocation() {
        locating = true
        locationMissing = false
        scope.launch {
            val found = try {
                platform.locate()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                null
            }
            locating = false
            if (found == null) {
                locationMissing = true
            } else {
                // Stored under one fixed name and shown in the current language.
                pick(City(HebrewTexts.myLocation, "", coarse(found.latitude), coarse(found.longitude)))
            }
        }
    }

    val back: () -> Unit = { screen = Screen.Home }
    platform.backHandler(screen != Screen.Home && city != null, back)

    val current = report
    val now = localIso(seconds, current?.weather?.utcOffsetSeconds ?: 7200)
    val age = if (current == null) 0L else (seconds - current.fetchedAt).coerceAtLeast(0)
    val conditions = current?.let { nowConditions(it, now, age) }
    val today = current?.weather?.days?.firstOrNull { it.date == dateOf(now) }

    val offset = current?.weather?.utcOffsetSeconds ?: 7200
    val warnings = if (warningsApply) warningsState(warningsSnapshot, warningsFailed, seconds) else null
    val warningsContent: (@Composable () -> Unit)? = warnings?.let { state -> { WarningsSection(state, now, offset) } }

    Box(Modifier.fillMaxSize()) {
        LivingSky(
            kind = conditions?.kind ?: SkyKind.CLEAR,
            phase = today?.let { skyPhase(now, it.sunrise, it.sunset) } ?: SkyPhase.NIGHT,
            animate = !reduceMotion && !platform.systemReducesMotion,
            modifier = Modifier.fillMaxSize(),
        )
        // Each screen starts at the top.
        key(screen) {
            Column(
                Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(16.dp)) {
                    when (val shown = screen) {
                        Screen.Cities -> CitiesScreen(
                            saved = saved,
                            geocoding = geocoding,
                            locating = locating,
                            locationMessage = if (locationMissing) texts.locationFailed else null,
                            onChooseLanguage = ::chooseLanguage,
                            onUseLocation = ::useLocation,
                            onPick = ::pick,
                            onRemove = { removed ->
                                saved = saved - removed
                                repository.savedCities = saved
                            },
                            onBack = if (city == null) null else back,
                        )
                        Screen.About -> AboutScreen(
                            showsWarnings = warningsRepository != null,
                            onChooseLanguage = ::chooseLanguage,
                            systemReducesMotion = platform.systemReducesMotion,
                            privacyUrl = platform.privacyUrl,
                            reduceMotion = reduceMotion,
                            onReduceMotion = {
                                reduceMotion = it
                                repository.reduceMotion = it
                            },
                            onBack = back,
                        )
                        Screen.Home -> {
                            val selected = city
                            if (selected != null && current != null) {
                                HomeScreen(
                                    selected, current, now, age, loading,
                                    HomeActions(
                                        cities = { screen = Screen.Cities },
                                        refresh = { refreshCount++ },
                                        compare = { screen = Screen.Compare },
                                        about = { screen = Screen.About },
                                        day = { screen = Screen.DayDetail(it) },
                                    ),
                                    warningsContent,
                                    warningsConfigured = warningsRepository != null,
                                )
                            } else if (failed) {
                                warningsContent?.invoke()
                                Text(texts.loadFailed, color = Color.White)
                                TextButton(onClick = { refreshCount++ }) { Text(texts.retry) }
                                TextButton(onClick = { screen = Screen.Cities }) { Text(texts.chooseOtherCity) }
                            } else {
                                CircularProgressIndicator(Modifier.padding(top = 80.dp))
                                Text(texts.loadingForecast, color = Color.White, modifier = Modifier.padding(top = 16.dp))
                            }
                        }
                        Screen.Compare -> {
                            val models = current?.models
                            if (models != null) CompareScreen(models, now, back) else LaunchedEffect(Unit) { back() }
                        }
                        is Screen.DayDetail ->
                            if (current != null) DayScreen(shown.day, current, dateOf(now), back) else LaunchedEffect(Unit) { back() }
                    }
                }
            }
        }
    }
}
