package com.winlator.cmod.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.preference.PreferenceManager
import com.winlator.cmod.R
import com.winlator.cmod.ui.uiStr

/** Accent colour overrides applied on top of the selected base theme. */
enum class WinZAccent(val id: String, val color: Long) {
    DEFAULT("default", 0L),
    EMBER("ember", 0xFFFF5A2B),
    TEAL("teal", 0xFF35D0BA),
    AZURE("azure", 0xFF7FB4FF),
    VIOLET("violet", 0xFFC7A6FF),
    LIME("lime", 0xFFB8F26A);

    companion object {
        fun fromId(id: String?): WinZAccent = values().firstOrNull { it.id == id } ?: DEFAULT
    }
}

/** Liquid-glass surface strength: how translucent cards and dialogs are. */
enum class WinZGlass(val id: String) {
    OFF("off"),
    SOFT("soft"),
    STRONG("strong");

    companion object {
        fun fromId(id: String?): WinZGlass = values().firstOrNull { it.id == id } ?: SOFT
    }
}

data class WinZPersonalizationState(
    val accent: WinZAccent,
    val glass: WinZGlass,
    val roundCorners: Boolean
)

object WinZPersonalization {
    private const val KEY_ACCENT = "winz_accent"
    private const val KEY_GLASS = "winz_glass"
    private const val KEY_ROUND = "winz_round_corners"

    private val state = mutableStateOf(
        WinZPersonalizationState(WinZAccent.DEFAULT, WinZGlass.SOFT, false)
    )
    private var initialized = false

    private fun ensureInitialized(context: android.content.Context) {
        if (initialized) return
        val prefs = PreferenceManager.getDefaultSharedPreferences(context.applicationContext)
        state.value = WinZPersonalizationState(
            WinZAccent.fromId(prefs.getString(KEY_ACCENT, WinZAccent.DEFAULT.id)),
            WinZGlass.fromId(prefs.getString(KEY_GLASS, WinZGlass.SOFT.id)),
            prefs.getBoolean(KEY_ROUND, false)
        )
        initialized = true
    }

    @Composable
    fun current(): WinZPersonalizationState {
        ensureInitialized(LocalContext.current)
        return state.value
    }

    fun setAccent(context: android.content.Context, accent: WinZAccent) {
        ensureInitialized(context)
        PreferenceManager.getDefaultSharedPreferences(context.applicationContext)
            .edit().putString(KEY_ACCENT, accent.id).apply()
        state.value = state.value.copy(accent = accent)
    }

    fun setGlass(context: android.content.Context, glass: WinZGlass) {
        ensureInitialized(context)
        PreferenceManager.getDefaultSharedPreferences(context.applicationContext)
            .edit().putString(KEY_GLASS, glass.id).apply()
        state.value = state.value.copy(glass = glass)
    }

    fun setRoundCorners(context: android.content.Context, round: Boolean) {
        ensureInitialized(context)
        PreferenceManager.getDefaultSharedPreferences(context.applicationContext)
            .edit().putBoolean(KEY_ROUND, round).apply()
        state.value = state.value.copy(roundCorners = round)
    }
}

/** Current glass strength, provided by [WinlatorTheme] and consumed by surfaces. */
val LocalGlassStrength = compositionLocalOf { WinZGlass.SOFT }

internal fun withAccent(scheme: ColorScheme, accent: WinZAccent): ColorScheme {
    if (accent == WinZAccent.DEFAULT) return scheme
    val c = Color(accent.color)
    val dark = scheme.background.luminance() < 0.5f
    return scheme.copy(
        primary = c,
        onPrimary = if (dark) Color(0xFF07080B) else Color.White,
        primaryContainer = if (dark) c.copy(alpha = 0.26f).compositeOver(scheme.surface) else c.copy(alpha = 0.20f).compositeOver(scheme.surface),
        onPrimaryContainer = if (dark) c.copy(alpha = 0.92f).compositeOver(scheme.onPrimaryContainer.copy(alpha = 0f)).copy(alpha = 1f) else c.copy(alpha = 0.90f).compositeOver(Color.White),
        secondary = c.copy(alpha = 0.80f).compositeOver(scheme.secondary),
        secondaryContainer = c.copy(alpha = 0.18f).compositeOver(scheme.surface),
        onSecondaryContainer = if (dark) scheme.onSurface else c.copy(alpha = 0.85f).compositeOver(Color.Black)
    )
}

private fun Color.compositeOver(background: Color): Color {
    val a = alpha
    return Color(
        red = red * a + background.red * (1 - a),
        green = green * a + background.green * (1 - a),
        blue = blue * a + background.blue * (1 - a),
        alpha = 1f
    )
}

private fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

@Composable
fun WinZPersonalizationCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val personalization = WinZPersonalization.current()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = glassCardColor(),
        border = BorderStroke(1.dp, glassBorderColor())
    ) {
        Column {
            // Accent colour
            Column(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 12.dp)) {
                Text(uiStr(R.string.ui_accent_color), style = MaterialTheme.typography.bodyLarge)
                Row(
                    Modifier.padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WinZAccent.values().forEach { accent ->
                        val selected = personalization.accent == accent
                        val swatch = if (accent == WinZAccent.DEFAULT) {
                            MaterialTheme.colorScheme.onSurface
                        } else Color(accent.color)
                        Surface(
                            onClick = { WinZPersonalization.setAccent(context, accent) },
                            modifier = Modifier.size(34.dp),
                            shape = CircleShape,
                            color = swatch,
                            border = BorderStroke(
                                if (selected) 2.dp else 1.dp,
                                if (selected) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            if (selected) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    Icon(
                                        Icons.Outlined.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = if (accent == WinZAccent.DEFAULT) MaterialTheme.colorScheme.surface
                                        else Color(0xFF07080B)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            HorizontalDivider(Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .55f))
            // Glass strength
            Column(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 12.dp)) {
                Text(uiStr(R.string.ui_glass_effects), style = MaterialTheme.typography.bodyLarge)
                Row(
                    Modifier.padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassModePill(
                        label = uiStr(R.string.ui_glass_off),
                        selected = personalization.glass == WinZGlass.OFF,
                        modifier = Modifier.weight(1f)
                    ) { WinZPersonalization.setGlass(context, WinZGlass.OFF) }
                    GlassModePill(
                        label = uiStr(R.string.ui_glass_soft),
                        selected = personalization.glass == WinZGlass.SOFT,
                        modifier = Modifier.weight(1f)
                    ) { WinZPersonalization.setGlass(context, WinZGlass.SOFT) }
                    GlassModePill(
                        label = uiStr(R.string.ui_glass_strong),
                        selected = personalization.glass == WinZGlass.STRONG,
                        modifier = Modifier.weight(1f)
                    ) { WinZPersonalization.setGlass(context, WinZGlass.STRONG) }
                }
            }
            HorizontalDivider(Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .55f))
            // Round corners
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(uiStr(R.string.ui_round_corners), style = MaterialTheme.typography.bodyLarge)
                }
                Switch(
                    checked = personalization.roundCorners,
                    onCheckedChange = { WinZPersonalization.setRoundCorners(context, it) }
                )
            }
        }
    }
}

@Composable
private fun GlassModePill(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Box(Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
