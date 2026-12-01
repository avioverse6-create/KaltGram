package com.kaltgram

import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import io.github.neoruaa.glasmio.ui.GlasmioButton
import io.github.neoruaa.glasmio.ui.GlasmioSwitch
import io.github.neoruaa.glasmio.ui.GlasmioSlider
import io.github.neoruaa.glasmio.ui.GlasmioIconButton
import io.github.neoruaa.glasmio.ui.GlasmioMenu
import io.github.neoruaa.glasmio.ui.GlasmioMenuItem
import io.github.neoruaa.glasmio.icons.SfIcon
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.glasmioColorScheme
import io.github.neoruaa.glasmio.core.glasmioTypography
import io.github.neoruaa.glasmio.glass.GlasmioBackdropHost
import io.github.neoruaa.glasmio.glass.GlassSurface
import io.github.neoruaa.glasmio.glass.GlassEmphasis
import io.github.neoruaa.glasmio.icons.GlasmioIconProvider
import io.github.neoruaa.glasmio.icons.GlasmioIconResolver
import io.github.neoruaa.glasmio.icons.SfSymbol
import io.github.neoruaa.glasmio.ui.GlasmioNavigationBar
import io.github.neoruaa.glasmio.ui.GlasmioTabItem
import java.io.File
import kotlin.math.roundToInt

private val DarkBg = Color(0xFF000000)
private val LightBg = Color(0xFFF4F4F6)
private val DarkPanel = Color(0xFF202024)
private val LightPanel = Color(0xFFFFFFFF)
private val DarkText = Color(0xFFFFFFFF)
private val LightText = Color(0xFF111114)
private val DarkMuted = Color(0xFF85858D)
private val LightMuted = Color(0xFF777780)
private val AccentOptions = listOf(
    "Синий" to Color(0xFF0A84FF),
    "Голубой" to Color(0xFF32ADE6),
    "Фиолетовый" to Color(0xFFAF52DE),
    "Розовый" to Color(0xFFFF2D55),
    "Красный" to Color(0xFFFF3B30),
    "Оранжевый" to Color(0xFFFF9500),
    "Жёлтый" to Color(0xFFFFCC00),
    "Зелёный" to Color(0xFF34C759),
    "Бирюзовый" to Color(0xFF30B0C7),
    "Белый" to Color(0xFFFFFFFF),
)

private enum class KaltTab(val label: String, val symbol: SfSymbol) {
    Chats("Чаты", SfSymbol.Layers),
    Contacts("Контакты", SfSymbol.PersonFilled),
    Feed("Лента", SfSymbol.InfoCircle),
    Profile("Профиль", SfSymbol.House),
}

private class KaltSfIconResolver(
    private val chats: ImageVector,
    private val contacts: ImageVector,
    private val showAvatarPlaceholder: Boolean,
) : GlasmioIconResolver {
    private val emptyAvatar = ImageVector.Builder("KaltEmptyAvatarTab", 24.dp, 24.dp, 24f, 24f).build()
    private val avatar = ImageVector.Builder("KaltAvatarTab", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 1f)
            curveTo(5.92f, 1f, 1f, 5.92f, 1f, 12f)
            curveTo(1f, 18.08f, 5.92f, 23f, 12f, 23f)
            curveTo(18.08f, 23f, 23f, 18.08f, 23f, 12f)
            curveTo(23f, 5.92f, 18.08f, 1f, 12f, 1f)
            close()
        }
        path(
            fill = SolidColor(Color.White),
            stroke = SolidColor(Color.White),
            strokeLineWidth = 0.7f,
            strokeLineCap = StrokeCap.Round,
        ) {
            moveTo(12f, 6f)
            curveTo(9.9f, 6f, 8.2f, 7.7f, 8.2f, 9.8f)
            curveTo(8.2f, 11.9f, 9.9f, 13.6f, 12f, 13.6f)
            curveTo(14.1f, 13.6f, 15.8f, 11.9f, 15.8f, 9.8f)
            curveTo(15.8f, 7.7f, 14.1f, 6f, 12f, 6f)
            close()
            moveTo(5.8f, 19.2f)
            curveTo(6.7f, 16.4f, 8.8f, 14.9f, 12f, 14.9f)
            curveTo(15.2f, 14.9f, 17.3f, 16.4f, 18.2f, 19.2f)
            curveTo(14.6f, 22.1f, 9.4f, 22.1f, 5.8f, 19.2f)
            close()
        }
    }.build()

    private val newspaper = ImageVector.Builder("KaltNewspaper", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(12f, 7.5f); lineTo(13.5f, 7.5f)
            moveTo(12f, 10.5f); lineTo(13.5f, 10.5f)
            moveTo(4.5f, 13.5f); lineTo(12f, 13.5f)
            moveTo(4.5f, 16.5f); lineTo(12f, 16.5f)
            moveTo(15f, 7.5f); lineTo(18.375f, 7.5f)
            curveTo(18.996f, 7.5f, 19.5f, 8.004f, 19.5f, 8.625f)
            lineTo(19.5f, 18f)
            curveTo(19.5f, 19.243f, 18.493f, 20.25f, 17.25f, 20.25f)
            moveTo(16.5f, 7.5f); lineTo(16.5f, 4.875f)
            curveTo(16.5f, 4.254f, 15.996f, 3.75f, 15.375f, 3.75f)
            lineTo(4.125f, 3.75f)
            curveTo(3.504f, 3.75f, 3f, 4.254f, 3f, 4.875f)
            lineTo(3f, 18f)
            curveTo(3f, 19.243f, 4.007f, 20.25f, 5.25f, 20.25f)
            lineTo(18.75f, 20.25f)
            moveTo(6f, 7.5f); lineTo(9f, 7.5f); lineTo(9f, 10.5f); lineTo(6f, 10.5f); close()
        }
    }.build()

    override fun resolve(systemName: String): ImageVector? = when (systemName) {
        "square.3.layers.3d" -> chats
        "person.fill" -> contacts
        "house" -> if (showAvatarPlaceholder) avatar else emptyAvatar
        "info.circle" -> newspaper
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
        setContent { KaltGramRoot() }
    }
}

