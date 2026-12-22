package com.zaxe.builder.feature.settings

import android.content.Context
import androidx.compose.runtime.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class SurfaceStyle { LIQUID_GLASS, MATTE_PRO }
enum class ThemeMode { SYSTEM, DARK, LIGHT, AMOLED_BLACK }
enum class AccentPalette { TITANIUM, EMERALD, COBALT, AMBER, MONOCHROME }
enum class WorkspaceLayoutPreset { CLEAN_FOCUS, ANDROID_PRO, WEB_STUDIO }

data class WorkspacePreferencesState(
    val surfaceStyle: SurfaceStyle = SurfaceStyle.LIQUID_GLASS,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentPalette: AccentPalette = AccentPalette.TITANIUM,
    val layoutPreset: WorkspaceLayoutPreset = WorkspaceLayoutPreset.CLEAN_FOCUS,
    val editorFontSize: Int = 13,
    val showPoolHud: Boolean = true,
    val showVoiceMascot: Boolean = true,
    val showBuildPill: Boolean = true,
    val showSessionTabs: Boolean = true,
    val showSwipeRadar: Boolean = true,
    val showVirtualPhone: Boolean = true,
    val shizukuAutomationEnabled: Boolean = false
)

class WorkspacePreferencesManager(context: Context) {
    private val _state = MutableStateFlow(WorkspacePreferencesState())
    val state: StateFlow<WorkspacePreferencesState> = _state.asStateFlow()

    fun updateSurfaceStyle(style: SurfaceStyle) {
        _state.value = _state.value.copy(surfaceStyle = style)
    }

    fun updateThemeMode(mode: ThemeMode) {
        _state.value = _state.value.copy(themeMode = mode)
    }

    fun updateAccentPalette(palette: AccentPalette) {
        _state.value = _state.value.copy(accentPalette = palette)
    }

    fun updateEditorFontSize(size: Int) {
        _state.value = _state.value.copy(editorFontSize = size.coerceIn(11, 18))
    }

    fun toggleShizuku(enabled: Boolean) {
        _state.value = _state.value.copy(shizukuAutomationEnabled = enabled)
    }
}
