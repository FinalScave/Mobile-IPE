package com.qiplat.open.ui.widget.input

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.widget.AppCompatSpinner
import androidx.appcompat.widget.AppCompatTextView
import androidx.appcompat.widget.LinearLayoutCompat
import com.qiplat.open.ui.R
import com.qiplat.open.ui.util.ToStringConverter

open class QiOptionInputField @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
): LinearLayoutCompat(context, attrs, defStyleAttr) {

    private var rootView: ViewGroup
    private var titleView: AppCompatTextView
    private var spinner: AppCompatSpinner
    private var adapter: ArrayAdapter<String>
    private var items: MutableList<String> = ArrayList()

    init {
        LayoutInflater.from(context).inflate(R.layout.widget_option_input, this, true)
        rootView = findViewById(R.id.selectable_item_layout)
        titleView = findViewById(R.id.selectable_item_title)
        spinner = findViewById(R.id.selectable_item_spinner)
        adapter = ArrayAdapter(context, android.R.layout.simple_list_item_1, items)
        spinner.adapter = adapter

        initAttrs(context, attrs)
    }

    private fun initAttrs(context: Context, attrs: AttributeSet?) {
        attrs ?: return
    }

    override fun setBackground(background: Drawable?) {
        rootView.setBackground(background)
    }

    fun setTitle(title: String) {
        titleView.text = title
    }

    fun getTitle(): String {
        return titleView.text.toString()
    }

    fun addItems(items: Array<String>) {
        this.items.addAll(items)
        adapter.notifyDataSetChanged()
    }

    fun addItems(items: List<String>) {
        this.items.addAll(items)
        adapter.notifyDataSetChanged()
    }

    fun <T> addItems(items: Array<T>, converter: ToStringConverter<T>) {
        val titles = ArrayList<String>()
        for (item in items) {
            titles.add(converter.convert(item))
        }
        this.items.addAll(titles)
        adapter.notifyDataSetChanged()
    }

    fun <T> addItems(items: List<T>, converter: ToStringConverter<T>) {
        val titles = ArrayList<String>()
        for (item in items) {
            titles.add(converter.convert(item))
        }
        this.items.addAll(titles)
        adapter.notifyDataSetChanged()
    }

    fun getSelectedItem(): String {
        return items[spinner.selectedItemPosition]
    }

    fun getSelection(): Int {
        return spinner.selectedItemPosition
    }

    fun setSelection(position: Int) {
        spinner.setSelection(position)
    }

    fun setItemEnabled(enabled: Boolean) {
        spinner.setEnabled(enabled)
    }

    fun setOnItemSelectedListener(listener: AdapterView.OnItemSelectedListener) {
        spinner.onItemSelectedListener = listener
    }
}