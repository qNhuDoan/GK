package com.example.note

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class MainActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var notesList: MutableList<Pair<String, Note>>
    private lateinit var adapter: NoteAdapter
    private var notesListener: ListenerRegistration? = null
    private val currentUser = FirebaseAuth.getInstance().currentUser

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (currentUser?.email != "dpqnhu237@gmail.com") {
            startActivity(Intent(this, ViewOnlyActivity::class.java))
            finish()
            return
        }

        notesList = mutableListOf()
        adapter = NoteAdapter(notesList, this, true)

        val recyclerView = findViewById<RecyclerView>(R.id.rvNotes)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        loadNotes()

        findViewById<Button>(R.id.btnAddNote).setOnClickListener {
            startActivity(Intent(this, AddEditNoteActivity::class.java))
        }

        findViewById<Button>(R.id.btnLogout).setOnClickListener { logout() }
    }

    private fun loadNotes() {
        notesListener = db.collection("notes")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Toast.makeText(this, "Load failed: ${error.message}", Toast.LENGTH_LONG).show()
                    return@addSnapshotListener
                }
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

    private fun logout() {
        FirebaseAuth.getInstance().signOut()
        val intent = Intent(this, LoginActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        notesListener?.remove()
    }
}
