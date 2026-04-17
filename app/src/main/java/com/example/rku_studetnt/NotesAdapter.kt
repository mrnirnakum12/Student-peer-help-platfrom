package com.example.rku_studetnt

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.core.text.HtmlCompat

class NotesAdapter(
    private var notesList: MutableList<Note>,
    private val onDeleteClick: (Note, Int) -> Unit
) : RecyclerView.Adapter<NotesAdapter.NoteViewHolder>() {

    class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNoteTitle: TextView = itemView.findViewById(R.id.tvNoteTitle)
        val tvNoteSubject: TextView = itemView.findViewById(R.id.tvNoteSubject)
        val tvNoteDescription: TextView = itemView.findViewById(R.id.tvNoteDescription)
        val ivDeleteNote: ImageView = itemView.findViewById(R.id.ivDeleteNote)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notesList[position]
        holder.tvNoteTitle.text = note.title
        holder.tvNoteSubject.text = note.subject
        holder.tvNoteDescription.text = HtmlCompat.fromHtml(
            note.description ?: "", 
            HtmlCompat.FROM_HTML_MODE_COMPACT
        )

        holder.ivDeleteNote.setOnClickListener {
            onDeleteClick(note, holder.adapterPosition)
        }
    }

    override fun getItemCount(): Int {
        return notesList.size
    }

    fun updateData(newNotesList: MutableList<Note>) {
        this.notesList = newNotesList
        notifyDataSetChanged()
    }
}
