package com.example.nudgev1

import android.Manifest
import android.app.Activity
import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.animation.core.animateRectAsState
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.produceState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.composed
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.nudgev1.data.AppDatabase
import com.example.nudgev1.data.ClassSchedule
import com.example.nudgev1.data.Subtask
import com.example.nudgev1.data.Task
import com.example.nudgev1.data.TaskWithSubtasks
import com.example.nudgev1.data.UserStats
import com.example.nudgev1.weather.DaySlot
import com.example.nudgev1.weather.HourSlot
import com.example.nudgev1.weather.WeatherUiState
import com.example.nudgev1.weather.WeatherViewModel
import com.example.nudgev1.weather.rainDuringClass
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor
import kotlinx.coroutines.Job
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as JTextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.roundToInt
import kotlin.random.Random

// ---------------------------------------------------------------------------
// COLORS & THEME
// ---------------------------------------------------------------------------

data class NudgeColors(
    val bg: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val ink: Color,
    val muted: Color,
    val line: Color,
    val blue: Color,
    val onBlue: Color,
    val blueSoft: Color,
    val yellow: Color,
    val butter: Color,
    val butterInk: Color,
    val peach: Color,
    val peachInk: Color,
    val mint: Color,
    val mintInk: Color,
    val lavender: Color,
    val lavenderInk: Color,
    val pink: Color,
    val pinkInk: Color,
    val nav: Color,
    val navContent: Color,
    val focusBg: Color,
    val isDark: Boolean
)

val LightNudge = NudgeColors(
    bg = Color(0xFFFFF9F0),
    surface = Color(0xFFFFFFFF),
    surfaceAlt = Color(0xFFF4EEE6),
    ink = Color(0xFF2E1C15),
    muted = Color(0xFF8A817C),
    line = Color(0xFFEFE7DE),
    blue = Color(0xFF2B4CFF),
    onBlue = Color(0xFFFFFFFF),
    blueSoft = Color(0xFFE8ECFF),
    yellow = Color(0xFFFFD84D),
    butter = Color(0xFFFFE8A3),
    butterInk = Color(0xFF7A5A00),
    peach = Color(0xFFFFD4C2),
    peachInk = Color(0xFFA8401A),
    mint = Color(0xFFCFF3E2),
    mintInk = Color(0xFF13795B),
    lavender = Color(0xFFE3DDFF),
    lavenderInk = Color(0xFF4B3BB5),
    pink = Color(0xFFFFE1E1),
    pinkInk = Color(0xFFC62828),
    nav = Color(0xFF2B4CFF),
    navContent = Color(0xCCFFFFFF),
    focusBg = Color(0xFF2A2257),
    isDark = false
)

val DarkNudge = NudgeColors(
    bg = Color(0xFF17120F),
    surface = Color(0xFF241C18),
    surfaceAlt = Color(0xFF2E2420),
    ink = Color(0xFFF6EEE8),
    muted = Color(0xFFA99C94),
    line = Color(0xFF3A2F29),
    blue = Color(0xFF5C78FF),
    onBlue = Color(0xFFFFFFFF),
    blueSoft = Color(0xFF26305E),
    yellow = Color(0xFFFFD84D),
    butter = Color(0xFF4A3F1E),
    butterInk = Color(0xFFFFD978),
    peach = Color(0xFF4A2C22),
    peachInk = Color(0xFFFFB199),
    mint = Color(0xFF173B30),
    mintInk = Color(0xFF7FE0BE),
    lavender = Color(0xFF2E2858),
    lavenderInk = Color(0xFFC4B6FF),
    pink = Color(0xFF4A2326),
    pinkInk = Color(0xFFFF8A8A),
    nav = Color(0xFF3550E6),
    navContent = Color(0xCCFFFFFF),
    focusBg = Color(0xFF1C1640),
    isDark = true
)

val LocalNudge = staticCompositionLocalOf { LightNudge }

val NC: NudgeColors
    @Composable @ReadOnlyComposable get() = LocalNudge.current

enum class ThemeMode(val label: String) { SYSTEM("System"), LIGHT("Light"), DARK("Dark") }

val Fredoka = FontFamily(
    Font(R.font.fredoka_regular, FontWeight.Normal),
    Font(R.font.fredoka_medium, FontWeight.Medium),
    Font(R.font.fredoka_semibold, FontWeight.SemiBold),
    Font(R.font.fredoka_bold, FontWeight.Bold)
)

private val defaultTypography = Typography()

private fun TextStyle.nudge(weight: FontWeight, spacing: Float) =
    copy(fontFamily = Fredoka, fontWeight = weight, letterSpacing = spacing.sp)

val NudgeTypography = Typography(
    displayLarge = defaultTypography.displayLarge.nudge(FontWeight.Bold, -1f),
    displayMedium = defaultTypography.displayMedium.nudge(FontWeight.Bold, -0.8f),
    displaySmall = defaultTypography.displaySmall.nudge(FontWeight.Bold, -0.6f),
    headlineLarge = defaultTypography.headlineLarge.nudge(FontWeight.Bold, -0.5f),
    headlineMedium = defaultTypography.headlineMedium.nudge(FontWeight.Bold, -0.4f),
    headlineSmall = defaultTypography.headlineSmall.nudge(FontWeight.Bold, -0.3f),
    titleLarge = defaultTypography.titleLarge.nudge(FontWeight.Bold, -0.3f),
    titleMedium = defaultTypography.titleMedium.nudge(FontWeight.SemiBold, 0f),
    titleSmall = defaultTypography.titleSmall.nudge(FontWeight.SemiBold, 0f),
    bodyLarge = defaultTypography.bodyLarge.nudge(FontWeight.Medium, 0f),
    bodyMedium = defaultTypography.bodyMedium.nudge(FontWeight.Medium, 0f),
    bodySmall = defaultTypography.bodySmall.nudge(FontWeight.Medium, 0f),
    labelLarge = defaultTypography.labelLarge.nudge(FontWeight.SemiBold, 0f),
    labelMedium = defaultTypography.labelMedium.nudge(FontWeight.SemiBold, 0f),
    labelSmall = defaultTypography.labelSmall.nudge(FontWeight.SemiBold, 0f)
)

@Composable
fun NudgeTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val c = if (dark) DarkNudge else LightNudge
    val scheme = if (dark) {
        darkColorScheme(
            primary = c.blue, onPrimary = c.onBlue, secondary = c.yellow, background = c.bg, onBackground = c.ink,
            surface = c.surface, onSurface = c.ink, surfaceVariant = c.surfaceAlt, onSurfaceVariant = c.muted,
            surfaceContainerHigh = c.surface, surfaceContainerHighest = c.surfaceAlt, surfaceContainerLow = c.bg,
            outline = c.line, error = c.pinkInk
        )
    } else {
        lightColorScheme(
            primary = c.blue, onPrimary = c.onBlue, secondary = c.yellow, background = c.bg, onBackground = c.ink,
            surface = c.surface, onSurface = c.ink, surfaceVariant = c.surfaceAlt, onSurfaceVariant = c.muted,
            surfaceContainerHigh = c.surface, surfaceContainerHighest = c.surfaceAlt, surfaceContainerLow = c.bg,
            outline = c.line, error = c.pinkInk
        )
    }
    CompositionLocalProvider(LocalNudge provides c) {
        MaterialTheme(colorScheme = scheme, typography = NudgeTypography) {
            SystemBarIcons(lightIcons = dark)
            content()
        }
    }
}

/** Sets whether the status/navigation bar icons are drawn light (for dark backgrounds) or dark. */
@Composable
fun SystemBarIcons(lightIcons: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(lightIcons) {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !lightIcons
            controller.isAppearanceLightNavigationBars = !lightIcons
        }
        onDispose { }
    }
}

// ---------------------------------------------------------------------------
// ACTIVITY & PROFILE
// ---------------------------------------------------------------------------

class Profile(context: Context) {
    private val prefs = context.getSharedPreferences("nudge_prefs", Context.MODE_PRIVATE)

    var name by mutableStateOf(prefs.getString("user_name", "") ?: "")
        private set
    var city by mutableStateOf(prefs.getString("user_city", "") ?: "")
        private set
    var themeMode by mutableStateOf(
        runCatching { ThemeMode.valueOf(prefs.getString("theme_mode", ThemeMode.SYSTEM.name)!!) }.getOrDefault(ThemeMode.SYSTEM)
    )
        private set
    var remindersEnabled by mutableStateOf(prefs.getBoolean(NotificationHelper.KEY_REMINDERS, true))
        private set

    var tourDone by mutableStateOf(prefs.getBoolean("tour_done", false))
        private set

    val isSetUp: Boolean get() = name.isNotBlank() && city.isNotBlank()

    fun finishTour() {
        tourDone = true
        prefs.edit().putBoolean("tour_done", true).apply()
    }

    fun save(newName: String, newCity: String) {
        name = newName.trim()
        city = newCity.trim()
        prefs.edit().putString("user_name", name).putString("user_city", city).apply()
    }

    fun updateTheme(mode: ThemeMode) {
        themeMode = mode
        prefs.edit().putString("theme_mode", mode.name).apply()
    }

    fun updateReminders(enabled: Boolean) {
        remindersEnabled = enabled
        prefs.edit().putBoolean(NotificationHelper.KEY_REMINDERS, enabled).apply()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.createNotificationChannel(this)

        setContent {
            val context = LocalContext.current
            val profile = remember { Profile(context) }
            NudgeTheme(mode = profile.themeMode) {
                Box(Modifier.fillMaxSize().background(NC.bg)) {
                    AnimatedContent(
                        targetState = profile.isSetUp,
                        transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(250)) },
                        label = "onboarding"
                    ) { setUp ->
                        if (setUp) {
                            NudgeApp(profile = profile)
                        } else {
                            OnboardingScreen { name, city -> profile.save(name, city) }
                        }
                    }
                }
            }
        }
    }
}

data class AlarmInfo(val taskId: Int, val title: String, val due: Long, val subject: String) {
    val isPreview: Boolean get() = taskId == NotificationHelper.PREVIEW_ALARM_ID

    companion object {
        fun from(intent: Intent) = AlarmInfo(
            taskId = intent.getIntExtra(NotificationHelper.EXTRA_TASK_ID, NotificationHelper.PREVIEW_ALARM_ID),
            title = intent.getStringExtra(NotificationHelper.EXTRA_TITLE) ?: "A task",
            due = intent.getLongExtra(NotificationHelper.EXTRA_DUE, 0L),
            subject = intent.getStringExtra(NotificationHelper.EXTRA_SUBJECT) ?: ""
        )
    }
}

/** Full-screen page shown over the lock screen while a due alarm rings. */
class AlarmActivity : ComponentActivity() {
    private var info by mutableStateOf(AlarmInfo(NotificationHelper.PREVIEW_ALARM_ID, "", 0L, ""))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        info = AlarmInfo.from(intent)
        val mode = Profile(this).themeMode

