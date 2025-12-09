package com.jacky.post8_398

import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.jacky.post8_398.databinding.ItemBookBinding


class BookAdapter(
    private val books: List<Book>,
    private val onEdit: (Book) -> Unit,
    private val onDelete: (Book) -> Unit,
    private val onChecked: (Book, Boolean) -> Unit
) : RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    class BookViewHolder(private val binding: ItemBookBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(book: Book, onEdit: (Book) -> Unit, onDelete: (Book) -> Unit, onChecked: (Book, Boolean) -> Unit) {
            binding.tvTitle.text = book.title
            binding.tvRelease.text = book.releaseDate
            binding.tvDescription.text = book.description

            binding.cbComplete.setOnCheckedChangeListener(null)

            binding.cbComplete.isChecked = book.isCompleted

            if (book.isCompleted) {
                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvDescription.paintFlags = binding.tvDescription.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

                binding.tvTitle.setTextColor(Color.parseColor("#9E9E9E"))
                binding.tvDescription.setTextColor(Color.parseColor("#BDBDBD"))

                binding.tvRelease.setTextColor(Color.parseColor("#9E9E9E"))
                binding.cvDate.setCardBackgroundColor(Color.parseColor("#EEEEEE"))

            } else {
                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvDescription.paintFlags = binding.tvDescription.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

                binding.tvTitle.setTextColor(Color.BLACK)
                binding.tvDescription.setTextColor(Color.parseColor("#757575"))

                binding.tvRelease.setTextColor(Color.parseColor("#006064"))
                binding.cvDate.setCardBackgroundColor(Color.parseColor("#E0F7FA"))
            }

            binding.cbComplete.setOnCheckedChangeListener { _, isChecked ->
                onChecked(book, isChecked)
            }

            itemView.setOnClickListener { onEdit(book) }
            binding.btnDelete.setOnClickListener { onDelete(book) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = ItemBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        holder.bind(books[position], onEdit, onDelete, onChecked)
    }

    override fun getItemCount() = books.size
}