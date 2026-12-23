package com.qiplat.open.ui.widget.tab

import android.content.Context
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams
import com.qiplat.open.ui.widget.ListAdapterBase

internal class QiTabAdapter : ListAdapterBase<QiTabItem>() {
    private var onTabEventListener: OnTabEventListener? = null
        set(value) {
            field = value
        }
    private var defaultTabWidth = 100
        set(value) {
            field = value
        }
    private var maxTabWidth = 200
        set(value) {
            field = value
        }
    private var activePosition = 0

    init {
        setOnItemClickListener { itemView, data, position ->
            if (changeActiveItem(position)) {
                onTabEventListener?.onTabSelected(itemView, position)
            }
        }
        setOnItemLongClickListener { itemView, data, position ->
            onTabEventListener?.onTabLongPress(itemView, position)
        }
        setItemLongClickEnabled(true)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QiTabViewHolder {
        return QiTabViewHolder(createItemView(parent.context))
    }

    override fun createDiffCallback(
        oldList: MutableList<QiTabItem>?,
        newList: MutableList<QiTabItem>?
    ): DiffCallback<QiTabItem> = QiTabDiffCallback(oldList, newList)

    private fun createItemView(context: Context): QiTabView {
        return QiTabView(context)
    }

    private fun changeActiveItem(newPosition: Int): Boolean {
        val oldActivePosition = activePosition
        if (newPosition >= 0 && newPosition < dataList.size) {
            activePosition = newPosition
            notifyItemChanged(oldActivePosition)
            notifyItemChanged(activePosition)
            return true
        }
        return false
    }

    inner class QiTabViewHolder(itemView: QiTabView) : ViewHolderBase<QiTabItem>(itemView) {
        override fun bindItem(data: QiTabItem, position: Int) {
            val rootView = itemView as QiTabView
            rootView.title = data.title
            rootView.selectState = (activePosition == position)
            rootView.tabIndex = position
            rootView.setClosingEnabled(data.supportRemoving)
            val layoutParams = rootView.layoutParams
            if (data.autoAdjusting) {
                layoutParams.width = LayoutParams.WRAP_CONTENT
            } else {
                layoutParams.width = defaultTabWidth
            }
            if (layoutParams.width > maxTabWidth)  {
                layoutParams.width = maxTabWidth
            }
            //rootView.layoutParams = layoutParams
            rootView.setCloseClickListener {
                onTabEventListener?.onTabClose(position)
            }
        }
    }

    inner class QiTabDiffCallback(
        oldList: MutableList<QiTabItem>?,
        newList: MutableList<QiTabItem>?
    ) : DiffCallback<QiTabItem>(oldList, newList)
}