        setContent {
            NudgeTheme(mode = mode) {
                LaunchedEffect(Unit) {
                    AlarmEvents.stopped.collect { if (it == info.taskId) finish() }
                }
                BackHandler { }
                AlarmScreen(
                    info = info,
                    onDone = {
                        val app = applicationContext
                        val id = info.taskId
                        CoroutineScope(Dispatchers.IO).launch { NotificationHelper.completeFromAlarm(app, id) }
                        if (!info.isPreview) Toast.makeText(this, "Nice work! Marked as done.", Toast.LENGTH_SHORT).show()
                        finish()
                    },
                    onSnooze = {
                        NotificationHelper.snoozeAlarm(this, info.taskId, info.title, info.due, info.subject)
                        if (!info.isPreview) {
                            Toast.makeText(this, "Snoozed for ${NotificationHelper.SNOOZE_MINUTES} minutes", Toast.LENGTH_SHORT).show()
                        }
                        finish()
                    },
                    onStop = {
                        NotificationHelper.stopAlarm(this, info.taskId)
                        finish()
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        info = AlarmInfo.from(intent)
    }
}

@Composable
fun AlarmScreen(info: AlarmInfo, onDone: () -> Unit, onSnooze: () -> Unit, onStop: () -> Unit) {
    SystemBarIcons(lightIcons = true)
    val now by produceState(ZonedDateTime.now()) {
        while (true) {
            value = ZonedDateTime.now()
            delay(1_000)
        }
    }
    val pulse = rememberInfiniteTransition(label = "alarmPulse")
    val ring by pulse.animateFloat(
        0f, 1f, infiniteRepeatable(tween(1_800, easing = LinearOutSlowInEasing)), label = "alarmRing"
    )
    val wiggle by pulse.animateFloat(
        -9f, 9f, infiniteRepeatable(tween(180, easing = LinearEasing), RepeatMode.Reverse), label = "alarmWiggle"
    )
    val nowMillis = now.toInstant().toEpochMilli()
    val dueLabel = when {
        info.isPreview -> "Preview"
        info.due > 0L && info.due < nowMillis - 90_000L -> "Was due ${formatTime(info.due)}"
        else -> "Due now"
    }
    val white = Color.White
    val ink = LightNudge.ink
    val yellow = LightNudge.yellow

    Box(
        Modifier
            .fillMaxSize()
            .background(LightNudge.nav)
    ) {
        AmbientBlobs(accent = yellow, active = true)
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    now.format(DateTimeFormatter.ofPattern("h:mm", Locale.US)),
                    color = white,
                    fontSize = 68.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-2).sp
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    now.format(DateTimeFormatter.ofPattern("a", Locale.US)),
                    color = white.copy(alpha = 0.8f),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 14.dp)
                )
            }
            Text(
                now.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.US)),
                color = white.copy(alpha = 0.75f),
                fontSize = 15.sp
            )

            Spacer(Modifier.weight(1f))

            Box(Modifier.size(230.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    for (k in 0..2) {
                        val p = (ring + k / 3f) % 1f
                        drawCircle(
                            color = yellow.copy(alpha = (1f - p) * 0.45f),
                            radius = size.minDimension * (0.27f + 0.23f * p),
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                }
                Box(
                    Modifier
                        .size(124.dp)
                        .shadow(24.dp, CircleShape, ambientColor = yellow, spotColor = yellow)
                        .clip(CircleShape)
                        .background(yellow),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Alarm,
                        contentDescription = null,
                        tint = ink,
                        modifier = Modifier
                            .size(62.dp)
                            .rotate(wiggle)
                    )
                }
            }

            Spacer(Modifier.height(22.dp))
            Pill(dueLabel, white.copy(alpha = 0.18f), white)
            Spacer(Modifier.height(12.dp))
            Text(
                info.title,
                color = white,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                lineHeight = 34.sp,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            if (info.subject.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    info.subject,
                    color = white.copy(alpha = 0.75f),
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.weight(1f))

            Row(
                Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .shadow(16.dp, RoundedCornerShape(50), ambientColor = yellow, spotColor = yellow)
                    .clip(RoundedCornerShape(50))
                    .background(yellow)
                    .bounceClick(onDone),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = ink, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(8.dp))
                Text("Mark as done", color = ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AlarmSecondaryButton(Icons.Rounded.Snooze, "Snooze ${NotificationHelper.SNOOZE_MINUTES} min", Modifier.weight(1f), onSnooze)
                AlarmSecondaryButton(Icons.Rounded.AlarmOff, "Stop", Modifier.weight(1f), onStop)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun AlarmSecondaryButton(icon: ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier
            .height(56.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.16f))
            .bounceClick(onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ---------------------------------------------------------------------------
// APP TOUR (first-run spotlight guide)
// ---------------------------------------------------------------------------

/** Where each highlightable part of the screen currently is, in window coordinates. */
class TourState {
    val targets = mutableStateMapOf<String, Rect>()
}

val LocalTour = staticCompositionLocalOf<TourState?> { null }

/** Marks this element so the app tour can spotlight it. Does nothing outside a tour. */
fun Modifier.tourTarget(key: String): Modifier = composed {
    val tour = LocalTour.current
    if (tour == null) {
        Modifier
    } else {
        DisposableEffect(key) { onDispose { tour.targets.remove(key) } }
        Modifier.onGloballyPositioned { tour.targets[key] = it.boundsInRoot() }
    }
}

data class TourStep(
    val target: String?,
    val icon: ImageVector,
    val title: String,
    val body: String,
    val round: Boolean = false
)

fun appTourSteps(name: String) = listOf(
    TourStep(
        null, Icons.Rounded.AutoAwesome,
        "Welcome to Nudge${if (name.isBlank()) "" else ", $name"}!",
        "Here is a quick tour of your new study planner. It only takes half a minute."
    ),
    TourStep(
        "add", Icons.Rounded.AddTask, "Add a task",
        "Tap + for homework, exams or projects. Give it a due date, a reminder, or an alarm that rings when it is due.",
        round = true
    ),
    TourStep(
        "progress", Icons.Rounded.DonutLarge, "Your day at a glance",
        "This ring fills up as you finish today's tasks. Clear them all for a little celebration."
    ),
    TourStep(
        "weather", Icons.Rounded.WbCloudy, "Weather for your city",
        "See the temperature and get a heads up when rain is coming before your classes."
    ),
    TourStep(
        "streak", Icons.Rounded.LocalFireDepartment, "Keep your streak going",
        "Finish at least one task a day to grow your streak and unlock badges."
    ),
    TourStep(
        "focus", Icons.Rounded.Timer, "Focus timer",
        "Start a 25-minute session with short breaks in between. Link it to a task to track your study time."
    ),
    TourStep(
        "tab_tasks", Icons.Rounded.CheckCircle, "All your tasks",
        "Search, filter and sort everything. Swipe a task to complete or delete it.",
        round = true
    ),
    TourStep(
        "tab_calendar", Icons.Rounded.CalendarMonth, "Your schedule",
        "Add your classes and see your deadlines on a calendar, day by day.",
        round = true
    ),
    TourStep(
        "tab_study", Icons.Rounded.SmartToy, "Meet Nudgy",
        "Your AI study buddy. Ask it anything, get quizzed, or let it plan your week.",
        round = true
    ),
    TourStep(
        "tab_me", Icons.Rounded.Person, "Your space",
        "Badges, dark mode, reminders and the home screen widget live here. You can replay this tour from here anytime.",
        round = true
    )
)

@Composable
fun TourOverlay(
    steps: List<TourStep>,
    step: Int,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onSkip: () -> Unit
) {
    val tour = LocalTour.current
    val density = LocalDensity.current
    val current = steps[step]
    val last = step == steps.lastIndex
    BackHandler { if (step > 0) onBack() else onSkip() }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .pointerInput(step) { detectTapGestures { onNext() } }
    ) {
        val screenW = constraints.maxWidth.toFloat()
        val screenH = constraints.maxHeight.toFloat()
        val pad = with(density) { 8.dp.toPx() }
        val raw = current.target?.let { tour?.targets?.get(it) }
            ?.takeIf { it.width > 0f && it.top >= 0f && it.bottom <= screenH }
        val hole = raw?.let {
            if (current.round) {
                val r = maxOf(it.width, it.height) / 2f + pad / 4f
                Rect(it.center.x - r, it.center.y - r, it.center.x + r, it.center.y + r)
            } else {
                Rect(it.left - pad, it.top - pad, it.right + pad, it.bottom + pad)
            }
        } ?: Rect(Offset(screenW / 2f, screenH / 2f), Size.Zero)
        val animHole by animateRectAsState(hole, spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow), label = "tourHole")
        val pulse = rememberInfiniteTransition(label = "tourPulse")
        val glow by pulse.animateFloat(0f, 1f, infiniteRepeatable(tween(1_400, easing = LinearOutSlowInEasing)), label = "tourGlow")
        val ringColor = LightNudge.yellow
        val corner = with(density) { 26.dp.toPx() }

        Canvas(
            Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            drawRect(Color(0xFF120A06).copy(alpha = 0.72f))
            if (raw != null) {
                val radius = if (current.round) CornerRadius(animHole.width / 2f) else CornerRadius(corner)
                drawRoundRect(Color.Black, animHole.topLeft, animHole.size, radius, blendMode = BlendMode.Clear)
                val grow = 14.dp.toPx() * glow
                val ring = Rect(animHole.left - grow, animHole.top - grow, animHole.right + grow, animHole.bottom + grow)
                val ringRadius = if (current.round) CornerRadius(ring.width / 2f) else CornerRadius(corner + grow)
                drawRoundRect(
                    ringColor.copy(alpha = 0.9f * (1f - glow)),
                    ring.topLeft,
                    ring.size,
                    ringRadius,
                    style = Stroke(width = 3.dp.toPx())
                )
            }
        }

        val insets = WindowInsets.systemBars.asPaddingValues()
        Layout(
            content = {
                Box(
                    Modifier
                        .size(18.dp)
                        .rotate(45f)
                        .background(NC.surface, RoundedCornerShape(4.dp))
                )
                TourCard(
                    step = current,
                    index = step,
                    total = steps.size,
                    last = last,
                    onNext = onNext,
                    onSkip = onSkip
                )
            }
        ) { measurables, constraints ->
            val margin = 18.dp.roundToPx()
            val cardConstraints = constraints.copy(minWidth = 0, minHeight = 0, maxWidth = constraints.maxWidth - 2 * margin)
            val arrow = measurables[0].measure(constraints.copy(minWidth = 0, minHeight = 0))
            val card = measurables[1].measure(cardConstraints)
            val gap = 18.dp.toPx()
            val top = tooltipTop(
                targetTop = raw?.let { hole.top },
                targetBottom = raw?.let { hole.bottom },
                screenHeight = screenH,
                cardHeight = card.height.toFloat(),
                gap = gap,
                minTop = insets.calculateTopPadding().toPx() + 12.dp.toPx(),
                maxBottom = screenH - insets.calculateBottomPadding().toPx() - 12.dp.toPx()
            ).roundToInt()
            layout(constraints.maxWidth, constraints.maxHeight) {
                if (raw != null) {
                    val below = top > hole.center.y
                    val ax = (hole.center.x - arrow.width / 2f)
                        .coerceIn(margin + 24.dp.toPx(), constraints.maxWidth - margin - 24.dp.toPx() - arrow.width)
                    val ay = if (below) top - arrow.height / 2 else top + card.height - arrow.height / 2
                    arrow.place(ax.roundToInt(), ay)
                }
                card.place(margin, top)
            }
        }
    }
}

@Composable
private fun TourCard(step: TourStep, index: Int, total: Int, last: Boolean, onNext: () -> Unit, onSkip: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(20.dp, RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .background(NC.surface)
            .pointerInput(Unit) { detectTapGestures { } }
            .padding(18.dp)
    ) {
        AnimatedContent(
            targetState = step,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(120)) },
            label = "tourText"
        ) { s ->
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(s.icon, NC.blueSoft, NC.blue, size = 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        s.title,
                        color = NC.ink,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(s.body, color = NC.muted, fontSize = 14.sp, lineHeight = 20.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!last) {
                Text(
                    "Skip",
                    color = NC.muted,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onSkip)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                repeat(total) { i ->
                    val active = i == index
                    val w by animateDpAsState(if (active) 16.dp else 6.dp, label = "tourDot")
                    Box(
                        Modifier
                            .height(6.dp)
                            .width(w)
                            .clip(RoundedCornerShape(50))
                            .background(if (active) NC.blue else NC.line)
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Row(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(NC.blue)
                    .bounceClick(onNext)
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (last) "Let's go" else "Next",
                    color = NC.onBlue,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                if (!last) {
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = NC.onBlue, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// SHARED COMPONENTS
// ---------------------------------------------------------------------------

val Categories = listOf("Assignment", "Exam", "Project", "Personal")
val Priorities = listOf("High", "Medium", "Low")

data class Swatch(val icon: ImageVector, val bg: Color, val ink: Color)

@Composable
fun categoryStyle(category: String): Swatch = when (category) {
    "Exam" -> Swatch(Icons.Rounded.Quiz, NC.pink, NC.pinkInk)
    "Project" -> Swatch(Icons.Rounded.Extension, NC.mint, NC.mintInk)
    "Personal" -> Swatch(Icons.Rounded.Person, NC.lavender, NC.lavenderInk)
    else -> Swatch(Icons.Rounded.Description, NC.butter, NC.butterInk)
}

@Composable
fun priorityStyle(priority: String): Pair<Color, Color> = when (priority) {
    "High" -> NC.pink to NC.pinkInk
    "Low" -> NC.mint to NC.mintInk
    else -> NC.butter to NC.butterInk
}

@Composable
fun classSwatch(index: Int): Swatch = when (index % 6) {
    1 -> Swatch(Icons.Rounded.Science, NC.peach, NC.peachInk)
    2 -> Swatch(Icons.Rounded.Palette, NC.lavender, NC.lavenderInk)
    3 -> Swatch(Icons.Rounded.Calculate, NC.butter, NC.butterInk)
    4 -> Swatch(Icons.Rounded.Forum, NC.pink, NC.pinkInk)
    5 -> Swatch(Icons.Rounded.Computer, NC.blueSoft, NC.blue)
    else -> Swatch(Icons.Rounded.School, NC.mint, NC.mintInk)
}

@Composable
fun rememberNow(periodMs: Long = 30_000L): ZonedDateTime {
    var now by remember { mutableStateOf(ZonedDateTime.now()) }
    LaunchedEffect(periodMs) {
        while (isActive) {
            delay(periodMs)
            now = ZonedDateTime.now()
        }
    }
    return now
}

fun Modifier.bounceClick(onClick: () -> Unit): Modifier = composed {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, spring(stiffness = Spring.StiffnessMedium), label = "press")
    this
        .scale(scale)
        .pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    pressed = true
                    tryAwaitRelease()
                    pressed = false
                },
                onTap = { onClick() }
            )
        }
}

fun Modifier.staggerIn(index: Int): Modifier = composed {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * 70L)
        progress.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
    }
    graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 36f
    }
}

@Composable
fun WeekStrip(tasks: List<TaskWithSubtasks>, today: LocalDate, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val zone = ZoneId.systemDefault()
    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
    val byDay = remember(tasks, today) {
        tasks.filter { it.task.dueAt != null }.groupBy { it.task.dueAt!!.toZoned(zone).toLocalDate() }
    }
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NC.surface)
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        (0 until 7).forEach { i ->
            val day = monday.plusDays(i.toLong())
            val dayTasks = byDay[day].orEmpty()
            val pending = dayTasks.count { !it.task.isCompleted }
            val allDone = dayTasks.isNotEmpty() && pending == 0
            val isToday = day == today
            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 2.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isToday) NC.blue else Color.Transparent)
                    .padding(vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    day.dayOfWeek.getDisplayName(JTextStyle.NARROW, Locale.US),
                    color = if (isToday) NC.onBlue.copy(alpha = 0.8f) else NC.muted,
                    fontSize = 11.sp
                )
                Text(
                    day.dayOfMonth.toString(),
                    color = if (isToday) NC.onBlue else if (day.isBefore(today)) NC.muted else NC.ink,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(3.dp))
                Box(Modifier.height(6.dp), contentAlignment = Alignment.Center) {
                    when {
                        allDone -> Icon(Icons.Rounded.Check, contentDescription = "All done", tint = if (isToday) NC.yellow else NC.mintInk, modifier = Modifier.size(10.dp))
                        pending > 0 -> Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            repeat(minOf(pending, 3)) {
                                Box(Modifier.size(5.dp).clip(CircleShape).background(if (isToday) NC.yellow else NC.blue))
                            }
                        }
                    }
                }
            }
        }
    }
}

private val StudyTips = listOf(
    "Break big tasks into small steps. Finishing one feels great and keeps you moving.",
    "Try the 25-minute focus timer, then take a 5-minute break. Your brain will thank you.",
    "Review your notes within 24 hours of class. It makes them much easier to remember.",
    "Teach a topic to a friend (or the AI buddy). If you can explain it, you understand it.",
    "Put your phone face down while focusing. Out of sight, out of mind.",
    "Start with the hardest task while your energy is highest.",
    "Sleep is study time too. Memories get stronger while you rest.",
    "Quiz yourself instead of re-reading. Testing beats highlighting.",
    "Drink water and stretch between sessions. Small breaks keep you sharp.",
    "Plan tomorrow tonight. Waking up with a plan saves willpower.",
    "Celebrate small wins. Every checked task counts!",
    "Mix subjects in one study session to keep your mind fresh."
)

@Composable
fun TipCard(today: LocalDate, modifier: Modifier = Modifier) {
    val tip = StudyTips[(today.dayOfYear) % StudyTips.size]
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(NC.butter)
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        IconBadge(Icons.Rounded.Lightbulb, NC.surface.copy(alpha = 0.6f), NC.butterInk, size = 36.dp, iconSize = 20.dp)
        Spacer(Modifier.width(12.dp))
        Column {
            Text("Tip of the day", color = NC.butterInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Text(tip, color = NC.ink, fontSize = 14.sp, lineHeight = 19.sp)
        }
    }
}

@Composable
fun BentoTile(
    color: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(color)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(14.dp),
        content = content
    )
}

@Composable
fun Pill(text: String, bg: Color, fg: Color, modifier: Modifier = Modifier, bold: Boolean = true) {
    Text(
        text,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        color = fg,
        fontSize = 11.sp,
        fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal,
        maxLines = 1
    )
}

@Composable
fun NudgeChip(text: String, selected: Boolean, modifier: Modifier = Modifier, icon: ImageVector? = null, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) NC.ink else NC.surface, label = "chipBg")
    val fg by animateColorAsState(if (selected) NC.bg else NC.muted, label = "chipFg")
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(start = if (icon != null) 10.dp else 14.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text,
            color = fg,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
fun IconBadge(icon: ImageVector, bg: Color, tint: Color, size: Dp = 40.dp, iconSize: Dp = 20.dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.34f))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
    }
}

@Composable
fun weatherIcon(code: String): ImageVector {
    val night = code.endsWith("n")
    return when (code.take(2)) {
        "01" -> if (night) Icons.Rounded.NightsStay else Icons.Rounded.WbSunny
        "02" -> if (night) Icons.Rounded.Cloud else Icons.Rounded.WbCloudy
        "03", "04" -> Icons.Rounded.Cloud
        "09", "10" -> Icons.Rounded.Umbrella
        "11" -> Icons.Rounded.Thunderstorm
        "13" -> Icons.Rounded.AcUnit
        "50" -> Icons.Rounded.Dehaze
        else -> Icons.Rounded.WbCloudy
    }
}

fun badgeIcon(badge: Badge): ImageVector = when (badge) {
    Badge.FIRST_STEP -> Icons.Rounded.Eco
    Badge.STREAK_7 -> Icons.Rounded.LocalFireDepartment
    Badge.FOCUS_10H -> Icons.Rounded.Timer
    Badge.EARLY_BIRD -> Icons.Rounded.TrackChanges
    Badge.FIFTY -> Icons.Rounded.Verified
}

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, count: Int? = null, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        modifier = modifier.fillMaxWidth().padding(top = 18.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 17.sp, letterSpacing = (-0.4).sp, fontWeight = FontWeight.Bold, color = NC.ink)
        if (count != null) {
            Spacer(Modifier.width(8.dp))
            Pill(count.toString(), NC.surfaceAlt, NC.muted)
        }
        Spacer(Modifier.weight(1f))
        if (action != null && onAction != null) {
            Text(
                action,
                color = NC.blue,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onAction() }.padding(6.dp)
            )
        }
    }
}

@Composable
fun IconSquareButton(
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    badge: Boolean = false,
    bg: Color = NC.surface,
    tint: Color = NC.ink,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .size(42.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(21.dp))
        if (badge) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(9.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF6B3D))
            )
        }
    }
}

@Composable
fun Avatar(name: String, size: Dp = 42.dp, bg: Color = NC.blue, fg: Color = NC.onBlue, onClick: (() -> Unit)? = null) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.34f))
            .background(bg)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(
            name.trim().firstOrNull()?.uppercase() ?: "N",
            color = fg,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.44f).sp
        )
    }
}

@Composable
fun NudgeWordmark(tint: Color, height: Dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.nudge_wordmark_white),
        contentDescription = "Nudge",
        colorFilter = ColorFilter.tint(tint),
        modifier = modifier.height(height)
    )
}

@Composable
fun NudgeMark(tint: Color, size: Dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.nudge_mark),
        contentDescription = null,
        colorFilter = ColorFilter.tint(tint),
        modifier = modifier.size(size)
    )
}

@Composable
fun EmptyState(icon: ImageVector, title: String, subtitle: String, modifier: Modifier = Modifier, action: String? = null, onAction: (() -> Unit)? = null) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(NC.surface)
            .padding(vertical = 26.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconBadge(icon, NC.blueSoft, NC.blue, size = 56.dp, iconSize = 28.dp)
        Spacer(Modifier.height(12.dp))
        Text(title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = NC.ink, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, fontSize = 13.sp, color = NC.muted, textAlign = TextAlign.Center)
        if (action != null && onAction != null) {
            Spacer(Modifier.height(14.dp))
            PrimaryButton(action, onClick = onAction, modifier = Modifier.height(44.dp))
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = NC.blue,
    textColor: Color = NC.onBlue,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = textColor,
            disabledContainerColor = NC.surfaceAlt,
            disabledContentColor = NC.muted
        ),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}

@Composable
fun ProgressRing(
    progress: Float,
    size: Dp,
    stroke: Dp,
    track: Color,
    color: Color,
    content: @Composable BoxScope.() -> Unit
) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(900, easing = FastOutSlowInEasing), label = "ring")
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = stroke.toPx()
            val arcSize = Size(this.size.width - s, this.size.height - s)
            drawArc(track, 0f, 360f, false, Offset(s / 2, s / 2), arcSize, style = Stroke(s))
            if (animated > 0f) {
                drawArc(color, -90f, 360f * animated, false, Offset(s / 2, s / 2), arcSize, style = Stroke(s, cap = StrokeCap.Round))
            }
        }
        content()
    }
}

@Composable
fun RoundCheck(checked: Boolean, onToggle: () -> Unit, size: Dp = 24.dp, color: Color = NC.blue) {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(checked) {
        if (checked) {
            scale.animateTo(1.25f, tween(110))
            scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }
    val bg by animateColorAsState(if (checked) color else Color.Transparent, label = "check")
    Box(
        modifier = Modifier
            .size(size + 16.dp)
            .clip(CircleShape)
            .clickable { onToggle() },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .scale(scale.value)
                .clip(RoundedCornerShape(size * 0.32f))
                .background(bg)
                .border(2.dp, color, RoundedCornerShape(size * 0.32f)),
            contentAlignment = Alignment.Center
        ) {
            if (checked) Icon(Icons.Rounded.Check, contentDescription = "Done", tint = Color.White, modifier = Modifier.size(size * 0.7f))
        }
    }
}

@Composable
fun ScreenTitle(title: String, modifier: Modifier = Modifier, onBack: (() -> Unit)? = null, trailing: @Composable RowScope.() -> Unit = {}) {
    Row(
        modifier = modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconSquareButton(Icons.AutoMirrored.Rounded.ArrowBack, "Back", onClick = onBack)
            Spacer(Modifier.width(12.dp))
        }
        Text(title, fontSize = if (onBack != null) 22.sp else 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp, color = NC.ink, modifier = Modifier.weight(1f))
        trailing()
    }
}

