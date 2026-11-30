package com.example.txtreader.ui

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.PowerManager
import android.view.View
import android.view.WindowManager
import android.widget.SeekBar
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.txtreader.R
import com.example.txtreader.data.BookRepository
import com.example.txtreader.data.PreferencesManager
import com.example.txtreader.data.ReplaceRule
import com.example.txtreader.data.ReaderSettings
import com.example.txtreader.util.TextCleaner
import com.example.txtreader.databinding.ActivityReadBinding
import com.example.txtreader.reader.TxtReader
import com.example.txtreader.util.toast
import kotlinx.coroutines.launch

class ReadActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var binding: ActivityReadBinding
    private lateinit var prefs: PreferencesManager
    private lateinit var repo: BookRepository
    private lateinit var settings: ReaderSettings
    private lateinit var reader: TxtReader
    private var bookPath = ""
    private var bookName = ""
    // 记录加载正文时的净化/简繁状态，设置页返回后据此判断是否需要重新载入
    private var loadedClean = false
    private var loadedTraditional = false

    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null
    private var lastShake = 0L
    private var wakeLock: PowerManager.WakeLock? = null

    private val settingsProvider = object : TxtReader.ReaderSettingsProvider {
        override val textSize get() = settings.textSize
        override val lineSpacing get() = settings.lineSpacing
        override val paragraphSpacing get() = settings.paragraphSpacing
        override val letterSpacing get() = settings.letterSpacing
        override val marginSpace get() = settings.marginSpace
        override val typefacePath get() = settings.typefacePath
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReadBinding.inflate(layoutInflater)
        setContentView(binding.root)

        bookPath = intent.getStringExtra("book_path") ?: ""
        bookName = intent.getStringExtra("book_name") ?: "未命名"
        prefs = PreferencesManager(this)
        repo = BookRepository(this)
        settings = prefs.loadReaderSettings()

        setupViews()
        setupSensor()
        acquireWakeLock()
        loadBook()
    }

    private fun setupViews() {
        binding.readerView.settings = settings
        binding.readerView.onPageChanged = { updatePageInfo() }
        binding.readerView.onTapMenu = { toggleSettingsPanel() }
        binding.readerView.onOpenChapters = { showChapters() }
        binding.readerView.onBrightnessDelta = { delta -> adjustBrightness(delta.toInt()) }

        binding.btnFontDec.setOnClickListener { change { it.textSize = (it.textSize - 2f).coerceAtLeast(10f) } }
        binding.btnFontInc.setOnClickListener { change { it.textSize = (it.textSize + 2f).coerceAtMost(60f) } }
        binding.btnDayNight.setOnClickListener { toggleDayNight() }
        binding.btnChapters.setOnClickListener { showChapters() }
        binding.btnBrightnessDec.setOnClickListener { adjustBrightness(-10) }
        binding.btnBrightnessInc.setOnClickListener { adjustBrightness(10) }
        binding.btnPageWay.setOnClickListener {
            settings.pageWay = if (settings.pageWay == 0) 1 else 0
            toast(if (settings.pageWay == 0) R.string.page_horizontal else R.string.page_vertical)
            saveSettings()
        }
        binding.btnSettings.setOnClickListener { startActivity(Intent(this, BookSettingActivity::class.java)) }

        binding.seekProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                if (fromUser && reader.pageCount > 0) {
                    reader.goTo(p.coerceAtMost(reader.pageCount - 1))
                    binding.readerView.refresh()
                }
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
    }

    private fun loadBook() {
        lifecycleScope.launch {
            val f = java.io.File(bookPath)
            if (!f.exists()) { toast(getString(R.string.book_not_exists, bookName)); finish(); return@launch }
            reader = TxtReader(f, settingsProvider)
            // 净化替换 + 简繁转换：仅在启用时应用
            val activeRules = if (settings.cleanEnabled) {
                val saved = ReplaceRule.deserialize(prefs.replaceRulesRaw)
                if (saved.isEmpty()) TextCleaner.DEFAULT_RULES else saved
            } else emptyList()
            val ok = reader.load(activeRules, settings.traditional)
            if (!ok) { toast("文件读取失败"); finish(); return@launch }
            loadedClean = settings.cleanEnabled
            loadedTraditional = settings.traditional

            binding.readerView.reader = reader
            repaginate()

            val saved = repo.queryReadingList().firstOrNull { it.path == bookPath }
            if (saved != null && saved.progress > 0) reader.seekToProgress(saved.progress)
            binding.readerView.refresh()

            applyTheme()
        }
    }

    /** 设置页返回后，净化/简繁变化导致正文改变时重新载入并尽量保留进度 */
    private fun reloadContent() {
        lifecycleScope.launch {
            val f = java.io.File(bookPath)
            if (!f.exists()) return@launch
            val progress = reader.getProgress()
            val activeRules = if (settings.cleanEnabled) {
                val saved = ReplaceRule.deserialize(prefs.replaceRulesRaw)
                if (saved.isEmpty()) TextCleaner.DEFAULT_RULES else saved
            } else emptyList()
            val ok = reader.load(activeRules, settings.traditional)
            loadedClean = settings.cleanEnabled
            loadedTraditional = settings.traditional
            if (!ok) return@launch
            repaginate()
            reader.seekToProgress(progress)
            binding.readerView.refresh()
            applyTheme()
        }
    }

    private fun repaginate() {
        binding.readerView.post {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = settings.textSize }
            val w = binding.readerView.width
            val h = binding.readerView.height
            if (w > 0 && h > 0) {
                val chars = reader.measureCharsPerPage(paint, w, h, settingsProvider)
                reader.paginate(chars)
                binding.readerView.refresh()
                binding.seekProgress.max = maxOf(0, reader.pageCount - 1)
                updatePageInfo()
            }
        }
    }

    private fun updatePageInfo() {
        binding.pageInfo.text = getString(
            R.string.chapter_progress, reader.getPageIndex() + 1, reader.pageCount
        )
        binding.seekProgress.progress = reader.getPageIndex()
    }

    private fun change(block: (ReaderSettings) -> Unit) {
        block(settings); saveSettings(); applyTheme(); repaginate()
    }

    private fun saveSettings() = prefs.saveReaderSettings(settings)

    private fun applyTheme() {
        val night = settings.timeMode == 1
        binding.readerView.settings = settings
        binding.readerView.setBackgroundColor(if (night) settings.bgColor else settings.bgColor)
        binding.readerView.refresh()
    }

    private fun toggleDayNight() {
        settings.timeMode = if (settings.timeMode == 0) 1 else 0
        settings.bgColor = if (settings.timeMode == 1) 0xFF1A1A1A.toInt() else 0xFFE6E6E6.toInt()
        settings.textColor = if (settings.timeMode == 1) 0xFF9E9E9E.toInt() else 0xFF333333.toInt()
        btnDayNightLabel()
        saveSettings(); applyTheme()
    }

    private fun btnDayNightLabel() {
        binding.btnDayNight.text = getString(if (settings.timeMode == 1) R.string.day_mode else R.string.night_mode)
    }

    private fun adjustBrightness(delta: Int) {
        val current = if (settings.brightnessDay > 0) settings.brightnessDay else 128
        val next = (current + delta).coerceIn(20, 255)
        settings.brightnessDay = next
        val lp = window.attributes
        lp.screenBrightness = next / 255f
        window.attributes = lp
        saveSettings()
    }

    private fun toggleSettingsPanel() {
        binding.settingsPanel.visibility =
            if (binding.settingsPanel.visibility == View.VISIBLE) View.GONE else View.VISIBLE
    }

    private fun showChapters() {
        val chapters = reader.chapters
        if (chapters.isEmpty()) { toast(R.string.chapter_not_loaded); return }
        val titles = chapters.map { it.title }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle(R.string.chapter)
            .setItems(titles) { _, which ->
                val charPos = chapters[which].position
                // 依据每页字符数换算出目标页
                val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = settings.textSize
                }
                val chars = reader.measureCharsPerPage(
                    paint, binding.readerView.width, binding.readerView.height, settingsProvider
                )
                val targetPage = charPos / maxOf(1, chars)
                reader.goTo(targetPage)
                binding.readerView.refresh()
            }
            .show()
    }

    private fun setupSensor() {
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        accelerometer?.let { sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        val x = event.values[0]; val y = event.values[1]; val z = event.values[2]
        val g = 9.81f
        val accel = sqrt(x * x + y * y + z * z) - g
        val now = System.currentTimeMillis()
        if (accel > 12f && now - lastShake > 1000) {
            lastShake = now
            toggleSettingsPanel()
        }
    }

    private fun sqrt(v: Float) = kotlin.math.sqrt(v.toDouble()).toFloat()

    private fun acquireWakeLock() {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.SCREEN_DIM_WAKE_LOCK, "dushu:reader").apply {
            setReferenceCounted(false); acquire()
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun saveProgress() {
        if (!::reader.isInitialized) return
        lifecycleScope.launch {
            repo.updateProgress(
                bookPath, reader.getProgress(), reader.currentChapterTitle(),
                com.example.txtreader.reader.ChapterDetector.serialize(reader.chapters),
                reader.getPageIndex().toLong(), reader.pageCount.toLong()
            )
        }
    }

    override fun onPause() {
        super.onPause()
        saveSettings(); saveProgress()
        sensorManager?.unregisterListener(this)
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.let { sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }
        if (::reader.isInitialized) {
            // 从设置页返回：重新载入设置
            settings = prefs.loadReaderSettings()
            // 净化/简繁状态变了要重新处理正文，再重新分页
            if (settings.cleanEnabled != loadedClean || settings.traditional != loadedTraditional) {
                reloadContent()
            } else {
                applyTheme()
                repaginate()
            }
        }
    }

    override fun onDestroy() {
        wakeLock?.release()
        super.onDestroy()
    }

    override fun onBackPressed() {
        if (binding.settingsPanel.visibility == View.VISIBLE) {
            binding.settingsPanel.visibility = View.GONE
        } else {
            saveProgress()
            super.onBackPressed()
        }
    }
}
