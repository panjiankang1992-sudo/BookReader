package com.yuyutian.bookreader.ui.copilot

import android.app.Dialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.AutoCompleteTextView
import android.widget.ImageButton
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.textfield.TextInputEditText
import com.yuyutian.bookreader.R

/**
 * Copilot 设置对话框
 */
class CopilotSettingsDialog : DialogFragment() {

    private lateinit var prefs: SharedPreferences
    private var listener: SettingsSaveListener? = null

    interface SettingsSaveListener {
        fun onSettingsSaved(apiKey: String, baseUrl: String, model: String)
    }

    fun setSettingsSaveListener(listener: SettingsSaveListener) {
        this.listener = listener
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is SettingsSaveListener) {
            listener = context
        }
        // 初始化 SharedPreferences（在 onAttach 中 context 可用）
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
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
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_copilot_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack: ImageButton = view.findViewById(R.id.btnBack)
        val btnSave: MaterialButton = view.findViewById(R.id.btnSave)
        val apiKeyInput: TextInputEditText = view.findViewById(R.id.apiKeyInput)
        val baseUrlInput: TextInputEditText = view.findViewById(R.id.baseUrlInput)
        val modelDropdown: AutoCompleteTextView = view.findViewById(R.id.modelDropdown)
        val shortTermMemoryCount: TextView = view.findViewById(R.id.shortTermMemoryCount)
        val longTermMemoryCount: TextView = view.findViewById(R.id.longTermMemoryCount)
        val btnClearShortTerm: MaterialButton = view.findViewById(R.id.btnClearShortTerm)
        val btnClearAll: MaterialButton = view.findViewById(R.id.btnClearAll)
        val todayRequests: TextView = view.findViewById(R.id.todayRequests)
        val todayTokens: TextView = view.findViewById(R.id.todayTokens)
        val monthlyCost: TextView = view.findViewById(R.id.monthlyCost)

        // 加载保存的设置
        apiKeyInput.setText(prefs.getString(KEY_API_KEY, ""))
        baseUrlInput.setText(prefs.getString(KEY_BASE_URL, CopilotAgent.DEFAULT_BASE_URL))
        modelDropdown.setText(prefs.getString(KEY_MODEL, CopilotAgent.DEFAULT_MODEL), false)

        // 模型列表
        val models = listOf(
            "gpt-3.5-turbo",
            "gpt-4",
            "gpt-4-turbo",
            "claude-3-opus-20240229",
            "claude-3-sonnet-20240229",
            "claude-3-haiku-20240307"
        )
        val adapter = android.widget.ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, models)
        modelDropdown.setAdapter(adapter)

        // 返回
        btnBack.setOnClickListener { dismiss() }

        // 保存
        btnSave.setOnClickListener {
            val apiKey = apiKeyInput.text?.toString() ?: ""
            val baseUrl = baseUrlInput.text?.toString() ?: CopilotAgent.DEFAULT_BASE_URL
            val model = modelDropdown.text?.toString() ?: CopilotAgent.DEFAULT_MODEL

            prefs.edit().apply {
                putString(KEY_API_KEY, apiKey)
                putString(KEY_BASE_URL, baseUrl)
                putString(KEY_MODEL, model)
                apply()
            }

            listener?.onSettingsSaved(apiKey, baseUrl, model)
            dismiss()
        }

        // 清除记忆
        btnClearShortTerm.setOnClickListener {
            // 清除短期记忆
            shortTermMemoryCount.text = "0 条"
        }

        btnClearAll.setOnClickListener {
            // 清除全部记忆
            shortTermMemoryCount.text = "0 条"
            longTermMemoryCount.text = "0 条"
        }

        // 统计
        val requestCount = prefs.getInt(KEY_TODAY_REQUESTS, 0)
        val tokenCount = prefs.getInt(KEY_TODAY_TOKENS, 0)
        val cost = prefs.getFloat(KEY_MONTHLY_COST, 0f)

        todayRequests.text = "$requestCount 次"
        todayTokens.text = "$tokenCount"
        monthlyCost.text = String.format("$%.2f", cost)
    }

    override fun show(fragmentManager: FragmentManager, tag: String?) {
        try {
            super.show(fragmentManager, tag)
        } catch (e: Exception) {
            // Dialog already showing
        }
    }

    companion object {
        const val TAG = "CopilotSettingsDialog"
        private const val PREFS_NAME = "copilot_prefs"
        private const val KEY_API_KEY = "api_key"
        private const val KEY_BASE_URL = "base_url"
        private const val KEY_MODEL = "model"
        private const val KEY_TODAY_REQUESTS = "today_requests"
        private const val KEY_TODAY_TOKENS = "today_tokens"
        private const val KEY_MONTHLY_COST = "monthly_cost"

        fun newInstance(): CopilotSettingsDialog {
            return CopilotSettingsDialog()
        }
    }
}
