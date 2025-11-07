package com.example.note

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FirebaseFirestore

class NoteAdapter(
    private val notes: List<Pair<String, Note>>,
    private val context: Context,
    private val isAdmin: Boolean // phân quyền
) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val ivFile: ImageView = itemView.findViewById(R.id.ivFile)
        val btnEdit: Button = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val (key, note) = notes[position]

        holder.tvTitle.text = note.title ?: ""
        holder.tvDescription.text = note.description ?: ""

        note.fileUrl?.takeIf { it.isNotEmpty() }?.let { url ->
            Glide.with(context).load(url).into(holder.ivFile)
        } ?: run { holder.ivFile.setImageDrawable(null) }

        // Chỉ admin mới thấy nút edit/delete
        holder.btnEdit.visibility = if (isAdmin) View.VISIBLE else View.GONE
        holder.btnDelete.visibility = if (isAdmin) View.VISIBLE else View.GONE

        holder.btnEdit.setOnClickListener {
            val intent = Intent(context, AddEditNoteActivity::class.java)
            intent.putExtra("noteKey", key)
            context.startActivity(intent)
        }

        holder.btnDelete.setOnClickListener {
            FirebaseFirestore.getInstance().collection("notes")
                .document(key)
                .delete()
        }
    }

    override fun getItemCount(): Int = notes.size
}
