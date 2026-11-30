package com.example.txtreader.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.txtreader.data.Book
import com.example.txtreader.databinding.ItemBookBinding
import com.example.txtreader.util.formatFileSize

class BookAdapter(
    private val onClick: (Book) -> Unit
) : RecyclerView.Adapter<BookAdapter.VH>() {

    private val items = mutableListOf<Book>()

    fun submit(list: List<Book>) {
        items.clear(); items.addAll(list); notifyDataSetChanged()
    }

    inner class VH(val binding: ItemBookBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val book = items[position]
        holder.binding.bookName.text = book.name
        holder.binding.bookMeta.text = buildString {
            append(formatFileSize(book.length))
            if (book.progress > 0) append(" · ${(book.progress * 100).toInt()}%")
        }
        holder.itemView.setOnClickListener { onClick(book) }
    }

    override fun getItemCount() = items.size
}
