package com.qiplat.open.ui.module.list

import android.content.Context
import android.util.AttributeSet
import android.view.View
import com.qiplat.open.ui.R

/**
 * @description 如果无内容则展示空内容
 * @author haydar
 * @date 8/1/21 2:12 AM
 */
open class QiEmptyRecyclerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = R.attr.recyclerViewStyle
) : QiRecyclerView(context, attrs, defStyleAttr) {

    private var emptyView: View? = null

    init {
        this.overScrollMode = OVER_SCROLL_NEVER
    }


    private val observer: AdapterDataObserver = object : AdapterDataObserver() {
        override fun onChanged() {
            checkIfEmpty()
        }

        override fun onItemRangeChanged(positionStart: Int, itemCount: Int) {
            checkIfEmpty()
        }

        override fun onItemRangeChanged(positionStart: Int, itemCount: Int, payload: Any?) {
            checkIfEmpty()
        }

        override fun onItemRangeInserted(positionStart: Int, itemCount: Int) {
            checkIfEmpty()
        }

        override fun onItemRangeRemoved(positionStart: Int, itemCount: Int) {
            checkIfEmpty()
        }

        override fun onItemRangeMoved(fromPosition: Int, toPosition: Int, itemCount: Int) {
            checkIfEmpty()
        }
    }

    override fun setAdapter(newAdapter: Adapter<*>?) {
        adapter?.unregisterAdapterDataObserver(observer)
        super.setAdapter(newAdapter)
        newAdapter?.registerAdapterDataObserver(observer)

        checkIfEmpty()
    }

    private fun checkIfEmpty() {
        if (emptyView == null) return

        if (adapter == null || adapter?.itemCount == 0) {
            emptyView?.visibility = VISIBLE
            this.visibility = GONE
        } else {
            emptyView?.visibility = GONE
            this.visibility = VISIBLE
        }
    }

    fun setEmptyView(view: View) {
        this.emptyView = view
        checkIfEmpty()
    }

    fun refreshEmptyView() {
        checkIfEmpty()
    }
}
