package com.example.txtreader.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.txtreader.R
import java.io.File

class FileAdapter(
    private val onFileClick: (File) -> Unit
) : RecyclerView.Adapter<FileAdapter.VH>() {

    private val items = mutableListOf<File>()

    fun submit(list: List<File>) { items.clear(); items.addAll(list); notifyDataSetChanged() }

    inner class VH(val view: TextView) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val tv = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_1, parent, false) as TextView
        return VH(tv)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val f = items[position]
        holder.view.text = if (f.isDirectory) "📁 ${f.name}" else f.name
        holder.view.setOnClickListener { onFileClick(f) }
    }

    override fun getItemCount() = items.size
}
