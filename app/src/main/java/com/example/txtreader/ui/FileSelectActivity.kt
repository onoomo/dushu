package com.example.txtreader.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.txtreader.R
import com.example.txtreader.databinding.ActivityFileSelectBinding
import com.example.txtreader.ui.adapter.FileAdapter
import com.example.txtreader.util.FileScanner
import java.io.File

class FileSelectActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFileSelectBinding
    private lateinit var adapter: FileAdapter
    private var currentDir: File = Environment.getExternalStorageDirectory()
    private val selected = mutableSetOf<File>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFileSelectBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = getString(R.string.file_list_mode)

        adapter = FileAdapter { file ->
            if (file.isDirectory) { currentDir = file; refresh() }
            else {
                if (file in selected) selected.remove(file) else selected.add(file)
                Toast.makeText(this, getString(R.string.selected_count, selected.size), Toast.LENGTH_SHORT).show()
            }
        }
        binding.fileRecycler.layoutManager = LinearLayoutManager(this)
        binding.fileRecycler.adapter = adapter

        binding.btnConfirm.setOnClickListener {
            val first = selected.firstOrNull()
            if (first == null) { Toast.makeText(this, R.string.please_select_file, Toast.LENGTH_SHORT).show() }
            else {
                val data = Intent().putExtra("path", first.absolutePath)
                setResult(Activity.RESULT_OK, data); finish()
            }
        }
        refresh()
    }

    private fun refresh() {
        binding.pathText.text = currentDir.absolutePath
        val list = FileScanner.listDir(currentDir)
        adapter.submit(list)
        binding.btnConfirm.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
    }

    override fun onBackPressed() {
        if (currentDir.parentFile != null && currentDir != Environment.getExternalStorageDirectory()) {
            currentDir = currentDir.parentFile!!; refresh()
        } else super.onBackPressed()
    }
}