@Composable
fun FieldBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leading: ImageVector? = null,
    big: Boolean = false,
    singleLine: Boolean = true,
    isError: Boolean = false,
    imeAction: ImeAction = ImeAction.Next,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
    onDone: (() -> Unit)? = null
) {
    val border = if (isError) NC.pinkInk else Color.Transparent
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(NC.surface)
            .border(1.5.dp, border, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = if (big) 15.dp else 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) {
            Icon(leading, contentDescription = null, tint = NC.muted, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            textStyle = TextStyle(
                fontFamily = Fredoka,
                fontSize = if (big) 18.sp else 15.sp,
                fontWeight = if (big) FontWeight.Medium else FontWeight.Normal,
                color = NC.ink
            ),
            cursorBrush = Brush.verticalGradient(listOf(NC.blue, NC.blue)),
            keyboardOptions = KeyboardOptions(capitalization = capitalization, imeAction = imeAction),
            keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }, onSend = { onDone?.invoke() }),
            modifier = Modifier.weight(1f),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) {
                        Text(placeholder, color = NC.muted, fontSize = if (big) 18.sp else 15.sp)
                    }
                    inner()
                }
            }
        )
    }
}

@Composable
fun SelectBox(text: String, leading: ImageVector, modifier: Modifier = Modifier, muted: Boolean = false, onClick: () -> Unit) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(NC.surface)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(leading, contentDescription = null, tint = if (muted) NC.muted else NC.blue, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, color = if (muted) NC.muted else NC.ink, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun FieldLabel(text: String) {
    Text(text, color = NC.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 6.dp, bottom = 6.dp))
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirm: String,
    dismiss: String = "Cancel",
    destructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NC.surface,
        shape = RoundedCornerShape(26.dp),
        title = { Text(title, fontWeight = FontWeight.SemiBold, color = NC.ink) },
        text = { Text(text, color = NC.muted) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirm, color = if (destructive) NC.pinkInk else NC.blue, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(dismiss, color = NC.muted) } }
    )
}

fun startOfToday(zone: ZoneId = ZoneId.systemDefault()): Long = LocalDate.now(zone).atStartOfDay(zone).toInstant().toEpochMilli()

fun Long.toZoned(zone: ZoneId = ZoneId.systemDefault()): ZonedDateTime = Instant.ofEpochMilli(this).atZone(zone)

private val longDateFmt = DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.US)
private val shortDateFmt = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US)

fun formatLongDate(date: LocalDate): String = date.format(longDateFmt)
fun formatShortDate(date: LocalDate): String = date.format(shortDateFmt)

fun reminderLabel(minutes: Int?): String = when (minutes) {
    null -> "No reminder"
    0 -> "At due time"
    15 -> "15 min before"
    60 -> "1 hour before"
    1440 -> "1 day before"
    else -> "$minutes min before"
}

val ReminderOptions = listOf<Int?>(null, 0, 15, 60, 1440)

// ---------------------------------------------------------------------------
// APP SHELL & NAVIGATION
// ---------------------------------------------------------------------------

val BarSpace: Dp
    @Composable get() = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 104.dp

private val TabRoutes = listOf("home", "tasks", "calendar", "study", "me")

data class TaskSheetRequest(val item: TaskWithSubtasks?, val presetDate: LocalDate? = null)
data class ClassSheetRequest(val item: ClassSchedule?)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NudgeApp(profile: Profile) {
    val context = LocalContext.current
    val nav = rememberNavController()
    val taskVm: TaskViewModel = viewModel()
    val classVm: ClassViewModel = viewModel()
    val aiVm: AIViewModel = viewModel()
    val weatherVm: WeatherViewModel = viewModel()
    val focusVm: FocusViewModel = viewModel()

    val tasks by taskVm.tasks.collectAsStateWithLifecycle()
    val classes by classVm.classes.collectAsStateWithLifecycle()
    val stats by taskVm.userStats.collectAsStateWithLifecycle()
    val weather by weatherVm.uiState.collectAsStateWithLifecycle()

    var taskSheet by remember { mutableStateOf<TaskSheetRequest?>(null) }
    var classSheet by remember { mutableStateOf<ClassSheetRequest?>(null) }
    var confettiKey by remember { mutableIntStateOf(0) }
    val snackbar = remember { SnackbarHostState() }
    val tour = remember { TourState() }
    val tourSteps = remember(profile.name) { appTourSteps(profile.name) }
    var tourStep by remember { mutableIntStateOf(-1) }
    var tourRequest by remember { mutableIntStateOf(if (profile.tourDone) 0 else 1) }
    val scope = rememberCoroutineScope()

    // The tour waits until the notification permission prompt has been answered, so it never hides behind it.
    var permissionAnswered by remember { mutableStateOf(Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { permissionAnswered = true }
        LaunchedEffect(Unit) { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) }
    }
    LaunchedEffect(profile.city) { weatherVm.fetchWeatherForCity(profile.city) }
    LaunchedEffect(tasks, classes) { NudgeWidget.refresh(context) }

