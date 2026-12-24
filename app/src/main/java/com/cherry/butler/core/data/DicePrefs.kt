package com.cherry.butler.core.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Whether "/roll" is turned into a result. */
@Singleton
class DicePrefs @Inject constructor(@ApplicationContext context: Context) {
    private val prefs = context.getSharedPreferences("butler_dice", Context.MODE_PRIVATE)

    init { on = prefs.getBoolean("on", true) }

    fun set(value: Boolean) {
        on = value
        prefs.edit().putBoolean("on", value).apply()
    }

    companion object {
        var on by mutableStateOf(true)
            private set
    }
}
