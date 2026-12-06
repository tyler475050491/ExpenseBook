package com.workbuddy.moneybook.data

import android.content.Context
import com.workbuddy.moneybook.model.Settings
import com.workbuddy.moneybook.model.THEME_SYSTEM
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AppPrefs(context: Context) {

    private val sp = context.getSharedPreferences("moneybook_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(read())
    val settings: StateFlow<Settings> = _settings

    private fun read(): Settings = Settings(
        themeMode = sp.getInt("theme_mode", THEME_SYSTEM),
        budget = sp.getLong("month_budget", 0L),
    )

    fun setThemeMode(mode: Int) {
        sp.edit().putInt("theme_mode", mode).apply()
        _settings.value = read()
    }

    fun setBudget(cents: Long) {
        sp.edit().putLong("month_budget", cents).apply()
        _settings.value = read()
    }
}