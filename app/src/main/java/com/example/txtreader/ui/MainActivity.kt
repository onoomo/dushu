package com.example.txtreader.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.txtreader.R
import com.example.txtreader.data.Book
import com.example.txtreader.data.BookRepository
import com.example.txtreader.data.PreferencesManager
import com.example.txtreader.databinding.ActivityMainBinding
import com.example.txtreader.ui.adapter.BookAdapter
import com.example.txtreader.util.FileScanner
import com.example.txtreader.util.PinyinUtils
import com.example.txtreader.util.bookNameFromFileName
import com.example.txtreader.util.toast
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var repo: BookRepository
    private lateinit var prefs: PreferencesManager
    private lateinit var adapter: BookAdapter
    private var allBooks: List<Book> = emptyList()

    private val pickFiles = registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) importUris(uris)
    }

    private val requestPerm = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.all { it }) loadBooks() else toast(R.string.permission_needed)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repo = BookRepository(this)
        prefs = PreferencesManager(this)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { binding.drawerLayout.openDrawer(DrawerLayout.START) }

        setupViews()
        if (hasStoragePermission()) loadBooks() else requestPerm.launch(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
            else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE)
        )
    }

    private fun setupViews() {
        adapter = BookAdapter { book -> openBook(book) }
        binding.bookRecycler.layoutManager = LinearLayoutManager(this)
        binding.bookRecycler.adapter = adapter

        binding.fabImport.setOnClickListener { showImportMenu() }

        binding.navView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_import -> showImportMenu()
                R.id.nav_settings -> startActivity(Intent(this, BookSettingActivity::class.java))
                R.id.nav_about -> showAbout()
            }
            binding.drawerLayout.closeDrawers()
            true
        }

        binding.topBanner.setOnClickListener { editTopText() }
        binding.topImage.setOnClickListener { pickTopImage.launch(arrayOf("image/*")) }
    }

    private val pickTopImage = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val path = copyToApp(uri, "top_image")
            prefs.topPicturePath = path
            binding.topImage.setImageURI(uri)
        }
    }

    private fun hasStoragePermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
        else ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
    }

    private fun loadBooks() {
        lifecycleScope.launch {
            val reading = repo.queryReadingList()
            if (reading.isEmpty()) {
                val scanned = FileScanner.scan()
                scanned.forEach { repo.insertAll(it) }
                allBooks = repo.queryAllBooks()
            } else {
                allBooks = reading
            }
            adapter.submit(allBooks)
            binding.emptyHint.visibility = if (allBooks.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }
    }

    private fun showImportMenu() {
        val items = arrayOf(getString(R.string.file_list_mode), getString(R.string.folder_mode))
        AlertDialog.Builder(this)
            .setTitle(R.string.select_operation)
            .setItems(items) { _, which ->
                if (which == 0) pickFiles.launch(arrayOf("text/plain", "*/*"))
                else startActivityForResult(Intent(this, FileSelectActivity::class.java), REQ_FILE_SELECT)
            }
            .show()
    }

    private fun importUris(uris: List<Uri>) {
        toast(R.string.importing)
        lifecycleScope.launch {
            var count = 0
            uris.forEach { uri ->
                val name = uri.lastPathSegment?.bookNameFromFileName() ?: "未命名"
                val path = copyToApp(uri, name + ".txt")
                val book = Book(
                    name = name, path = path, length = java.io.File(path).length(),
                    firstLetter = PinyinUtils.firstLetter(name),
                    lastModifyTime = "", opened = true
                )
                if (repo.findByPath(path) == null) repo.insertAll(book)
                repo.addToReadingList(book)
                count++
            }
            loadBooks()
            toast(getString(R.string.imported_count, count))
        }
    }

    private fun copyToApp(uri: Uri, name: String): String {
        val dir = java.io.File(filesDir, "books").apply { mkdirs() }
        val out = java.io.File(dir, name)
        contentResolver.openInputStream(uri).use { input ->
            java.io.FileOutputStream(out).use { output -> input?.copyTo(output) }
        }
        return out.absolutePath
    }

    private fun editTopText() {
        val input = android.widget.EditText(this).apply { setText(prefs.topText) }
        AlertDialog.Builder(this)
            .setTitle(R.string.file_list_mode)
            .setView(input)
            .setPositiveButton(R.string.done) { _, _ ->
                prefs.topText = input.text.toString()
                binding.topText.text = input.text.toString().ifBlank { getString(R.string.rest_eyes) }
            }
            .show()
    }

    private fun showAbout() {
        val ver = try { packageManager.getPackageInfo(packageName, 0).versionName } catch (e: Exception) { "1.0" }
        AlertDialog.Builder(this)
            .setTitle(R.string.about)
            .setMessage(getString(R.string.about_desc) + "\n\n" + getString(R.string.version, ver))
            .setPositiveButton(R.string.done, null)
            .setNeutralButton(R.string.feedback_email) { _, _ ->
                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${getString(R.string.feedback_email)}"))
                intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.feedback_subject))
                startActivity(intent)
            }
            .show()
    }

    private fun openBook(book: Book) {
        val intent = Intent(this, ReadActivity::class.java).apply {
            putExtra("book_path", book.path)
            putExtra("book_name", book.name)
        }
        startActivity(intent)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_FILE_SELECT && resultCode == Activity.RESULT_OK) {
            val path = data?.getStringExtra("path")
            if (path != null) {
                val f = java.io.File(path)
                val name = f.name.bookNameFromFileName()
                lifecycleScope.launch {
                    val book = Book(name = name, path = path, length = f.length(),
                        firstLetter = PinyinUtils.firstLetter(name), opened = true)
                    repo.insertAll(book); repo.addToReadingList(book); loadBooks()
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_search -> {
                startActivity(Intent(this, SearchTxtActivity::class.java)); true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onResume() {
        super.onResume()
        binding.topText.text = prefs.topText.ifBlank { getString(R.string.rest_eyes) }
        if (prefs.topPicturePath.isNotBlank()) {
            runCatching { binding.topImage.setImageURI(Uri.parse(prefs.topPicturePath)) }
        }
    }

    companion object { const val REQ_FILE_SELECT = 1001 }
}
