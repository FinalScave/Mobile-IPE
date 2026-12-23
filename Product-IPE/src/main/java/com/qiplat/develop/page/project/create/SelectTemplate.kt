package com.qiplat.develop.page.project.create

import android.app.Activity
import android.content.Intent
import androidx.recyclerview.widget.GridLayoutManager
import com.rapid.api.framework.common.intent.IntentKeys
import com.rapid.api.project.Template
import com.qiplat.develop.R
import com.qiplat.develop.databinding.ActivitySelectTemplateBinding
import com.qiplat.develop.page.project.create.adapter.TemplateAdapter
import com.rapid.android.ui.app.BindingBackActivity

/**
 * 选择工程模板
 * @author Scave
 */
class SelectTemplate : BindingBackActivity<ActivitySelectTemplateBinding>() {
    override fun getPageTitle(): String = getString(R.string.title_select_template)

    override fun initViews() {
        val adapter = TemplateAdapter(R.layout.item_project_template, null)
        binding.projectTemplateList.layoutManager = GridLayoutManager(this, GridLayoutManager.VERTICAL).also {
            it.spanCount = 2
        }
        binding.projectTemplateList.adapter = adapter
        adapter.setOnItemClickListener { _, _, position ->
            setResultAndFinish(position)
        }

        intent?.let { intent ->
            intent.getStringExtra(IntentKeys.PROJECT_TYPE_ID)?.let { id ->
                projectFramework.getManager(id)?.also { projectManager ->
                    (projectManager.templates as? MutableList<Template<*>>)?.let {
                        adapter.setNewInstance(it)
                    }
                }
            }
        }
    }

    private fun setResultAndFinish(position: Int) {
        Intent().apply {
            putExtra(IntentKeys.PROJECT_TEMPLATE_INDEX, position)
            setResult(Activity.RESULT_OK, this)
            mFinish()
        }
    }
}