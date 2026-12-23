package com.qiplat.develop.framework.domain.editor.location

import android.content.Context
import android.view.View
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.qiplat.develop.R
import com.rapid.android.ui.widget.dialog.CenterPopupDialog
import com.rapid.android.ui.widget.editor.QiCodeEditor
import com.rapid.framework.data.document.Location
import com.rapid.framework.vfs.VirtualFile

class LocationDisplayDialog(context: Context) : CenterPopupDialog(context) {
    private val adapter: LocationAdapter
    private val titleView: AppCompatTextView
    private val recyclerView: RecyclerView
    private val codeEditor: QiCodeEditor
    private val confirmButton: View
    private var contentProvider: LocationContentProvider? = null
    private var listener: OnLocationPerformListener? = null
    private var activeLocation: Location? = null
    private var openedFile: VirtualFile? = null

    init {
        val view = View.inflate(context, R.layout.widget_project_code_definition, null)
        this.titleView = view.findViewById(R.id.project_code_definition_title)
        this.recyclerView = view.findViewById(R.id.project_code_definition_list)
        this.codeEditor = view.findViewById(R.id.project_code_definition_preview)
        this.confirmButton = view.findViewById(R.id.project_code_definition_go)
        this.adapter = LocationAdapter(R.layout.item_project_code_definition, null)
        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
        recyclerView.layoutManager = layoutManager
        recyclerView.adapter = adapter
        setContent(view)

        titleView.setText("引用")

        adapter.setCallback {
            previewOnLocation(it)
        }

        confirmButton.setOnClickListener {
            activeLocation?.let { location ->
                listener?.onPerformLocation(location)
            }
        }
    }

    fun setLocations(locations: MutableList<Location>?) {
        locations ?: return
        adapter.setNewInstance(locations)
        locations.firstOrNull()?.let {
            previewOnLocation(it)
        }
    }

    fun setLocationContentProvider(contentProvider: LocationContentProvider?) {
        this.contentProvider = contentProvider
    }

    fun setOnLocationPerformListener(listener: OnLocationPerformListener?) {
        this.listener = listener
    }

    private fun previewOnLocation(location: Location) {
        contentProvider?.run {
            // 如果已经打开过一次了就不重复打开了
            if (!location.virtualFile.equals(openedFile)) {
                val text = provideText(location)
                codeEditor.setText(text)
                provideHighlight(codeEditor)
                openedFile = location.virtualFile
            }
            val start = location.range.start
            codeEditor.gotoPosition(start.line, start.character)
            activeLocation = location
        }
    }
}