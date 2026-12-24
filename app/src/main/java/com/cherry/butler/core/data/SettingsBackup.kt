package com.cherry.butler.core.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Exports Butler's preference files to one JSON string and reads them back.
 * The preference files may hold proxy details, so the exported file should be kept private.
 */
@Singleton
class SettingsBackup @Inject constructor(@ApplicationContext private val context: Context) {

    fun export(password: String = "", secrets: Boolean = true, lorebooks: List<String> = emptyList()): String {

        val root = JSONObject()
        for (name in FILES) {
            if (name == "butler_secrets" && !secrets) continue
            val file = JSONObject()
            for ((key, value) in context.getSharedPreferences(name, Context.MODE_PRIVATE).all) {
                val entry = JSONObject()
                when (value) {
                    is Boolean -> entry.put("t", "b").put("v", value)
                    is Int -> entry.put("t", "i").put("v", value)
                    is Long -> entry.put("t", "l").put("v", value)
                    is Float -> entry.put("t", "f").put("v", value.toDouble())
                    is String -> entry.put("t", "s").put("v", value)
                    is Set<*> -> entry.put("t", "set").put("v", JSONArray(value.filterIsInstance<String>()))
                    else -> continue
                }
                file.put(key, entry)
            }
            root.put(name, file)
        }
        root.put("lorebooks", JSONArray(lorebooks))
        return if (password.isEmpty()) root.toString(2) else BackupCrypto.lock(root.toString(), password)
    }

    /** The lorebooks in a backup, each as its own JSON. */
    fun lorebooks(input: String, password: String = ""): List<String> {
        val text = if (BackupCrypto.isLocked(input)) BackupCrypto.open(input, password) else input
        val array = JSONObject(text).optJSONArray("lorebooks") ?: return emptyList()
        return List(array.length()) { array.getString(it) }
    }

    /** Returns how many settings were restored. Throws IllegalArgumentException for a file that is not a backup. */
    fun import(input: String, password: String = ""): Int {
        val text = if (BackupCrypto.isLocked(input)) BackupCrypto.open(input, password) else input
        require(text.length <= MAX_CHARS) { "This backup is too large." }
        val root = try {
            JSONObject(text)
        } catch (e: Exception) {
            throw IllegalArgumentException("This is not a Butler backup.", e)
        }
        var restored = 0
        for (name in FILES) {
            val file = root.optJSONObject(name) ?: continue
            val editor = context.getSharedPreferences(name, Context.MODE_PRIVATE).edit()
            val keys = file.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val entry = file.optJSONObject(key) ?: continue
                when (entry.optString("t")) {
                    "b" -> editor.putBoolean(key, entry.getBoolean("v"))
                    "i" -> editor.putInt(key, entry.getInt("v"))
                    "l" -> editor.putLong(key, entry.getLong("v"))
                    "f" -> editor.putFloat(key, entry.getDouble("v").toFloat())
                    "s" -> editor.putString(key, entry.getString("v"))
                    "set" -> {
                        val array = entry.getJSONArray("v")
                        editor.putStringSet(key, HashSet<String>(List(array.length()) { array.getString(it) }))
                    }
                    else -> continue
                }
                restored++
            }
            editor.apply()
        }
        require(restored > 0) { "This backup has no settings in it." }
        return restored
    }

    companion object {
        const val MAX_CHARS = 2_000_000
        val FILES = listOf("butler_prefs", "butler_bookmarks", "butler_bubble_skin", "butler_secrets", "butler_stats", "butler_dice", "butler_ui")
    }
}