    fun showMessage(message: String, action: String? = null, onAction: () -> Unit = {}) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            val result = snackbar.showSnackbar(message, actionLabel = action, duration = SnackbarDuration.Short)
            if (result == SnackbarResult.ActionPerformed) onAction()
        }
    }

    val navBackStack by nav.currentBackStackEntryAsState()
    val route = navBackStack?.destination?.route
    val showBar = route in TabRoutes && !WindowInsets.isImeVisible

    fun goTab(target: String) {
        if (route == target) return
        nav.navigate(target) {
            popUpTo(nav.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val onToggle: (Task) -> Unit = { task ->
        if (!task.isCompleted) {
            val now = ZonedDateTime.now()
            val active = setOf(TaskGroup.TODAY, TaskGroup.OVERDUE)
            val remaining = tasks.count { it.task.id != task.id && groupOf(it.task, now) in active }
            if (groupOf(task, now) in active && remaining == 0) confettiKey++
        }
        taskVm.toggleTaskCompletion(task)
    }
    val onDelete: (TaskWithSubtasks) -> Unit = { item ->
        taskVm.deleteTask(item)
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            val result = snackbar.showSnackbar("Deleted “${item.task.title}”", actionLabel = "Undo", duration = SnackbarDuration.Short)
            if (result == SnackbarResult.ActionPerformed) taskVm.restoreTask(item)
        }
    }
    val onEdit: (TaskWithSubtasks) -> Unit = { taskSheet = TaskSheetRequest(it) }
    val onFocus: (Task?) -> Unit = { task -> nav.navigate("focus/${task?.id ?: -1}") }

    LaunchedEffect(tourRequest, permissionAnswered) {
        if (tourRequest > 0 && permissionAnswered) {
            // let Home finish its entrance animation so every spotlight lands in the right place
            delay(900)
            tourStep = 0
        }
    }
    fun endTour() {
        tourStep = -1
        profile.finishTour()
    }

    CompositionLocalProvider(LocalTour provides tour) {
        Box(Modifier.fillMaxSize().background(NC.bg)) {
            NavHost(
                navController = nav,
                startDestination = "home",
                enterTransition = { fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 40 } },
                exitTransition = { fadeOut(tween(160)) },
                popEnterTransition = { fadeIn(tween(220)) },
                popExitTransition = { fadeOut(tween(160)) + slideOutVertically(tween(220)) { it / 40 } }
            ) {
                composable("home") {
                    HomeScreen(
                        profile = profile,
                        tasks = tasks,
                        classes = classes,
                        stats = stats,
                        weather = weather,
                        focusVm = focusVm,
                        onToggle = onToggle,
                        onEdit = onEdit,
                        onOpen = { if (it in TabRoutes) goTab(it) else nav.navigate(it) },
                        onGoTab = { goTab(it) },
                        onAddClass = { classSheet = ClassSheetRequest(null) },
                        onEditClass = { classSheet = ClassSheetRequest(it) },
                        onFocus = onFocus,
                        tourActive = tourStep >= 0
                    )
                }
                composable("tasks") {
                    TasksScreen(
                        tasks = tasks,
                        onToggle = onToggle,
                        onDelete = onDelete,
                        onEdit = onEdit,
                        onFocus = onFocus,
                        onSubtask = { s, done -> taskVm.setSubtaskDone(s, done) },
                        onAdd = { taskSheet = TaskSheetRequest(null) }
                    )
                }
                composable("calendar") {
                    CalendarScreen(
                        tasks = tasks,
                        classes = classes,
                        onEditTask = onEdit,
                        onToggle = onToggle,
                        onAddTask = { date -> taskSheet = TaskSheetRequest(null, date) },
                        onAddClass = { classSheet = ClassSheetRequest(null) },
                        onEditClass = { classSheet = ClassSheetRequest(it) }
                    )
                }
                composable("study") {
                    StudyAIScreen(profile = profile, viewModel = aiVm, tasks = tasks)
                }
                composable("weather") {
                    WeatherScreen(
                        weather = weather,
                        classes = classes,
                        onBack = { nav.popBackStack() },
                        onRefresh = { weatherVm.fetchWeatherForCity(profile.city, force = true) }
                    )
                }
                composable("me") {
                    MeScreen(
                        profile = profile,
                        stats = stats,
                        tasks = tasks,
                        onProfileSaved = { weatherVm.fetchWeatherForCity(profile.city, force = true) },
                        onRemindersChanged = { enabled ->
                            profile.updateReminders(enabled)
                            if (enabled) {
                                taskVm.rescheduleReminders()
                            } else {
                                tasks.forEach { NotificationHelper.cancel(context, it.task.id) }
                            }
                        },
                        onReplayTour = {
                            goTab("home")
                            tourRequest++
                        },
                        onReset = {
                            taskVm.resetAll()
                            aiVm.clearChat()
                            focusVm.reset()
                            Toast.makeText(context, "All data cleared", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
                composable(
                    "focus/{taskId}",
                    arguments = listOf(navArgument("taskId") { type = NavType.IntType })
                ) { entry ->
                    val taskId = entry.arguments?.getInt("taskId") ?: -1
                    FocusScreen(
                        viewModel = focusVm,
                        routeTaskId = taskId,
                        tasks = tasks.map { it.task },
                        onClose = { nav.popBackStack() }
                    )
                }
            }

            AnimatedVisibility(
                visible = showBar,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut()
            ) {
                NudgeBottomBar(
                    current = route,
                    showAdd = route in setOf("home", "tasks", "calendar"),
                    onNavigate = { goTab(it) },
                    onAdd = { taskSheet = TaskSheetRequest(null) }
                )
            }

            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = if (showBar) 84.dp else 12.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(16.dp),
                    containerColor = NC.ink,
                    contentColor = NC.bg,
                    actionColor = NC.yellow
                )
            }

            if (confettiKey > 0) {
                key(confettiKey) { Confetti() }
            }

            AnimatedVisibility(
                visible = tourStep >= 0 && route == "home",
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(250))
            ) {
                val shown = tourStep.coerceIn(0, tourSteps.lastIndex)
                TourOverlay(
                    steps = tourSteps,
                    step = shown,
                    onNext = { if (shown == tourSteps.lastIndex) endTour() else tourStep = shown + 1 },
                    onBack = { tourStep = (shown - 1).coerceAtLeast(0) },
                    onSkip = { endTour() }
                )
            }
        }
    }

    taskSheet?.let { request ->
        TaskSheet(
            initial = request.item,
            presetDate = request.presetDate,
            onDismiss = { taskSheet = null },
            onSave = { task, subtasks ->
                taskVm.saveTask(task, subtasks)
                taskSheet = null
                if ((task.reminderMinutes != null || task.alarm) && task.dueAt != null && !task.isCompleted) {
                    val now = System.currentTimeMillis()
                    val remindAt = taskReminderTrigger(task, now)
                    val alarmAt = alarmTrigger(task, now)
                    when {
                        !profile.remindersEnabled -> showMessage("Reminders are off in Me → Settings")
                        !NotificationHelper.canNotify(context) -> showMessage("Notifications are blocked", "Allow") { openNotificationSettings(context) }
                        remindAt == null && alarmAt == null -> showMessage("That due time has passed, so no reminder was set")
                        alarmAt != null && remindAt != null ->
                            showMessage("Reminder ${formatReminderTime(remindAt)}, alarm at ${formatTime(alarmAt)}")
                        alarmAt != null -> showMessage("Alarm set for ${formatReminderTime(alarmAt)}")
                        else -> showMessage("Reminder set for ${formatReminderTime(remindAt!!)}")
                    }
                }
            },
            onDelete = request.item?.let { item -> { taskSheet = null; onDelete(item) } }
        )
    }

    classSheet?.let { request ->
        ClassSheet(
            initial = request.item,
            onDismiss = { classSheet = null },
            onSave = { c ->
                if (c.id == 0) classVm.addClass(c) else classVm.updateClass(c)
                classSheet = null
            },
            onDelete = request.item?.let { c -> { classVm.deleteClass(c); classSheet = null } }
        )
    }
}

fun openNotificationSettings(context: Context) {
    val intent = android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
        addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

fun openFullScreenAlarmSettings(context: Context) {
    val intent = if (Build.VERSION.SDK_INT >= 34) {
        Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, Uri.parse("package:${context.packageName}"))
    } else {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    }
    runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

fun formatReminderTime(millis: Long, zone: ZoneId = ZoneId.systemDefault()): String {
    val time = millis.toZoned(zone)
    val today = LocalDate.now(zone)
    val clock = formatTime(millis, zone)
    return when (time.toLocalDate()) {
        today -> "today at $clock"
        today.plusDays(1) -> "tomorrow at $clock"
        else -> "${formatShortDate(time.toLocalDate())} at $clock"
    }
}

private data class NavTab(val route: String, val label: String, val icon: ImageVector)

private val NavTabs = listOf(
    NavTab("home", "Home", Icons.Outlined.Home),
    NavTab("tasks", "Tasks", Icons.Outlined.CheckCircle),
    NavTab("calendar", "Schedule", Icons.Outlined.Schedule),
    NavTab("study", "Nudgy", Icons.Outlined.Chat),
    NavTab("me", "Me", Icons.Outlined.People)
)

@Composable
fun NudgeBottomBar(current: String?, showAdd: Boolean, onNavigate: (String) -> Unit, onAdd: () -> Unit) {
    val itemWidth = 54.dp
    val itemHeight = 46.dp
    val selectedIndex = NavTabs.indexOfFirst { it.route == current }.coerceAtLeast(0)
    val indicatorX by animateDpAsState(
        targetValue = itemWidth * selectedIndex,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "navIndicator"
    )
    Row(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(bottom = 12.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .shadow(18.dp, RoundedCornerShape(50), ambientColor = NC.nav, spotColor = NC.nav)
                .clip(RoundedCornerShape(50))
                .background(NC.nav)
                .padding(8.dp)
        ) {
            Box(
                Modifier
                    .offset(x = indicatorX)
                    .size(itemWidth, itemHeight)
                    .clip(RoundedCornerShape(50))
                    .background(NC.yellow)
            )
            Row {
                NavTabs.forEach { tab ->
                    val selected = tab.route == current
                    val tint by animateColorAsState(if (selected) LightNudge.ink else Color.White, label = "navTint")
                    Box(
                        modifier = Modifier
                            .size(itemWidth, itemHeight)
                            .tourTarget("tab_${tab.route}")
                            .clip(RoundedCornerShape(50))
                            .clickable { onNavigate(tab.route) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(tab.icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(22.dp))
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = showAdd,
            enter = fadeIn() + expandHorizontally(),
            exit = fadeOut() + shrinkHorizontally()
        ) {
            Row {
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .tourTarget("add")
                        .shadow(14.dp, CircleShape, ambientColor = NC.yellow, spotColor = NC.yellow)
                        .clip(CircleShape)
                        .background(NC.yellow)
                        .bounceClick(onAdd),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "New task", tint = LightNudge.ink, modifier = Modifier.size(30.dp))
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// ONBOARDING
// ---------------------------------------------------------------------------

@Composable
fun OnboardingScreen(onDone: (String, String) -> Unit) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("") }

    BackHandler(enabled = step > 0) { step-- }

    AnimatedContent(
        targetState = step,
        transitionSpec = {
            if (targetState > initialState) {
                (slideInHorizontally(tween(320)) { it } + fadeIn()) togetherWith (slideOutHorizontally(tween(320)) { -it / 3 } + fadeOut())
            } else {
                (slideInHorizontally(tween(320)) { -it } + fadeIn()) togetherWith (slideOutHorizontally(tween(320)) { it / 3 } + fadeOut())
            }
        },
        label = "onboardingStep"
    ) { s ->
        when (s) {
            0 -> WelcomeStep(onStart = { step = 1 })
            1 -> QuestionStep(
                step = 1,
                title = "What should we call you?",
                subtitle = "Nudge will use it to cheer you on.",
                value = name,
                onValueChange = { name = it.take(24) },
                placeholder = "Your name",
                button = "Continue",
                capitalization = KeyboardCapitalization.Words,
                onBack = { step = 0 },
                onNext = { step = 2 }
            )
            else -> QuestionStep(
                step = 2,
                title = "Where do you study, ${name.trim().ifBlank { "friend" }}?",
                subtitle = "Your city is used for the weather and rain alerts before class.",
                value = city,
                onValueChange = { city = it.take(40) },
                placeholder = "City (e.g. Manila)",
                button = "Let's go!",
                capitalization = KeyboardCapitalization.Words,
                onBack = { step = 1 },
                onNext = { onDone(name, city) }
            )
        }
    }
}

@Composable
private fun WelcomeStep(onStart: () -> Unit) {
    SystemBarIcons(lightIcons = true)
    val brand = LightNudge.blue
    Box(
        Modifier
            .fillMaxSize()
            .background(brand)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Color.White.copy(alpha = 0.07f), radius = size.width * 0.42f, center = Offset(size.width * 0.95f, size.height * 0.08f))
            drawCircle(Color.White.copy(alpha = 0.06f), radius = size.width * 0.28f, center = Offset(size.width * 0.02f, size.height * 0.46f))
            drawCircle(LightNudge.yellow.copy(alpha = 0.18f), radius = size.width * 0.12f, center = Offset(size.width * 0.86f, size.height * 0.62f))
        }
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 26.dp, vertical = 20.dp)
        ) {
            Spacer(Modifier.weight(0.9f))
            NudgeWordmark(tint = Color.White, height = 76.dp, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(14.dp))
            Text(
                "Your gentle push to get things done.",
                color = Color.White.copy(alpha = 0.92f),
                fontSize = 17.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.weight(1f))
            listOf(
                Icons.Rounded.TaskAlt to "Track tasks, exams and projects",
                Icons.Rounded.CalendarMonth to "Know your next class at a glance",
                Icons.Rounded.AutoAwesome to "Focus timer + Nudgy, your AI study buddy"
            ).forEach { (icon, text) ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(text, color = Color.White, fontSize = 15.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
            PrimaryButton(
                "Get started",
                color = LightNudge.yellow,
                textColor = LightNudge.ink,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                onClick = onStart
            )
            Spacer(Modifier.height(14.dp))
            StepDots(current = 0, active = Color.White, inactive = Color.White.copy(alpha = 0.4f))
        }
    }
}

@Composable
private fun StepDots(current: Int, active: Color, inactive: Color) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        repeat(3) { i ->
            val width by animateFloatAsState(if (i == current) 22f else 8f, label = "dot")
            Box(
                Modifier
                    .padding(horizontal = 3.dp)
                    .size(width = width.dp, height = 8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (i == current) active else inactive)
            )
        }
    }
}

@Composable
private fun QuestionStep(
    step: Int,
    title: String,
    subtitle: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    button: String,
    capitalization: KeyboardCapitalization,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val canContinue = value.isNotBlank()
    Column(
        Modifier
            .fillMaxSize()
            .background(NC.bg)
            .systemBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconSquareButton(Icons.AutoMirrored.Rounded.ArrowBack, "Back", onClick = onBack)
            Spacer(Modifier.weight(1f))
            Box(Modifier.width(80.dp)) { StepDots(current = step, active = NC.blue, inactive = NC.line) }
        }
        Spacer(Modifier.height(36.dp))
        Box(
            Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(NC.blue),
            contentAlignment = Alignment.Center
        ) {
            NudgeMark(tint = Color.White, size = 36.dp)
        }
        Spacer(Modifier.height(24.dp))
        Text(title, fontSize = 28.sp, letterSpacing = (-0.4).sp, fontWeight = FontWeight.Bold, color = NC.ink, lineHeight = 34.sp)
        Spacer(Modifier.height(8.dp))
        Text(subtitle, fontSize = 15.sp, color = NC.muted)
        Spacer(Modifier.height(24.dp))
        FieldBox(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder,
            big = true,
            imeAction = ImeAction.Done,
            capitalization = capitalization,
            onDone = { if (canContinue) onNext() }
        )
        Spacer(Modifier.weight(1f))
        PrimaryButton(
            button,
            enabled = canContinue,
            icon = Icons.AutoMirrored.Rounded.ArrowForward,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            onClick = onNext
        )
    }
}

// ---------------------------------------------------------------------------
// HOME
// ---------------------------------------------------------------------------

fun classCountdown(start: LocalDateTime, end: LocalDateTime, now: LocalDateTime): String {
    if (!now.isBefore(start)) return "Now · until ${formatMinutesOfDay(end.hour * 60 + end.minute)}"
    val minutes = ChronoUnit.MINUTES.between(now, start)
    return when {
        minutes < 60 -> "in ${maxOf(minutes, 1)} min"
        start.toLocalDate() == now.toLocalDate() -> "in ${minutes / 60}h ${minutes % 60}m"
        start.toLocalDate() == now.toLocalDate().plusDays(1) -> "Tomorrow"
        else -> start.dayOfWeek.getDisplayName(JTextStyle.SHORT, Locale.US)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    profile: Profile,
    tasks: List<TaskWithSubtasks>,
    classes: List<ClassSchedule>,
    stats: UserStats,
    weather: WeatherUiState,
    focusVm: FocusViewModel,
    onToggle: (Task) -> Unit,
    onEdit: (TaskWithSubtasks) -> Unit,
    onOpen: (String) -> Unit,
    onGoTab: (String) -> Unit,
    onAddClass: () -> Unit,
    onEditClass: (ClassSchedule) -> Unit,
    onFocus: (Task?) -> Unit,
    tourActive: Boolean = false
) {
    val now = rememberNow()
    val today = now.toLocalDate()
    val activeGroups = setOf(TaskGroup.TODAY, TaskGroup.OVERDUE)
    val pending = tasks.filter { !it.task.isCompleted }
    val remainingToday = pending.count { groupOf(it.task, now) in activeGroups }
    val completedToday = tasks.count { t -> t.task.isCompleted && t.task.completedAt?.toZoned(now.zone)?.toLocalDate() == today }
    val totalToday = remainingToday + completedToday
    val progress = if (totalToday == 0) 0f else completedToday.toFloat() / totalToday
    val dueSoon = pending.sortedWith(compareBy(nullsLast()) { it.task.dueAt }).take(3)
    val next = nextClass(classes, now.toLocalDateTime())
    val streak = visibleStreak(stats, today.toEpochDay())
    val dayAhead = now.plusHours(24).toInstant().toEpochMilli()
    val alerts = pending.filter { it.task.dueAt != null && it.task.dueAt <= dayAhead }.sortedBy { it.task.dueAt }
    val focus by focusVm.state.collectAsStateWithLifecycle()
    var showBell by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    LaunchedEffect(tourActive) { if (tourActive) listState.animateScrollToItem(0) }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = BarSpace)
    ) {
        item {
            Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                NudgeWordmark(tint = NC.blue, height = 30.dp)
                Spacer(Modifier.weight(1f))
                IconSquareButton(Icons.Rounded.NotificationsNone, "Reminders", badge = alerts.isNotEmpty()) { showBell = true }
                Spacer(Modifier.width(8.dp))
                Avatar(profile.name, size = 42.dp) { onOpen("me") }
            }
        }
        item {
            Column(Modifier.padding(top = 18.dp)) {
                Text(formatLongDate(today), color = NC.muted, fontSize = 13.sp)
                Spacer(Modifier.height(2.dp))
                val greetIcon = when (greetingFor(now.hour)) {
                    "Good morning" -> Icons.Rounded.WbSunny
                    "Good afternoon" -> Icons.Rounded.LightMode
                    "Good evening" -> Icons.Rounded.WbTwilight
                    else -> Icons.Rounded.Bedtime
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${greetingFor(now.hour)}, ${profile.name}!", fontSize = 26.sp, letterSpacing = (-0.4).sp, fontWeight = FontWeight.Bold, color = NC.ink, lineHeight = 31.sp, modifier = Modifier.weight(1f, fill = false))
                    Spacer(Modifier.width(8.dp))
                    Icon(greetIcon, contentDescription = null, tint = Color(0xFFF5A623), modifier = Modifier.size(26.dp))
                }
                Text(
                    buildAnnotatedString {
                        if (remainingToday > 0) {
                            withStyle(SpanStyle(color = NC.blue)) { append("$remainingToday ${if (remainingToday == 1) "task" else "tasks"}") }
                            append(" left for today")
                        } else if (completedToday > 0) {
                            append("All done for today")
                        } else {
                            append("Nothing due today")
                        }
                    },
                    fontSize = 26.sp,
                    letterSpacing = (-0.4).sp,
                    fontWeight = FontWeight.Bold,
                    color = NC.ink,
                    lineHeight = 31.sp
                )
            }
        }
        item {
            WeekStrip(tasks = tasks, today = today, modifier = Modifier.padding(top = 16.dp).staggerIn(0), onClick = { onGoTab("calendar") })
        }
        if (focus.running) {
            item {
                Row(
                    Modifier
                        .padding(top = 14.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NC.lavender)
                        .clickable { onOpen("focus/${focus.taskId ?: -1}") }
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = NC.lavenderInk, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "${focus.mode.label} · ${formatClock(focus.remainingSec)} left",
                        color = NC.lavenderInk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = NC.lavenderInk, modifier = Modifier.size(18.dp))
                }
            }
        }
        item {
            Spacer(Modifier.height(16.dp))
            Row(Modifier.staggerIn(1), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BentoTile(NC.blue, Modifier.weight(1f).height(236.dp).tourTarget("progress"), onClick = { onGoTab("tasks") }) {
                    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Today's progress", color = NC.onBlue.copy(alpha = 0.85f), fontSize = 13.sp, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.weight(1f))
                        ProgressRing(progress, 108.dp, 11.dp, track = Color.White.copy(alpha = 0.22f), color = NC.yellow) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(if (totalToday == 0) "—" else "${(progress * 100).toInt()}%", color = NC.onBlue, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                Text("$completedToday of $totalToday", color = NC.onBlue.copy(alpha = 0.8f), fontSize = 11.sp)
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        Text(
                            when {
                                totalToday == 0 -> "Free day"
                                progress >= 1f -> "All done!"
                                progress >= 0.5f -> "Almost there!"
                                else -> "You've got this"
                            },
                            color = NC.onBlue,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BentoTile(NC.butter, Modifier.fillMaxWidth().height(112.dp).tourTarget("weather"), onClick = { onOpen("weather") }) {
                        Icon(if (weather.hasData) weatherIcon(weather.icon) else Icons.Rounded.WbCloudy, contentDescription = null, tint = NC.butterInk, modifier = Modifier.align(Alignment.TopEnd).size(28.dp))
                        Column {
                            Text(weather.city.ifBlank { profile.city }, color = NC.butterInk, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(end = 34.dp))
                            Text(weather.temp?.let { "$it°" } ?: "--°", color = NC.ink, fontSize = 28.sp, letterSpacing = (-0.4).sp, fontWeight = FontWeight.Bold)
                            Text(
                                when {
                                    weather.missingKey -> "Tap to set up"
                                    weather.isLoading && !weather.hasData -> "Loading…"
                                    weather.error != null && !weather.hasData -> "Can't load"
                                    weather.nextRain != null -> "Rain at ${formatTime(weather.nextRain!!.time, now.zone)}"
                                    else -> weather.condition
                                },
                                color = NC.butterInk,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    BentoTile(NC.peach, Modifier.fillMaxWidth().height(112.dp).tourTarget("streak"), onClick = { onOpen("me") }) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = NC.peachInk, modifier = Modifier.align(Alignment.TopEnd).size(28.dp))
                        Column {
                            Text("Streak", color = NC.peachInk, fontSize = 12.sp)
                            Text("$streak ${if (streak == 1) "day" else "days"}", color = NC.ink, fontSize = 26.sp, letterSpacing = (-0.4).sp, fontWeight = FontWeight.Bold)
                            Text("Best: ${stats.longestStreak}", color = NC.peachInk, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(12.dp))
            if (next != null) {
                val (cls, start) = next
                val end = start.toLocalDate().atStartOfDay().plusMinutes(cls.endMinutes.toLong())
                val swatch = classSwatch(cls.colorIndex)
                Row(
                    Modifier
                        .staggerIn(2)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(NC.mint)
                        .combinedClickable(onClick = { onGoTab("calendar") }, onLongClick = { onEditClass(cls) })
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        Modifier
                            .clip(RoundedCornerShape(15.dp))
                            .background(NC.surface)
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val label = formatMinutesOfDay(cls.startMinutes)
                        Text(label.substringBefore(" "), color = NC.mintInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(label.substringAfter(" "), color = NC.mintInk.copy(alpha = 0.8f), fontSize = 10.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(swatch.icon, contentDescription = null, tint = NC.mintInk, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(cls.subjectName, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = NC.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(
                            listOf(cls.room, if (!now.toLocalDateTime().isBefore(start)) "in class now" else "next class").filter { it.isNotBlank() }.joinToString(" · "),
                            color = NC.mintInk,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Pill(classCountdown(start, end, now.toLocalDateTime()), NC.mintInk, NC.mint)
                }
            } else {
                Row(
                    Modifier
                        .staggerIn(2)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(NC.mint)
                        .clickable { onAddClass() }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconBadge(Icons.Rounded.School, NC.surface.copy(alpha = 0.7f), NC.mintInk)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("No classes yet", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = NC.ink)
                        Text("Add your schedule to see what's next", color = NC.mintInk, fontSize = 12.sp)
                    }
                    Pill("+ Add", NC.mintInk, NC.mint)
                }
            }
        }
        item {
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier
                    .staggerIn(3)
                    .fillMaxWidth()
                    .tourTarget("focus")
                    .clip(RoundedCornerShape(22.dp))
                    .background(NC.lavender)
                    .clickable { onFocus(null) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBadge(Icons.Rounded.Timer, NC.surface.copy(alpha = 0.7f), NC.lavenderInk)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Start a focus session", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = NC.ink)
                    Text("25 minutes, no distractions", color = NC.lavenderInk, fontSize = 12.sp)
                }
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = NC.lavenderInk)
            }
        }
        item {
            SectionHeader("Due soon", action = if (pending.isNotEmpty()) "See all" else null, onAction = { onGoTab("tasks") })
        }
        if (dueSoon.isEmpty()) {
            item {
                EmptyState(
                    Icons.Rounded.Celebration,
                    if (tasks.isEmpty()) "No tasks yet" else "Nothing pending",
                    if (tasks.isEmpty()) "Tap the + button to add your first task." else "You're all caught up. Enjoy the free time!"
                )
            }
        } else {
            items(dueSoon, key = { it.task.id }) { item ->
                TaskRow(
                    item = item,
                    now = now,
                    onToggle = { onToggle(item.task) },
                    onClick = { onEdit(item) },
                    onFocus = { onFocus(item.task) },
                    modifier = Modifier.animateItem().padding(bottom = 8.dp)
                )
            }
        }
        item {
            Spacer(Modifier.height(10.dp))
            TipCard(today, Modifier.staggerIn(6))
        }
    }

    if (showBell) {
        ModalBottomSheet(
            onDismissRequest = { showBell = false },
            containerColor = NC.bg,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(Modifier.padding(horizontal = 18.dp).padding(bottom = 28.dp)) {
                Text("Coming up", fontSize = 22.sp, letterSpacing = (-0.4).sp, fontWeight = FontWeight.Bold, color = NC.ink)
                Text("Overdue and due in the next 24 hours", fontSize = 13.sp, color = NC.muted)
                Spacer(Modifier.height(14.dp))
                if (alerts.isEmpty()) {
                    EmptyState(Icons.Rounded.NotificationsOff, "All quiet", "Nothing is due in the next 24 hours.")
                } else {
                    alerts.forEach { item ->
                        val swatch = categoryStyle(item.task.category)
                        val overdue = (item.task.dueAt ?: 0L) < now.toInstant().toEpochMilli()
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(NC.surface)
                                .clickable { showBell = false; onEdit(item) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconBadge(swatch.icon, swatch.bg, swatch.ink, size = 38.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.task.title, fontWeight = FontWeight.SemiBold, color = NC.ink, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    if (item.task.alarm) "Alarm at ${formatTime(item.task.dueAt!!)}" else reminderLabel(item.task.reminderMinutes),
                                    color = NC.muted,
                                    fontSize = 12.sp
                                )
                            }
                            Pill(
                                relativeDue(item.task.dueAt!!, now),
                                if (overdue) NC.pink else NC.blueSoft,
                                if (overdue) NC.pinkInk else NC.blue
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// TASKS
// ---------------------------------------------------------------------------

private val TaskFilters = listOf("All", "Today", "Upcoming", "Exams", "Done")
private val SortOptions = listOf("Due date", "Priority", "A–Z")

private fun groupTitle(group: TaskGroup): String = when (group) {
    TaskGroup.OVERDUE -> "Overdue"
    TaskGroup.TODAY -> "Today"
    TaskGroup.UPCOMING -> "Upcoming"
    TaskGroup.NO_DATE -> "No date"
    TaskGroup.DONE -> "Done"
}

private fun taskComparator(sort: String): Comparator<TaskWithSubtasks> {
    val byDue = compareBy<TaskWithSubtasks, Long?>(nullsLast()) { it.task.dueAt }
    return when (sort) {
        "Priority" -> compareBy<TaskWithSubtasks> { Priorities.indexOf(it.task.priority).let { i -> if (i < 0) 1 else i } }.then(byDue)
        "A–Z" -> compareBy { it.task.title.lowercase() }
        else -> byDue.thenBy { Priorities.indexOf(it.task.priority) }
    }
}

@Composable
fun TasksScreen(
    tasks: List<TaskWithSubtasks>,
    onToggle: (Task) -> Unit,
    onDelete: (TaskWithSubtasks) -> Unit,
    onEdit: (TaskWithSubtasks) -> Unit,
    onFocus: (Task?) -> Unit,
    onSubtask: (Subtask, Boolean) -> Unit,
    onAdd: () -> Unit
) {
    var filter by rememberSaveable { mutableStateOf("All") }
    var sort by rememberSaveable { mutableStateOf("Due date") }
    var sortMenu by remember { mutableStateOf(false) }
    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val now = rememberNow()

    val total = tasks.size
    val done = tasks.count { it.task.isCompleted }
    val comparator = taskComparator(sort)

    val visibleGroups: List<TaskGroup> = when (filter) {
        "Today" -> listOf(TaskGroup.OVERDUE, TaskGroup.TODAY)
        "Upcoming" -> listOf(TaskGroup.UPCOMING)
        "Done" -> listOf(TaskGroup.DONE)
        "Exams" -> listOf(TaskGroup.OVERDUE, TaskGroup.TODAY, TaskGroup.UPCOMING, TaskGroup.NO_DATE)
        else -> listOf(TaskGroup.OVERDUE, TaskGroup.TODAY, TaskGroup.UPCOMING, TaskGroup.NO_DATE, TaskGroup.DONE)
    }
    val source = (if (filter == "Exams") tasks.filter { it.task.category == "Exam" } else tasks)
        .filter { matchesQuery(it.task, query) }
    val sections = visibleGroups.mapNotNull { group ->
        val items = source.filter { groupOf(it.task, now) == group }.let { list ->
            if (group == TaskGroup.DONE) list.sortedByDescending { it.task.completedAt ?: 0L } else list.sortedWith(comparator)
        }
        if (items.isEmpty()) null else group to items
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = BarSpace)
    ) {
        item {
            ScreenTitle("My Tasks") {
                IconSquareButton(
                    if (searching) Icons.Rounded.SearchOff else Icons.Rounded.Search,
                    "Search tasks",
                    bg = if (searching) NC.blue else NC.surface,
                    tint = if (searching) NC.onBlue else NC.ink
                ) {
                    searching = !searching
                    if (!searching) query = ""
                }
                Spacer(Modifier.width(8.dp))
                Box {
                    IconSquareButton(Icons.AutoMirrored.Rounded.Sort, "Sort") { sortMenu = true }
                    DropdownMenu(
                        expanded = sortMenu,
                        onDismissRequest = { sortMenu = false },
                        containerColor = NC.surface,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Sort by", color = NC.muted, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
                        SortOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option, color = NC.ink, fontWeight = if (option == sort) FontWeight.SemiBold else FontWeight.Normal) },
                                trailingIcon = { if (option == sort) Icon(Icons.Rounded.Check, null, tint = NC.blue) },
                                onClick = { sort = option; sortMenu = false }
                            )
                        }
                    }
                }
            }
        }
        item {
            AnimatedVisibility(searching, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                FieldBox(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "Search title, subject or category…",
                    leading = Icons.Rounded.Search,
                    imeAction = ImeAction.Search,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
        }
        item {
            Column(
                Modifier
                    .padding(top = 10.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(NC.surface)
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("$done of $total done", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = NC.ink)
                    Spacer(Modifier.weight(1f))
                    Text(if (total == 0) "No tasks yet" else "${(done * 100 / total)}%", color = NC.muted, fontSize = 13.sp)
                }
                Spacer(Modifier.height(9.dp))
                val animated by animateFloatAsState(if (total == 0) 0f else done.toFloat() / total, tween(700), label = "bar")
                Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(6.dp)).background(NC.blueSoft)) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(animated).clip(RoundedCornerShape(6.dp)).background(NC.blue))
                }
            }
        }
        item {
            LazyRow(
                modifier = Modifier.padding(top = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(TaskFilters) { f -> NudgeChip(f, selected = filter == f) { filter = f } }
            }
        }
        if (sections.isEmpty()) {
            item {
                Spacer(Modifier.height(18.dp))
                if (query.isNotBlank()) {
                    EmptyState(Icons.Rounded.SearchOff, "No matches", "Nothing matches “${query.trim()}”. Try another word.")
                } else when (filter) {
                    "Done" -> EmptyState(Icons.Rounded.Eco, "Nothing finished yet", "Swipe a task to the right to mark it done.")
                    "Today" -> EmptyState(Icons.Rounded.WbSunny, "Nothing due today", "Enjoy the breathing room, or plan ahead.", action = "Add a task", onAction = onAdd)
                    "Exams" -> EmptyState(Icons.Rounded.Quiz, "No exams coming up", "Add an exam so Nudge can remind you to review.", action = "Add exam", onAction = onAdd)
                    else -> EmptyState(Icons.Rounded.Description, "No tasks here", "Tap + to add assignments, exams and projects.", action = "Add a task", onAction = onAdd)
                }
            }
        }
        sections.forEach { (group, items) ->
            item(key = "header-$group") {
                SectionHeader(groupTitle(group), count = items.size, modifier = Modifier.animateItem())
            }
            items(items, key = { it.task.id }) { item ->
                SwipeTaskRow(
                    item = item,
                    now = now,
                    onToggle = { onToggle(item.task) },
                    onDelete = { onDelete(item) },
                    onClick = { onEdit(item) },
                    onFocus = { onFocus(item.task) },
                    onSubtask = onSubtask,
                    modifier = Modifier.animateItem().padding(bottom = 8.dp)
                )
            }
        }
        if (tasks.isNotEmpty() && sections.isNotEmpty()) {
            item {
                Text(
                    "Swipe right to finish · left to delete",
                    color = NC.muted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
fun SwipeTaskRow(
    item: TaskWithSubtasks,
    now: ZonedDateTime,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit,
    onFocus: () -> Unit,
    onSubtask: (Subtask, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentToggle by rememberUpdatedState(onToggle)
    val currentDelete by rememberUpdatedState(onDelete)
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> { currentToggle(); false }
                SwipeToDismissBoxValue.EndToStart -> { currentDelete(); true }
                else -> false
            }
        },
        positionalThreshold = { it * 0.35f }
    )
    SwipeToDismissBox(
        state = state,
        modifier = modifier,
        backgroundContent = {
            val direction = state.dismissDirection
            val bg = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> NC.mint
                SwipeToDismissBoxValue.EndToStart -> NC.pink
                else -> Color.Transparent
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(bg)
                    .padding(horizontal = 20.dp),
                contentAlignment = if (direction == SwipeToDismissBoxValue.StartToEnd) Alignment.CenterStart else Alignment.CenterEnd
            ) {
                when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (item.task.isCompleted) Icons.AutoMirrored.Rounded.Undo else Icons.Rounded.Check, null, tint = NC.mintInk)
                        Spacer(Modifier.width(6.dp))
                        Text(if (item.task.isCompleted) "Not done" else "Done", color = NC.mintInk, fontWeight = FontWeight.SemiBold)
                    }
                    SwipeToDismissBoxValue.EndToStart -> Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Delete", color = NC.pinkInk, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Rounded.DeleteOutline, null, tint = NC.pinkInk)
                    }
                    else -> Unit
                }
            }
        }
    ) {
        TaskRow(item = item, now = now, onToggle = onToggle, onClick = onClick, onFocus = onFocus, onSubtask = onSubtask)
    }
}

@Composable
fun TaskRow(
    item: TaskWithSubtasks,
    now: ZonedDateTime,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    onFocus: () -> Unit,
    modifier: Modifier = Modifier,
    onSubtask: ((Subtask, Boolean) -> Unit)? = null
) {
    val task = item.task
    val swatch = categoryStyle(task.category)
    val (_, priorityInk) = priorityStyle(task.priority)
    var expanded by rememberSaveable(task.id) { mutableStateOf(false) }
    val steps = item.subtasks.sortedBy { it.position }
    val stepsDone = steps.count { it.done }
    val textColor by animateColorAsState(if (task.isCompleted) NC.muted else NC.ink, label = "taskText")

    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NC.surface)
            .drawBehind {
                if (!task.isCompleted) drawRect(swatch.ink, size = Size(5.dp.toPx(), size.height))
            }
            .clickable { onClick() }
            .padding(start = 6.dp, end = 10.dp, top = 6.dp, bottom = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundCheck(task.isCompleted, onToggle = onToggle, color = if (task.isCompleted) NC.mintInk else NC.blue)
            Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
                Text(
                    task.title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = textColor,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(priorityInk))
                    Spacer(Modifier.width(6.dp))
                    Icon(swatch.icon, contentDescription = null, tint = NC.muted, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        listOf(task.subject, task.category).filter { it.isNotBlank() }.joinToString(" · "),
                        color = NC.muted,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (Repeat.from(task.repeat) != Repeat.NONE) {
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Rounded.Repeat, contentDescription = "Repeats", tint = NC.blue, modifier = Modifier.size(14.dp))
                    }
                    if (task.alarm && !task.isCompleted && task.dueAt != null) {
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Rounded.Alarm, contentDescription = "Alarm on", tint = NC.blue, modifier = Modifier.size(14.dp))
                    }
                }
                if (steps.isNotEmpty()) {
                    Row(
                        Modifier
                            .padding(top = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { expanded = !expanded }
                            .padding(vertical = 2.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (expanded) Icons.Rounded.ExpandMore else Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = NC.blue,
                            modifier = Modifier.size(16.dp)
                        )
                        Text("$stepsDone of ${steps.size} steps", color = NC.blue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                val due = task.dueAt
                if (due != null && !task.isCompleted) {
                    val group = groupOf(task, now)
                    val (bg, fg) = when (group) {
                        TaskGroup.OVERDUE -> NC.pink to NC.pinkInk
                        TaskGroup.TODAY -> NC.butter to NC.butterInk
                        else -> NC.surfaceAlt to NC.muted
                    }
                    Pill(relativeDue(due, now), bg, fg)
                } else if (task.isCompleted && task.studyDuration > 0) {
                    Pill("${task.studyDuration} min focused", NC.lavender, NC.lavenderInk)
                }
                if (!task.isCompleted) {
                    Box(
                        Modifier
                            .padding(top = 4.dp)
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable { onFocus() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.PlayCircle, contentDescription = "Focus on this task", tint = NC.blue, modifier = Modifier.size(24.dp))
                    }
                }
            }
        }
        AnimatedVisibility(visible = expanded && steps.isNotEmpty(), enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            Column(Modifier.padding(start = 40.dp, bottom = 4.dp)) {
                steps.forEach { step ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = onSubtask != null) { onSubtask?.invoke(step, !step.done) }
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val c by animateColorAsState(if (step.done) NC.mintInk else NC.line, label = "step")
                        Box(
                            Modifier.size(18.dp).clip(RoundedCornerShape(6.dp)).background(if (step.done) c else Color.Transparent)
                                .border(2.dp, c, RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (step.done) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(13.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            step.title,
                            fontSize = 13.sp,
                            color = if (step.done) NC.muted else NC.ink,
                            textDecoration = if (step.done) TextDecoration.LineThrough else null
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// ADD / EDIT TASK SHEET
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskSheet(
    initial: TaskWithSubtasks?,
    presetDate: LocalDate?,
    onDismiss: () -> Unit,
    onSave: (Task, List<Subtask>) -> Unit,
    onDelete: (() -> Unit)?
) {
    val zone = ZoneId.systemDefault()
    val start = initial?.task
    val startDue = start?.dueAt?.toZoned(zone)
    var title by remember { mutableStateOf(start?.title ?: "") }
    var subject by remember { mutableStateOf(start?.subject ?: "") }
    var category by remember { mutableStateOf(start?.category ?: "Assignment") }
    var priority by remember { mutableStateOf(start?.priority ?: "Medium") }
    var date by remember { mutableStateOf(startDue?.toLocalDate() ?: presetDate) }
    var time by remember { mutableStateOf(startDue?.toLocalTime() ?: LocalTime.of(23, 59)) }
    var reminder by remember { mutableStateOf(if (start != null) start.reminderMinutes else 60) }
    var repeat by remember { mutableStateOf(Repeat.from(start?.repeat)) }
    var alarm by remember { mutableStateOf(start?.alarm ?: false) }
    val steps = remember { mutableStateListOf<Subtask>().apply { addAll(initial?.subtasks?.sortedBy { it.position } ?: emptyList()) } }
    var newStep by remember { mutableStateOf("") }
    var titleError by remember { mutableStateOf(false) }
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }
    var reminderMenu by remember { mutableStateOf(false) }
    val today = LocalDate.now(zone)

    fun addStep() {
        val t = newStep.trim()
        if (t.isNotEmpty()) {
            steps.add(Subtask(taskId = start?.id ?: 0, title = t))
            newStep = ""
        }
    }

    fun save() {
        if (title.isBlank()) {
            titleError = true
            return
        }
        addStep()
        val dueAt = date?.atTime(time)?.atZone(zone)?.toInstant()?.toEpochMilli()
        val task = Task(
            id = start?.id ?: 0,
            title = title.trim(),
            subject = subject.trim(),
            category = category,
            priority = priority,
            dueAt = dueAt,
            reminderMinutes = if (dueAt == null) null else reminder,
            isCompleted = start?.isCompleted ?: false,
            completedAt = start?.completedAt,
            studyDuration = start?.studyDuration ?: 0L,
            repeat = if (dueAt != null && repeat != Repeat.NONE) repeat.name else null,
            alarm = dueAt != null && alarm
        )
        onSave(task, steps.toList())
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = NC.bg,
        dragHandle = { BottomSheetDefaults.DragHandle(color = NC.line) }
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (start == null) "New task" else "Edit task", fontSize = 22.sp, letterSpacing = (-0.4).sp, fontWeight = FontWeight.Bold, color = NC.ink, modifier = Modifier.weight(1f))
                if (onDelete != null) {
                    IconSquareButton(Icons.Rounded.DeleteOutline, "Delete task", bg = NC.pink, tint = NC.pinkInk, onClick = onDelete)
                }
            }
            Spacer(Modifier.height(14.dp))
            FieldBox(
                value = title,
                onValueChange = { title = it; titleError = false },
                placeholder = "What do you need to do?",
                big = true,
                isError = titleError
            )
            if (titleError) Text("Give your task a name", color = NC.pinkInk, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, start = 6.dp))
            Spacer(Modifier.height(8.dp))
            FieldBox(value = subject, onValueChange = { subject = it }, placeholder = "Subject (e.g. Physics)", leading = Icons.Rounded.MenuBook)

            FieldLabel("Category")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Categories.forEach { c ->
                    NudgeChip(c, selected = category == c, icon = categoryStyle(c).icon) { category = c }
                }
            }

            FieldLabel("Priority")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Priorities.forEach { p ->
                    val fg = priorityStyle(p).second
                    val selected = priority == p
                    Text(
                        p,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) fg else NC.surface)
                            .clickable { priority = p }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        color = if (selected) NC.surface else fg,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }

            FieldLabel("Due")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NudgeChip("Today", selected = date == today) { date = today }
                NudgeChip("Tomorrow", selected = date == today.plusDays(1)) { date = today.plusDays(1) }
                NudgeChip("Next week", selected = date == today.plusWeeks(1)) { date = today.plusWeeks(1) }
                NudgeChip("No date", selected = date == null) { date = null }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectBox(
                    text = date?.let { formatShortDate(it) } ?: "Pick a date",
                    leading = Icons.Rounded.Event,
                    muted = date == null,
                    modifier = Modifier.weight(1f)
                ) { showDate = true }
                SelectBox(
                    text = formatMinutesOfDay(time.hour * 60 + time.minute),
                    leading = Icons.Rounded.Schedule,
                    muted = date == null,
                    modifier = Modifier.weight(1f)
                ) { showTime = true }
            }
            Spacer(Modifier.height(8.dp))
            Box {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NC.blueSoft)
                        .clickable(enabled = date != null) { reminderMenu = true }
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = NC.blue, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Remind me", color = NC.ink, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Text(
                        if (date == null) "Set a date first" else reminderLabel(reminder),
                        color = if (date == null) NC.muted else NC.blue,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    if (date != null) Icon(Icons.Rounded.ExpandMore, null, tint = NC.blue)
                }
                DropdownMenu(
                    expanded = reminderMenu,
                    onDismissRequest = { reminderMenu = false },
                    containerColor = NC.surface,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    ReminderOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(reminderLabel(option), color = NC.ink) },
                            trailingIcon = { if (option == reminder) Icon(Icons.Rounded.Check, null, tint = NC.blue) },
                            onClick = { reminder = option; reminderMenu = false }
                        )
                    }
                }
            }

            val previewDue = date?.atTime(time)?.atZone(zone)?.toInstant()?.toEpochMilli()
            val previewTrigger = reminderTrigger(previewDue, reminder, System.currentTimeMillis())
            // When the alarm rings at the same moment, the alarm row already says so.
            val coveredByAlarm = alarm && previewTrigger != null && previewTrigger == previewDue
            if (previewDue != null && reminder != null && !coveredByAlarm) {
                Text(
                    when {
                        previewTrigger == null -> "This time has already passed"
                        previewTrigger == previewDue && reminder != 0 -> "Too close for that. You'll be reminded ${formatReminderTime(previewTrigger)}"
                        else -> "You'll be reminded ${formatReminderTime(previewTrigger)}"
                    },
                    color = if (previewTrigger == null) NC.pinkInk else NC.muted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 6.dp, start = 6.dp)
                )
            }

            Spacer(Modifier.height(8.dp))
            val alarmOn = alarm && date != null
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (alarmOn) NC.butter else NC.surface)
                    .clickable(enabled = date != null) { alarm = !alarm }
                    .padding(start = 14.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (alarmOn) Icons.Rounded.AlarmOn else Icons.Rounded.Alarm,
                    contentDescription = null,
                    tint = when {
                        date == null -> NC.muted
                        alarmOn -> NC.butterInk
                        else -> NC.blue
                    },
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text("Alarm when due", color = NC.ink, fontSize = 14.sp)
                    Text(
                        when {
                            date == null -> "Set a date first"
                            alarmOn -> "Rings at ${formatMinutesOfDay(time.hour * 60 + time.minute)} until you stop it"
                            else -> "Ring like an alarm clock at the due time"
                        },
                        color = if (alarmOn) NC.butterInk else NC.muted,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = alarmOn,
                    onCheckedChange = { alarm = it },
                    enabled = date != null,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = NC.blue,
                        uncheckedThumbColor = NC.muted,
                        uncheckedTrackColor = NC.surfaceAlt,
                        uncheckedBorderColor = NC.line
                    )
                )
            }

            FieldLabel("Repeat")
            if (date == null) {
                Text("Pick a due date to make this task repeat", color = NC.muted, fontSize = 13.sp, modifier = Modifier.padding(start = 6.dp))
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Repeat.values().forEach { r ->
                        val label = when (r) {
                            Repeat.NONE -> "Once"
                            Repeat.DAILY -> "Daily"
                            Repeat.WEEKLY -> "Weekly"
                            Repeat.MONTHLY -> "Monthly"
                        }
                        NudgeChip(label, selected = repeat == r, icon = if (r == Repeat.NONE) null else Icons.Rounded.Repeat) { repeat = r }
                    }
                }
            }

            FieldLabel("Steps (optional)")
            steps.forEachIndexed { index, step ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(NC.surface)
                        .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${index + 1}.", color = NC.muted, fontSize = 13.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        step.title,
                        color = if (step.done) NC.muted else NC.ink,
                        textDecoration = if (step.done) TextDecoration.LineThrough else null,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { steps.removeAt(index) }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Remove step", tint = NC.muted, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                FieldBox(
                    value = newStep,
                    onValueChange = { newStep = it },
                    placeholder = "Add a step…",
                    leading = Icons.Rounded.AddTask,
                    imeAction = ImeAction.Done,
                    onDone = { addStep() },
                    modifier = Modifier.weight(1f)
                )
                if (newStep.isNotBlank()) {
                    Spacer(Modifier.width(8.dp))
                    IconSquareButton(Icons.Rounded.Add, "Add step", bg = NC.blue, tint = NC.onBlue) { addStep() }
                }
            }

            Spacer(Modifier.height(18.dp))
            PrimaryButton(
                if (start == null) "Add task" else "Save changes",
                modifier = Modifier.fillMaxWidth().height(54.dp),
                onClick = { save() }
            )
        }
    }

    if (showDate) {
        val initialMillis = (date ?: today).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { date = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() }
                    showDate = false
                }) { Text("OK", color = NC.blue, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text("Cancel", color = NC.muted) } },
            colors = DatePickerDefaults.colors(containerColor = NC.surface)
        ) {
            DatePicker(
                state = pickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = NC.surface,
                    selectedDayContainerColor = NC.blue,
                    todayDateBorderColor = NC.blue,
                    todayContentColor = NC.blue
                )
            )
        }
    }

    if (showTime) {
        TimePickDialog(
            initialMinutes = time.hour * 60 + time.minute,
            onDismiss = { showTime = false },
            onConfirm = { minutes ->
                time = LocalTime.of(minutes / 60, minutes % 60)
                if (date == null) date = today
                showTime = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickDialog(initialMinutes: Int, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    val state = rememberTimePickerState(initialHour = initialMinutes / 60, initialMinute = initialMinutes % 60, is24Hour = false)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NC.surface,
        shape = RoundedCornerShape(28.dp),
        title = { Text("Pick a time", color = NC.ink, fontWeight = FontWeight.SemiBold) },
        text = {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TimePicker(
                    state = state,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = NC.surfaceAlt,
                        selectorColor = NC.blue,
                        containerColor = NC.surface,
                        periodSelectorSelectedContainerColor = NC.blueSoft,
                        periodSelectorSelectedContentColor = NC.blue,
                        timeSelectorSelectedContainerColor = NC.blueSoft,
                        timeSelectorSelectedContentColor = NC.blue,
                        timeSelectorUnselectedContainerColor = NC.surfaceAlt,
                        timeSelectorUnselectedContentColor = NC.ink,
                        clockDialSelectedContentColor = Color.White,
                        clockDialUnselectedContentColor = NC.ink
                    )
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour * 60 + state.minute) }) {
                Text("OK", color = NC.blue, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = NC.muted) } }
    )
}

