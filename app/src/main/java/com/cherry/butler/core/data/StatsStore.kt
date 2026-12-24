package com.cherry.butler.core.data

import android.content.Context
import com.cherry.butler.core.generation.ReplyStats
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Keeps reply stats across restarts. */
@Singleton
class StatsStore @Inject constructor(@ApplicationContext context: Context) {
    private val prefs = context.getSharedPreferences("butler_stats", Context.MODE_PRIVATE)

    init {
        ReplyStats.on = prefs.getBoolean("on", true)
        for ((key, value) in prefs.all) key.toLongOrNull()?.let { ReplyStats.lines[it] = value.toString() }
    }

    fun record(id: Long, line: String) {
        ReplyStats.lines[id] = line
        prefs.edit().putString(id.toString(), line).apply()
    }

    fun remove(ids: List<Long>) {
        val editor = prefs.edit()
        ids.forEach { ReplyStats.lines.remove(it); editor.remove(it.toString()) }
        editor.apply()
    }

    fun setOn(on: Boolean) {
        ReplyStats.on = on
        prefs.edit().putBoolean("on", on).apply()
    }
}