@Composable
private fun KaltGramRoot() {
    val context = LocalContext.current
    val view = LocalView.current
    val prefs = remember(context) {
        context.getSharedPreferences("kaltgram_interface", android.content.Context.MODE_PRIVATE)
    }
    var selectedTab by rememberSaveable { mutableStateOf(KaltTab.Chats) }
    val tabOrder = listOf(KaltTab.Chats, KaltTab.Contacts, KaltTab.Feed, KaltTab.Profile)
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    var isDark by remember { mutableStateOf(prefs.getBoolean("is_dark", true)) }
    var accentIndex by remember { mutableIntStateOf(prefs.getInt("accent_index", 0).coerceIn(0, AccentOptions.lastIndex)) }
    val accent = AccentOptions[accentIndex].second
    val bg = if (isDark) DarkBg else LightBg
    val panel = if (isDark) DarkPanel else LightPanel
    val fg = if (isDark) DarkText else LightText
    val muted = if (isDark) DarkMuted else LightMuted

    var displayName by remember { mutableStateOf(prefs.getString("profile_name", "METADON") ?: "METADON") }
    var avatarPath by remember { mutableStateOf(prefs.getString("profile_photo", null)) }
    var tabFontScale by remember { mutableFloatStateOf(prefs.getFloat("tab_font_scale", 1f).coerceIn(0.8f, 1.4f)) }
    var profileMenuOpen by remember { mutableStateOf(false) }
    var secretTapCount by remember { mutableIntStateOf(0) }
    var secretSettingsOpen by rememberSaveable { mutableStateOf(false) }
    var qrOpen by remember { mutableStateOf(false) }
    var storyOpen by remember { mutableStateOf(false) }
    var barOrigin by remember { mutableStateOf(Offset.Zero) }
    var profileIconBounds by remember { mutableStateOf<Rect?>(null) }
    var fontPath by remember { mutableStateOf(prefs.getString("tab_font_path", null)) }
    var fontName by remember { mutableStateOf(prefs.getString("tab_font_name", null) ?: "Системный") }
    var fontError by remember { mutableStateOf<String?>(null) }
    var editName by remember { mutableStateOf(false) }
    var nameDraft by remember { mutableStateOf(displayName) }

    val customTypeface = remember(fontPath) {
        fontPath?.let { runCatching { Typeface.createFromFile(File(it)) }.getOrNull() }
    }
    val fontFamily = remember(customTypeface) { customTypeface?.let { FontFamily(it) } ?: FontFamily.Default }
    val avatarBitmap = remember(avatarPath) {
        avatarPath?.let { path -> runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull() }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) runCatching {
            val target = File(context.filesDir, "kaltgram-profile-avatar")
            context.contentResolver.openInputStream(uri).use { input ->
                requireNotNull(input) { "Не удалось открыть изображение" }
                target.outputStream().use { output -> input.copyTo(output) }
            }
            BitmapFactory.decodeFile(target.absolutePath) ?: error("Файл не является изображением")
            target.absolutePath
        }.onSuccess { path ->
            avatarPath = path
            prefs.edit().putString("profile_photo", path).apply()
        }
    }

    val fontPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) runCatching {
            val target = File(context.filesDir, "kaltgram-tabbar-font.ttf")
            context.contentResolver.openInputStream(uri).use { input ->
                requireNotNull(input) { "Не удалось открыть файл" }
                target.outputStream().use { output -> input.copyTo(output) }
            }
            Typeface.createFromFile(target)
            target.absolutePath
        }.onSuccess { path ->
            fontPath = path
            fontName = uri.lastPathSegment?.substringAfterLast('/')?.take(48) ?: "Пользовательский TTF"
            prefs.edit().putString("tab_font_path", path).putString("tab_font_name", fontName).apply()
            fontError = null
        }.onFailure { fontError = it.message ?: "Не удалось загрузить шрифт" }
    }

    LaunchedEffect(tabFontScale) { prefs.edit().putFloat("tab_font_scale", tabFontScale).apply() }
    SideEffect {
        prefs.edit().putBoolean("is_dark", isDark).putInt("accent_index", accentIndex).apply()
        val window = (view.context as? ComponentActivity)?.window
        window?.let {
            WindowCompat.getInsetsController(it, view).apply {
                isAppearanceLightStatusBars = !isDark
                isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    val chatsVector = ImageVector.vectorResource(R.drawable.kalt_ic_chats)
    val contactsVector = ImageVector.vectorResource(R.drawable.kalt_ic_contacts)
    val iconResolver = remember(chatsVector, contactsVector, avatarBitmap == null) {
        KaltSfIconResolver(chatsVector, contactsVector, showAvatarPlaceholder = avatarBitmap == null)
    }

    GlasmioTheme(
        isDark = isDark,
        colorScheme = glasmioColorScheme(isDark = isDark, accent = accent),
        typography = glasmioTypography(fontFamily = fontFamily),
        colors = io.github.neoruaa.glasmio.core.defaultGlassColors(isDark, accent).copy(
            container = if (isDark) Color(0xFFE7ECF5).copy(alpha = 0.30f) else Color(0xFFFFFFFF).copy(alpha = 0.38f),
        ),
        appearance = io.github.neoruaa.glasmio.core.GlassAppearance(liquidGlassEnabled = true, reduceTransparency = false),
    ) {
        GlasmioBackdropHost(
            modifier = Modifier.fillMaxSize(),
            sampledContent = {
                // A neutral ambient source for Glasmio's real lens/refraction materials.
                // Never put profile photos in the global backdrop: every glass control samples it.
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.linearGradient(
                            if (isDark) listOf(Color(0xFF080A10), Color(0xFF10131A), Color(0xFF050608))
                            else listOf(Color(0xFFF7F8FC), Color(0xFFE9EDF4), Color(0xFFFFFFFF))
                        )
                    )
                )
            },
            overlayContent = {
                Box(Modifier.fillMaxSize().background(bg)) {
                    when {
                        secretSettingsOpen -> SettingsScreen(
                            isDark = isDark, accentIndex = accentIndex, fontName = fontName,
                            fontScale = tabFontScale, fontError = fontError, fg = fg, muted = muted, panel = panel,
                            onBack = { secretSettingsOpen = false },
                            onThemeChange = { isDark = it },
                            onAccentChange = { accentIndex = it },
                            onChooseFont = { fontPicker.launch(arrayOf("font/ttf", "font/*", "application/octet-stream")) },
                            onResetFont = {
                                fontPath = null
                                fontName = "Системный"
                                fontError = null
                                prefs.edit().remove("tab_font_path").putString("tab_font_name", "Системный").apply()
                            },
                            onFontScaleChange = { tabFontScale = it },
                        )
                        settingsOpen -> SettingsScreen(
                            isDark = isDark, accentIndex = accentIndex, fontName = fontName,
                            fontScale = tabFontScale, fontError = fontError, fg = fg, muted = muted, panel = panel,
                            onBack = { settingsOpen = false },
                            onThemeChange = { isDark = it },
                            onAccentChange = { accentIndex = it },
                            onChooseFont = { fontPicker.launch(arrayOf("font/ttf", "font/*", "application/octet-stream")) },
                            onResetFont = {
                                fontPath = null
                                fontName = "Системный"
                                fontError = null
                                prefs.edit().remove("tab_font_path").putString("tab_font_name", "Системный").apply()
                            },
                            onFontScaleChange = { tabFontScale = it },
                        )
                        selectedTab == KaltTab.Profile -> ProfileScreen(
                            displayName = displayName, avatar = avatarBitmap, fg = fg, muted = muted, panel = panel,
                            onChoosePhoto = { photoPicker.launch(arrayOf("image/*")) },
                            onStory = { storyOpen = true },
                            onSettings = { settingsOpen = true }, menuOpen = profileMenuOpen, onMenuOpenChange = { profileMenuOpen = it }, onQr = { qrOpen = true },
                        )
                        selectedTab == KaltTab.Chats -> EmptySection("Чаты", "Ваши переписки будут здесь", fg, muted)
                        selectedTab == KaltTab.Contacts -> EmptySection("Контакты", "Ваши контакты будут здесь", fg, muted)
                        selectedTab == KaltTab.Feed -> EmptySection("Лента", "Публикации будут здесь", fg, muted)
                        else -> EmptySection(selectedTab.label, "Раздел пока пуст", fg, muted)
                    }

                    Box(
                        Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding()
                            .padding(start = 26.dp, end = 26.dp, bottom = 8.dp)
                            .onGloballyPositioned { barOrigin = it.positionInWindow() },
                        contentAlignment = Alignment.Center,
                    ) {
                        val density = LocalDensity.current
                        val baseTabTextWidthPx = remember(customTypeface, density.density, density.fontScale) {
                            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                typeface = customTypeface ?: Typeface.DEFAULT
                                textSize = 10f * density.density * density.fontScale
                            }
                            listOf("Контакты", "Профиль", "Чаты", "Лента").maxOf { paint.measureText(it) }
                        }
                        val fitWidthPx = with(density) { 67.dp.toPx() }
                        val fittedTabFontScale = if (baseTabTextWidthPx * tabFontScale > fitWidthPx) {
                            (fitWidthPx / baseTabTextWidthPx).coerceIn(0.8f, tabFontScale)
                        } else tabFontScale
                        CompositionLocalProvider(
                            LocalDensity provides androidx.compose.ui.unit.Density(density.density, density.fontScale * fittedTabFontScale),
                        ) {
                            GlasmioIconProvider(resolver = iconResolver, defaultTint = { fg }) {
                                        GlasmioNavigationBar(
                                            items = remember(tabOrder) {
                                                tabOrder.map { GlasmioTabItem(it, it.label, it.symbol) }
                                            },
                                            selectedKey = selectedTab,
                                            onSelected = {
                                                selectedTab = it
                                                settingsOpen = false
                                                secretSettingsOpen = false
                                                if (it == KaltTab.Profile) {
                                                    secretTapCount++
                                                    if (secretTapCount >= 10) {
                                                        secretSettingsOpen = true
                                                        secretTapCount = 0
                                                    }
                                                } else secretTapCount = 0
                                            },
                                            onExpand = {},
                                            compactProgress = remember { androidx.compose.runtime.mutableFloatStateOf(0f) },
                                            compactSize = 44.dp,
                                            onItemIconBoundsChanged = { key, bounds ->
                                                if (key == KaltTab.Profile) profileIconBounds = bounds
                                            },
                                        )
                                    }
                        }
                        val bounds = profileIconBounds
                        if (bounds != null && KaltTab.Profile in tabOrder) {
                            val x = with(density) { (bounds.left - barOrigin.x + (bounds.width - 24.dp.toPx()) / 2f).toDp() }
                            val y = with(density) { (bounds.top - barOrigin.y + (bounds.height - 24.dp.toPx()) / 2f).toDp() }
                            Box(
                                Modifier.align(Alignment.TopStart).offset(x, y).size(24.dp).clip(CircleShape),
                            ) {
                                if (avatarBitmap != null) {
                                    Image(
                                        bitmap = avatarBitmap,
                                        contentDescription = "Аватар профиля",
                                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                    )
                                }
                            }
                        }
                    }
                }
            },
        )
    }

    if (storyOpen) {
        AlertDialog(
            onDismissRequest = { storyOpen = false },
            title = { Text("История") },
            text = { Text("Создание историй появится здесь.") },
            confirmButton = { TextButton(onClick = { storyOpen = false }) { Text("Закрыть") } },
        )
    }
    if (qrOpen) {
        AlertDialog(
            onDismissRequest = { qrOpen = false },
            title = { Text("QR-код профиля") },
            text = { Text(displayName) },
            confirmButton = { TextButton(onClick = { qrOpen = false }) { Text("Закрыть") } },
        )
    }
    if (editName) {
        AlertDialog(
            onDismissRequest = { editName = false },
            title = { Text("Изменить имя") },
            text = {
                OutlinedTextField(value = nameDraft, onValueChange = { nameDraft = it.take(32) }, singleLine = true, label = { Text("Имя профиля") })
            },
            confirmButton = {
                TextButton(onClick = {
                    val clean = nameDraft.trim()
                    if (clean.isNotEmpty()) {
                        displayName = clean
                        prefs.edit().putString("profile_name", clean).apply()
                    }
                    editName = false
                }) { Text("Сохранить") }
            },
            dismissButton = { TextButton(onClick = { editName = false }) { Text("Отмена") } },
        )
    }
}

