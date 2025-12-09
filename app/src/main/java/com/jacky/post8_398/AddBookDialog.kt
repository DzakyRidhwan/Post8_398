package com.jacky.post8_398

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import com.jacky.post8_398.databinding.UploadDialogBinding

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddBookDialog(
    private val context: Context,
    private val booksRef: DatabaseReference,
    private val existingBook: Book? = null
) {

    fun show() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        if (existingBook != null) {
            dialogBinding.editTextTitleBook.setText(existingBook.title)
            dialogBinding.editTextDescription.setText(existingBook.description)
            dialogBinding.editTextRelease.setText(existingBook.releaseDate)
        }

        dialogBinding.editTextRelease.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(context, { _, year, month, day ->
                val selectedDate = Calendar.getInstance()
                selectedDate.set(year, month, day)

                val dateFormat = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
                dialogBinding.editTextRelease.setText(dateFormat.format(selectedDate.time))

            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        val titleDialog = if (existingBook == null) "Tambah Tugas" else "Edit Tugas"
        val btnText = if (existingBook == null) "Tambah" else "Simpan"

        MaterialAlertDialogBuilder(context)
            .setTitle(titleDialog)
            .setView(dialogBinding.root)
            .setPositiveButton(btnText) { _, _ ->
                val title = dialogBinding.editTextTitleBook.text.toString()
                val release = dialogBinding.editTextRelease.text.toString()
                val description = dialogBinding.editTextDescription.text.toString()

                if (title.isEmpty() || release.isEmpty()) {
                    Toast.makeText(context, "Mohon lengkapi data wajib!", Toast.LENGTH_SHORT).show()
                } else {
                    if (existingBook == null) {
                        saveData(title, release, description)
                    } else {
                        updateData(existingBook.id, title, release, description, existingBook.isCompleted)
                    }
                }
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun saveData(title: String, release: String, description: String) {
        val id = booksRef.push().key
        val newBook = Book(id, title, description, release, false)
        id?.let { booksRef.child(it).setValue(newBook) }
        Toast.makeText(context, "Tugas ditambahkan", Toast.LENGTH_SHORT).show()
    }

    private fun updateData(id: String?, title: String, release: String, description: String, isCompleted: Boolean) {
        if (id != null) {
            val updatedBook = Book(id, title, description, release, isCompleted)
            booksRef.child(id).setValue(updatedBook)
            Toast.makeText(context, "Tugas diperbarui", Toast.LENGTH_SHORT).show()
        }
    }
}