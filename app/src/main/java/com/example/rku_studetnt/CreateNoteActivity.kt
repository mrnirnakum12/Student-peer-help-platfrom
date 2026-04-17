package com.example.rku_studetnt

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.graphics.Typeface
import android.text.Spannable
import android.text.style.AlignmentSpan
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import android.text.Layout
import androidx.core.text.HtmlCompat

class CreateNoteActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_note)

        val etNoteTitle = findViewById<EditText>(R.id.etNoteTitle)
        val etNoteSubject = findViewById<EditText>(R.id.etNoteSubject)
        val etNoteBody = findViewById<EditText>(R.id.etNoteBody)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }

        findViewById<TextView>(R.id.btnBold).setOnClickListener { formatText(StyleSpan(Typeface.BOLD)) }
        findViewById<TextView>(R.id.btnItalic).setOnClickListener { formatText(StyleSpan(Typeface.ITALIC)) }
        findViewById<TextView>(R.id.btnUnderline).setOnClickListener { formatText(UnderlineSpan()) }
        
        findViewById<ImageView>(R.id.btnAlign).setOnClickListener {
            formatText(AlignmentSpan.Standard(Layout.Alignment.ALIGN_CENTER))
        }

        findViewById<ImageView>(R.id.btnCase).setOnClickListener {
            toggleCase(etNoteBody)
        }

        findViewById<TextView>(R.id.tvSave).setOnClickListener {
            val title = etNoteTitle.text.toString().trim()
            val subject = etNoteSubject.text.toString().trim()
            val description = HtmlCompat.toHtml(etNoteBody.text, HtmlCompat.TO_HTML_PARAGRAPH_LINES_CONSECUTIVE).trim()

            if (title.isEmpty() || description.isEmpty()) {
                Toast.makeText(this, "Title and Body cannot be empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val note = Note(
                id = System.currentTimeMillis().toString(),
                title = title,
                subject = subject,
                description = description
            )

            // Save using SharedPreferences (NotesStorage)
            val currentNotes = NotesStorage.getNotes(this)
            currentNotes.add(0, note) // add to top
            NotesStorage.saveNotes(this, currentNotes)

            Toast.makeText(this, "Note Saved", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun formatText(span: Any) {
        val etNoteBody = findViewById<EditText>(R.id.etNoteBody)
        val start = etNoteBody.selectionStart
        val end = etNoteBody.selectionEnd
        if (start < end) {
            etNoteBody.text.setSpan(span, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }

    private fun toggleCase(editText: EditText) {
        val start = editText.selectionStart
        val end = editText.selectionEnd
        if (start < end) {
            val selectedText = editText.text.substring(start, end)
            val newText = if (selectedText == selectedText.uppercase()) {
                selectedText.lowercase()
            } else {
                selectedText.uppercase()
            }
            editText.text.replace(start, end, newText)
        }
    }
}
