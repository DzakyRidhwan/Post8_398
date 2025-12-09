package com.jacky.post8_398

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.jacky.post8_398.databinding.ActivityMainBinding


class MainActivity : AppCompatActivity() {

    private lateinit var rvBooks: RecyclerView
    private lateinit var booksRef : DatabaseReference
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        rvBooks = binding.rvBooks
        rvBooks.layoutManager = LinearLayoutManager(this)

        booksRef = FirebaseDatabase.getInstance().getReference("books")

        fetchData()
        setupAddButton()
    }

    private fun fetchData() {
        booksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val books = mutableListOf<Book>()
                for (data in snapshot.children) {
                    val book = data.getValue(Book::class.java)
                    book?.id = data.key // Simpan ID
                    book?.let { books.add(it) }
                }

                if (books.isEmpty()) {
                    binding.rvBooks.visibility = View.GONE
                    binding.layoutEmpty.visibility = View.VISIBLE
                } else {
                    binding.rvBooks.visibility = View.VISIBLE
                    binding.layoutEmpty.visibility = View.GONE
                }

                rvBooks.adapter = BookAdapter(books,
                    onEdit = { book ->
                        AddBookDialog(this@MainActivity, booksRef, book).show()
                    },
                    onDelete = { book ->
                        showDeleteConfirmation(book)
                    },
                    onChecked = { book, isChecked ->
                        book.id?.let { id ->
                            booksRef.child(id).child("completed").setValue(isChecked)
                                .addOnSuccessListener {
                                    val pesan = if (isChecked) "Tugas selesai" else "Tugas aktif kembali"
                                    Toast.makeText(this@MainActivity, pesan, Toast.LENGTH_SHORT).show()
                                }
                        }
                    }
                )
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showDeleteConfirmation(book: Book) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Tugas")
            .setMessage("Hapus tugas '${book.title}'?")
            .setPositiveButton("Hapus") { _, _ ->
                book.id?.let { id ->
                    booksRef.child(id).removeValue()
                        .addOnSuccessListener {
                            Toast.makeText(this, "Tugas dihapus", Toast.LENGTH_SHORT).show()
                        }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun setupAddButton() {
        binding.fabAddBooks.setOnClickListener {
            AddBookDialog(this, booksRef, null).show()
        }
    }
}