// ---------------------------------------------------------------------------
// CALENDAR
// ---------------------------------------------------------------------------

private val monthTitleFmt = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US)
private val WeekOrder = listOf(
    DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY,
    DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY
)

fun daysLabel(days: Int): String = when (days) {
    ClassSchedule.WEEKDAYS -> "Weekdays"
    0b1111111 -> "Every day"
    0 -> "No days"
    else -> WeekOrder.filter { days and dayBit(it) != 0 }.joinToString(", ") { it.getDisplayName(JTextStyle.SHORT, Locale.US) }
}

@Composable
fun CalendarScreen(
    tasks: List<TaskWithSubtasks>,
    classes: List<ClassSchedule>,
    onEditTask: (TaskWithSubtasks) -> Unit,
    onToggle: (Task) -> Unit,
    onAddTask: (LocalDate) -> Unit,
    onAddClass: () -> Unit,
    onEditClass: (ClassSchedule) -> Unit
) {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    var month by remember { mutableStateOf(YearMonth.from(today)) }
    var selected by remember { mutableStateOf(today) }

    val tasksByDate = remember(tasks) {
        tasks.filter { it.task.dueAt != null }.groupBy { it.task.dueAt!!.toZoned(zone).toLocalDate() }
    }
    val dayTasks = tasksByDate[selected].orEmpty().sortedBy { it.task.dueAt }
    val dayClasses = classes.filter { it.meetsOn(selected.dayOfWeek) }.sortedBy { it.startMinutes }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = BarSpace)
    ) {
        item {
            ScreenTitle("Calendar") {
                if (selected != today || month != YearMonth.from(today)) {
                    NudgeChip("Today", selected = false) {
                        month = YearMonth.from(today)
                        selected = today
                    }
                }
            }
        }
        item {
            Column(
                Modifier
                    .padding(top = 10.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(NC.surface)
                    .pointerInput(Unit) {
                        var dragged = 0f
                        detectHorizontalDragGestures(
                            onDragStart = { dragged = 0f },
                            onDragEnd = {
                                if (dragged > 90f) month = month.minusMonths(1)
                                else if (dragged < -90f) month = month.plusMonths(1)
                            }
                        ) { _, delta -> dragged += delta }
                    }
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconSquareButton(Icons.Rounded.ChevronLeft, "Previous month", bg = NC.bg) { month = month.minusMonths(1) }
                    AnimatedContent(month, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "month", modifier = Modifier.weight(1f)) { m ->
                        Text(m.format(monthTitleFmt), fontWeight = FontWeight.Bold, fontSize = 17.sp, letterSpacing = (-0.4).sp, color = NC.ink, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                    IconSquareButton(Icons.Rounded.ChevronRight, "Next month", bg = NC.bg) { month = month.plusMonths(1) }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth()) {
                    listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                        Text(it, color = NC.muted, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(6.dp))
                AnimatedContent(
                    targetState = month,
                    transitionSpec = {
                        val forward = targetState > initialState
                        (slideInHorizontally(tween(280)) { if (forward) it else -it } + fadeIn()) togetherWith
                            (slideOutHorizontally(tween(280)) { if (forward) -it else it } + fadeOut())
                    },
                    label = "monthGrid"
                ) { shown ->
                    Column {
                        monthCells(shown).chunked(7).forEach { week ->
                            Row(Modifier.fillMaxWidth()) {
                                week.forEach { date ->
                                    Box(Modifier.weight(1f).height(44.dp).padding(2.dp), contentAlignment = Alignment.Center) {
                                        if (date != null) {
                                            val isSelected = date == selected
                                            val isToday = date == today
                                            val bg = when {
                                                isSelected -> NC.blue
                                                isToday -> NC.blueSoft
                                                else -> Color.Transparent
                                            }
                                            val fg = when {
                                                isSelected -> NC.onBlue
                                                isToday -> NC.blue
                                                else -> NC.ink
                                            }
                                            val dots = tasksByDate[date].orEmpty().filter { !it.task.isCompleted }
                                                .map { it.task.category }.distinct().take(3)
                                            Box(
                                                Modifier
                                                    .fillMaxSize()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(bg)
                                                    .clickable { selected = date },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    date.dayOfMonth.toString(),
                                                    color = fg,
                                                    fontSize = 14.sp,
                                                    fontWeight = if (isSelected || isToday) FontWeight.SemiBold else FontWeight.Normal
                                                )
                                                if (dots.isNotEmpty()) {
                                                    Row(
                                                        Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp),
                                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                                    ) {
                                                        dots.forEach { cat ->
                                                            Box(
                                                                Modifier.size(5.dp).clip(CircleShape)
                                                                    .background(if (isSelected) NC.onBlue else categoryStyle(cat).ink)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Categories.forEach { cat ->
                        Row(Modifier.padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(categoryStyle(cat).ink))
                            Spacer(Modifier.width(4.dp))
                            Text(cat, color = NC.muted, fontSize = 10.5.sp)
                        }
                    }
                }
            }
        }
        item {
            SectionHeader(
                if (selected == today) "Today · ${formatShortDate(selected)}" else formatLongDate(selected),
                action = "+ Task",
                onAction = { onAddTask(selected) }
            )
        }
        if (dayClasses.isEmpty() && dayTasks.isEmpty()) {
            item { EmptyState(Icons.Rounded.EventAvailable, "Free day", "No classes or deadlines on this day.") }
        } else {
            val entries = dayClasses.map { it.startMinutes to it as Any } +
                dayTasks.map { t -> t.task.dueAt!!.toZoned(zone).let { it.hour * 60 + it.minute } to t as Any }
            items(entries.sortedBy { it.first }) { (minutes, entry) ->
                when (entry) {
                    is ClassSchedule -> AgendaRow(
                        time = formatMinutesOfDay(minutes),
                        swatch = classSwatch(entry.colorIndex),
                        title = entry.subjectName,
                        subtitle = listOf("Class", entry.room, "until ${formatMinutesOfDay(entry.endMinutes)}").filter { it.isNotBlank() }.joinToString(" · "),
                        onClick = { onEditClass(entry) }
                    )
                    is TaskWithSubtasks -> AgendaRow(
                        time = formatMinutesOfDay(minutes),
                        swatch = categoryStyle(entry.task.category),
                        title = entry.task.title,
                        subtitle = "${entry.task.category} due" + if (entry.task.isCompleted) " · done" else "",
                        done = entry.task.isCompleted,
                        onClick = { onEditTask(entry) },
                        onToggle = { onToggle(entry.task) }
                    )
                }
            }
        }
        item {
            SectionHeader("Your classes", count = classes.size.takeIf { it > 0 }, action = "+ Class", onAction = onAddClass)
        }
        if (classes.isEmpty()) {
            item {
                EmptyState(Icons.Rounded.School, "No classes yet", "Add your weekly schedule so Nudge can show your next class.", action = "Add class", onAction = onAddClass)
            }
        } else {
            items(classes, key = { "class-${it.id}" }) { c ->
                val swatch = classSwatch(c.colorIndex)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(NC.surface)
                        .clickable { onEditClass(c) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconBadge(swatch.icon, swatch.bg, swatch.ink)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(c.subjectName, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = NC.ink)
                        Text(
                            "${daysLabel(c.days)} · ${formatMinutesOfDay(c.startMinutes)}–${formatMinutesOfDay(c.endMinutes)}" + if (c.room.isNotBlank()) " · ${c.room}" else "",
                            color = NC.muted,
                            fontSize = 12.sp
                        )
                    }
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit class", tint = NC.muted, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun AgendaRow(
    time: String,
    swatch: Swatch,
    title: String,
    subtitle: String,
    done: Boolean = false,
    onClick: () -> Unit,
    onToggle: (() -> Unit)? = null
) {
    val lineColor = NC.line
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Text(
            time.replace(" ", "\n"),
            color = NC.muted,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.width(42.dp).padding(top = 14.dp)
        )
        Box(
            Modifier
                .width(22.dp)
                .fillMaxHeight()
                .drawBehind {
                    drawLine(lineColor, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), strokeWidth = 2.dp.toPx())
                },
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                Modifier
                    .padding(top = 18.dp)
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(if (done) NC.muted else swatch.ink)
                    .border(2.5.dp, NC.bg, CircleShape)
            )
        }
        Row(
            Modifier
                .weight(1f)
                .padding(bottom = 8.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(NC.surface)
                .clickable { onClick() }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBadge(swatch.icon, swatch.bg, swatch.ink, size = 38.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = if (done) NC.muted else NC.ink,
                    textDecoration = if (done) TextDecoration.LineThrough else null,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(subtitle, color = NC.muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (onToggle != null) {
                RoundCheck(done, onToggle = onToggle, size = 20.dp, color = if (done) NC.mintInk else NC.blue)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// ADD / EDIT CLASS SHEET
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassSheet(
    initial: ClassSchedule?,
    onDismiss: () -> Unit,
    onSave: (ClassSchedule) -> Unit,
    onDelete: (() -> Unit)?
) {
    var name by remember { mutableStateOf(initial?.subjectName ?: "") }
    var room by remember { mutableStateOf(initial?.room ?: "") }
    var start by remember { mutableIntStateOf(initial?.startMinutes ?: 8 * 60) }
    var end by remember { mutableIntStateOf(initial?.endMinutes ?: (9 * 60 + 30)) }
    var days by remember { mutableIntStateOf(initial?.days ?: ClassSchedule.WEEKDAYS) }
    var color by remember { mutableIntStateOf(initial?.colorIndex ?: 0) }
    var nameError by remember { mutableStateOf(false) }
    var picking by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    val timeError = end <= start
    val daysError = days == 0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = NC.bg,
        dragHandle = { BottomSheetDefaults.DragHandle(color = NC.line) }
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (initial == null) "New class" else "Edit class", fontSize = 22.sp, letterSpacing = (-0.4).sp, fontWeight = FontWeight.Bold, color = NC.ink, modifier = Modifier.weight(1f))
                if (onDelete != null) {
                    IconSquareButton(Icons.Rounded.DeleteOutline, "Delete class", bg = NC.pink, tint = NC.pinkInk) { confirmDelete = true }
                }
            }
            Spacer(Modifier.height(14.dp))
            FieldBox(
                value = name,
                onValueChange = { name = it; nameError = false },
                placeholder = "Subject (e.g. Data Structures)",
                big = true,
                isError = nameError,
                capitalization = KeyboardCapitalization.Words
            )
            if (nameError) Text("Give your class a name", color = NC.pinkInk, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, start = 6.dp))
            Spacer(Modifier.height(8.dp))
            FieldBox(value = room, onValueChange = { room = it }, placeholder = "Room (e.g. Rm 402)", leading = Icons.Rounded.Place, imeAction = ImeAction.Done)

            FieldLabel("Time")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                SelectBox(formatMinutesOfDay(start), Icons.Rounded.Schedule, Modifier.weight(1f)) { picking = "start" }
                Text("to", color = NC.muted)
                SelectBox(formatMinutesOfDay(end), Icons.Rounded.Schedule, Modifier.weight(1f)) { picking = "end" }
            }
            if (timeError) Text("End time must be after the start time", color = NC.pinkInk, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, start = 6.dp))

            FieldLabel("Days")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                WeekOrder.forEach { d ->
                    val on = days and dayBit(d) != 0
                    val bg by animateColorAsState(if (on) NC.blue else NC.surface, label = "day")
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(bg)
                            .clickable { days = days xor dayBit(d) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            d.getDisplayName(JTextStyle.NARROW, Locale.US),
                            color = if (on) NC.onBlue else NC.muted,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            if (daysError) Text("Pick at least one day", color = NC.pinkInk, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, start = 6.dp))

            FieldLabel("Color")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                (0 until 6).forEach { i ->
                    val sw = classSwatch(i)
                    Box(
                        Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(sw.bg)
                            .border(2.5.dp, if (color == i) sw.ink else Color.Transparent, RoundedCornerShape(14.dp))
                            .clickable { color = i },
                        contentAlignment = Alignment.Center
                    ) { Icon(sw.icon, contentDescription = null, tint = sw.ink, modifier = Modifier.size(20.dp)) }
                }
            }

            Spacer(Modifier.height(20.dp))
            PrimaryButton(
                if (initial == null) "Add class" else "Save changes",
                enabled = !timeError && !daysError,
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                if (name.isBlank()) {
                    nameError = true
                } else {
                    onSave(
                        ClassSchedule(
                            id = initial?.id ?: 0,
                            subjectName = name.trim(),
                            room = room.trim(),
                            startMinutes = start,
                            endMinutes = end,
                            days = days,
                            colorIndex = color
                        )
                    )
                }
            }
        }
    }

    picking?.let { which ->
        TimePickDialog(
            initialMinutes = if (which == "start") start else end,
            onDismiss = { picking = null },
            onConfirm = { minutes ->
                if (which == "start") {
                    val length = (end - start).coerceAtLeast(30)
                    start = minutes
                    if (end <= start) end = (start + length).coerceAtMost(23 * 60 + 59)
                } else {
                    end = minutes
                }
                picking = null
            }
        )
    }

    if (confirmDelete && onDelete != null) {
        ConfirmDialog(
            title = "Delete this class?",
            text = "“${initial?.subjectName}” will be removed from your schedule.",
            confirm = "Delete",
            destructive = true,
            onConfirm = { confirmDelete = false; onDelete() },
            onDismiss = { confirmDelete = false }
        )
    }
}

// ---------------------------------------------------------------------------
// FOCUS TIMER
// ---------------------------------------------------------------------------

enum class FocusMode(val label: String, val minutes: Int) {
    FOCUS("Focus", 25),
    SHORT("Short break", 5),
    LONG("Long break", 15)
}

data class FocusState(
    val mode: FocusMode = FocusMode.FOCUS,
    val totalSec: Int = FocusMode.FOCUS.minutes * 60,
    val remainingSec: Int = FocusMode.FOCUS.minutes * 60,
    val running: Boolean = false,
    val sessionsDone: Int = 0,
    val taskId: Int? = null,
    val todayMinutes: Int = 0
) {
    val started: Boolean get() = running || remainingSec < totalSec
}

fun formatClock(seconds: Int): String = "%02d:%02d".format(seconds / 60, seconds % 60)

class FocusViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("nudge_prefs", Context.MODE_PRIVATE)
    private val db = AppDatabase.getDatabase(application)
    private val _state = MutableStateFlow(FocusState(todayMinutes = loadTodayMinutes()))
    val state: StateFlow<FocusState> = _state.asStateFlow()
    private var endAt = 0L
    private var ticker: Job? = null

    private fun loadTodayMinutes(): Int {
        val today = LocalDate.now().toEpochDay()
        return if (prefs.getLong("focus_day", -1L) == today) prefs.getInt("focus_today", 0) else 0
    }

    private fun addTodayMinutes(minutes: Int): Int {
        val total = loadTodayMinutes() + minutes
        prefs.edit().putLong("focus_day", LocalDate.now().toEpochDay()).putInt("focus_today", total).apply()
        return total
    }

    fun attachTask(taskId: Int?) {
        val s = _state.value
        if (!s.started) _state.value = s.copy(taskId = taskId?.takeIf { it > 0 }, todayMinutes = loadTodayMinutes())
    }

    fun selectMode(mode: FocusMode) {
        stopTicker()
        _state.value = _state.value.copy(mode = mode, totalSec = mode.minutes * 60, remainingSec = mode.minutes * 60, running = false)
    }

    fun toggle() = if (_state.value.running) pause() else start()

    private fun start() {
        val s = _state.value
        endAt = SystemClock.elapsedRealtime() + s.remainingSec * 1000L
        _state.value = s.copy(running = true)
        ticker?.cancel()
        ticker = viewModelScope.launch {
            while (isActive) {
                val left = ((endAt - SystemClock.elapsedRealtime() + 999) / 1000).toInt()
                if (left <= 0) {
                    complete()
                    break
                }
                if (left != _state.value.remainingSec) _state.value = _state.value.copy(remainingSec = left)
                delay(250)
            }
        }
    }

    private fun pause() {
        stopTicker()
        val left = ((endAt - SystemClock.elapsedRealtime() + 999) / 1000).toInt().coerceAtLeast(0)
        _state.value = _state.value.copy(running = false, remainingSec = left)
    }

    fun resetTimer() {
        stopTicker()
        val s = _state.value
        _state.value = s.copy(running = false, remainingSec = s.totalSec)
    }

    fun skip() {
        stopTicker()
        advance()
    }

    fun reset() {
        stopTicker()
        prefs.edit().remove("focus_day").remove("focus_today").apply()
        _state.value = FocusState()
    }

    private fun stopTicker() {
        ticker?.cancel()
        ticker = null
    }

    private fun complete() {
        val s = _state.value
        val app = getApplication<Application>()
        if (s.mode == FocusMode.FOCUS) {
            val minutes = s.mode.minutes
            viewModelScope.launch { recordFocus(db, s.taskId, minutes.toLong()) }
            val today = addTodayMinutes(minutes)
            _state.value = s.copy(sessionsDone = s.sessionsDone + 1, todayMinutes = today, remainingSec = 0, running = false)
            NotificationHelper.showFocusDone(app, "Focus session complete", "Nice work. Take a short break, you earned it.")
        } else {
            _state.value = s.copy(remainingSec = 0, running = false)
            NotificationHelper.showFocusDone(app, "Break's over", "Ready for another focus session?")
        }
        vibrate(app)
        advance()
    }

    private fun advance() {
        val s = _state.value
        val next = if (s.mode == FocusMode.FOCUS) {
            if (s.sessionsDone > 0 && s.sessionsDone % 4 == 0) FocusMode.LONG else FocusMode.SHORT
        } else {
            FocusMode.FOCUS
        }
        _state.value = s.copy(mode = next, totalSec = next.minutes * 60, remainingSec = next.minutes * 60, running = false)
    }

    @Suppress("DEPRECATION")
    private fun vibrate(context: Context) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(android.os.VibratorManager::class.java)?.defaultVibrator
        } else {
            context.getSystemService(Vibrator::class.java)
        } ?: return
        val pattern = longArrayOf(0, 220, 120, 220)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } else {
            vibrator.vibrate(pattern, -1)
        }
    }

    override fun onCleared() {
        stopTicker()
    }
}

@Composable
private fun AmbientBlobs(accent: Color, active: Boolean) {
    val drift = rememberInfiniteTransition(label = "ambient")
    val t by drift.animateFloat(0f, 1f, infiniteRepeatable(tween(18_000, easing = LinearEasing)), label = "drift")
    val strength by animateFloatAsState(if (active) 1f else 0.55f, tween(800), label = "ambientStrength")
    Canvas(Modifier.fillMaxSize()) {
        val angle = t * 2f * Math.PI.toFloat()
        val blobs = listOf(
            Triple(0.2f + 0.12f * cos(angle), 0.18f + 0.06f * sin(angle), 0.55f),
            Triple(0.85f + 0.08f * sin(angle * 2), 0.5f + 0.1f * cos(angle), 0.45f),
            Triple(0.35f + 0.1f * sin(angle), 0.88f + 0.05f * cos(angle * 2), 0.6f)
        )
        blobs.forEachIndexed { i, (x, y, r) ->
            val center = Offset(x * size.width, y * size.height)
            val radius = r * size.width
            val color = if (i == 1) Color(0xFF5C78FF) else accent
            drawCircle(
                Brush.radialGradient(listOf(color.copy(alpha = 0.22f * strength), Color.Transparent), center = center, radius = radius),
                radius = radius,
                center = center
            )
        }
    }
}

@Composable
fun FocusScreen(viewModel: FocusViewModel, routeTaskId: Int, tasks: List<Task>, onClose: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var confirmExit by remember { mutableStateOf(false) }
    var picking by remember { mutableStateOf(false) }
    val view = LocalView.current
    val task = tasks.firstOrNull { it.id == state.taskId }
    val pickable = tasks.filter { !it.isCompleted }.sortedWith(compareBy(nullsLast()) { it.dueAt }).take(8)

    LaunchedEffect(routeTaskId) { if (routeTaskId > 0) viewModel.attachTask(routeTaskId) }
    DisposableEffect(state.running) {
        view.keepScreenOn = state.running
        onDispose { view.keepScreenOn = false }
    }
    SystemBarIcons(lightIcons = true)
    BackHandler { if (state.started) confirmExit = true else onClose() }

    val bg = NC.focusBg
    val accent = when (state.mode) {
        FocusMode.FOCUS -> Color(0xFFB9A8FF)
        FocusMode.SHORT -> Color(0xFF7FE0BE)
        FocusMode.LONG -> Color(0xFFFFD84D)
    }
    val accentAnimated by animateColorAsState(accent, tween(500), label = "accent")
    val progress = if (state.totalSec == 0) 0f else state.remainingSec.toFloat() / state.totalSec
    val ringProgress by animateFloatAsState(progress, tween(400, easing = LinearEasing), label = "focusRing")
    val pulse = rememberInfiniteTransition(label = "pulse")
    val glow by pulse.animateFloat(0.10f, 0.22f, infiniteRepeatable(tween(1600), RepeatMode.Reverse), label = "glow")
    val onBreak = state.mode != FocusMode.FOCUS
    var inhale by remember { mutableStateOf(true) }
    LaunchedEffect(state.running, onBreak) {
        while (state.running && onBreak) {
            inhale = !inhale
            delay(4000)
        }
    }
    val breathScale by animateFloatAsState(
        if (state.running && onBreak) (if (inhale) 1.05f else 0.95f) else 1f,
        tween(3800, easing = FastOutSlowInEasing),
        label = "breath"
    )

    Box(Modifier.fillMaxSize().background(bg)) {
        AmbientBlobs(accentAnimated, active = state.running)
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 22.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconSquareButton(Icons.Rounded.Close, "Close", bg = Color.White.copy(alpha = 0.1f), tint = Color.White) {
                    if (state.started) confirmExit = true else onClose()
                }
                Text("Focus mode", color = Color.White, fontSize = 17.sp, letterSpacing = (-0.4).sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                Spacer(Modifier.size(42.dp))
            }
            Spacer(Modifier.height(18.dp))
            Row(
                Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.1f))
                    .padding(4.dp)
            ) {
                FocusMode.values().forEach { mode ->
                    val selected = state.mode == mode
                    Text(
                        "${mode.label} ${mode.minutes}",
                        color = if (selected) bg else Color.White.copy(alpha = if (state.running) 0.4f else 0.85f),
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) Color.White else Color.Transparent)
                            .clickable(enabled = !state.running) { viewModel.selectMode(mode) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Box(Modifier.size(260.dp).scale(breathScale), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = 14.dp.toPx()
                    drawCircle(accentAnimated.copy(alpha = if (state.running) glow else 0.08f), radius = size.minDimension / 2)
                    val inset = stroke / 2 + 10.dp.toPx()
                    val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                    drawArc(Color.White.copy(alpha = 0.12f), 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
                    drawArc(accentAnimated, -90f, 360f * ringProgress, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(formatClock(state.remainingSec), color = Color.White, fontSize = 54.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text(
                        when {
                            state.running && state.mode == FocusMode.FOCUS -> "stay with it"
                            state.running -> if (inhale) "breathe in…" else "breathe out…"
                            state.started -> "paused"
                            state.mode == FocusMode.FOCUS -> "ready when you are"
                            else -> "time for a break"
                        },
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 14.sp
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            Box {
                Column(
                    Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable(enabled = !state.started) { picking = true }
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(task?.title ?: "Free focus", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        when {
                            task != null -> task.subject.ifBlank { task.category } + if (!state.started) "  ·  tap to change" else ""
                            !state.started -> "Tap to pick a task"
                            else -> "No task linked"
                        },
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 12.sp
                    )
                }
                DropdownMenu(expanded = picking, onDismissRequest = { picking = false }, containerColor = NC.surface, shape = RoundedCornerShape(16.dp)) {
                    DropdownMenuItem(text = { Text("Free focus", color = NC.ink) }, leadingIcon = { Icon(Icons.Rounded.AllInclusive, null, tint = NC.blue) }, onClick = { viewModel.attachTask(null); picking = false })
                    pickable.forEach { t ->
                        DropdownMenuItem(
                            text = { Text(t.title, color = NC.ink, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = { Icon(categoryStyle(t.category).icon, null, tint = categoryStyle(t.category).ink) },
                            trailingIcon = { if (t.id == state.taskId) Icon(Icons.Rounded.Check, null, tint = NC.blue) },
                            onClick = { viewModel.attachTask(t.id); picking = false }
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            val filled = if (state.sessionsDone > 0 && state.sessionsDone % 4 == 0) 4 else state.sessionsDone % 4
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(4) { i ->
                    Box(
                        Modifier
                            .size(width = 30.dp, height = 7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (i < filled) Color(0xFFB9A8FF) else Color.White.copy(alpha = 0.18f))
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Session ${(state.sessionsDone % 4) + 1} of 4 · ${state.todayMinutes} min focused today",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 12.sp
            )
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(22.dp), verticalAlignment = Alignment.CenterVertically) {
                IconSquareButton(Icons.Rounded.Refresh, "Reset timer", bg = Color.White.copy(alpha = 0.12f), tint = Color.White, modifier = Modifier.size(54.dp)) {
                    viewModel.resetTimer()
                }
                Box(
                    Modifier
                        .size(82.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(NC.yellow)
                        .bounceClick { viewModel.toggle() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (state.running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (state.running) "Pause" else "Start",
                        tint = LightNudge.ink,
                        modifier = Modifier.size(38.dp)
                    )
                }
                IconSquareButton(Icons.Rounded.SkipNext, "Skip to next", bg = Color.White.copy(alpha = 0.12f), tint = Color.White, modifier = Modifier.size(54.dp)) {
                    viewModel.skip()
                }
            }
            Spacer(Modifier.height(18.dp))
        }
    }

    if (confirmExit) {
        ConfirmDialog(
            title = "End this session?",
            text = "The timer will stop and this session won't count toward your focus time.",
            confirm = "End session",
            dismiss = "Keep going",
            destructive = true,
            onConfirm = {
                confirmExit = false
                viewModel.resetTimer()
                onClose()
            },
            onDismiss = { confirmExit = false }
        )
    }
}

// ---------------------------------------------------------------------------
// STUDY AI
// ---------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyAIScreen(profile: Profile, viewModel: AIViewModel, tasks: List<TaskWithSubtasks>) {
    val chat by viewModel.chatHistory.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val mode by viewModel.mode.collectAsStateWithLifecycle()
    var input by rememberSaveable { mutableStateOf("") }
    var confirmClear by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val keyboard = LocalSoftwareKeyboardController.current
    val imeVisible = WindowInsets.isImeVisible

    val pendingTasks = tasks.filter { !it.task.isCompleted }.map { it.task }
    val quickActions = listOf(
        QuickActionItem(Icons.Rounded.EventNote, "Plan my week", "A day-by-day plan from your tasks") { viewModel.planMyWeek(pendingTasks) },
        QuickActionItem(Icons.Rounded.Quiz, "Quiz me", "Practice questions with a score") { viewModel.startQuiz() },
        QuickActionItem(Icons.Rounded.Summarize, "Summarize notes", "Paste notes, get key points") { viewModel.startNotes() },
        QuickActionItem(Icons.Rounded.Lightbulb, "Explain simply", "Any topic, in plain words") { input = "Explain like I'm new to: " }
    )

    fun send() {
        if (input.isBlank() || isLoading) return
        viewModel.sendMessage(input)
        input = ""
        keyboard?.hide()
    }

    LaunchedEffect(chat.size, isLoading, error) {
        val count = listState.layoutInfo.totalItemsCount
        if (count > 0) listState.animateScrollToItem(count - 1)
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(46.dp).clip(RoundedCornerShape(16.dp)).background(NC.blue),
                contentAlignment = Alignment.Center
            ) {
                NudgeMark(tint = Color.White, size = 26.dp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Nudgy", fontWeight = FontWeight.Bold, fontSize = 19.sp, letterSpacing = (-0.4).sp, color = NC.ink)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(if (viewModel.hasKey) NC.mintInk else NC.muted))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        when {
                            isLoading -> "typing…"
                            !viewModel.hasKey -> "Needs an API key"
                            else -> "AI study buddy · online"
                        },
                        color = if (viewModel.hasKey) NC.mintInk else NC.muted,
                        fontSize = 12.sp
                    )
                }
            }
            if (chat.isNotEmpty()) {
                IconSquareButton(Icons.Rounded.DeleteSweep, "Clear chat") { confirmClear = true }
            }
        }

        AnimatedVisibility(mode != ChatMode.NORMAL) {
            Row(
                Modifier
                    .padding(horizontal = 18.dp, vertical = 4.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NC.lavender)
                    .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (mode == ChatMode.QUIZ) "Quiz mode is on" else "Notes mode: paste your notes",
                    color = NC.lavenderInk,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { viewModel.endMode() }) { Text("End", color = NC.lavenderInk) }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                ChatBubble(ChatMessage("Hi ${profile.name}! I'm Nudgy, your AI study buddy. Ask me anything, or try one of these:", false))
            }
            if (chat.isEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        quickActions.chunked(2).forEachIndexed { row, pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                pair.forEachIndexed { col, qa ->
                                    val index = row * 2 + col
                                    val (bg, ink) = listOf(NC.lavender to NC.lavenderInk, NC.mint to NC.mintInk, NC.butter to NC.butterInk, NC.peach to NC.peachInk)[index]
                                    QuickActionCard(
                                        icon = qa.icon,
                                        title = qa.title,
                                        hint = qa.hint,
                                        color = bg,
                                        ink = ink,
                                        enabled = !isLoading,
                                        modifier = Modifier.weight(1f).staggerIn(index),
                                        onClick = qa.action
                                    )
                                }
                            }
                        }
                    }
                }
            }
            items(chat, key = { it.id }) { message -> ChatBubble(message) }
            if (isLoading) {
                item { TypingBubble() }
            }
            error?.let { e ->
                item {
                    Column(
                        Modifier
                            .fillMaxWidth(0.9f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(NC.pink)
                            .padding(14.dp)
                    ) {
                        Text(e, color = NC.pinkInk, fontSize = 14.sp)
                        if (viewModel.hasKey) {
                            Spacer(Modifier.height(8.dp))
                            Row {
                                Pill("Retry", NC.pinkInk, NC.pink, modifier = Modifier.clickable { viewModel.retry() })
                                Spacer(Modifier.width(8.dp))
                                Pill("Dismiss", NC.surface, NC.pinkInk, modifier = Modifier.clickable { viewModel.dismissError() })
                            }
                        }
                    }
                }
            }
        }

        if (chat.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                items(quickActions) { qa -> QuickAction(qa.icon, qa.title, enabled = !isLoading, onClick = qa.action) }
            }
        }

        Row(
            Modifier
                .then(if (imeVisible) Modifier.padding(bottom = 8.dp) else Modifier.navigationBarsPadding().padding(bottom = 90.dp))
                .padding(horizontal = 14.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(NC.surface)
                .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = input,
                onValueChange = { input = it },
                maxLines = 5,
                textStyle = TextStyle(fontFamily = Fredoka, fontSize = 15.sp, color = NC.ink),
                cursorBrush = Brush.verticalGradient(listOf(NC.blue, NC.blue)),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { send() }),
                modifier = Modifier.weight(1f).padding(vertical = 8.dp),
                decorationBox = { inner ->
                    Box {
                        if (input.isEmpty()) {
                            Text(
                                when (mode) {
                                    ChatMode.QUIZ -> "Type a topic or your answer…"
                                    ChatMode.NOTES -> "Paste your notes here…"
                                    ChatMode.NORMAL -> "Ask a study question…"
                                },
                                color = NC.muted,
                                fontSize = 15.sp
                            )
                        }
                        inner()
                    }
                }
            )
            val canSend = input.isNotBlank() && !isLoading
            val sendBg by animateColorAsState(if (canSend) NC.blue else NC.surfaceAlt, label = "send")
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(sendBg)
                    .clickable(enabled = canSend) { send() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = if (canSend) NC.onBlue else NC.muted, modifier = Modifier.size(20.dp))
            }
        }
    }

    if (confirmClear) {
        ConfirmDialog(
            title = "Clear this chat?",
            text = "All messages with Nudgy will be deleted.",
            confirm = "Clear",
            destructive = true,
            onConfirm = { confirmClear = false; viewModel.clearChat() },
            onDismiss = { confirmClear = false }
        )
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    title: String,
    hint: String,
    color: Color,
    ink: Color,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color)
            .clickable(enabled = enabled) { onClick() }
            .padding(14.dp)
    ) {
        IconBadge(icon, NC.surface.copy(alpha = 0.7f), ink, size = 36.dp, iconSize = 20.dp)
        Spacer(Modifier.height(10.dp))
        Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = NC.ink)
        Text(hint, fontSize = 12.sp, color = NC.muted, lineHeight = 15.sp)
    }
}

data class QuickActionItem(val icon: ImageVector, val title: String, val hint: String, val action: () -> Unit)

@Composable
private fun QuickAction(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(NC.lavender)
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = NC.lavenderInk, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, color = NC.lavenderInk, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatBubble(message: ChatMessage) {
    val context = LocalContext.current
    val isUser = message.isUser
    val shape = if (isUser) {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 6.dp)
    } else {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 20.dp)
    }
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isUser) {
            Box(
                Modifier.size(28.dp).clip(RoundedCornerShape(10.dp)).background(NC.blue),
                contentAlignment = Alignment.Center
            ) { NudgeMark(tint = Color.White, size = 16.dp) }
            Spacer(Modifier.width(8.dp))
        }
        Box(
            Modifier
                .widthIn(max = 290.dp)
                .clip(shape)
                .background(if (isUser) NC.blue else NC.surface)
                .combinedClickable(
                    onClick = {},
                    onLongClick = {
                        val clipboard = context.getSystemService(ClipboardManager::class.java)
                        clipboard?.setPrimaryClip(ClipData.newPlainText("Nudge", message.text))
                        Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                    }
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            if (isUser) {
                Text(message.text, color = NC.onBlue, fontSize = 15.sp)
            } else {
                Markdown(content = message.text, colors = markdownColor(text = NC.ink))
            }
        }
    }
}

@Composable
private fun TypingBubble() {
    val transition = rememberInfiniteTransition(label = "typing")
    Row(verticalAlignment = Alignment.Bottom) {
        Box(
            Modifier.size(28.dp).clip(RoundedCornerShape(10.dp)).background(NC.blue),
            contentAlignment = Alignment.Center
        ) { NudgeMark(tint = Color.White, size = 16.dp) }
        Spacer(Modifier.width(8.dp))
        Row(
            Modifier
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 20.dp))
                .background(NC.surface)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(3) { i ->
                val offset by transition.animateFloat(
                    initialValue = 0f,
                    targetValue = -6f,
                    animationSpec = infiniteRepeatable(tween(420, delayMillis = i * 140, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                    label = "dot$i"
                )
                Box(
                    Modifier
                        .offset(y = offset.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(NC.muted)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// WEATHER
// ---------------------------------------------------------------------------

private val hourFmt = DateTimeFormatter.ofPattern("h a", Locale.US)

@Composable
fun WeatherScreen(
    weather: WeatherUiState,
    classes: List<ClassSchedule>,
    onBack: () -> Unit,
    onRefresh: () -> Unit
) {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = bottom)
    ) {
        item {
            ScreenTitle("Weather", onBack = onBack) {
                if (weather.isLoading) {
                    CircularProgressIndicator(color = NC.blue, strokeWidth = 2.5.dp, modifier = Modifier.size(24.dp).padding(2.dp))
                } else if (!weather.missingKey) {
                    IconSquareButton(Icons.Rounded.Refresh, "Refresh", onClick = onRefresh)
                }
            }
        }
        when {
            weather.missingKey -> item {
                Spacer(Modifier.height(16.dp))
                EmptyState(
                    Icons.Rounded.Key,
                    "Weather needs an API key",
                    "Add OPENWEATHER_API_KEY to local.properties and rebuild the app. You can get a free key at openweathermap.org."
                )
            }
            !weather.hasData && weather.error != null -> item {
                Spacer(Modifier.height(16.dp))
                EmptyState(Icons.Rounded.CloudOff, "Can't load the weather", weather.error, action = "Try again", onAction = onRefresh)
            }
            !weather.hasData -> item {
                Box(Modifier.fillMaxWidth().height(260.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = NC.blue)
                        Spacer(Modifier.height(12.dp))
                        Text("Checking the sky…", color = NC.muted)
                    }
                }
            }
            else -> {
                item {
                    Box(
                        Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(28.dp))
                            .background(Brush.linearGradient(listOf(NC.butter, NC.peach)))
                            .padding(20.dp)
                    ) {
                        Icon(weatherIcon(weather.icon), contentDescription = weather.condition, tint = NC.butterInk, modifier = Modifier.align(Alignment.TopEnd).size(84.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Place, contentDescription = null, tint = NC.butterInk, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(weather.city, color = NC.butterInk, fontSize = 14.sp)
                            }
                            Spacer(Modifier.height(18.dp))
                            Text("${weather.temp}°", color = NC.ink, fontSize = 68.sp, letterSpacing = (-0.4).sp, fontWeight = FontWeight.Bold, lineHeight = 70.sp)
                            Text("${weather.condition} · Feels like ${weather.feelsLike}°", color = NC.peachInk, fontSize = 14.sp)
                        }
                    }
                }
                if (weather.error != null) {
                    item {
                        Text(
                            "Showing the last update. ${weather.error}",
                            color = NC.pinkInk,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
                item {
                    val hit = rainDuringClass(weather.hourly, classes, today, zone)
                    val rain = weather.nextRain
                    val (alertIcon, title, body) = when {
                        hit != null -> Triple(
                            Icons.Rounded.Umbrella,
                            "Rain likely around ${hit.first.time.toZoned(zone).format(hourFmt)}",
                            "You have ${hit.second.subjectName} at ${formatMinutesOfDay(hit.second.startMinutes)}. Bring an umbrella!"
                        )
                        rain != null -> Triple(
                            Icons.Rounded.WaterDrop,
                            "Rain expected around ${rain.time.toZoned(zone).format(hourFmt)}",
                            "${rain.pop}% chance. None of today's classes are affected."
                        )
                        else -> Triple(Icons.Rounded.WbSunny, "No rain expected soon", "Looks like a good day to walk to class.")
                    }
                    Row(
                        Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (hit != null) NC.blueSoft else NC.surface)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconBadge(alertIcon, if (hit != null) NC.surface else NC.blueSoft, NC.blue)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(title, fontWeight = FontWeight.SemiBold, color = NC.ink, fontSize = 15.sp)
                            Text(body, color = NC.muted, fontSize = 13.sp)
                        }
                    }
                }
                item {
                    Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        WeatherStat(Icons.Rounded.WaterDrop, "${weather.humidity}%", "Humidity", Modifier.weight(1f))
                        WeatherStat(Icons.Rounded.Air, "${weather.windKmh} km/h", "Wind", Modifier.weight(1f))
                        WeatherStat(Icons.Rounded.Thermostat, "${weather.feelsLike}°", "Feels like", Modifier.weight(1f))
                    }
                }
                if (weather.hourly.isNotEmpty()) {
                    item { SectionHeader("Next hours") }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(weather.hourly) { slot ->
                                val first = slot == weather.hourly.first()
                                Column(
                                    Modifier
                                        .width(70.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(if (first) NC.blue else NC.surface)
                                        .padding(vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    val fg = if (first) NC.onBlue else NC.ink
                                    Text(if (first) "Now" else slot.time.toZoned(zone).format(hourFmt), color = fg.copy(alpha = 0.8f), fontSize = 12.sp)
                                    Icon(weatherIcon(slot.icon), contentDescription = null, tint = fg, modifier = Modifier.padding(vertical = 6.dp).size(22.dp))
                                    Text("${slot.temp}°", color = fg, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                    Text(if (slot.pop >= 20) "${slot.pop}% rain" else " ", color = fg.copy(alpha = 0.75f), fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
                if (weather.daily.isNotEmpty()) {
                    item { SectionHeader("Next ${weather.daily.size} days") }
                    item {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(NC.surface)
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            weather.daily.forEachIndexed { i, day ->
                                if (i > 0) HorizontalDivider(color = NC.line)
                                DayRow(day, today)
                            }
                        }
                    }
                }
                weather.updatedAt?.let { updated ->
                    item {
                        Text(
                            "Updated ${formatTime(updated, zone)} · OpenWeather",
                            color = NC.muted,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherStat(icon: ImageVector, value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(NC.surface)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = NC.blue, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(4.dp))
        Text(value, fontWeight = FontWeight.SemiBold, color = NC.ink, fontSize = 15.sp)
        Text(label, color = NC.muted, fontSize = 11.sp)
    }
}

@Composable
private fun DayRow(day: DaySlot, today: LocalDate) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            if (day.date == today) "Today" else day.date.dayOfWeek.getDisplayName(JTextStyle.SHORT, Locale.US),
            color = NC.ink,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            modifier = Modifier.width(60.dp)
        )
        Icon(weatherIcon(day.icon), contentDescription = null, tint = NC.blue, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(if (day.pop >= 20) "${day.pop}%" else "", color = NC.blue, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text("${day.max}°", color = NC.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Text("  /  ${day.min}°", color = NC.muted, fontSize = 14.sp)
    }
}

// ---------------------------------------------------------------------------
// ME / SETTINGS
// ---------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeScreen(
    profile: Profile,
    stats: UserStats,
    tasks: List<TaskWithSubtasks>,
    onProfileSaved: () -> Unit,
    onRemindersChanged: (Boolean) -> Unit,
    onReplayTour: () -> Unit,
    onReset: () -> Unit
) {
    val context = LocalContext.current
    var editing by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    var notificationsAllowed by remember { mutableStateOf(NotificationHelper.canNotify(context)) }
    var alarmScreenAllowed by remember { mutableStateOf(NotificationHelper.canShowAlarmScreen(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        notificationsAllowed = NotificationHelper.canNotify(context)
        alarmScreenAllowed = NotificationHelper.canShowAlarmScreen(context)
    }
    val earned = earnedBadges(stats, tasks.map { it.task })
    val level = 1 + stats.totalTasksCompleted / 10
    val bottom = BarSpace

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = bottom)
    ) {
        item { ScreenTitle("Me") }
        item {
            Row(
                Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(NC.blue)
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Avatar(profile.name, size = 60.dp, bg = Color.White, fg = LightNudge.blue)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(profile.name, color = NC.onBlue, fontSize = 22.sp, letterSpacing = (-0.4).sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Place, contentDescription = null, tint = NC.onBlue.copy(alpha = 0.85f), modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("${profile.city} · Level $level learner", color = NC.onBlue.copy(alpha = 0.85f), fontSize = 13.sp)
                    }
                }
                NudgeMark(tint = Color.White.copy(alpha = 0.35f), size = 40.dp)
            }
        }
        item {
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileStat(stats.totalTasksCompleted.toString(), "tasks done", Modifier.weight(1f))
                ProfileStat("%.1fh".format(Locale.US, stats.totalFocusMinutes / 60.0), "focused", Modifier.weight(1f))
                ProfileStat(stats.longestStreak.toString(), "best streak", Modifier.weight(1f))
            }
        }
        item { SectionHeader("Badges", count = earned.size) }
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                maxItemsInEachRow = 3
            ) {
                Badge.values().forEachIndexed { i, badge ->
                    val got = badge in earned
                    val bg = when (i % 5) {
                        0 -> NC.mint
                        1 -> NC.peach
                        2 -> NC.lavender
                        3 -> NC.butter
                        else -> NC.blueSoft
                    }
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (got) bg else NC.surfaceAlt)
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            if (got) badgeIcon(badge) else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (got) NC.ink else NC.muted.copy(alpha = 0.7f),
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(badge.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (got) NC.ink else NC.muted, textAlign = TextAlign.Center)
                        Text(badge.hint, fontSize = 10.sp, color = NC.muted, textAlign = TextAlign.Center, lineHeight = 12.sp)
                    }
                }
            }
        }
        item { SectionHeader("Settings") }
        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(NC.surface)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Column(Modifier.padding(vertical = 10.dp)) {
                    SettingLabel(Icons.Rounded.DarkMode, "Appearance")
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(NC.surfaceAlt)
                            .padding(4.dp)
                    ) {
                        ThemeMode.values().forEach { mode ->
                            val selected = profile.themeMode == mode
                            Text(
                                mode.label,
                                textAlign = TextAlign.Center,
                                color = if (selected) NC.onBlue else NC.muted,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 14.sp,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(if (selected) NC.blue else Color.Transparent)
                                    .clickable { profile.updateTheme(mode) }
                                    .padding(vertical = 8.dp)
                            )
                        }
                    }
                }
                HorizontalDivider(color = NC.line)
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        SettingLabel(Icons.Rounded.NotificationsActive, "Reminders & alarms")
                        Text("Notify me before tasks are due and ring their alarms", color = NC.muted, fontSize = 12.sp)
                    }
                    Switch(
                        checked = profile.remindersEnabled,
                        onCheckedChange = onRemindersChanged,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = NC.blue,
                            uncheckedThumbColor = NC.muted,
                            uncheckedTrackColor = NC.surfaceAlt,
                            uncheckedBorderColor = NC.line
                        )
                    )
                }
                HorizontalDivider(color = NC.line)
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        SettingLabel(Icons.Rounded.Campaign, "Notifications")
                        Text(
                            if (notificationsAllowed) "Allowed on this phone" else "Blocked. Reminders can't show up",
                            color = if (notificationsAllowed) NC.mintInk else NC.pinkInk,
                            fontSize = 12.sp
                        )
                    }
                    if (notificationsAllowed) {
                        Pill(
                            "Send test",
                            NC.blueSoft,
                            NC.blue,
                            modifier = Modifier.clickable {
                                NotificationHelper.sendTest(context)
                                Toast.makeText(context, "Test notification sent. Check your status bar!", Toast.LENGTH_SHORT).show()
                            }
                        )
                    } else {
                        Pill("Allow", NC.pinkInk, NC.pink, modifier = Modifier.clickable { openNotificationSettings(context) })
                    }
                }
                HorizontalDivider(color = NC.line)
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        SettingLabel(Icons.Rounded.Alarm, "Due alarms")
                        Text(
                            if (alarmScreenAllowed) "Rings over your lock screen" else "Only shows as a banner. Allow the full-screen alarm",
                            color = if (alarmScreenAllowed) NC.muted else NC.pinkInk,
                            fontSize = 12.sp
                        )
                    }
                    if (alarmScreenAllowed || Build.VERSION.SDK_INT < 34) {
                        Pill(
                            "Try it",
                            NC.blueSoft,
                            NC.blue,
                            modifier = Modifier.clickable {
                                if (notificationsAllowed) NotificationHelper.previewAlarm(context) else openNotificationSettings(context)
                            }
                        )
                    } else {
                        Pill("Allow", NC.pinkInk, NC.pink, modifier = Modifier.clickable { openFullScreenAlarmSettings(context) })
                    }
                }
                HorizontalDivider(color = NC.line)
                SettingsLink(Icons.Rounded.Widgets, "Add home screen widget") {
                    if (!NudgeWidget.requestPin(context)) {
                        Toast.makeText(context, "Long-press your home screen, tap Widgets, then find Nudge", Toast.LENGTH_LONG).show()
                    }
                }
                HorizontalDivider(color = NC.line)
                SettingsLink(Icons.Rounded.Explore, "Replay app tour") { onReplayTour() }
                HorizontalDivider(color = NC.line)
                SettingsLink(Icons.Rounded.Edit, "Edit name & city") { editing = true }
                HorizontalDivider(color = NC.line)
                SettingsLink(Icons.Rounded.DeleteForever, "Reset all data", color = NC.pinkInk) { confirmReset = true }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().padding(top = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                NudgeWordmark(tint = NC.muted.copy(alpha = 0.6f), height = 22.dp)
                Text("Version 1.0", color = NC.muted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }

    if (editing) {
        var name by remember { mutableStateOf(profile.name) }
        var city by remember { mutableStateOf(profile.city) }
        AlertDialog(
            onDismissRequest = { editing = false },
            containerColor = NC.bg,
            shape = RoundedCornerShape(26.dp),
            title = { Text("Edit profile", fontWeight = FontWeight.SemiBold, color = NC.ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FieldBox(name, { name = it.take(24) }, "Your name", leading = Icons.Rounded.Person, capitalization = KeyboardCapitalization.Words)
                    FieldBox(city, { city = it.take(40) }, "City", leading = Icons.Rounded.Place, capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done)
                }
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank() && city.isNotBlank(),
                    onClick = {
                        val cityChanged = !city.trim().equals(profile.city, ignoreCase = true)
                        profile.save(name, city)
                        editing = false
                        if (cityChanged) onProfileSaved()
                    }
                ) { Text("Save", color = NC.blue, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = { TextButton(onClick = { editing = false }) { Text("Cancel", color = NC.muted) } }
        )
    }

    if (confirmReset) {
        ConfirmDialog(
            title = "Reset all data?",
            text = "This deletes all tasks, classes, chat history, streaks and badges. Your name and city stay. This can't be undone.",
            confirm = "Reset",
            destructive = true,
            onConfirm = { confirmReset = false; onReset() },
            onDismiss = { confirmReset = false }
        )
    }
}

@Composable
private fun ProfileStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(NC.surface)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 22.sp, letterSpacing = (-0.4).sp, fontWeight = FontWeight.Bold, color = NC.ink)
        Text(label, fontSize = 12.sp, color = NC.muted)
    }
}

@Composable
private fun SettingsLink(icon: ImageVector, text: String, color: Color = NC.ink, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = if (color == NC.ink) NC.blue else color, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, color = color, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = NC.muted)
    }
}

