package com.kaltgram

import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.glasmioColorScheme
import io.github.neoruaa.glasmio.core.glasmioTypography
import io.github.neoruaa.glasmio.glass.GlasmioBackdropHost
import io.github.neoruaa.glasmio.icons.GlasmioIconProvider
import io.github.neoruaa.glasmio.icons.GlasmioIconResolver
import io.github.neoruaa.glasmio.icons.SfSymbol
import io.github.neoruaa.glasmio.ui.GlasmioNavigationBar
import io.github.neoruaa.glasmio.ui.GlasmioTabItem
import java.io.File
import java.io.IOException
import kotlin.math.roundToInt

private val KaltBlack = Color(0xFF050505)
private val Panel = Color(0xFF151518)
private val Muted = Color(0xFF98989F)

private enum class KaltTab(val label: String, val symbol: SfSymbol) {
    Chats("Чаты", SfSymbol.Layers),
    Contacts("Контакты", SfSymbol.PersonFilled),
    Profile("Профиль", SfSymbol.House),
}

/**
 * Glasmio resolves these names through its icon-provider extension point.
 * The vectors are monochrome SF-style outlines, so the glass renderer tints them
 * normally instead of layering a second set of glyphs into its sampled backdrop.
 */
private object KaltSfIconResolver : GlasmioIconResolver {
    private val chats = ImageVector.Builder("KaltChats", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(5.1f, 5.2f)
            curveTo(3.9f, 5.2f, 3f, 6.1f, 3f, 7.3f)
            verticalLineTo(14f)
            curveTo(3f, 15.2f, 3.9f, 16.1f, 5.1f, 16.1f)
            horizontalLineTo(7f)
            verticalLineTo(19.2f)
            lineTo(10.2f, 16.1f)
            horizontalLineTo(13.9f)
            curveTo(15.1f, 16.1f, 16f, 15.2f, 16f, 14f)
            verticalLineTo(7.3f)
            curveTo(16f, 6.1f, 15.1f, 5.2f, 13.9f, 5.2f)
            close()
            moveTo(10.1f, 8.3f)
            horizontalLineTo(12.8f)
            moveTo(6.2f, 9.2f)
            horizontalLineTo(12.8f)
            moveTo(6.2f, 12.1f)
            horizontalLineTo(11.1f)
            moveTo(10.1f, 8.3f)
            curveTo(10.1f, 7.1f, 11f, 6.2f, 12.2f, 6.2f)
            horizontalLineTo(18.9f)
            curveTo(20.1f, 6.2f, 21f, 7.1f, 21f, 8.3f)
            verticalLineTo(14.8f)
            curveTo(21f, 16f, 20.1f, 16.9f, 18.9f, 16.9f)
            horizontalLineTo(17f)
            verticalLineTo(19.8f)
            lineTo(13.8f, 16.9f)
        }
    }.build()

    private val contacts = ImageVector.Builder("KaltContacts", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(9f, 11.2f)
            curveTo(10.9f, 11.2f, 12.4f, 9.7f, 12.4f, 7.8f)
            curveTo(12.4f, 5.9f, 10.9f, 4.4f, 9f, 4.4f)
            curveTo(7.1f, 4.4f, 5.6f, 5.9f, 5.6f, 7.8f)
            curveTo(5.6f, 9.7f, 7.1f, 11.2f, 9f, 11.2f)
            moveTo(2.8f, 19.5f)
            curveTo(3.2f, 15.9f, 5.5f, 13.7f, 9f, 13.7f)
            curveTo(12.5f, 13.7f, 14.8f, 15.9f, 15.2f, 19.5f)
            moveTo(15.1f, 5.1f)
            curveTo(17.2f, 5.5f, 18.4f, 7.1f, 18.4f, 8.9f)
            curveTo(18.4f, 10.4f, 17.5f, 11.5f, 16.1f, 12f)
            moveTo(17f, 14.1f)
            curveTo(19.3f, 14.7f, 20.7f, 16.4f, 21.1f, 19.5f)
        }
    }.build()

    private val profile = ImageVector.Builder("KaltProfile", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(12f, 12f)
            curveTo(14.2f, 12f, 16f, 10.2f, 16f, 8f)
            curveTo(16f, 5.8f, 14.2f, 4f, 12f, 4f)
            curveTo(9.8f, 4f, 8f, 5.8f, 8f, 8f)
            curveTo(8f, 10.2f, 9.8f, 12f, 12f, 12f)
            moveTo(4.5f, 20f)
            curveTo(5f, 16.3f, 7.7f, 14.3f, 12f, 14.3f)
            curveTo(16.3f, 14.3f, 19f, 16.3f, 19.5f, 20f)
        }
    }.build()

    override fun resolve(systemName: String): ImageVector? = when (systemName) {
        "square.3.layers.3d" -> chats
        "person.fill" -> contacts
        "house" -> profile
        else -> null
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        window.isStatusBarContrastEnforced = false
        window.isNavigationBarContrastEnforced = false
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        setContent { KaltGramRoot() }
    }
}