@Composable
private fun ProfileScreen(
    displayName: String,
    avatar: androidx.compose.ui.graphics.ImageBitmap?,
    fg: Color,
    muted: Color,
    panel: Color,
    menuOpen: Boolean,
    onMenuOpenChange: (Boolean) -> Unit,
    onQr: () -> Unit,
    onChoosePhoto: () -> Unit,
    onStory: () -> Unit,
    onSettings: () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp)) {
        var avatarExpanded by rememberSaveable { mutableStateOf(false) }
        var verticalDrag by remember { mutableFloatStateOf(0f) }
        val avatarSize by animateDpAsState(
            targetValue = if (avatarExpanded && avatar != null) maxWidth else 108.dp,
            animationSpec = spring(dampingRatio = 0.86f, stiffness = 320f),
            label = "profileAvatarSize",
        )
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 8.dp, bottom = 112.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                Modifier.fillMaxWidth().height(42.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlasmioIconButton(
                    onClick = onQr,
                    modifier = Modifier.size(38.dp),
                    size = 38.dp,
                    emphasis = GlassEmphasis.Regular,
                    sampleBackdrop = true,
                ) {
                    SvgOutlineIcon(QrSvgPaths, Modifier.align(Alignment.Center).size(26.dp), fg, filledPathIndices = setOf(1))
                }
                GlasmioMenu(
                    expanded = menuOpen,
                    onExpandedChange = onMenuOpenChange,
                    itemCount = 3,
                    forceBelowAnchor = true,
                    anchor = { open ->
                        GlasmioIconButton(
                            onClick = open,
                            modifier = Modifier.size(38.dp),
                            size = 38.dp,
                            emphasis = GlassEmphasis.Regular,
                            sampleBackdrop = true,
                        ) {
                            SfIcon(SfSymbol.Ellipsis, "Дополнительное меню", modifier = Modifier.align(Alignment.Center), tint = fg, size = 25.dp, weight = FontWeight.Normal)
                        }
                    },
                ) { backdrop, close ->
                    GlasmioMenuItem("Цвета профиля", { close() }, systemName = "paintpalette", backdrop = backdrop)
                    GlasmioMenuItem("Изменить имя", { close() }, systemName = "pencil", backdrop = backdrop)
                    GlasmioMenuItem("Купить Graf's", { close() }, systemName = "cart", backdrop = backdrop)
                }
            }

            Spacer(Modifier.height(18.dp))
            if (avatarExpanded && avatar != null) {
                // The enlarged profile hero owns its own mirrored photo backdrop.
                // It ends at the data card and cannot leak into Settings or other screens.
                Box(
                    Modifier.fillMaxWidth().height(avatarSize + 150.dp)
                        .pointerInput(avatarExpanded) {
                            detectVerticalDragGestures(
                                onVerticalDrag = { change, dragAmount ->
                                    verticalDrag += dragAmount
                                    if (verticalDrag < -36f) avatarExpanded = false
                                    change.consume()
                                },
                                onDragEnd = { verticalDrag = 0f },
                                onDragCancel = { verticalDrag = 0f },
                            )
                        },
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Image(
                        bitmap = avatar,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                            .graphicsLayer { scaleX = 1.18f; scaleY = 1.18f }
                            .blur(30.dp)
                            .alpha(0.68f),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    )
                    Column(
                        Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Image(
                            bitmap = avatar,
                            contentDescription = "Аватар профиля",
                            modifier = Modifier.size(avatarSize),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(displayName, color = fg, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        Text("@username", color = muted, fontSize = 13.sp, maxLines = 1)
                        Spacer(Modifier.height(22.dp))
                        ProfileActionsRow(fg, muted, onChoosePhoto, onStory, onSettings)
                    }
                }
            } else {
                Box(
                    Modifier.size(avatarSize)
                        .clip(CircleShape)
                        .background(Color(0xFFE95F86))
                        .pointerInput(avatar, avatarExpanded) {
                            detectVerticalDragGestures(
                                onVerticalDrag = { change, dragAmount ->
                                    verticalDrag += dragAmount
                                    if (verticalDrag > 36f && avatar != null) avatarExpanded = true
                                    change.consume()
                                },
                                onDragEnd = { verticalDrag = 0f },
                                onDragCancel = { verticalDrag = 0f },
                            )
                        }
                        .clickable {
                            if (avatar == null) onChoosePhoto() else avatarExpanded = true
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (avatar != null) {
                        Image(
                            bitmap = avatar,
                            contentDescription = "Аватар профиля",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        )
                    } else {
                        Text(
                            displayName.trim().split(Regex("\\s+")).mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("").uppercase().ifBlank { "ME" },
                            color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Medium,
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text(displayName, color = fg, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text("@username", color = muted, fontSize = 13.sp, maxLines = 1)
                Spacer(Modifier.height(28.dp))
                ProfileActionsRow(fg, muted, onChoosePhoto, onStory, onSettings)
            }

            Spacer(Modifier.height(26.dp))
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(panel)
                    .padding(horizontal = 18.dp),
            ) {
                ProfileDataRow("Номер телефона", "+144 444 44", fg, muted)
                HorizontalDivider(color = muted.copy(alpha = 0.22f), thickness = 0.7.dp)
                ProfileDataRow("Описание", "Описание профиля", fg, muted)
                HorizontalDivider(color = muted.copy(alpha = 0.22f), thickness = 0.7.dp)
                ProfileDataRow("Имя пользователя", "@username", fg, muted)
            }
        }
    }
}

@Composable
private fun ProfileActionsRow(
    fg: Color,
    muted: Color,
    onChoosePhoto: () -> Unit,
    onStory: () -> Unit,
    onSettings: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Top,
    ) {
        ProfileAction("Фото", fg, muted, onChoosePhoto, CameraSvgPaths)
        ProfileAction("История", fg, muted, onStory, StorySvgPaths)
        ProfileAction("Настройки", fg, muted, onSettings, SettingsSvgPaths)
    }
}

@Composable
private fun ProfileAction(label: String, fg: Color, muted: Color, onClick: () -> Unit, paths: List<String>) {
    Column(
        modifier = Modifier.widthIn(min = 76.dp, max = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GlasmioIconButton(
            onClick = onClick,
            modifier = Modifier.size(50.dp),
            size = 50.dp,
            emphasis = GlassEmphasis.Regular,
            sampleBackdrop = true,
        ) {
            SvgOutlineIcon(paths, Modifier.align(Alignment.Center).size(28.dp), fg)
        }
        Spacer(Modifier.height(6.dp))
        Text(label, color = muted, fontSize = 10.sp, fontWeight = FontWeight.Normal, maxLines = 1, softWrap = false)
    }
}


@Composable
private fun ProfileDataRow(label: String, value: String, fg: Color, muted: Color) {
    Column(Modifier.fillMaxWidth().padding(vertical = 15.dp)) {
        Text(label, color = muted, fontSize = 12.sp, fontWeight = FontWeight.Normal)
        Spacer(Modifier.height(5.dp))
        Text(value, color = fg, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SettingsScreen(
    isDark: Boolean, accentIndex: Int, fontName: String, fontScale: Float, fontError: String?,
    fg: Color, muted: Color, panel: Color, onBack: () -> Unit, onThemeChange: (Boolean) -> Unit,
    onAccentChange: (Int) -> Unit, onChooseFont: () -> Unit, onResetFont: () -> Unit,
    onFontScaleChange: (Float) -> Unit,
) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp).padding(top = 18.dp, bottom = 120.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = fg, fontSize = 34.sp, modifier = Modifier.clickable(onClick = onBack).padding(end = 14.dp))
            Text("Настройки", color = fg, fontSize = 29.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(24.dp))
        SettingsCard(panel) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Светлая тема", color = fg, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(if (isDark) "Сейчас включена тёмная" else "Сейчас включена светлая", color = muted, fontSize = 13.sp)
                }
                GlasmioSwitch(checked = !isDark, onCheckedChange = { onThemeChange(!it) })
            }
        }
        Spacer(Modifier.height(14.dp))
        SettingsCard(panel) {
            Text("Акцент таб-бара", color = fg, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text("Цвет выделения и активных элементов", color = muted, fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))
            AccentOptions.forEachIndexed { index, item ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { onAccentChange(index) }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(25.dp).clip(CircleShape).background(item.second))
                    Text(item.first, color = fg, fontSize = 15.sp, modifier = Modifier.weight(1f).padding(start = 12.dp))
                    if (accentIndex == index) Text("✓", color = item.second, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        SettingsCard(panel) {
            Text("Шрифт", color = fg, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(fontName, color = muted, fontSize = 13.sp, maxLines = 1)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlasmioButton(onClick = onChooseFont) { Text("Выбрать TTF", color = fg) }
                GlasmioButton(onClick = onResetFont) { Text("Сбросить", color = fg) }
            }
            if (fontError != null) Text(fontError, color = Color(0xFFFF453A), fontSize = 12.sp)
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Размер подписей", color = fg, fontSize = 15.sp, modifier = Modifier.weight(1f))
                Text("${(fontScale * 100).roundToInt()}%", color = muted)
            }
            GlasmioSlider(value = fontScale, onValueChange = onFontScaleChange, valueRange = 0.8f..1.4f)
        }
    }
}

@Composable
private fun SettingsCard(panel: Color, content: @Composable ColumnScope.() -> Unit) {
    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        emphasis = GlassEmphasis.Regular,
        sampleBackdrop = true,
    ) {
        Column(Modifier.fillMaxWidth().padding(17.dp), content = content)
    }
}

@Composable
private fun EmptySection(title: String, subtitle: String, fg: Color, muted: Color) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().padding(start = 26.dp, end = 26.dp, top = 36.dp, bottom = 110.dp),
    ) {
        Text(title, color = fg, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text(subtitle, color = muted, fontSize = 15.sp)
    }
}


