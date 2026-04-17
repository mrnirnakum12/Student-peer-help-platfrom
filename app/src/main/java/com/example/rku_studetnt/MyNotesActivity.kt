package com.example.rku_studetnt

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MyNotesActivity : AppCompatActivity() {

    private lateinit var rvNotes: RecyclerView
    private lateinit var notesAdapter: NotesAdapter
    private var notesList: MutableList<Note> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_notes)

        rvNotes = findViewById(R.id.rvNotes)
        rvNotes.layoutManager = LinearLayoutManager(this)

        notesAdapter = NotesAdapter(notesList) { note, position ->
            deleteNotePrompt(note)
        }
        rvNotes.adapter = notesAdapter

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        findViewById<FloatingActionButton>(R.id.fabAddNote).setOnClickListener {
            startActivity(Intent(this, CreateNoteActivity::class.java))
        }

        setupBottomNavigation()
    }

    override fun onResume() {
        super.onResume()
        loadNotesFromStorage()
    }

    private fun loadNotesFromStorage() {
        notesList.clear()
        notesList.addAll(NotesStorage.getNotes(this))
        notesAdapter.notifyDataSetChanged()
        updateEmptyView()
    }

    private fun deleteNotePrompt(note: Note) {
        AlertDialog.Builder(this)
            .setTitle("Delete Note")
            .setMessage("Are you sure you want to delete this note?")
            .setPositiveButton("Yes") { _, _ ->
                val currentNotes = NotesStorage.getNotes(this)
                val target = currentNotes.find { it.id == note.id }
                if (target != null) {
                    currentNotes.remove(target)
                    NotesStorage.saveNotes(this, currentNotes)
                    loadNotesFromStorage()
                    Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun updateEmptyView() {
        // Implementation depends on if there's a tvEmpty in activity_my_notes.xml
    }

    private fun setupBottomNavigation() {
        findViewById<ImageView>(R.id.ivHome).setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
        }
        findViewById<ImageView>(R.id.ivNotes).setOnClickListener {
            // Already on Notes
        }
        findViewById<ImageView>(R.id.ivCalendar).setOnClickListener {
            startActivity(Intent(this, CalendarActivity::class.java))
        }
        findViewById<ImageView>(R.id.ivExperiences).setOnClickListener {
            startActivity(Intent(this, ExperienceActivity::class.java))
        }
        findViewById<ImageView>(R.id.ivProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }
}
