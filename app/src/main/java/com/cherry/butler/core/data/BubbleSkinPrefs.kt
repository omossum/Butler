package com.cherry.butler.core.data

import android.content.Context
import com.cherry.butler.core.design.BubbleSkin
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Which bubble skin is picked. Kept in its own file so no existing setting is touched. */
@Singleton
class BubbleSkinPrefs @Inject constructor(@ApplicationContext context: Context) {
    private val prefs = context.getSharedPreferences("butler_bubble_skin", Context.MODE_PRIVATE)

    private val _skin = MutableStateFlow(
        BubbleSkin.entries.firstOrNull { it.key == prefs.getString(KEY, null) } ?: BubbleSkin.Classic,
    )
    val skin: StateFlow<BubbleSkin> = _skin.asStateFlow()

    fun set(skin: BubbleSkin) {
        _skin.value = skin
        prefs.edit().putString(KEY, skin.key).apply()
    }

    private companion object {
        const val KEY = "skin"
    }
}
