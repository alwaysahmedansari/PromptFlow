package com.promptflow.app
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
class Store(context: Context) {
 private val prefs = context.getSharedPreferences("promptflow", Context.MODE_PRIVATE)
 fun scripts(): List<Script> = runCatching {
  val arr = JSONArray(prefs.getString("scripts", "[]") ?: "[]")
  List(arr.length()) { i -> val o = arr.getJSONObject(i); Script(o.getString("id"), o.getString("title"), o.getString("body"), o.getLong("updated")) }.sortedByDescending { it.updated }
 }.getOrDefault(emptyList())
 fun save(scripts: List<Script>) {
  val arr = JSONArray(); scripts.forEach { arr.put(JSONObject().put("id",it.id).put("title",it.title).put("body",it.body).put("updated",it.updated)) }
  prefs.edit().putString("scripts",arr.toString()).apply()
 }
 fun settings() = PromptSettings(prefs.getFloat("speed",42f),prefs.getFloat("font",25f),prefs.getFloat("opacity",.86f),prefs.getFloat("height",210f),prefs.getInt("theme",0))
 fun saveSettings(s: PromptSettings) { prefs.edit().putFloat("speed",s.speed).putFloat("font",s.font).putFloat("opacity",s.opacity).putFloat("height",s.height).putInt("theme",s.theme).apply() }
}