@Composable
private fun SettingLabel(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = NC.blue, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, color = NC.ink, fontSize = 15.sp)
    }
}

// ---------------------------------------------------------------------------
// CELEBRATION
// ---------------------------------------------------------------------------

private data class Particle(val x: Float, val vx: Float, val vy: Float, val size: Float, val spin: Float, val color: Color)

@Composable
fun Confetti() {
    val colors = listOf(LightNudge.blue, LightNudge.yellow, Color(0xFFFF8A65), Color(0xFF7FE0BE), Color(0xFFB9A8FF), Color(0xFFFF6B9A))
    val particles = remember {
        List(90) {
            Particle(
                x = Random.nextFloat(),
                vx = (Random.nextFloat() - 0.5f) * 0.5f,
                vy = 0.25f + Random.nextFloat() * 0.55f,
                size = 6f + Random.nextFloat() * 8f,
                spin = (Random.nextFloat() - 0.5f) * 900f,
                color = colors.random()
            )
        }
    }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) { progress.animateTo(1f, tween(2200, easing = LinearEasing)) }
    if (progress.value >= 1f) return
    Canvas(Modifier.fillMaxSize()) {
        val t = progress.value
        val alpha = if (t > 0.75f) (1f - t) / 0.25f else 1f
        particles.forEach { p ->
            val x = (p.x + p.vx * t) * size.width
            val y = -40f + (p.vy * t + 0.9f * t * t) * size.height
            rotate(p.spin * t, Offset(x, y)) {
                drawRect(p.color.copy(alpha = alpha), topLeft = Offset(x - p.size / 2, y - p.size / 4), size = Size(p.size, p.size / 2))
            }
        }
    }
}