private val CameraSvgPaths = listOf(
    """M6.827 6.175A2.31 2.31 0 0 1 5.186 7.23c-.38.054-.757.112-1.134.175C2.999 7.58 2.25 8.507 2.25 9.574V18a2.25 2.25 0 0 0 2.25 2.25h15A2.25 2.25 0 0 0 21.75 18V9.574c0-1.067-.75-1.994-1.802-2.169a47.865 47.865 0 0 0-1.134-.175 2.31 2.31 0 0 1-1.64-1.055l-.822-1.316a2.192 2.192 0 0 0-1.736-1.039 48.774 48.774 0 0 0-5.232 0 2.192 2.192 0 0 0-1.736 1.039l-.821 1.316Z""",
    """M16.5 12.75a4.5 4.5 0 1 1-9 0 4.5 4.5 0 0 1 9 0ZM18.75 10.5h.008v.008h-.008V10.5Z"""
)
private val SettingsSvgPaths = listOf(
    """M9.594 3.94c.09-.542.56-.94 1.11-.94h2.593c.55 0 1.02.398 1.11.94l.213 1.281c.063.374.313.686.645.87.074.04.147.083.22.127.325.196.72.257 1.075.124l1.217-.456a1.125 1.125 0 0 1 1.37.49l1.296 2.247a1.125 1.125 0 0 1-.26 1.431l-1.003.827c-.293.241-.438.613-.43.992a7.723 7.723 0 0 1 0 .255c-.008.378.137.75.43.991l1.004.827c.424.35.534.955.26 1.43l-1.298 2.247a1.125 1.125 0 0 1-1.369.491l-1.217-.456c-.355-.133-.75-.072-1.076.124a6.47 6.47 0 0 1-.22.128c-.331.183-.581.495-.644.869l-.213 1.281c-.09.543-.56.94-1.11.94h-2.594c-.55 0-1.019-.398-1.11-.94l-.213-1.281c-.062-.374-.312-.686-.644-.87a6.52 6.52 0 0 1-.22-.127c-.325-.196-.72-.257-1.076-.124l-1.217.456a1.125 1.125 0 0 1-1.369-.49l-1.297-2.247a1.125 1.125 0 0 1 .26-1.431l1.004-.827c.292-.24.437-.613.43-.991a6.932 6.932 0 0 1 0-.255c.007-.38-.138-.751-.43-.992l-1.004-.827a1.125 1.125 0 0 1-.26-1.43l1.297-2.247a1.125 1.125 0 0 1 1.37-.491l1.216.456c.356.133.751.072 1.076-.124.072-.044.146-.086.22-.128.332-.183.582-.495.644-.869l.214-1.28Z""",
    """M15 12a3 3 0 1 1-6 0 3 3 0 0 1 6 0Z"""
)
private val StorySvgPaths = listOf(
    """M12 3.25a8.75 8.75 0 1 0 8.75 8.75""",
    """M12 7.25v4.75l3.25 2""",
    """M17.5 2.75v5.5M14.75 5.5h5.5"""
)