@Composable
private fun KaltGramRoot() {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences("kaltgram_interface", android.content.Context.MODE_PRIVATE)
    }
    var selectedTab by rememberSaveable { mutableStateOf(KaltTab.Chats) }
    var tabFontScale by remember { mutableFloatStateOf(prefs.getFloat("tab_font_scale", 1f).coerceIn(0.8f, 1.4f)) }
    var fontPath by remember { mutableStateOf(prefs.getString("tab_font_path", null)) }
    var fontName by remember { mutableStateOf(prefs.getString("tab_font_name", null) ?: "Системный") }
    var fontError by remember { mutableStateOf<String?>(null) }

    val customTypeface = remember(fontPath) {
        fontPath?.let { path -> runCatching { Typeface.createFromFile(File(path)) }.getOrNull() }
    }
    val fontFamily = remember(customTypeface) {
        customTypeface?.let { FontFamily(it) } ?: FontFamily.Default
    }

    val fontPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val target = File(context.filesDir, "kaltgram-tabbar-font.ttf")
                context.contentResolver.openInputStream(uri).use { input ->
                    requireNotNull(input) { "Не удалось открыть файл" }
                    target.outputStream().use { output ->
                        val buffer = ByteArray(8 * 1024)
                        var total = 0L
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            total += count
                            require(total <= 20L * 1024L * 1024L) { "Файл слишком большой (максимум 20 МБ)" }
                            output.write(buffer, 0, count)
                        }
                    }
                }
                // Validate the font before saving its path; a broken file never replaces
                // the last working selection.
                Typeface.createFromFile(target)
                target.absolutePath
            }.onSuccess { path ->
                fontPath = path
                fontName = uri.lastPathSegment?.substringAfterLast('/')?.take(48) ?: "Пользовательский TTF"
                prefs.edit().putString("tab_font_path", path).putString("tab_font_name", fontName).apply()
                fontError = null
            }.onFailure { error ->
                fontError = error.message ?: "Не удалось загрузить шрифт"
            }
        }
    }

    LaunchedEffect(tabFontScale) {
        prefs.edit().putFloat("tab_font_scale", tabFontScale).apply()
    }

    GlasmioTheme(
        isDark = true,
        colorScheme = glasmioColorScheme(isDark = true, accent = Color.White),
        typography = glasmioTypography(fontFamily = fontFamily),
    ) {
        GlasmioBackdropHost(
            modifier = Modifier.fillMaxSize(),
            sampledContent = {
                // Keep the sampled plane clean: no duplicated tab glyphs or text behind
                // the glass lens. This removes the old phantom/reflected icon copies.
                Box(Modifier.fillMaxSize().background(KaltBlack))
            },
            overlayContent = {
                Box(Modifier.fillMaxSize().background(KaltBlack)) {
                    when (selectedTab) {
                        KaltTab.Chats -> EmptySection(title = "Чаты", subtitle = "Ваши переписки будут здесь")
                        KaltTab.Contacts -> EmptySection(title = "Контакты", subtitle = "Ваши контакты будут здесь")
                        KaltTab.Profile -> ProfileSettings(
                            fontName = fontName,
                            fontScale = tabFontScale,
                            fontError = fontError,
                            onChooseFont = { fontPicker.launch(arrayOf("font/ttf", "font/*", "application/octet-stream")) },
                            onResetFont = {
                                fontPath = null
                                fontName = "Системный"
                                fontError = null
                                prefs.edit().remove("tab_font_path").putString("tab_font_name", "Системный").apply()
                            },
                            onFontScaleChange = { tabFontScale = it },
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(start = 26.dp, end = 26.dp, bottom = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        // Font scale is scoped to the bar only; the rest of the interface
                        // keeps its normal Android accessibility scaling.
                        val density = LocalDensity.current
                        CompositionLocalProvider(
                            LocalDensity provides androidx.compose.ui.unit.Density(density.density, density.fontScale * tabFontScale),
                        ) {
                            GlasmioIconProvider(
                                resolver = KaltSfIconResolver,
                                defaultTint = { Color.White },
                            ) {
                                GlasmioNavigationBar(
                                    items = remember {
                                        listOf(
                                            GlasmioTabItem(KaltTab.Chats, KaltTab.Chats.label, KaltTab.Chats.symbol),
                                            GlasmioTabItem(KaltTab.Contacts, KaltTab.Contacts.label, KaltTab.Contacts.symbol),
                                            GlasmioTabItem(KaltTab.Profile, KaltTab.Profile.label, KaltTab.Profile.symbol),
                                        )
                                    },
                                    selectedKey = selectedTab,
                                    onSelected = { selectedTab = it },
                                    onExpand = {},
                                    compactProgress = remember { androidx.compose.runtime.mutableFloatStateOf(0f) },
                                    compactSize = 44.dp,
                                )
                            }
                        }
                    }
                }
            },
        )
    }
}

@Composable
private fun EmptySection(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(start = 26.dp, end = 26.dp, top = 36.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        Text(title, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text(subtitle, color = Muted, fontSize = 15.sp)
    }
}

@Composable
private fun ProfileSettings(
    fontName: String,
    fontScale: Float,
    fontError: String?,
    onChooseFont: () -> Unit,
    onResetFont: () -> Unit,
    onFontScaleChange: (Float) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 30.dp, bottom = 124.dp),
    ) {
        Text("Профиль", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Настройки интерфейса", color = Muted, fontSize = 15.sp)
        Spacer(Modifier.height(28.dp))

        Text("ТАБ-БАР", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
        Spacer(Modifier.height(10.dp))
        Surface(
            color = Panel,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("Шрифт", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(5.dp))
                Text(fontName, color = Muted, fontSize = 13.sp, maxLines = 1)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = onChooseFont,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                    ) {
                        Text("Выбрать TTF", fontWeight = FontWeight.SemiBold)
                    }
                    TextButton(onClick = onResetFont) {
                        Text("Сбросить", color = Color.White)
                    }
                }
                if (fontError != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(fontError, color = Color(0xFFFF7777), fontSize = 12.sp)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Surface(
            color = Panel,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Размер шрифта", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Text("${(fontScale * 100).roundToInt()}%", color = Muted, fontSize = 14.sp)
                }
                Spacer(Modifier.height(6.dp))
                Text("Меняется только текст подписей таб-бара.", color = Muted, fontSize = 13.sp)
                Slider(
                    value = fontScale,
                    onValueChange = onFontScaleChange,
                    valueRange = 0.8f..1.4f,
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Меньше", color = Muted, fontSize = 11.sp)
                    Text("Больше", color = Muted, fontSize = 11.sp)
                }
            }
        }
    }
}
