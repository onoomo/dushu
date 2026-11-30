package com.example.txtreader.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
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
import com.example.txtreader.util.isNightMode
import com.example.txtreader.util.toast
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var repo: BookRepository
    private lateinit var prefs: PreferencesManager
    private lateinit var adapter: BookAdapter
    private var allBooks: List<Book> = emptyList()

    private val pickFiles = registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) importUris(uris)
    }

    // 启动时立即弹出系统权限申请对话框。权限只用于「扫描内存卡」；
    // 明暗切换/换图/换字/SAF 导入都不依赖它，因此授权与否都正常进入书架，
    // 拒绝后不再弹 toast 打扰，也不把主界面挡住。
    private val requestPerm = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        loadBooks()
    }

    // 顶部背景图选择：选择图片 / 还原系统图片，均走此回调
    private val pickTopImage = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val path = copyToApp(uri, "top_image.jpg")
            prefs.topPicturePath = path
            applyTopImage()
            toast(R.string.select_image)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // 必须在 super.onCreate 之前设置主题，明暗切换靠 recreate 生效
        applyThemeBeforeCreate()

        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 沉浸式：隐藏状态栏，内容延伸到状态栏区域
        setupImmersiveStatusBar()

        repo = BookRepository(this)
        prefs = PreferencesManager(this)

        setupViews()
        applyTopImage()
        applyTopText()

        // 启动即请求权限（弹出系统权限对话框）；已授权则直接加载书架
        if (hasStoragePermission()) {
            loadBooks()
        } else {
            requestPerm.launch(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                    arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
                else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            )
        }
    }

    /** 根据夜间模式设置主题（在 super.onCreate 前调用） */
    private fun applyThemeBeforeCreate() {
        setTheme(if (this.isNightMode()) R.style.Theme_Dushu_NoActionBar_Night else R.style.Theme_Dushu_NoActionBar)
    }

    /** 真正隐藏状态栏：内容延伸到屏幕顶端，状态栏图标完全不显示 */
    private fun setupImmersiveStatusBar() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.statusBars())
        // 从边缘滑动可临时唤出状态栏，松手后自动重新隐藏
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        // 适配挖孔屏/刘海屏：允许内容延伸到挖孔区域（含状态栏一侧），避免顶部留黑边
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
    }

    private fun setupViews() {
        adapter = BookAdapter { book -> openBook(book) }
        binding.bookRecycler.layoutManager = LinearLayoutManager(this)
        binding.bookRecycler.adapter = adapter

        binding.fabImport.setOnClickListener { showImportMenu() }

        // 明暗切换菜单标题随当前模式变化
        binding.navView.menu.findItem(R.id.nav_day_night)?.title =
            getString(if (this.isNightMode()) R.string.day_mode else R.string.night_mode)

        binding.navView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_search -> startActivity(Intent(this, SearchTxtActivity::class.java))
                R.id.nav_import -> showImportMenu()
                R.id.nav_settings -> startActivity(Intent(this, BookSettingActivity::class.java))
                R.id.nav_day_night -> toggleDayNight()
                R.id.nav_about -> showAbout()
            }
            binding.drawerLayout.closeDrawers()
            true
        }

        // 左上角按钮打开侧边栏
        binding.menuButton.setOnClickListener { binding.drawerLayout.openDrawer(GravityCompat.START) }

        // 换图：点击图片弹出「选择操作」
        binding.topImage.setOnClickListener { showImageOptions() }
        // 换字：点击文字进入编辑态
        binding.topTextLabel.setOnClickListener { startEditTopText() }
        binding.topText.setOnClickListener { }
        binding.topTextDone.setOnClickListener { finishEditTopText() }
    }

    // ---------- 换图 ----------
    private fun showImageOptions() {
        val items = arrayOf(getString(R.string.select_image), getString(R.string.restore_image), getString(R.string.cancel))
        AlertDialog.Builder(this)
            .setTitle(R.string.select_operation)
            .setItems(items) { _, which ->
                when (which) {
                    0 -> pickTopImage.launch(arrayOf("image/*"))
                    1 -> restoreDefaultImage()
                    2 -> { /* 取消 */ }
                }
            }
            .show()
    }

    private fun restoreDefaultImage() {
        prefs.topPicturePath = ""
        applyTopImage()
        toast(R.string.restore_image)
    }

    private fun applyTopImage() {
        val path = prefs.topPicturePath
        if (path.isNotBlank() && File(path).exists()) {
            runCatching {
                binding.topImage.setImageBitmap(decodeSampledBitmap(path))
            }.onFailure { binding.topImage.setImageResource(R.drawable.top_default) }
        } else {
            binding.topImage.setImageResource(R.drawable.top_default)
        }
    }

    /** 按 View 尺寸缩放解码，避免大图 OOM */
    private fun decodeSampledBitmap(path: String): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        val dm = resources.displayMetrics
        val targetW = if (binding.topImage.width > 0) binding.topImage.width else dm.widthPixels
        val targetH = if (binding.topImage.height > 0) binding.topImage.height else dm.heightPixels / 3
        val scale = maxOf(bounds.outWidth / targetW, bounds.outHeight / targetH, 1)
        return BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = scale })
            ?: throw IllegalArgumentException("无法解码图片")
    }

    // ---------- 换字 ----------
    private fun startEditTopText() {
        binding.topEditPanel.visibility = View.VISIBLE
        binding.topTextLabel.visibility = View.GONE
        binding.topText.setText(prefs.topText.ifBlank { getString(R.string.rest_eyes) })
        binding.topText.requestFocus()
        binding.topText.setSelection(binding.topText.text?.length ?: 0)
    }

    private fun finishEditTopText() {
        val text = binding.topText.text.toString()
        prefs.topText = text
        binding.topTextLabel.text = text.ifBlank { getString(R.string.rest_eyes) }
        binding.topEditPanel.visibility = View.GONE
        binding.topTextLabel.visibility = View.VISIBLE
        hideKeyboard()
    }

    private fun applyTopText() {
        binding.topTextLabel.text = prefs.topText.ifBlank { getString(R.string.rest_eyes) }
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
        imm.hideSoftInputFromWindow(binding.topText.windowToken, 0)
    }

    // ---------- 明暗切换 ----------
    private fun toggleDayNight() {
        val night = !this.isNightMode()
        prefs.timeMode = if (night) 1 else 0
        // 重新创建 Activity 以应用新主题
        recreate()
    }

    // ---------- 书架与导入 ----------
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
            binding.emptyHint.visibility = if (allBooks.isEmpty()) View.VISIBLE else View.GONE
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
                    name = name, path = path, length = File(path).length(),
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
        val dir = File(filesDir, "books").apply { mkdirs() }
        val out = File(dir, name)
        contentResolver.openInputStream(uri).use { input ->
            FileOutputStream(out).use { output -> input?.copyTo(output) }
        }
        return out.absolutePath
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
                val f = File(path)
                val name = f.name.bookNameFromFileName()
                lifecycleScope.launch {
                    val book = Book(name = name, path = path, length = f.length(),
                        firstLetter = PinyinUtils.firstLetter(name), opened = true)
                    repo.insertAll(book); repo.addToReadingList(book); loadBooks()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        applyTopText()
        applyTopImage()
    }

    companion object { const val REQ_FILE_SELECT = 1001 }
}
