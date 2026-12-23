package com.qiplat.open.ui.widget.dialog

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.annotation.StringRes
import com.qiplat.open.ui.R
import com.qiplat.open.ui.module.button.QiButton
import com.qiplat.open.ui.module.layout.QiLinearLayout
import com.qiplat.open.ui.module.list.QiListView
import com.qiplat.open.ui.module.text.QiTextView
import com.qiplat.open.ui.util.ToStringConverter


/**
 * @description 底部对话框
 * @author Scave
 * @date 9/27/21 3:52 PM
 */
open class QiBottomListDialog(context: Context) : BaseBottomDialog(context) {
    private lateinit var rootView: QiLinearLayout
    private lateinit var titleView: QiTextView
    private lateinit var contentListView: QiListView
    private lateinit var positiveButton: QiButton
    private lateinit var negativeButton: QiButton
    private lateinit var extraButton: QiButton

    private lateinit var contentListAdapter: ArrayAdapter<String>
    private val contentList = ArrayList<String>()

    override fun getLayoutId(): Int {
        return R.layout.dialog_bottom_list
    }

    override fun initOnclick() {
        val window = baseDialog.window!!
        titleView = window.findViewById(R.id.dialog_title)
        positiveButton = window.findViewById(R.id.dialog_button_positive)
        negativeButton = window.findViewById(R.id.dialog_button_negative)
        extraButton = window.findViewById(R.id.dialog_button_extra)
        rootView = window.findViewById(R.id.dialog_root)
        contentListView = window.findViewById(R.id.dialog_list_view)
        rootView.setOnClickListener { this.dismiss() }
        negativeButton.setOnClickListener { this.dismiss() }
    }

    override fun setCancelable(cancelable: Boolean): QiBottomListDialog {
        super.setCancelable(cancelable)
        rootView.setOnClickListener { }
        return this
    }

    fun setTitle(resId: Int): QiBottomListDialog {
        titleView.setText(resId)
        return this
    }

    fun setTitle(title: String): QiBottomListDialog {
        titleView.text = title
        return this
    }

    fun setContentItems(
        listItems: Array<String>,
        listener: AdapterView.OnItemClickListener?,
    ): QiBottomListDialog {
        contentList.clear()
        contentList.addAll(listItems)
        initAdapter()
        //contentListAdapter.notifyDataSetChanged()
        contentListView.onItemClickListener = listener
        return this
    }

    fun setContentItems(
        listItems: List<String>,
        listener: AdapterView.OnItemClickListener?,
    ): QiBottomListDialog {
        contentList.clear()
        contentList.addAll(listItems)
        initAdapter()
        //contentListAdapter.notifyDataSetChanged()
        contentListView.onItemClickListener = listener
        return this
    }

    fun <R> setContentItems(
        listItems: Array<R>,
        converter: ToStringConverter<R>,
        listener: AdapterView.OnItemClickListener?
    ): QiBottomListDialog {
        contentList.clear()
        contentList.addAll(listItems.map { converter.convert(it) })
        initAdapter()
        //contentListAdapter.notifyDataSetChanged()
        contentListView.onItemClickListener = listener
        return this
    }

    fun <R> setContentItems(
        listItems: List<R>,
        converter: ToStringConverter<R>,
        listener: AdapterView.OnItemClickListener?
    ): QiBottomListDialog {
        contentList.clear()
        contentList.addAll(listItems.map { converter.convert(it) })
        initAdapter()
        //contentListAdapter.notifyDataSetChanged()
        contentListView.onItemClickListener = listener
        return this
    }

    fun setPositiveButton(
        text: String,
        listener: View.OnClickListener,
    ): QiBottomListDialog {
        positiveButton.text = text
        positiveButton.setOnClickListener(listener)
        positiveButton.visibility = View.VISIBLE
        return this
    }

    fun setPositiveButton(
        @StringRes id: Int,
        listener: View.OnClickListener,
    ): QiBottomListDialog {
        return this.setPositiveButton(context.getString(id), listener)
    }

    fun setNegativeButton(
        text: String,
        listener: View.OnClickListener,
    ): QiBottomListDialog {
        negativeButton.text = text
        negativeButton.setOnClickListener(listener)
        negativeButton.visibility = View.VISIBLE
        return this
    }

    fun setNegativeButton(
        @StringRes id: Int,
        listener: View.OnClickListener,
    ): QiBottomListDialog {
        return this.setNegativeButton(context.getString(id), listener)
    }

    fun setExtraButton(
        text: String,
        listener: View.OnClickListener,
    ): QiBottomListDialog {
        extraButton.text = text
        extraButton.setOnClickListener(listener)
        extraButton.visibility = View.VISIBLE
        return this
    }

    fun setExtraButton(
        @StringRes id: Int,
        listener: View.OnClickListener,
    ): QiBottomListDialog {
        return this.setExtraButton(context.getString(id), listener)
    }

    fun getItemString(position: Int): String {
        return contentList[position]
    }

    private fun initAdapter() {
        contentListAdapter =
            object :
                ArrayAdapter<String>(context, android.R.layout.simple_list_item_1, contentList) {
                override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val view = super.getView(position, convertView, parent) as TextView
                    view.textSize = 16f
                    view.gravity = Gravity.CENTER
                    return view
                }
            }
        contentListView.adapter = contentListAdapter
    }

    companion object {
        @JvmStatic
        fun make(context: Context): QiBottomListDialog {
            return QiBottomListDialog(context)
        }
    }
}