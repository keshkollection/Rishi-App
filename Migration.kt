package com.rishi.neetos

import android.content.Context
import org.json.JSONObject

/** The Mistake Notebook stores question text, so reworded questions must be renamed there too. */
internal fun migrateMistakes(context: Context) {
    val prefs = context.getSharedPreferences("neetos", Context.MODE_PRIVATE)
    val saved = prefs.getStringSet("mistakes", emptySet()).orEmpty()
    if (saved.isEmpty()) return
    val renames = JSONObject(context.assets.open("question_renames.json").bufferedReader().use { it.readText() })
    val updated = saved.map { renames.optString(it, it) }.toSet()
    if (updated != saved) prefs.edit().putStringSet("mistakes", updated).apply()
}
