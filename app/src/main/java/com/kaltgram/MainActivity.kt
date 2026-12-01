package com.kaltgram

import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import io.github.neoruaa.glasmio.ui.GlasmioButton
import io.github.neoruaa.glasmio.ui.GlasmioIconButton
import io.github.neoruaa.glasmio.ui.GlasmioMenu
import io.github.neoruaa.glasmio.ui.GlasmioMenuItem
import io.github.neoruaa.glasmio.icons.SfIcon
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.IntOffset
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
    Favorites("Избранное", SfSymbol.Heart),
    Music("Музыка", SfSymbol.MusicNote),
    Profile("Профиль", SfSymbol.House),
}

private class KaltSfIconResolver(
    private val chats: ImageVector,
    private val contacts: ImageVector,
) : GlasmioIconResolver {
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
        "house" -> avatar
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
    var tabOrder by remember {
        mutableStateOf(
            (prefs.getString("tab_order", "Chats,Contacts,Feed,Profile") ?: "Chats,Contacts,Feed,Profile")
                .split(",").mapNotNull { name -> KaltTab.values().firstOrNull { it.name == name } }
                .ifEmpty { listOf(KaltTab.Chats, KaltTab.Profile) }
        )
    }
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
    var tabFontScale by remember { mutableFloatStateOf(prefs.getFloat("tab_font_scale", 1f).coerceIn(0.8f, 1.25f)) }
    var symbolScale by remember { mutableFloatStateOf(prefs.getFloat("symbol_scale", 1f).coerceIn(0.75f, 1.35f)) }
    var profileMenuOpen by remember { mutableStateOf(false) }
    var secretTapCount by remember { mutableIntStateOf(0) }
    var secretSettingsOpen by rememberSaveable { mutableStateOf(false) }
    var qrOpen by remember { mutableStateOf(false) }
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

    LaunchedEffect(tabFontScale, symbolScale) { prefs.edit().putFloat("tab_font_scale", tabFontScale).putFloat("symbol_scale", symbolScale).apply() }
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
    val iconResolver = remember(chatsVector, contactsVector) { KaltSfIconResolver(chatsVector, contactsVector) }

    GlasmioTheme(
        isDark = isDark,
        colorScheme = glasmioColorScheme(isDark = isDark, accent = accent),
        typography = glasmioTypography(fontFamily = fontFamily),
        colors = io.github.neoruaa.glasmio.core.defaultGlassColors(isDark, accent).copy(
            container = if (isDark) Color(0xFFBFC5D2).copy(alpha = 0.20f) else Color(0xFFFFFFFF).copy(alpha = 0.34f),
        ),
        appearance = io.github.neoruaa.glasmio.core.GlassAppearance(liquidGlassEnabled = true, reduceTransparency = false),
    ) {
        GlasmioBackdropHost(
            modifier = Modifier.fillMaxSize(),
            sampledContent = { Box(Modifier.fillMaxSize().background(bg)) },
            overlayContent = {
                Box(Modifier.fillMaxSize().background(bg)) {
                    when {
                        secretSettingsOpen -> SettingsScreen(
                            isDark = isDark, accentIndex = accentIndex, fontName = fontName,
                            fontScale = tabFontScale, symbolScale = symbolScale, fontError = fontError, fg = fg, muted = muted, panel = panel,
                            onBack = { secretSettingsOpen = false },
                            onThemeChange = { isDark = it }, onAccentChange = { accentIndex = it },
                            onChooseFont = { fontPicker.launch(arrayOf("font/ttf", "font/*", "application/octet-stream")) },
                            onResetFont = { fontPath = null; fontName = "Системный"; prefs.edit().remove("tab_font_path").apply() },
                            onFontScaleChange = { tabFontScale = it }, onSymbolScaleChange = { symbolScale = it },
                        )
                        settingsOpen -> TabLayoutSettingsScreen(
                            tabs = tabOrder,
                            onBack = { settingsOpen = false },
                            onTabsChange = { next ->
                                tabOrder = next
                                prefs.edit().putString("tab_order", next.joinToString(",") { it.name }).apply()
                                if (selectedTab !in next) selectedTab = next.firstOrNull() ?: KaltTab.Profile
                            },
                        )
                        selectedTab == KaltTab.Profile -> ProfileScreen(
                            displayName = displayName, avatar = avatarBitmap, fg = fg, muted = muted, panel = panel,
                            onChoosePhoto = { photoPicker.launch(arrayOf("image/*")) },
                            onEdit = { nameDraft = displayName; editName = true },
                            onSettings = { settingsOpen = true }, menuOpen = profileMenuOpen, onMenuOpenChange = { profileMenuOpen = it }, onQr = { qrOpen = true },
                        )
                        selectedTab == KaltTab.Chats -> EmptySection("Чаты", "Ваши переписки будут здесь", fg, muted)
                        selectedTab == KaltTab.Contacts -> EmptySection("Контакты", "Ваши контакты будут здесь", fg, muted)
                        selectedTab == KaltTab.Feed -> EmptySection("Лента", "Публикации будут здесь", fg, muted)
                        else -> EmptySection(selectedTab.label, "Раздел пока пуст", fg, muted)
                    }

                    Box(
                        Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding().onGloballyPositioned { barOrigin = it.positionInWindow() }
                            .padding(start = 26.dp, end = 26.dp, bottom = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        val density = LocalDensity.current
                        CompositionLocalProvider(
                            LocalDensity provides androidx.compose.ui.unit.Density(density.density, density.fontScale * tabFontScale),
                        ) {
                            GlasmioIconProvider(resolver = iconResolver, defaultTint = { fg }) {
                                GlassSurface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(50.dp),
                                    emphasis = io.github.neoruaa.glasmio.glass.GlassEmphasis.Regular,
                                ) {
                                    Box(Modifier.padding(3.dp), contentAlignment = Alignment.Center) {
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
                            }
                        }
                        val bounds = profileIconBounds
                        if (bounds != null && KaltTab.Profile in tabOrder) {
                            val x = with(density) { (bounds.left - barOrigin.x).toDp() }
                            val y = with(density) { (bounds.top - barOrigin.y).toDp() }
                            Box(
                                Modifier.offset(x, y).size(22.dp).clip(CircleShape)
                                    .clickable {
                                        secretTapCount++
                                        if (secretTapCount >= 10) {
                                            secretSettingsOpen = true
                                            settingsOpen = false
                                            secretTapCount = 0
                                        }
                                    },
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
    onEdit: () -> Unit,
    onSettings: () -> Unit,
) {
    Box(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 14.dp)) {
      Column(
        Modifier.fillMaxSize().padding(top = 8.dp, bottom = 112.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            GlasmioIconButton(onClick = onQr, size = 48.dp) {
                SfIcon("qrcode", "QR-код", tint = fg, size = 22.dp, weight = FontWeight.SemiBold)
            }
            GlasmioMenu(
                expanded = menuOpen,
                onExpandedChange = onMenuOpenChange,
                itemCount = 3,
                forceBelowAnchor = true,
                anchor = { open ->
                    GlasmioIconButton(onClick = open, size = 48.dp) {
                        SfIcon(SfSymbol.Ellipsis, "Дополнительное меню", tint = fg, size = 21.dp, weight = FontWeight.Bold)
                    }
                },
            ) { backdrop, close ->
                GlasmioMenuItem("Цвета профиля", { close() }, systemName = "paintpalette", backdrop = backdrop)
                GlasmioMenuItem("Изменить имя", { close() }, systemName = "pencil", backdrop = backdrop)
                GlasmioMenuItem("Купить Graf's", { close() }, systemName = "cart", backdrop = backdrop)
            }
        }
        Spacer(Modifier.height(18.dp))
        Box(
            Modifier.size(108.dp).clip(CircleShape).background(Color(0xFFE95F86)).clickable(onClick = onChoosePhoto),
            contentAlignment = Alignment.Center,
        ) {
            if (avatar != null) Image(avatar, null, Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
            else Text(
                displayName.trim().split(Regex("\\s+")).mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("").uppercase().ifBlank { "ME" },
                color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(displayName, color = fg, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Spacer(Modifier.height(34.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            ProfileAction("Фото", CameraPlusIcon(), panel, fg, Modifier.weight(1f), onChoosePhoto)
            ProfileAction("Изменить", PencilIcon(), panel, fg, Modifier.weight(1f), onEdit)
            ProfileAction("Настройки", GearIcon(), panel, fg, Modifier.weight(1f), onSettings)
        }
      }

    }
}

@Composable
private fun ProfileAction(
    label: String, icon: ImageVector, panel: Color, fg: Color, modifier: Modifier, onClick: () -> Unit,
) {
    GlasmioButton(onClick = onClick, modifier = modifier.height(58.dp), size = io.github.neoruaa.glasmio.ui.GlasmioButtonSize.Small) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(imageVector = icon, contentDescription = label, tint = fg, modifier = Modifier.size(19.dp))
            Spacer(Modifier.height(3.dp))
            Text(label, color = fg, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
        }
    }
}

@Composable
private fun TabLayoutSettingsScreen(
    tabs: List<KaltTab>,
    onBack: () -> Unit,
    onTabsChange: (List<KaltTab>) -> Unit,
) {
    var previewSelected by remember(tabs) { mutableStateOf(tabs.firstOrNull() ?: KaltTab.Profile) }
    val available = KaltTab.values().filterNot { it in tabs }
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp).padding(top = 18.dp, bottom = 120.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("‹", fontSize = 34.sp, modifier = Modifier.clickable(onClick = onBack).padding(end = 14.dp))
            Text("Разделы таб-бара", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(18.dp))
        Text("ПРЕДПРОСМОТР", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), modifier = Modifier.fillMaxWidth()) {
            Box(Modifier.padding(vertical = 12.dp, horizontal = 4.dp)) {
                GlasmioNavigationBar(
                    items = tabs.map { GlasmioTabItem(it, it.label, it.symbol) },
                    selectedKey = if (previewSelected in tabs) previewSelected else tabs.first(),
                    onSelected = { previewSelected = it },
                    onExpand = {},
                    compactProgress = remember { androidx.compose.runtime.mutableFloatStateOf(0f) },
                    compactSize = 44.dp,
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("ТЕКУЩИЕ РАЗДЕЛЫ", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.34f), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                tabs.forEachIndexed { index, tab ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text(tab.label, modifier = Modifier.weight(1f), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        TextButton(onClick = {
                            if (index > 0) onTabsChange(tabs.toMutableList().apply { add(index - 1, removeAt(index)) })
                        }, enabled = index > 0) { Text("↑") }
                        TextButton(onClick = {
                            if (index < tabs.lastIndex) onTabsChange(tabs.toMutableList().apply { add(index + 1, removeAt(index)) })
                        }, enabled = index < tabs.lastIndex) { Text("↓") }
                        TextButton(onClick = {
                            if (tab != KaltTab.Profile && tabs.size > 1) onTabsChange(tabs.filterNot { it == tab })
                        }, enabled = tab != KaltTab.Profile && tabs.size > 1) { Text("Убрать") }
                    }
                    if (index != tabs.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                }
            }
        }
        if (available.isNotEmpty()) {
            Spacer(Modifier.height(22.dp))
            Text("ДОБАВИТЬ РАЗДЕЛ", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            available.forEach { tab ->
                TextButton(onClick = { onTabsChange(tabs.toMutableList().apply { add(size - 1, tab) }) }) {
                    Text("+  ${tab.label}")
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    isDark: Boolean, accentIndex: Int, fontName: String, fontScale: Float, symbolScale: Float, fontError: String?,
    fg: Color, muted: Color, panel: Color, onBack: () -> Unit, onThemeChange: (Boolean) -> Unit,
    onAccentChange: (Int) -> Unit, onChooseFont: () -> Unit, onResetFont: () -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onSymbolScaleChange: (Float) -> Unit,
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
                Switch(checked = !isDark, onCheckedChange = { onThemeChange(!it) })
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
                Button(onClick = onChooseFont) { Text("Выбрать TTF") }
                TextButton(onClick = onResetFont) { Text("Сбросить", color = fg) }
            }
            if (fontError != null) Text(fontError, color = Color(0xFFFF453A), fontSize = 12.sp)
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Размер подписей", color = fg, fontSize = 15.sp, modifier = Modifier.weight(1f))
                Text("${(fontScale * 100).roundToInt()}%", color = muted)
            }
            Slider(value = fontScale, onValueChange = onFontScaleChange, valueRange = 0.8f..1.25f)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) { Text("Размер символов", color = fg, fontSize = 15.sp, modifier = Modifier.weight(1f)); Text("${(symbolScale * 100).roundToInt()}%", color = muted) }
            Slider(value = symbolScale, onValueChange = onSymbolScaleChange, valueRange = 0.75f..1.35f)
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SettingsCard(panel: Color, content: @Composable ColumnScope.() -> Unit) {
    Surface(color = panel, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(17.dp), content = content)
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