private val QrSvgPaths = listOf(
    """M3.75 4.875c0-.621.504-1.125 1.125-1.125h4.5c.621 0 1.125.504 1.125 1.125v4.5c0 .621-.504 1.125-1.125 1.125h-4.5A1.125 1.125 0 0 1 3.75 9.375v-4.5ZM3.75 14.625c0-.621.504-1.125 1.125-1.125h4.5c.621 0 1.125.504 1.125 1.125v4.5c0 .621-.504 1.125-1.125 1.125h-4.5a1.125 1.125 0 0 1-1.125-1.125v-4.5ZM13.5 4.875c0-.621.504-1.125 1.125-1.125h4.5c.621 0 1.125.504 1.125 1.125v4.5c0 .621-.504 1.125-1.125 1.125h-4.5A1.125 1.125 0 0 1 13.5 9.375v-4.5Z""",
    """M6.75 6.75h.75v.75h-.75v-.75ZM6.75 16.5h.75v.75h-.75v-.75ZM16.5 6.75h.75v.75h-.75v-.75ZM13.5 13.5h.75v.75h-.75v-.75ZM13.5 19.5h.75v.75h-.75v-.75ZM19.5 13.5h.75v.75h-.75v-.75ZM19.5 19.5h.75v.75h-.75v-.75ZM16.5 16.5h.75v.75h-.75v-.75Z"""
)

