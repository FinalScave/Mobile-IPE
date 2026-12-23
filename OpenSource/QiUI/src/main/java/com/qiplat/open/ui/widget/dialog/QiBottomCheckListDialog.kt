package com.qiplat.open.ui.widget.dialog

import android.annotation.SuppressLint
import android.content.Context
import android.view.*
import android.widget.ArrayAdapter
import androidx.annotation.StringRes
import com.qiplat.open.ui.R
import com.qiplat.open.ui.module.button.QiButton
import com.qiplat.open.ui.module.check.QiCheckView
import com.qiplat.open.ui.module.layout.QiLinearLayout
import com.qiplat.open.ui.module.list.QiListView
import com.qiplat.open.ui.module.text.QiTextView


/**
 * @description 底部多选对话框
 * @author Scave
 */
open class QiBottomCheckListDialog(context: Context) : BaseBottomDialog(context) {

    private lateinit var rootView: QiLinearLayout
    private lateinit var titleView: QiTextView
    private lateinit var listView: QiListView
    private lateinit var positiveButton: QiButton
    private lateinit var negativeButton: QiButton
    private lateinit var extraButton: QiButton

    private lateinit var adapter: ListAdapter
    private lateinit var dataList: ArrayList<String>

    override fun getLayoutId(): Int {
        return R.layout.dialog_bottom_check_list
    }

    override fun initOnclick() {
        val window = baseDialog.window!!
        titleView = window.findViewById(R.id.dialog_title)
        positiveButton = window.findViewById(R.id.dialog_button_positive)
        negativeButton = window.findViewById(R.id.dialog_button_negative)
        extraButton = window.findViewById(R.id.dialog_button_extra)
        rootView = window.findViewById(R.id.dialog_root)
        listView = window.findViewById(R.id.dialog_list_view)
        rootView.setOnClickListener { this.dismiss() }
        negativeButton.setOnClickListener { this.dismiss() }
        dataList = ArrayList()
        adapter = ListAdapter(context, R.layout.item_dialog_check_list, dataList)
        listView.adapter = adapter
    }

    override fun setCancelable(cancelable: Boolean): QiBottomCheckListDialog {
        super.setCancelable(cancelable)
        rootView.setOnClickListener { }
        return this
    }

    fun setTitle(resId: Int): QiBottomCheckListDialog {
        titleView.setText(resId)
        return this
    }


    fun setTitle(title: String): QiBottomCheckListDialog {
        titleView.text = title
        return this
    }

    fun setChecked(position: Int, checked: Boolean): QiBottomCheckListDialog {
        adapter.setChecked(position, checked)
        adapter.notifyDataSetChanged()
        return this
    }

    fun setItems(
        listItems: Array<String>,
        listener: OnItemCheckedListener?
    ): QiBottomCheckListDialog {
        adapter.setItems(listItems)
        listView.setOnItemClickListener { _, _, position, _ ->
            adapter.changeChecked(position)
            listener?.onChecked(adapter.isChecked(position), position)
        }
        return this
    }

    fun setItems(
        listItems: List<String>,
        listener: OnItemCheckedListener?
    ): QiBottomCheckListDialog {
        adapter.setItems(listItems)
        listView.setOnItemClickListener { _, _, position, _ ->
            adapter.changeChecked(position)
            listener?.onChecked(adapter.isChecked(position), position)
        }
        return this
    }

    fun setPositiveButton(
        text: String,
        listener: View.OnClickListener,
    ): QiBottomCheckListDialog {
        positiveButton.text = text
        positiveButton.setOnClickListener(listener)
        positiveButton.visibility = View.VISIBLE
        return this
    }

    fun setPositiveButton(
        @StringRes id: Int,
        listener: View.OnClickListener,
    ): QiBottomCheckListDialog {
        return this.setPositiveButton(context.getString(id), listener)
    }

    fun setNegativeButton(
        text: String,
        listener: View.OnClickListener,
    ): QiBottomCheckListDialog {
        negativeButton.text = text
        negativeButton.setOnClickListener(listener)
        negativeButton.visibility = View.VISIBLE
        return this
    }

    fun setNegativeButton(
        @StringRes id: Int,
        listener: View.OnClickListener,
    ): QiBottomCheckListDialog {
        return this.setNegativeButton(context.getString(id), listener)
    }

    fun setExtraButton(
        text: String,
        listener: View.OnClickListener,
    ): QiBottomCheckListDialog {
        extraButton.text = text
        extraButton.setOnClickListener(listener)
        extraButton.visibility = View.VISIBLE
        return this
    }

    fun setExtraButton(
        @StringRes id: Int,
        listener: View.OnClickListener,
    ): QiBottomCheckListDialog {
        return this.setExtraButton(context.getString(id), listener)
    }

    fun isChecked(position: Int): Boolean {
        return adapter.isChecked(position)
    }

    inner class ListAdapter : ArrayAdapter<String> {
        private val records: ArrayList<Boolean> = ArrayList()
        private var data: List<String>

        constructor(
            context: Context,
            layoutRes: Int,
            data: List<String>
        ) : super(context, layoutRes, data) {
            this.data = data
            for (i in 0..data.size) {
                records.add(false)
            }
        }

        @SuppressLint("ViewHolder", "InflateParams")
        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val holder: ViewHolder
            val view: View
            if (convertView == null) {
                holder = ViewHolder()
                view = LayoutInflater.from(context).inflate(R.layout.item_dialog_check_list, null)
                val checkBox = view.findViewById<QiCheckView>(R.id.dialog_list_item_check)
                val titleView = view.findViewById<QiTextView>(R.id.dialog_list_item_text)
                holder.checkView = checkBox
                holder.titleView = titleView
                view.tag = holder
            } else {
                view = convertView
                holder = view.tag as ViewHolder
            }
            holder.checkView.isChecked = records[position]
            holder.titleView.text = data[position]
            return view
        }

        fun setChecked(position: Int, checked: Boolean) {
            records[position] = checked
        }

        fun changeChecked(position: Int) {
            records[position] = !records[position]
            notifyDataSetChanged()
        }

        fun isChecked(position: Int): Boolean {
            return records[position]
        }

        fun setItems(items: Array<String>) {
            dataList.clear();
            dataList.addAll(items)
            records.clear()
            for (i in 0..items.size) {
                records.add(false)
            }
            notifyDataSetChanged()
        }

        fun setItems(items: List<String>) {
            dataList.clear();
            dataList.addAll(items)
            records.clear()
            for (i in 0..items.size) {
                records.add(false)
            }
            notifyDataSetChanged()
        }
    }

    inner class ViewHolder {
        lateinit var checkView: QiCheckView
        lateinit var titleView: QiTextView
    }

    companion object {
        @JvmStatic
        fun make(context: Context): QiBottomCheckListDialog {
            return QiBottomCheckListDialog(context)
        }
    }

    interface OnItemCheckedListener {
        fun onChecked(isChecked: Boolean, position: Int)
    }
}