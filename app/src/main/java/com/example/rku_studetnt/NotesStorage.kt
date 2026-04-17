package com.example.rku_studetnt

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

object NotesStorage {
    private const val PREFS_NAME = "notes_prefs"
    private const val KEY_NOTES = "notes_list"

    private fun getPrefs(context: Context): SharedPreferences {
        val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: "default"
        return context.getSharedPreferences("${PREFS_NAME}_$uid", Context.MODE_PRIVATE)
    }

    fun saveNotes(context: Context, notes: List<Note>) {
        val jsonArray = JSONArray()
        for (note in notes) {
            val jsonObject = JSONObject().apply {
                put("id", note.id)
                put("title", note.title)
                put("subject", note.subject)
                put("description", note.description)
            }
            jsonArray.put(jsonObject)
        }
        getPrefs(context).edit().putString(KEY_NOTES, jsonArray.toString()).apply()
    }

    fun getNotes(context: Context): MutableList<Note> {
        val notesJson = getPrefs(context).getString(KEY_NOTES, null) ?: return mutableListOf()
        val notes = mutableListOf<Note>()
        try {
            val jsonArray = JSONArray(notesJson)
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                val id = jsonObject.optString("id", "")
                val title = jsonObject.optString("title", "")
                val subject = jsonObject.optString("subject", "")
                val description = jsonObject.optString("description", "")
                notes.add(Note(id, title, subject, description))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return notes
    }
}
