package com.qiplat.develop.page.module.search.adapter

import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.View
import com.chad.library.adapter.base.BaseQuickAdapter
import com.rapid.api.framework.common.interaction.SearchableItem
import com.qiplat.develop.R
import com.rapid.framework.data.descriptor.IntRange
import com.rapid.util.android.ContextUtils

class SearchObjectAdapter(layoutResId: Int, data: MutableList<SearchableItem>) :
    BaseQuickAdapter<SearchableItem, SearchObjectHolder>(layoutResId, data) {

    private var highlightColor = 0
    private val spanBuilder = SpannableStringBuilder()

    override fun convert(holder: SearchObjectHolder, item: SearchableItem) {
        holder.setIcon(item.icon.drawable)

        spanBuilder.replace(0, spanBuilder.length, item.title.string)
        highlight(spanBuilder, item.title.ranges)
        holder.setTitle(spanBuilder)

        spanBuilder.replace(0, spanBuilder.length, item.description.string)
        highlight(spanBuilder, item.description.ranges)
        holder.setDescription(spanBuilder)

        holder.view.setOnClickListener {
            item.performClick(holder.view.context)
        }
    }

    override fun createBaseViewHolder(view: View): SearchObjectHolder {
        return SearchObjectHolder(view)
    }

    private fun highlight(spanBuilder: SpannableStringBuilder, ranges: Array<IntRange>?) {
        spanBuilder.clearSpans()
        if (ranges == null) {
            return
        }
        if (highlightColor == 0) {
            highlightColor = ContextUtils.getColor(context, R.color.colorAccent)
        }
        for (it in ranges) {
            val start = it.start
            val end = it.end
            if (start < 0 || end < 0) {
                continue
            }
            spanBuilder.setSpan(
                ForegroundColorSpan(highlightColor),
                start,
                end,
                Spanned.SPAN_INCLUSIVE_EXCLUSIVE
            )
        }
    }
}