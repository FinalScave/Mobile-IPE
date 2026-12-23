package studio.ai.base.setting

import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.Adapter
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.qiplat.open.ui.module.layout.QiLinearLayout
import com.qiplat.open.ui.module.list.QiRecyclerView
import com.qiplat.open.ui.module.text.QiTextView
import com.qiplat.open.ui.widget.dialog.QiBottomDialog
import com.rapid.android.ui.app.RapidPluginPage
import com.rapid.android.ui.widget.input.RapidFormView
import com.rapid.framework.data.form.Form
import com.rapid.framework.data.form.FormInput
import com.rapid.framework.data.form.OptionFormInput
import com.rapid.util.function.Consumer
import studio.ai.base.setting.model.LLMConfig
import studio.ai.base.setting.model.LLMInfo

class LLMConfigPage : RapidPluginPage() {
    private lateinit var root: QiLinearLayout
    private lateinit var recyclerView: QiRecyclerView
    private lateinit var recyclerAdapter: ModelAdapter
    private lateinit var modelsConfig: LLMConfig

    private fun loadModelsConfig() {
        modelsConfig = LLMConfig.load(sharedPreferences)
    }

    private fun saveModelsConfig(config: LLMConfig) {
        config.save(sharedPreferences)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        loadModelsConfig()

        root = QiLinearLayout(
            activity
        )
        root.orientation = LinearLayoutCompat.VERTICAL
        root.gravity = Gravity.CENTER_HORIZONTAL or Gravity.TOP
        root.setPadding(16, 16, 16, 16)
        recyclerView = QiRecyclerView(activity).apply {
            layoutParams = LinearLayoutCompat.LayoutParams(
                LinearLayoutCompat.LayoutParams.MATCH_PARENT,
                LinearLayoutCompat.LayoutParams.MATCH_PARENT
            )
            setPadding(0, 16, 0, 16)
            setHasFixedSize(true)
            layoutManager = LinearLayoutManager(activity)
            addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(
                    outRect: Rect,
                    view: View,
                    parent: RecyclerView,
                    state: RecyclerView.State
                ) {
                    outRect.set(0, 8, 0, 8) // 上下间距各8dp
                }
            })
            recyclerAdapter = ModelAdapter(modelsConfig.models.toMutableList())
            adapter = recyclerAdapter
        }
        root.addView(recyclerView)

        val fab = FloatingActionButton(activity).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.BOTTOM or Gravity.END
                setMargins(0, 0, 32, 32)
            }
            setImageResource(android.R.drawable.ic_input_add) // 使用系统加号图标
            setOnClickListener {
                showModelInfoDialog(curLLMInfo = null) {
                    saveModelsConfig(modelsConfig.copy(modelsConfig.models + it))
                    reloadModelsView()
                }
            }
        }
        val container = FrameLayout(activity).apply {
            addView(root)
            addView(fab)
        }

        this.initialize(container, "大模型API配置")
        reloadModelsView()
    }


    private fun createLLMConfigView(model: LLMInfo): QiLinearLayout {
        val activity = getActivity()
        return QiLinearLayout(activity).apply {
            layoutParams = LinearLayoutCompat.LayoutParams(
                LinearLayoutCompat.LayoutParams.MATCH_PARENT,
                LinearLayoutCompat.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 16)
            }
            orientation = LinearLayoutCompat.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.WHITE)

            // 名称行
            addView(QiTextView(activity).apply {
                text = model.name
                textSize = 18f
                setTextColor("#1A1A1A".toColorInt())
                setPadding(0, 0, 0, 8) // 名称与模型名称间距
            })

            // 模型名称行
            addView(QiTextView(activity).apply {
                text = "模型: ${model.modelName}"
                textSize = 14f
                setTextColor("#666666".toColorInt())
            })

            // URL提示
            addView(QiTextView(activity).apply {
                text = model.baseUrl
                textSize = 12f
                setTextColor("#999999".toColorInt())
                setPadding(0, 8, 0, 0) // 上方间距
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
            })

            // 推理内容标签
            if (model.returnThinking) {
                addView(QiTextView(activity).apply {
                    text = "推理内容: 已启用"
                    textSize = 12f
                    setTextColor("#4CAF50".toColorInt())
                    setPadding(0, 4, 0, 0)
                })
            }

            // 思考长度标签
            if (model.reasoningEffort.isNotEmpty()) {
                addView(QiTextView(activity).apply {
                    text = "思考长度: ${model.reasoningEffort}"
                    textSize = 12f
                    setTextColor("#2196F3".toColorInt())
                    setPadding(0, 4, 0, 0)
                })
            }

            // 交互事件
            setOnClickListener {
                showModelInfoDialog(model) { updatedInfo ->
                    // 更新配置
                    val newModels = modelsConfig.models.toMutableList().apply {
                        set(indexOf(model), updatedInfo)
                    }
                    saveModelsConfig(modelsConfig.copy(models = newModels))
                    reloadModelsView()
                }
            }

            setOnLongClickListener {
                val dialog = QiBottomDialog.make(activity)
                dialog.setTitle("删除配置")
                dialog.setContent("确定删除 ${model.name} 的配置吗？")
                dialog.setPositiveButton("删除") {
                    val newModels = modelsConfig.models.toMutableList().apply {
                        remove(model)
                    }
                    saveModelsConfig(modelsConfig.copy(models = newModels))
                    reloadModelsView()
                    dialog.dismiss()
                }
                dialog.setNegativeButton("取消", { dialog.dismiss() })
                dialog.show()
                true
            }
        }
    }

    private fun reloadModelsView() {
        loadModelsConfig() // 重新加载最新配置
        recyclerAdapter.updateModels(modelsConfig.models)
    }

    private fun showModelInfoDialog(curLLMInfo: LLMInfo?, callback: Consumer<LLMInfo>) {
        val activity = getActivity()
        val rootView = QiLinearLayout(activity).apply {
            orientation = LinearLayoutCompat.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val formView = RapidFormView(activity)
        val form = Form()

        // 添加表单项
        form.addInput(
            FormInput(
                FormInput.Kind.STRING,
                AISettingsSPKeys.LLM.CUSTOM_NAME,
                "模型ID(不可重复)",
                "自定义模型的名称ID",
                curLLMInfo?.name ?: ""
            )
        )
        form.addInput(
            FormInput(
                FormInput.Kind.STRING,
                AISettingsSPKeys.LLM.MODEL_NAME,
                "模型名称",
                "输入所用的AI模型名称",
                curLLMInfo?.modelName ?: ""
            )
        )
        form.addInput(
            FormInput(
                FormInput.Kind.STRING,
                AISettingsSPKeys.LLM.BASE_URL,
                "API Base URL",
                "请输入模型提供商的Base URL",
                curLLMInfo?.baseUrl ?: ""
            )
        )
        form.addInput(
            FormInput(
                FormInput.Kind.STRING,
                AISettingsSPKeys.LLM.API_KEY,
                "API Key",
                "请输入API Key",
                curLLMInfo?.apiKey ?: ""
            )
        )
        form.addInput(
            FormInput(
                FormInput.Kind.BOOLEAN,
                AISettingsSPKeys.LLM.RETURN_THINKING,
                "启用推理内容",
                "开启后可显示推理模型的思考过程（如DeepSeek-R1）",
                curLLMInfo?.returnThinking ?: false
            )
        )
        val currentEffort = curLLMInfo?.reasoningEffort ?: ""
        val effortEntries = listOf("" to "不设置", "minimal" to "minimal", "low" to "low", "medium" to "medium", "high" to "high")
        // 将当前选中值排到第一位，确保 Spinner 默认选中正确
        val sortedEntries = effortEntries.sortedByDescending { it.first == currentEffort }
        val effortOptions = sortedEntries.map { (value, label) ->
            FormInput(FormInput.Kind.STRING, "effort_$value", label, "", value)
        }.toTypedArray()
        form.addInput(
            OptionFormInput(
                AISettingsSPKeys.LLM.REASONING_EFFORT,
                "思考长度(reasoning_effort)",
                "控制推理模型的思考深度",
                effortOptions
            )
        )

        formView.setForm(form)
        rootView.addView(formView)

        val dialog = QiBottomDialog.make(activity)
        dialog.setTitle("添加大模型配置")
        dialog.setContentView(rootView)
        dialog.setPositiveButton("确定") {
            formView.collectUserInput(null)
            val name = form.getInput(AISettingsSPKeys.LLM.CUSTOM_NAME).stringValue
            val apiKey = form.getInput(AISettingsSPKeys.LLM.API_KEY).stringValue
            val baseUrl = form.getInput(AISettingsSPKeys.LLM.BASE_URL).stringValue
            val modelName = form.getInput(AISettingsSPKeys.LLM.MODEL_NAME).stringValue
            val returnThinking = form.getInput(AISettingsSPKeys.LLM.RETURN_THINKING).booleanValue
            val reasoningEffort = form.getInput(AISettingsSPKeys.LLM.REASONING_EFFORT).value as? String ?: ""

            callback.accept(
                LLMInfo(
                    name = name,
                    modelName = modelName,
                    baseUrl = baseUrl,
                    apiKey = apiKey,
                    returnThinking = returnThinking,
                    reasoningEffort = reasoningEffort
                )
            )

            dialog.dismiss()
        }
        dialog.show()
    }

    private inner class ModelAdapter(
        val models: MutableList<LLMInfo>
    ) : Adapter<ViewHolder>() {

        open inner class ViewHolder(val view: View) : RecyclerView.ViewHolder(view)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            return ViewHolder(createLLMConfigView(models[viewType]))
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        }

        override fun getItemCount() = models.size

        override fun getItemViewType(position: Int) = position

        fun updateModels(newModels: List<LLMInfo>) {
            val oldSize = models.size
            models.clear()
            models.addAll(newModels)
            // 使用更智能的更新方式
            if (oldSize == models.size) {
                notifyItemRangeChanged(0, oldSize)
            } else {
                notifyDataSetChanged() // 仅在必要情况使用全量刷新
            }
        }
    }


}