@Composable
private fun SvgOutlineIcon(
    paths: List<String>,
    modifier: Modifier = Modifier,
    tint: Color,
    filledPathIndices: Set<Int> = emptySet(),
) {
    val parsed = remember(paths) { paths.map { PathParser().parsePathString(it).toPath() } }
    Canvas(modifier = modifier) {
        val scaleX = size.width / 24f
        val scaleY = size.height / 24f
        withTransform({ scale(scaleX, scaleY) }) {
            val stroke = Stroke(width = 1.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            parsed.forEachIndexed { index, path ->
                if (index in filledPathIndices) drawPath(path, color = tint)
                else drawPath(path, color = tint, style = stroke)
            }
        }
    }
}

private fun CameraPlusIcon() = ImageVector.Builder("CameraPlus", 28.dp, 28.dp, 28f, 28f).apply {
    path(fill = SolidColor(Color.Black)) {
        moveTo(9f, 5f); lineTo(11f, 2.8f); lineTo(17f, 2.8f); lineTo(19f, 5f)
        lineTo(23f, 5f); curveTo(24.7f, 5f, 26f, 6.3f, 26f, 8f)
        lineTo(26f, 19f); curveTo(26f, 20.7f, 24.7f, 22f, 23f, 22f)
        lineTo(5f, 22f); curveTo(3.3f, 22f, 2f, 20.7f, 2f, 19f)
        lineTo(2f, 8f); curveTo(2f, 6.3f, 3.3f, 5f, 5f, 5f); close()
    }
    path(fill = SolidColor(Color.White)) {
        moveTo(14f, 7f); curveTo(10.7f, 7f, 8f, 9.7f, 8f, 13f)
        curveTo(8f, 16.3f, 10.7f, 19f, 14f, 19f)
        curveTo(17.3f, 19f, 20f, 16.3f, 20f, 13f)
        curveTo(20f, 9.7f, 17.3f, 7f, 14f, 7f); close()
    }
    path(fill = SolidColor(Color.Black)) {
        moveTo(23f, 17f); lineTo(25f, 17f); lineTo(25f, 20f); lineTo(28f, 20f)
        lineTo(28f, 22f); lineTo(25f, 22f); lineTo(25f, 25f); lineTo(23f, 25f)
        lineTo(23f, 22f); lineTo(20f, 22f); lineTo(20f, 20f); lineTo(23f, 20f); close()
    }
}.build()

private fun PencilIcon() = ImageVector.Builder("Pencil", 28.dp, 28.dp, 28f, 28f).apply {
    path(fill = SolidColor(Color.Black)) {
        moveTo(3f, 19.5f); lineTo(18.8f, 3.7f); curveTo(19.7f, 2.8f, 21.1f, 2.8f, 22f, 3.7f)
        lineTo(24.3f, 6f); curveTo(25.2f, 6.9f, 25.2f, 8.3f, 24.3f, 9.2f)
        lineTo(8.5f, 25f); lineTo(2f, 26f); close()
    }
    path(fill = SolidColor(Color.White)) {
        moveTo(17.5f, 5f); lineTo(23f, 10.5f); lineTo(20.8f, 12.7f); lineTo(15.3f, 7.2f); close()
    }
}.build()

private fun GearIcon() = ImageVector.Builder("Gear", 28.dp, 28.dp, 28f, 28f).apply {
    path(fill = SolidColor(Color.Black)) {
        moveTo(11f, 2f); lineTo(17f, 2f); lineTo(18f, 5f); lineTo(20f, 6f)
        lineTo(23f, 5f); lineTo(26f, 10f); lineTo(24f, 12f); lineTo(24f, 16f)
        lineTo(26f, 18f); lineTo(23f, 23f); lineTo(20f, 22f); lineTo(18f, 23f)
        lineTo(17f, 26f); lineTo(11f, 26f); lineTo(10f, 23f); lineTo(8f, 22f)
        lineTo(5f, 23f); lineTo(2f, 18f); lineTo(4f, 16f); lineTo(4f, 12f)
        lineTo(2f, 10f); lineTo(5f, 5f); lineTo(8f, 6f); lineTo(10f, 5f); close()
    }
    path(fill = SolidColor(Color.White)) {
        moveTo(14f, 9f); curveTo(11.2f, 9f, 9f, 11.2f, 9f, 14f)
        curveTo(9f, 16.8f, 11.2f, 19f, 14f, 19f)
        curveTo(16.8f, 19f, 19f, 16.8f, 19f, 14f)
        curveTo(19f, 11.2f, 16.8f, 9f, 14f, 9f); close()
    }
}.build()
