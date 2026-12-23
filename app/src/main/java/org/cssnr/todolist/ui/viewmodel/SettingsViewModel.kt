package org.cssnr.todolist.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.cssnr.todolist.data.SettingsRepository
import org.cssnr.todolist.data.ThemeMode

data class SettingsState(
    val autoOpenLastList: Boolean = true,
    val selectListAfterAdd: Boolean = true,
    val showSearchCategories: Boolean = true,
    val titleCaseInput: Boolean = true,
    val searchStartOfWordsOnly: Boolean = false,
    val fullWidthStrikethrough: Boolean = false,
    val dynamicColor: Boolean = true,
    val seedHue: Float = SettingsRepository.DEFAULT_SEED_HUE,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val pureBlack: Boolean = false,
    val crashReporting: Boolean = true,
    val crashDisableCount: Int = 0,
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)

    val settings: StateFlow<SettingsState?> = combine(
        combine(
            settingsRepository.autoOpenLastList,
            settingsRepository.selectListAfterAdd,
            settingsRepository.showSearchCategories,
        ) { autoOpenLastList, selectListAfterAdd, showSearchCategories ->
            Triple(autoOpenLastList, selectListAfterAdd, showSearchCategories)
        },
        combine(
            settingsRepository.fullWidthStrikethrough,
            settingsRepository.dynamicColor,
            settingsRepository.seedHue,
        ) { fullWidthStrikethrough, dynamicColor, seedHue ->
            Triple(fullWidthStrikethrough, dynamicColor, seedHue)
        },
        combine(
            settingsRepository.themeMode,
            settingsRepository.pureBlack,
            settingsRepository.crashReporting,
        ) { themeMode, pureBlack, crashReporting ->
            Triple(themeMode, pureBlack, crashReporting)
        },
        combine(
            settingsRepository.crashDisableCount,
            settingsRepository.searchStartOfWordsOnly,
            settingsRepository.titleCaseInput,
        ) { crashDisableCount, searchStartOfWordsOnly, titleCaseInput ->
            Triple(crashDisableCount, searchStartOfWordsOnly, titleCaseInput)
        },
    ) { prefs, display, system, misc ->
        val (autoOpenLastList, selectListAfterAdd, showSearchCategories) = prefs
        val (fullWidthStrikethrough, dynamicColor, seedHue) = display
        val (themeMode, pureBlack, crashReporting) = system
        val (crashDisableCount, searchStartOfWordsOnly, titleCaseInput) = misc
        SettingsState(
            autoOpenLastList = autoOpenLastList,
            selectListAfterAdd = selectListAfterAdd,
            showSearchCategories = showSearchCategories,
            titleCaseInput = titleCaseInput,
            searchStartOfWordsOnly = searchStartOfWordsOnly,
            fullWidthStrikethrough = fullWidthStrikethrough,
            dynamicColor = dynamicColor,
            seedHue = seedHue,
            themeMode = themeMode,
            pureBlack = pureBlack,
            crashReporting = crashReporting,
            crashDisableCount = crashDisableCount,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null,
    )

    fun setAutoOpenLastList(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setAutoOpenLastList(enabled)
        }
    }

    fun setSelectListAfterAdd(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setSelectListAfterAdd(enabled)
        }
    }

    fun setShowSearchCategories(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setShowSearchCategories(enabled)
        }
    }

    fun setTitleCaseInput(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setTitleCaseInput(enabled)
        }
    }

    fun setSearchStartOfWordsOnly(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setSearchStartOfWordsOnly(enabled)
        }
    }

    fun setFullWidthStrikethrough(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setFullWidthStrikethrough(enabled)
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDynamicColor(enabled)
        }
    }

    fun setSeedHue(hue: Float) {
        viewModelScope.launch {
            settingsRepository.setSeedHue(hue)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun setPureBlack(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setPureBlack(enabled)
        }
    }

    fun setCrashReporting(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setCrashReporting(enabled)
        }
    }

    fun confirmCrashReportingDisable() {
        viewModelScope.launch {
            settingsRepository.confirmCrashReportingDisable()
        }
    }
}