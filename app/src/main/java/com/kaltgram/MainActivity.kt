package com.kaltgram

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.glasmioTypography
import io.github.neoruaa.glasmio.glass.GlasmioBackdropHost
import io.github.neoruaa.glasmio.icons.GlasmioIconProvider
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.icons.SfSymbol
import io.github.neoruaa.glasmio.ui.GlasmioNavigationBar
import io.github.neoruaa.glasmio.ui.GlasmioTabItem
import kotlin.math.roundToInt

private val KaltBlack = Color(0xFF050505)
private val InactiveIcon = Color(0xFF92929B)

private enum class KaltTab(
    val label: String,
    val regularSymbol: String,
    val selectedSymbol: String,
) {
    Chats(
        label = "Чаты",
        regularSymbol = "bubble.left.and.bubble.right",
        selectedSymbol = "bubble.left.and.bubble.right.fill",
    ),
    Contacts(
        label = "Контакты",
        regularSymbol = "person.2",
        selectedSymbol = "person.2.fill",
    ),
    Profile(
        label = "Профиль",
        regularSymbol = "person.crop.circle",
        selectedSymbol = "person.crop.circle.fill",
    ),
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

        setContent {
            val sfPro = rememberSfProFamily()
            GlasmioTheme(
                isDark = true,
                typography = glasmioTypography(fontFamily = sfPro),
            ) {
                KaltGramRoot()
            }
        }
    }
}

/**
 * SF Pro is host-provided, not bundled by Glasmio.
 * Add fonts/SF-Pro.ttf and fonts/SF-Pro-Bold.ttf to app/src/main/assets.
 * Until then, the app safely falls back to the Android sans family.
 */
@Composable
private fun rememberSfProFamily(): FontFamily {
    val context = LocalContext.current
    return remember(context) {
        // SF Pro is an optional, host-supplied font. Glasmio itself does not bundle it.
        // Check the asset directory first so a missing font never breaks startup.
        val fontFiles = context.assets.list("fonts")?.toSet().orEmpty()
        val regular = "SF-Pro.ttf" in fontFiles
        val bold = "SF-Pro-Bold.ttf" in fontFiles

        when {
            regular && bold -> FontFamily(
                Font(
                    path = "fonts/SF-Pro.ttf",
                    assetManager = context.assets,
                    weight = FontWeight.Normal,
                ),
                Font(
                    path = "fonts/SF-Pro-Bold.ttf",
                    assetManager = context.assets,
                    weight = FontWeight.Bold,
                ),
            )
            regular -> FontFamily(
                Font(
                    path = "fonts/SF-Pro.ttf",
                    assetManager = context.assets,
                    weight = FontWeight.Normal,
                ),
            )
            bold -> FontFamily(
                Font(
                    path = "fonts/SF-Pro-Bold.ttf",
                    assetManager = context.assets,
                    weight = FontWeight.Bold,
                ),
            )
            else -> FontFamily.Default
        }
    }
}

@Composable
private fun KaltGramRoot() {
    var selectedTab by rememberSaveable { mutableStateOf(KaltTab.Chats) }
    val compactProgress = remember { mutableFloatStateOf(0f) }
    val iconBounds = remember { mutableStateMapOf<KaltTab, Rect>() }
    var rootWindowOrigin by remember { mutableStateOf(Offset.Zero) }
    val density = LocalDensity.current

    // Glasmio's tab model supplies its own measured slots and material animation.
    // The full SFCompose catalog symbols are drawn into the recorded backdrop at those
    // exact slots, so the selected glass lens refracts the real glyphs instead of a fake overlay.
    val tabItems = remember {
        listOf(
            GlasmioTabItem(KaltTab.Chats, KaltTab.Chats.label, SfSymbol.Layers),
            GlasmioTabItem(KaltTab.Contacts, KaltTab.Contacts.label, SfSymbol.PersonFilled),
            GlasmioTabItem(KaltTab.Profile, KaltTab.Profile.label, SfSymbol.House),
        )
    }

    GlasmioBackdropHost(
        modifier = Modifier.fillMaxSize(),
        sampledContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(KaltBlack),
            ) {
                iconBounds.forEach { (tab, bounds) ->
                    val iconSize = with(density) {
                        minOf(bounds.width, bounds.height).toDp()
                    }
                    SfIcon(
                        systemName = if (selectedTab == tab) {
                            tab.selectedSymbol
                        } else {
                            tab.regularSymbol
                        },
                        contentDescription = null,
                        modifier = Modifier.offset {
                            IntOffset(
                                x = (bounds.left - rootWindowOrigin.x).roundToInt(),
                                y = (bounds.top - rootWindowOrigin.y).roundToInt(),
                            )
                        },
                        tint = if (selectedTab == tab) Color.White else InactiveIcon,
                        size = iconSize,
                        weight = if (selectedTab == tab) {
                            FontWeight.SemiBold
                        } else {
                            FontWeight.Medium
                        },
                    )
                }
            }
        },
        overlayContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned {
                        rootWindowOrigin = it.positionInWindow()
                    },
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        // Keep the entire capsule above Android's gesture/navigation area.
                        .navigationBarsPadding()
                        .padding(start = 18.dp, end = 18.dp, bottom = 8.dp),
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        // The enum symbols are transparent placeholders for Glasmio's
                        // tab layout. Real SF symbols are already in sampledContent above.
                        GlasmioIconProvider(defaultTint = { Color.Transparent }) {
                            GlasmioNavigationBar(
                                items = tabItems,
                                selectedKey = selectedTab,
                                onSelected = { selectedTab = it },
                                onExpand = { compactProgress.floatValue = 0f },
                                compactProgress = compactProgress,
                                compactSize = 44.dp,
                                onItemIconBoundsChanged = { tab, bounds ->
                                    iconBounds[tab] = bounds
                                },
                            )
                        }
                    }
                }
            }
        },
    )
}
