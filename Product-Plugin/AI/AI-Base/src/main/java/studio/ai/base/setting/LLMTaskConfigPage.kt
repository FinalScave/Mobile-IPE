package studio.ai.base.setting

import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.qiplat.open.ui.module.layout.QiLinearLayout
import com.qiplat.open.ui.module.list.QiRecyclerView
import com.qiplat.open.ui.module.text.QiTextView
import com.qiplat.open.ui.widget.input.QiOptionInputField
import com.rapid.android.ui.app.RapidPluginPage
import studio.ai.base.api.LLMTaskType
import studio.ai.base.setting.model.LLMConfig
import studio.ai.base.setting.model.LLMTaskTypeConfig
import studio.ai.base.setting.model.LLMTaskTypeInfo

class LLMTaskConfigPage : RapidPluginPage() {
    private lateinit var root: QiLinearLayout
    private lateinit var recyclerView: QiRecyclerView
    private lateinit var recyclerAdapter: TaskTypeAdapter

    private lateinit var taskConfig: LLMTaskTypeConfig
    private lateinit var modelsConfig: LLMConfig
    private val taskTypeList: List<LLMTaskType> = LLMTaskType.entries

    private fun loadConfig() {
        modelsConfig = LLMConfig.load(sharedPreferences)
        taskConfig = LLMTaskTypeConfig.load(sharedPreferences).let {
            if (it == LLMTaskTypeConfig.EMPTY) {
                LLMTaskTypeConfig(
                    tasks = mutableMapOf<LLMTaskType, LLMTaskTypeInfo>().apply {
                        for (taskType in LLMTaskType.entries) {
                            put(
                                taskType, LLMTaskTypeInfo(
                                    taskName = taskType.name,
                                    modelIDName = ""
                                )
                            )
                        }
                    }
                )
            } else {
                it
            }
        }
    }

    private fun saveTaskConfig() {
        taskConfig.save(sharedPreferences)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        loadConfig()

        root = QiLinearLayout(
            activity
        )
        root.orientation = LinearLayoutCompat.VERTICAL
        root.gravity = Gravity.CENTER_HORIZONTAL or Gravity.TOP
        root.setPadding(16, 16, 16, 16)

        setupTaskTypeList(root)
        this.initialize(root, "任务类型配置")
    }

    private fun setupTaskTypeList(container: QiLinearLayout) {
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
            recyclerAdapter = TaskTypeAdapter(taskConfig.tasks.toMutableMap())
            adapter = recyclerAdapter
        }
        container.addView(recyclerView)
    }

    private inner class TaskTypeAdapter(
        private val taskTypes: MutableMap<LLMTaskType, LLMTaskTypeInfo>
    ) : RecyclerView.Adapter<ViewHolder>() {

        open inner class ViewHolder(val view: View) : RecyclerView.ViewHolder(view)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            ViewHolder(createTaskTypeView(taskTypeList[viewType]))

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        }

        override fun getItemCount() = taskTypes.size
        override fun getItemViewType(position: Int) = position
    }

    private fun createTaskTypeView(
        llmType: LLMTaskType
    ): View {
        return androidx.constraintlayout.widget.ConstraintLayout(activity).apply {
            layoutParams = LinearLayoutCompat.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 16, 0, 16)
            }
            setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.WHITE)

            val targetModelName = taskConfig.tasks[llmType]?.modelIDName

            // 任务类型名称
            val tvName = QiTextView(activity).apply {
                id = View.generateViewId()
                text = llmType.value.name
                textSize = 16f
                setTextColor(resources.getColor(android.R.color.black))
                layoutParams = ConstraintLayout.LayoutParams(
                    ConstraintLayout.LayoutParams.WRAP_CONTENT,
                    ConstraintLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    startToStart = ConstraintLayout.LayoutParams.PARENT_ID
                    topToTop = ConstraintLayout.LayoutParams.PARENT_ID
                    marginStart = 0
                    topMargin = 0
                }
            }

            // 显示描述
            val tvDesc = QiTextView(activity).apply {
                id = View.generateViewId()
                text = "任务类型：${llmType.value.description}"
                textSize = 14f
                setTextColor(resources.getColor(android.R.color.darker_gray))
                setLineSpacing(4f, 1f)
                layoutParams = ConstraintLayout.LayoutParams(
                    ConstraintLayout.LayoutParams.MATCH_CONSTRAINT,
                    ConstraintLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    startToStart = ConstraintLayout.LayoutParams.PARENT_ID
                    endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
                    topToBottom = tvName.id
                    topMargin = 8
                }
            }

            // 输入字段
            val inputField = QiOptionInputField(activity).apply {
                id = View.generateViewId()
                layoutParams = ConstraintLayout.LayoutParams(
                    ConstraintLayout.LayoutParams.MATCH_CONSTRAINT,
                    ConstraintLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    startToStart = ConstraintLayout.LayoutParams.PARENT_ID
                    endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
                    topToBottom = tvDesc.id
                    topMargin = 16
                    bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
                    setTitle("选择所需模型ID")
                    addItems(modelsConfig.models) {
                        return@addItems it.name
                    }

                    if (targetModelName != null) {
                        setSelection(
                            modelsConfig.models.indexOfFirst { it.name == targetModelName }
                                .let { index ->
                                    if (index < 0) 0 else index
                                }
                        )
                    }

                    setOnItemSelectedListener(object : AdapterView.OnItemSelectedListener {
                        override fun onItemSelected(
                            parent: AdapterView<*>?,
                            view: View?,
                            position: Int,
                            id: Long
                        ) {
                            taskConfig = taskConfig.copy(
                                tasks = taskConfig.tasks.toMutableMap().apply {
                                    this[llmType] = LLMTaskTypeInfo(
                                        taskName = llmType.value.id,
                                        modelIDName = modelsConfig.models[position].name
                                    )
                                }
                            )
                            saveTaskConfig()
                        }

                        override fun onNothingSelected(parent: AdapterView<*>?) {
                        }
                    })
                }
            }

            addView(tvName)
            addView(tvDesc)
            addView(inputField)
        }
    }
}