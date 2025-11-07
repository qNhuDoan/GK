package com.example.note

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.TextUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.note.databinding.ActivityAddEditNoteBinding
import com.google.firebase.firestore.FirebaseFirestore

class AddEditNoteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditNoteBinding
    private val db = FirebaseFirestore.getInstance()
    private var noteKey: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        noteKey = intent.getStringExtra("noteKey")
        noteKey?.let { loadNote(it) }

        binding.etFileUrl.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val url = s.toString()
                if (!TextUtils.isEmpty(url)) {
                    Glide.with(this@AddEditNoteActivity).load(url).into(binding.ivPreview)
                } else binding.ivPreview.setImageDrawable(null)
            }
        })

        binding.btnSave.setOnClickListener { saveNote() }
    }

    private fun loadNote(key: String) {
        db.collection("notes").document(key).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val note = document.toObject(Note::class.java)
                    note?.let {
                        binding.etTitle.setText(it.title)
                        binding.etDescription.setText(it.description)
                        binding.etFileUrl.setText(it.fileUrl)
                        if (!it.fileUrl.isNullOrEmpty())
                            Glide.with(this).load(it.fileUrl).into(binding.ivPreview)
                    }
                }
            }
    }

    private fun saveNote() {
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val fileUrl = binding.etFileUrl.text.toString().trim()

        if (title.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Please enter title and description", Toast.LENGTH_SHORT).show()
            return
        }

        val key = noteKey ?: db.collection("notes").document().id
        val note = Note(title, description, fileUrl)

        db.collection("notes").document(key).set(note)
            .addOnSuccessListener {
                Toast.makeText(this, "Saved!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, MainActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                startActivity(intent)
                finish()
            }
    }
}
