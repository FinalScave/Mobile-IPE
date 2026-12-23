package com.qiplat.open.ui.widget.tab

import android.content.Context
import android.util.AttributeSet
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

open class QiTabBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : RecyclerView(context, attrs, defStyleAttr) {
    private var adapter: QiTabAdapter

    init {
        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        setLayoutManager(layoutManager)
        adapter = QiTabAdapter()
        setAdapter(adapter)
    }

    fun addTab(item: QiTabItem) {
        adapter.addItem(item)
    }
}