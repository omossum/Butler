package com.cherry.butler.core.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/** Things only some characters know, per chat, kept on the device. */
@Singleton
class SecretsStore @Inject constructor(@ApplicationContext context: Context) {
    data class Secret(val who: String, val what: String, val revealed: Boolean = false)
    data class Notes(val present: String = "", val place: String = "", val time: String = "", val characters: String = "")

    fun notes(chatId: Long): Notes = Notes(
        prefs.getString("present_$chatId", "").orEmpty(), prefs.getString("place_$chatId", "").orEmpty(),
        prefs.getString("time_$chatId", "").orEmpty(), prefs.getString("people_$chatId", "").orEmpty(),
    )

    fun setNotes(chatId: Long, n: Notes) {
        prefs.edit().putString("present_$chatId", n.present).putString("place_$chatId", n.place)
            .putString("time_$chatId", n.time).putString("people_$chatId", n.characters).apply()
    }

    private val prefs = context.getSharedPreferences("butler_secrets", Context.MODE_PRIVATE)

    fun get(chatId: Long): List<Secret> = runCatching {
        val array = JSONArray(prefs.getString("chat_$chatId", "[]"))
        List(array.length()) { array.getJSONObject(it).let { o -> Secret(o.getString("who"), o.getString("what"), o.optBoolean("open")) } }
    }.getOrDefault(emptyList())

    fun set(chatId: Long, secrets: List<Secret>) {
        val array = JSONArray()
        secrets.forEach { array.put(JSONObject().put("who", it.who).put("what", it.what).put("open", it.revealed)) }
        prefs.edit().putString("chat_$chatId", array.toString()).apply()
    }

    fun clear(chatId: Long) {
        val editor = prefs.edit()
        listOf("chat_", "present_", "place_", "time_", "people_").forEach { editor.remove("$it$chatId") }
        editor.apply()
    }

    /** The notes sent with each reply request, or null when the chat has none. */
    fun instructionFor(chatId: Long): String? {
        val out = mutableListOf<String>()
        val n = notes(chatId)
        val scene = listOf("Present" to n.present, "Place" to n.place, "Time" to n.time, "Character notes" to n.characters)
            .filter { it.second.isNotBlank() }
        if (scene.isNotEmpty()) out += "(OOC: Current scene.\n" + scene.joinToString("\n") { "${it.first}: ${it.second}" } + ")"
        val (open, hidden) = get(chatId).partition { it.revealed }
        if (hidden.isNotEmpty()) {
            out += "(OOC: Private knowledge. Only the named characters and the user know each item. No other character " +
                "may know, mention, hint at or act on it unless they learn it in the story.\n" +
                hidden.joinToString("\n") { "- ${it.who}: ${it.what}" } + ")"
        }
        if (open.isNotEmpty()) out += "(OOC: Now known to everyone: " + open.joinToString("; ") { it.what } + ")"
        return out.joinToString("\n\n").ifEmpty { null }
    }
}
