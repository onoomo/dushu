package com.example.txtreader.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.txtreader.R
import com.example.txtreader.data.BookRepository
import com.example.txtreader.databinding.ActivitySearchBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class SearchTxtActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchBinding
    private lateinit var repo: BookRepository
    private val results = mutableListOf<Result>()
    private lateinit var adapter: ResultAdapter

    data class Result(val bookName: String, val line: String, val path: String)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = getString(R.string.search)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        repo = BookRepository(this)

        adapter = ResultAdapter(results)
        binding.resultRecycler.layoutManager = LinearLayoutManager(this)
        binding.resultRecycler.adapter = adapter

        binding.searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) { search(s?.toString().orEmpty()) }
        })
    }

    private fun search(query: String) {
        if (query.length < 2) { results.clear(); adapter.notifyDataSetChanged(); return }
        CoroutineScope(Dispatchers.Main).launch {
            val r = withContext(Dispatchers.IO) {
                val found = mutableListOf<Result>()
                repo.queryReadingList().take(20).forEach { book ->
                    val f = File(book.path)
                    if (!f.exists()) return@forEach
                    val charset = com.example.txtreader.reader.CharsetDetector.detect(f)
                    val text = f.readText(charset = java.nio.charset.Charset.forName(charset))
                    var from = 0
                    var count = 0
                    while (count < 5) {
                        val idx = text.indexOf(query, from, ignoreCase = true)
                        if (idx < 0) break
                        val lineStart = text.lastIndexOf('\n', idx).let { if (it < 0) 0 else it + 1 }
                        val lineEnd = text.indexOf('\n', idx).let { if (it < 0) text.length else it }
                        found += Result(book.name, text.substring(lineStart, lineEnd).take(120), book.path)
                        from = idx + query.length; count++
                    }
                }
                found
            }
            results.clear(); results.addAll(r); adapter.notifyDataSetChanged()
            binding.noResult.visibility = if (r.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    inner class ResultAdapter(private val list: List<Result>) :
        RecyclerView.Adapter<ResultAdapter.VH>() {
        inner class VH(val view: TextView) : RecyclerView.ViewHolder(view)
        override fun onCreateViewHolder(p: ViewGroup, v: Int): VH {
            val tv = LayoutInflater.from(p.context).inflate(android.R.layout.simple_list_item_1, p, false) as TextView
            return VH(tv)
        }
        override fun onBindViewHolder(h: VH, p: Int) {
            val r = list[p]
            h.view.text = "${r.bookName}\n${r.line}"
            h.view.setOnClickListener {
                val intent = Intent(this@SearchTxtActivity, ReadActivity::class.java).apply {
                    putExtra("book_path", r.path); putExtra("book_name", r.bookName)
                }
                startActivity(intent)
            }
        }
        override fun getItemCount() = list.size
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
