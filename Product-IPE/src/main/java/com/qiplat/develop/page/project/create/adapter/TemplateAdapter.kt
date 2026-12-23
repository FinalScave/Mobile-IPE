package com.qiplat.develop.page.project.create.adapter

import android.view.View
import com.chad.library.adapter.base.BaseQuickAdapter
import com.qiplat.develop.R
import com.rapid.api.project.Template

class TemplateAdapter(layoutResId: Int, data: MutableList<Template<*>>?)
    : BaseQuickAdapter<Template<*>, TemplateHolder>(layoutResId, data) {

    override fun convert(holder: TemplateHolder, item: Template<*>) {
        val drawable = item.getPicture()
        if (drawable != null) {
            holder.setPicture(drawable)
        } else {
            holder.setPicture(R.drawable.ic_project_template_defalut)
        }
        holder.setTitle(item.getName())
    }

    override fun createBaseViewHolder(view: View): TemplateHolder {
        return TemplateHolder(view)
    }
}