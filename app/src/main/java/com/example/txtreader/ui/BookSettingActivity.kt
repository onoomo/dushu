package com.example.txtreader.ui

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.txtreader.R
import com.example.txtreader.data.PreferencesManager
import com.example.txtreader.data.BG_PRESETS
import com.example.txtreader.data.ReplaceRule
import com.example.txtreader.data.ReaderSettings
import com.example.txtreader.databinding.ActivitySettingsBinding
import com.example.txtreader.util.TextCleaner
import java.io.File
import java.io.FileOutputStream

class BookSettingActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var prefs: PreferencesManager
    private lateinit var settings: ReaderSettings
    private var rules: MutableList<ReplaceRule> = mutableListOf()

    private val pickFont = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val path = copyFont(uri)
            settings.typefacePath = path
            save()
            toast(getString(R.string.font) + ": " + (uri.lastPathSegment ?: ""))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        prefs = PreferencesManager(this)
        settings = prefs.loadReaderSettings()
        rules = ReplaceRule.deserialize(prefs.replaceRulesRaw).toMutableList()
        if (rules.isEmpty()) rules = TextCleaner.DEFAULT_RULES.toMutableList()
        bindViews()
    }

    private fun bindViews() {
        // 字号
        binding.textSizeLabel.text = getString(R.string.font_size) + " ${settings.textSize.toInt()}"
        binding.seekTextSize.progress = settings.textSize.toInt()
        binding.seekTextSize.max = 40
        binding.seekTextSize.setOnSeekBarChangeListener(simpleListener { p ->
            settings.textSize = p.toFloat().coerceAtLeast(10f)
            binding.textSizeLabel.text = getString(R.string.font_size) + " $p"
            save()
        })

        // 行距
        binding.lineSpacingLabel.text = getString(R.string.line_spacing) + " ${String.format("%.1f", settings.lineSpacing)}"
        binding.seekLineSpacing.progress = (settings.lineSpacing * 10).toInt().coerceIn(0, 30)
        binding.seekLineSpacing.setOnSeekBarChangeListener(simpleListener { p ->
            settings.lineSpacing = (p / 10f).coerceAtLeast(0.5f)
            binding.lineSpacingLabel.text = getString(R.string.line_spacing) + " ${String.format("%.1f", settings.lineSpacing)}"
            save()
        })

        // 段距
        binding.paraSpacingLabel.text = getString(R.string.paragraph_spacing) + " ${settings.paragraphSpacing}"
        binding.seekParaSpacing.progress = settings.paragraphSpacing.coerceIn(0, 80)
        binding.seekParaSpacing.setOnSeekBarChangeListener(simpleListener { p ->
            settings.paragraphSpacing = p
            binding.paraSpacingLabel.text = getString(R.string.paragraph_spacing) + " $p"
            save()
        })

        // 字距
        binding.letterSpacingLabel.text = getString(R.string.letter_spacing) + " ${settings.letterSpacing}"
        binding.seekLetterSpacing.progress = settings.letterSpacing.coerceIn(0, 20)
        binding.seekLetterSpacing.setOnSeekBarChangeListener(simpleListener { p ->
            settings.letterSpacing = p
            binding.letterSpacingLabel.text = getString(R.string.letter_spacing) + " $p"
            save()
        })

        // 边距
        binding.marginLabel.text = getString(R.string.margin) + " ${settings.marginSpace}"
        binding.seekMargin.progress = settings.marginSpace
        binding.seekMargin.setOnSeekBarChangeListener(simpleListener { p ->
            settings.marginSpace = p
            binding.marginLabel.text = getString(R.string.margin) + " $p"
            save()
        })

        setupBgPresets()

        // 字体选择
        binding.btnFont.setOnClickListener { pickFont.launch(arrayOf("application/x-font-ttf", "font/ttf", "application/octet-stream", "*/*")) }

        // 加粗 / 简繁
        binding.switchBold.isChecked = settings.textBold
        binding.switchBold.setOnCheckedChangeListener { _, c -> settings.textBold = c; save() }
        binding.switchTraditional.isChecked = settings.traditional
        binding.switchTraditional.setOnCheckedChangeListener { _, c -> settings.traditional = c; save() }

        // 翻页模式
        val rb = when (settings.pageAnim) {
            1 -> R.id.rbSimulation
            2 -> R.id.rbSlide
            3 -> R.id.rbScroll
            else -> R.id.rbCover
        }
        binding.pageAnimGroup.check(rb)
        binding.pageAnimGroup.setOnCheckedChangeListener { _: RadioGroup, id ->
            settings.pageAnim = when (id) {
                R.id.rbSimulation -> 1
                R.id.rbSlide -> 2
                R.id.rbScroll -> 3
                else -> 0
            }
            save()
        }

        // 净化替换
        binding.switchClean.isChecked = settings.cleanEnabled
        binding.switchClean.setOnCheckedChangeListener { _, c -> settings.cleanEnabled = c; save() }
        binding.btnReplaceRules.setOnClickListener { showRulesDialog() }

        // 其他开关
        binding.switchDayNight.isChecked = settings.timeMode == 1
        binding.switchDayNight.setOnCheckedChangeListener { _, c -> settings.timeMode = if (c) 1 else 0; save() }
        binding.switchAuto.isChecked = settings.autoDayNight
        binding.switchAuto.setOnCheckedChangeListener { _, c -> settings.autoDayNight = c; save() }
        binding.switchPageAnim.isChecked = settings.pageAnimSwitch
        binding.switchPageAnim.setOnCheckedChangeListener { _, c -> settings.pageAnimSwitch = c; save() }
    }

    private fun setupBgPresets() {
        val row = findViewById<LinearLayout>(R.id.bgPresetRow)
        val names = resources.getStringArray(R.array.bg_preset_names)
        BG_PRESETS.forEachIndexed { idx, color ->
            val btn = Button(this)
            btn.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(2, 0, 2, 0)
            }
            btn.text = names.getOrNull(idx) ?: "$idx"
            btn.textSize = 12f
            btn.isAllCaps = false
            btn.setOnClickListener {
                settings.bgPreset = idx
                settings.bgColor = color
                // 跟随背景调整文字明暗
                settings.textColor = if (idx >= 4) 0xFF9E9E9E.toInt() else 0xFF333333.toInt()
                save()
                highlightBgPreset(row)
            }
            row.addView(btn)
        }
        highlightBgPreset(row)
    }

    private fun highlightBgPreset(row: LinearLayout) {
        for (i in 0 until row.childCount) {
            val btn = row.getChildAt(i) as Button
            btn.isSelected = i == settings.bgPreset
            btn.alpha = if (i == settings.bgPreset) 1f else 0.6f
        }
    }

    private fun showRulesDialog() {
        val items = rules.map { rule ->
            val flag = if (rule.enabled) "✔" else "✘"
            (if (rule.isRegex) "[正则] " else "") + "$flag " + rule.pattern + " → " + rule.replacement
        }.toMutableList()
        items += getString(R.string.add_rule)

        AlertDialog.Builder(this)
            .setTitle(R.string.manage_rules)
            .setItems(items.toTypedArray()) { _, which ->
                if (which == rules.size) {
                    showEditRuleDialog(null)
                } else {
                    showRuleOptions(which)
                }
            }
            .setPositiveButton(R.string.done, null)
            .show()
    }

    private fun showRuleOptions(index: Int) {
        val rule = rules[index]
        val opts = arrayOf(
            getString(if (rule.enabled) R.string.disable_rule else R.string.enable_rule),
            getString(R.string.edit),
            getString(R.string.delete)
        )
        AlertDialog.Builder(this)
            .setTitle(rule.pattern)
            .setItems(opts) { _, w ->
                when (w) {
                    0 -> { rule.enabled = !rule.enabled; saveRules() }
                    1 -> showEditRuleDialog(index)
                    2 -> { rules.removeAt(index); saveRules() }
                }
            }
            .show()
    }

    private fun showEditRuleDialog(index: Int?) {
        val isNew = index == null
        val r = if (isNew) ReplaceRule() else rules[index]
        val et = android.widget.EditText(this)
        et.hint = getString(R.string.rule_pattern_hint)
        et.setText(r.pattern)
        val etRep = android.widget.EditText(this)
        etRep.hint = getString(R.string.rule_replacement_hint)
        etRep.setText(r.replacement)
        val cbRegex = android.widget.CheckBox(this)
        cbRegex.text = getString(R.string.use_regex)
        cbRegex.isChecked = r.isRegex
        val cbEnabled = android.widget.CheckBox(this)
        cbEnabled.text = getString(R.string.enable_rule)
        cbEnabled.isChecked = r.enabled

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
            addView(et)
            addView(etRep)
            addView(cbRegex)
            addView(cbEnabled)
        }
        AlertDialog.Builder(this)
            .setTitle(if (isNew) R.string.add_rule else R.string.edit)
            .setView(box)
            .setPositiveButton(R.string.done) { _, _ ->
                r.pattern = et.text.toString()
                r.replacement = etRep.text.toString()
                r.isRegex = cbRegex.isChecked
                r.enabled = cbEnabled.isChecked
                if (r.pattern.isNotEmpty()) {
                    if (isNew) rules.add(r)
                    saveRules()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun saveRules() {
        prefs.replaceRulesRaw = ReplaceRule.serialize(rules)
    }

    private fun copyFont(uri: Uri): String {
        val dir = File(filesDir, "fonts").apply { mkdirs() }
        val name = uri.lastPathSegment?.substringAfterLast('/') ?: "custom.ttf"
        val out = File(dir, name)
        contentResolver.openInputStream(uri).use { input ->
            FileOutputStream(out).use { output -> input?.copyTo(output) }
        }
        return out.absolutePath
    }

    private fun simpleListener(onChange: (Int) -> Unit) = object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) { if (fromUser) onChange(p) }
        override fun onStartTrackingTouch(sb: SeekBar?) {}
        override fun onStopTrackingTouch(sb: SeekBar?) {}
    }

    private fun save() = prefs.saveReaderSettings(settings)
    private fun toast(s: String) = android.widget.Toast.makeText(this, s, android.widget.Toast.LENGTH_SHORT).show()

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
