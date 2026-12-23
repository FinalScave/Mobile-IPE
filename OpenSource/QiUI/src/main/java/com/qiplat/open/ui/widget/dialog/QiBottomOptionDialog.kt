package com.qiplat.open.ui.widget.dialog


import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import com.qiplat.open.ui.R
import com.qiplat.open.ui.module.check.QiCheckView
import com.qiplat.open.ui.module.image.QiImageView
import com.qiplat.open.ui.module.image.QiRoundImageView
import com.qiplat.open.ui.module.layout.QiLinearLayout
import com.qiplat.open.ui.module.list.QiListView
import com.qiplat.open.ui.module.text.ClickOption
import com.qiplat.open.ui.module.text.QiRichTextView
import com.qiplat.open.ui.module.text.QiTextView
import com.qiplat.open.ui.util.ImageUtils

/**
 * 选择对户框
 */
class QiBottomOptionDialog(context: Context) : BaseBottomDialog(context) {
    private class ViewHolder {
        lateinit var checkBox: QiCheckView
        lateinit var titleView: QiTextView
        lateinit var descView: QiTextView
        lateinit var imageView: QiRoundImageView
    }

    private lateinit var rootView: QiLinearLayout
    private lateinit var titleView: QiTextView
    private lateinit var contentParentLayout: QiLinearLayout
    private lateinit var cancelButton: QiImageView
    private lateinit var dialogOptionsText: QiRichTextView
    private lateinit var listView: QiListView
    private lateinit var confirmButton: QiTextView
    private var currentItem: Item? = null

    override fun getLayoutId(): Int {
        return R.layout.dialog_selected_bottom
    }

    override fun initOnclick() {
        val window = baseDialog.window!!
        titleView = window.findViewById(R.id.dialog_title)
        cancelButton = window.findViewById(R.id.dialog_button_cancel)
        rootView = window.findViewById(R.id.dialog_root)
        contentParentLayout = window.findViewById(R.id.dialog_content_parent)
        dialogOptionsText = window.findViewById(R.id.dialog_options_text)
        listView = window.findViewById(R.id.select_dialog_listview)
        confirmButton = window.findViewById(R.id.select_dialog_confirm)
        rootView.setOnClickListener { this.dismiss() }
        cancelButton.setOnClickListener { this.dismiss() }
    }

    fun getDefaultAdapter(items: List<Item>): ArrayAdapter<Item> {
        return object : ArrayAdapter<Item>(context, R.layout.dialog_selected_item, items) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                var convertView = convertView
                val viewHolder: ViewHolder
                if (convertView == null) {
                    convertView = LayoutInflater.from(context)
                        .inflate(R.layout.dialog_selected_item, parent, false)
                    viewHolder = ViewHolder()
                    viewHolder.titleView = convertView.findViewById(R.id.item_title)
                    viewHolder.descView = convertView.findViewById(R.id.item_desc)
                    viewHolder.imageView = convertView.findViewById(R.id.item_img)
                    viewHolder.checkBox = convertView.findViewById(R.id.item_checkBox)
                    convertView.tag = viewHolder
                } else {
                    viewHolder = convertView.tag as ViewHolder
                }

                val item = getItem(position)!!
                // 标题
                viewHolder.titleView.text = item.title
                // 描述
                if (item.description == null) {
                    viewHolder.descView.visibility = View.GONE
                } else {
                    viewHolder.descView.visibility = View.VISIBLE
                    viewHolder.descView.text = item.description
                }
                if (item.imgUrl == null) {
                    viewHolder.imageView.visibility = View.GONE
                } else {
                    viewHolder.imageView.visibility = View.VISIBLE
                    ImageUtils.loadImage(item.imgUrl, item.title, viewHolder.imageView)
                }
                // 获取复选框和文本视图
                viewHolder.checkBox.isChecked = item.id == currentItem?.id
                return convertView!!
            }
        }
    }

    fun setAdapter(adapter: ArrayAdapter<Item>) {
        listView.setAdapter(adapter)

        // 设置列表项点击事件监听器
        listView.onItemClickListener =
            AdapterView.OnItemClickListener { parent, view, position, _ ->
                currentItem = listView.getItemAtPosition(position) as Item
                (listView.adapter as ArrayAdapter<*>).notifyDataSetChanged()
            }
    }

    fun setConfirmButtonEvent(text: String, event: ClickEvent) {
        confirmButton.text = text
        confirmButton.setOnClickListener {
            if (currentItem != null) {
                event.onClick(currentItem!!)
                this.dismiss()
            }
        }
    }

    fun setOptions(text: String, options: MutableMap<String, ClickOption>) {
        dialogOptionsText.setOptions(text, options)
        dialogOptionsText.visibility = View.VISIBLE
    }

    override fun setCancelable(cancelable: Boolean): QiBottomOptionDialog {
        baseDialog.setCancelable(cancelable)
        rootView.setOnClickListener { }
        return this
    }

    fun setTitle(resId: Int): QiBottomOptionDialog {
        titleView.setText(resId)
        return this
    }

    fun setTitle(title: String): QiBottomOptionDialog {
        titleView.text = title
        return this
    }

    companion object {
        @JvmStatic
        fun make(context: Context): QiBottomOptionDialog {
            return QiBottomOptionDialog(context)
        }
    }

    data class Item(
        val id: Int,
        val title: String,
        var description: String? = null,
        var imgUrl: String? = null,
        var data:Any? = null,
    )

    interface ClickEvent {
        fun onClick(item: Item)
    }
}