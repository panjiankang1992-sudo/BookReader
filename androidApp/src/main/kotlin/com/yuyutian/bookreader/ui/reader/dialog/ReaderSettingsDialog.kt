package com.yuyutian.bookreader.ui.reader.dialog

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.switchmaterial.SwitchMaterial
import com.yuyutian.bookreader.R
import com.yuyutian.bookreader.ui.ReaderConfig

/**
 * 阅读设置对话框
 * 对齐开源阅读(Legado)的完整设置项
 */
class ReaderSettingsDialog : DialogFragment() {

    private var listener: SettingsListener? = null
    private var currentConfig: ReaderConfig = ReaderConfig()

    interface SettingsListener {
        fun onConfigChanged(config: ReaderConfig)
        fun getCurrentConfig(): ReaderConfig
    }

    fun setSettingsListener(listener: SettingsListener) {
        this.listener = listener
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.FullScreenDialog)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState).apply {
            window?.apply {
                setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT
                )
                setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return try {
            inflater.inflate(R.layout.dialog_reader_settings, container, false)
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error inflating layout", e)
            null
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        android.util.Log.d(TAG, "onViewCreated start")

        try {
            // 获取当前配置
            android.util.Log.d(TAG, "Getting current config")
            currentConfig = listener?.getCurrentConfig() ?: ReaderConfig()

            android.util.Log.d(TAG, "Calling initViews")
            initViews(view)
            android.util.Log.d(TAG, "initViews done")

            android.util.Log.d(TAG, "Calling bindConfig")
            bindConfig(view)
            android.util.Log.d(TAG, "bindConfig done")
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error initializing views", e)
        }
        android.util.Log.d(TAG, "onViewCreated end")
    }

    private fun initViews(view: View) {
        android.util.Log.d(TAG, "initViews: btnBack")
        val btnBack: ImageButton = view.findViewById(R.id.btnBack)
        btnBack.setOnClickListener { dismiss() }

        android.util.Log.d(TAG, "initViews: pageModeGroup")
        // 翻页模式
        val pageModeGroup: ChipGroup = view.findViewById(R.id.pageModeGroup)
        pageModeGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            currentConfig.pageTurnMode = when (checkedIds[0]) {
                R.id.chipScroll -> ReaderConfig.MODE_SCROLL
                R.id.chipTap -> ReaderConfig.MODE_TAP
                R.id.chipSimulation -> ReaderConfig.MODE_SIMULATION
                else -> ReaderConfig.MODE_SCROLL
            }
            saveConfig()
        }

        // 字体大小
        android.util.Log.d(TAG, "initViews: fontSizeSeekBar")
        val fontSizeSeekBar: SeekBar = view.findViewById(R.id.fontSizeSeekBar)
        val fontSizeValue: TextView = view.findViewById(R.id.fontSizeValue)
        fontSizeSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    currentConfig.fontSize = 12 + progress
                    fontSizeValue.text = "${currentConfig.fontSize}sp"
                    saveConfig()
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // 背景颜色
        android.util.Log.d(TAG, "initViews: setupBgOptions start")
        setupBgOptions(view)
        android.util.Log.d(TAG, "initViews: setupBgOptions end")

        // 行间距
        android.util.Log.d(TAG, "initViews: lineSpacingSeekBar")
        val lineSpacingSeekBar: SeekBar = view.findViewById(R.id.lineSpacingSeekBar)
        val lineSpacingValue: TextView = view.findViewById(R.id.lineSpacingValue)
        lineSpacingSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    currentConfig.lineSpacing = progress
                    lineSpacingValue.text = "${progress}dp"
                    saveConfig()
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // 段间距
        val paragraphSpacingSeekBar: SeekBar = view.findViewById(R.id.paragraphSpacingSeekBar)
        val paragraphSpacingValue: TextView = view.findViewById(R.id.paragraphSpacingValue)
        paragraphSpacingSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    currentConfig.paragraphSpacing = progress
                    paragraphSpacingValue.text = "${progress}dp"
                    saveConfig()
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // 首行缩进
        val firstLineIndentSwitch: SwitchMaterial = view.findViewById(R.id.firstLineIndentSwitch)
        firstLineIndentSwitch.setOnCheckedChangeListener { _, isChecked ->
            currentConfig.firstLineIndent = isChecked
            saveConfig()
        }

        // 系统亮度
        val systemBrightnessSwitch: SwitchMaterial = view.findViewById(R.id.systemBrightnessSwitch)
        systemBrightnessSwitch.setOnCheckedChangeListener { _, isChecked ->
            currentConfig.useSystemBrightness = isChecked
            saveConfig()
        }

        // 护眼模式
        val eyeProtectionSwitch: SwitchMaterial = view.findViewById(R.id.eyeProtectionSwitch)
        eyeProtectionSwitch.setOnCheckedChangeListener { _, isChecked ->
            currentConfig.eyeProtection = isChecked
            saveConfig()
        }

        // 保持亮屏
        val keepScreenOnSwitch: SwitchMaterial = view.findViewById(R.id.keepScreenOnSwitch)
        keepScreenOnSwitch.setOnCheckedChangeListener { _, isChecked ->
            currentConfig.keepScreenOn = isChecked
            saveConfig()
        }

        // 自动翻页
        val autoPageSwitch: SwitchMaterial = view.findViewById(R.id.autoPageSwitch)
        val autoPageContainer: View = view.findViewById(R.id.autoPageContainer)
        val autoPageInterval: TextView = view.findViewById(R.id.autoPageInterval)
        val autoPageIntervalSeekBar: SeekBar = view.findViewById(R.id.autoPageIntervalSeekBar)

        autoPageSwitch.setOnCheckedChangeListener { _, isChecked ->
            currentConfig.autoPage = isChecked
            autoPageInterval.visibility = if (isChecked) View.VISIBLE else View.GONE
            autoPageIntervalSeekBar.visibility = if (isChecked) View.VISIBLE else View.GONE
            saveConfig()
        }

        autoPageIntervalSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    currentConfig.autoPageInterval = progress
                    autoPageInterval.text = "翻页间隔: ${progress}秒"
                    saveConfig()
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setupBgOptions(view: View) {
        android.util.Log.d(TAG, "setupBgOptions: bgOption0")
        val bgOption0 = view.findViewById<View>(R.id.bgOption0)
        android.util.Log.d(TAG, "setupBgOptions: bgOption1")
        val bgOption1 = view.findViewById<View>(R.id.bgOption1)
        android.util.Log.d(TAG, "setupBgOptions: bgOption2")
        val bgOption2 = view.findViewById<View>(R.id.bgOption2)
        android.util.Log.d(TAG, "setupBgOptions: bgOption3")
        val bgOption3 = view.findViewById<View>(R.id.bgOption3)
        android.util.Log.d(TAG, "setupBgOptions: bgChecks")
        val bgCheck0 = view.findViewById<View>(R.id.bgCheck0)
        val bgCheck1 = view.findViewById<View>(R.id.bgCheck1)
        val bgCheck2 = view.findViewById<View>(R.id.bgCheck2)
        val bgCheck3 = view.findViewById<View>(R.id.bgCheck3)
        android.util.Log.d(TAG, "setupBgOptions: bgOptionLabel")
        val bgOptionLabel: TextView = view.findViewById(R.id.bgOptionLabel)

        val bgOptions = listOf(
            Pair(bgOption0, Pair(0, "默认（米黄）")),
            Pair(bgOption1, Pair(1, "白色")),
            Pair(bgOption2, Pair(2, "护眼绿")),
            Pair(bgOption3, Pair(3, "夜间"))
        )
        val checks = listOf(bgCheck0, bgCheck1, bgCheck2, bgCheck3)

        android.util.Log.d(TAG, "setupBgOptions: forEachIndexed")
        bgOptions.forEachIndexed { index, (bgView, config) ->
            bgView?.setOnClickListener {
                currentConfig.bgColorIndex = config.first
                updateBgSelection(index, checks, bgOptionLabel, config.second)
                saveConfig()
            }
        }
        android.util.Log.d(TAG, "setupBgOptions: done")
    }

    private fun updateBgSelection(selectedIndex: Int, checks: List<View>, label: TextView, labelText: String) {
        checks.forEachIndexed { index, check ->
            check.visibility = if (index == selectedIndex) View.VISIBLE else View.GONE
        }
        label.text = labelText
    }

    private fun bindConfig(view: View) {
        // 翻页模式
        val pageModeGroup: ChipGroup = view.findViewById(R.id.pageModeGroup)
        when (currentConfig.pageTurnMode) {
            ReaderConfig.MODE_SCROLL -> pageModeGroup.check(R.id.chipScroll)
            ReaderConfig.MODE_TAP -> pageModeGroup.check(R.id.chipTap)
            ReaderConfig.MODE_SIMULATION -> pageModeGroup.check(R.id.chipSimulation)
        }

        // 字体大小
        val fontSizeSeekBar: SeekBar = view.findViewById(R.id.fontSizeSeekBar)
        val fontSizeValue: TextView = view.findViewById(R.id.fontSizeValue)
        fontSizeSeekBar.progress = currentConfig.fontSize - 12
        fontSizeValue.text = "${currentConfig.fontSize}sp"

        // 背景颜色
        val checks = listOf(
            view.findViewById<View>(R.id.bgCheck0),
            view.findViewById<View>(R.id.bgCheck1),
            view.findViewById<View>(R.id.bgCheck2),
            view.findViewById<View>(R.id.bgCheck3)
        )
        val bgOptionLabel: TextView = view.findViewById(R.id.bgOptionLabel)
        val labels = listOf("默认（米黄）", "白色", "护眼绿", "夜间")
        updateBgSelection(currentConfig.bgColorIndex, checks, bgOptionLabel, labels[currentConfig.bgColorIndex])

        // 行间距
        val lineSpacingSeekBar: SeekBar = view.findViewById(R.id.lineSpacingSeekBar)
        val lineSpacingValue: TextView = view.findViewById(R.id.lineSpacingValue)
        lineSpacingSeekBar.progress = currentConfig.lineSpacing
        lineSpacingValue.text = "${currentConfig.lineSpacing}dp"

        // 段间距
        val paragraphSpacingSeekBar: SeekBar = view.findViewById(R.id.paragraphSpacingSeekBar)
        val paragraphSpacingValue: TextView = view.findViewById(R.id.paragraphSpacingValue)
        paragraphSpacingSeekBar.progress = currentConfig.paragraphSpacing
        paragraphSpacingValue.text = "${currentConfig.paragraphSpacing}dp"

        // 开关状态
        view.findViewById<SwitchMaterial>(R.id.firstLineIndentSwitch).isChecked = currentConfig.firstLineIndent
        view.findViewById<SwitchMaterial>(R.id.systemBrightnessSwitch).isChecked = currentConfig.useSystemBrightness
        view.findViewById<SwitchMaterial>(R.id.eyeProtectionSwitch).isChecked = currentConfig.eyeProtection
        view.findViewById<SwitchMaterial>(R.id.keepScreenOnSwitch).isChecked = currentConfig.keepScreenOn
        view.findViewById<SwitchMaterial>(R.id.autoPageSwitch).isChecked = currentConfig.autoPage

        // 自动翻页间隔
        val autoPageInterval: TextView = view.findViewById(R.id.autoPageInterval)
        val autoPageIntervalSeekBar: SeekBar = view.findViewById(R.id.autoPageIntervalSeekBar)
        autoPageInterval.visibility = if (currentConfig.autoPage) View.VISIBLE else View.GONE
        autoPageIntervalSeekBar.visibility = if (currentConfig.autoPage) View.VISIBLE else View.GONE
        autoPageIntervalSeekBar.progress = currentConfig.autoPageInterval
        autoPageInterval.text = "翻页间隔: ${currentConfig.autoPageInterval}秒"
    }

    private fun saveConfig() {
        listener?.onConfigChanged(currentConfig)
    }

    override fun show(fragmentManager: FragmentManager, tag: String?) {
        try {
            super.show(fragmentManager, tag)
        } catch (e: Exception) {
            // Dialog already showing
        }
    }

    companion object {
        const val TAG = "ReaderSettingsDialog"

        fun newInstance(): ReaderSettingsDialog {
            return ReaderSettingsDialog()
        }
    }
}
