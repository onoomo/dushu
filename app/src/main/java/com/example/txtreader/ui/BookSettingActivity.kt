package com.example.txtreader.ui

import android.os.Bundle
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import com.example.txtreader.data.PreferencesManager
import com.example.txtreader.databinding.ActivitySettingsBinding

class BookSettingActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var prefs: PreferencesManager
    private lateinit var settings: com.example.txtreader.data.ReaderSettings

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        prefs = PreferencesManager(this)
        settings = prefs.loadReaderSettings()
        bindViews()
    }

    private fun bindViews() {
        binding.seekTextSize.progress = settings.textSize.toInt()
        binding.textSizeLabel.text = getString(com.example.txtreader.R.string.font_size) + " ${settings.textSize.toInt()}"
        binding.seekTextSize.setOnSeekBarChangeListener(simpleListener { p ->
            settings.textSize = p.toFloat().coerceAtLeast(10f)
            binding.textSizeLabel.text = getString(com.example.txtreader.R.string.font_size) + " $p"
            save()
        })

        binding.seekLineSpacing.progress = (settings.lineSpacing * 10).toInt()
        binding.seekLineSpacing.setOnSeekBarChangeListener(simpleListener { p ->
            settings.lineSpacing = (p / 10f).coerceAtLeast(0.8f)
            save()
        })

        binding.seekMargin.progress = settings.marginSpace
        binding.seekMargin.setOnSeekBarChangeListener(simpleListener { p ->
            settings.marginSpace = p; save()
        })

        binding.switchDayNight.isChecked = settings.timeMode == 1
        binding.switchDayNight.setOnCheckedChangeListener { _, checked ->
            settings.timeMode = if (checked) 1 else 0; save()
        }
        binding.switchAuto.isChecked = settings.autoDayNight
        binding.switchAuto.setOnCheckedChangeListener { _, checked -> settings.autoDayNight = checked; save() }
        binding.switchPageAnim.isChecked = settings.pageAnimSwitch
        binding.switchPageAnim.setOnCheckedChangeListener { _, checked -> settings.pageAnimSwitch = checked; save() }
        binding.switchPageWay.isChecked = settings.pageWay == 1
        binding.switchPageWay.setOnCheckedChangeListener { _, checked ->
            settings.pageWay = if (checked) 1 else 0; save()
        }
    }

    private fun simpleListener(onChange: (Int) -> Unit) = object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) { if (fromUser) onChange(p) }
        override fun onStartTrackingTouch(sb: SeekBar?) {}
        override fun onStopTrackingTouch(sb: SeekBar?) {}
    }

    private fun save() = prefs.saveReaderSettings(settings)

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
