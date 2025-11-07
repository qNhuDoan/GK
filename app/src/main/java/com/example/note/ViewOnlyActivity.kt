package com.example.note

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class ViewOnlyActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var notesList: MutableList<Pair<String, Note>>
    private lateinit var adapter: NoteAdapter
    private var notesListener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_only)

        notesList = mutableListOf()
        adapter = NoteAdapter(notesList, this, false)

        val recyclerView = findViewById<RecyclerView>(R.id.rvNotesView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        loadNotes()

        findViewById<Button>(R.id.btnLogoutView).setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }
    }

    private fun loadNotes() {
        notesListener = db.collection("notes")
            .addSnapshotListener { snapshot, _ ->
                snapshot?.let {
                    notesList.clear()
                    for (doc in it.documents) {
                        doc.toObject(Note::class.java)?.let { note ->
                            notesList.add(Pair(doc.id, note))
                        }
                    }
                    adapter.notifyDataSetChanged()
                }
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        notesListener?.remove()
    }
}
