package com.qiplat.open.ui.widget.selector.file

import android.content.Context
import android.os.Environment
import android.util.AttributeSet
import android.view.View
import android.widget.ListView
import com.qiplat.open.ui.util.VibratorUtils
import com.qiplat.open.ui.widget.selector.file.adapter.FileViewAdapter
import java.io.File
import java.util.Collections

/**
 * 文件选择视图
 */
open class QiFileSelectorView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = android.R.attr.listViewStyle
): ListView(context, attrs, defStyleAttr) {

    private val files = ArrayList<FileItem>()
    private var fileSelectedListener: OnFileSelectedListener? = null
    private var fileLongClickListener: OnFileLongClickedListener? = null
    private var controlItemListener: OnControlItemClickListener? = null
    private var adapter: FileViewAdapter
    private var currentDir: FileItem
    private var scanner: FileScanner = DefaultFileScanner()
    private var filter: FileSuffixFilter = FileSuffixFilter()
    private var controlEnabled = true
    private var comparator = Comparator<FileItem> { file1, file2 ->
        if (file1.isDirectory() && file2.isDirectory()) {
            file1.getName().compareTo(file2.getName())
        } else if (file1.isDirectory() && file2.isFile()) {
            -1
        } else if (file1.isFile() && file2.isDirectory()) {
            1
        } else if (file1.isFile() && file2.isFile()) {
            file1.getName().compareTo(file2.getName())
        } else {
            0
        }
    }

    init {
        this.currentDir = FileItem(Environment.getExternalStorageDirectory())
        this.adapter = FileViewAdapter(context, files)
        scrollBarSize = 0
        setAdapter(adapter)
        updateCurrentDir(currentDir)
        setOnItemClickListener { _, view, i, _ ->
            handleFileItemClick(i, view)
        }
        setOnItemLongClickListener { adapterView, view, i, l ->
            if (i > 1) {
                fileLongClickListener?.onLongClicked(adapter.getItem(i))
            }
            true
        }
    }

    override fun getAdapter(): FileViewAdapter {
        return adapter
    }

    fun setControlItemEnabled(enabled : Boolean) {
        this.controlEnabled = enabled
        adapter.setControlItemEnabled(enabled)
    }

    fun setScanner(scanner: FileScanner) {
        this.scanner = scanner
    }

    fun getCurrentDir(): FileItem {
        return this.currentDir
    }

    fun setCurrentDir(dir: File) {
        this.currentDir = FileItem(dir)
    }

    fun setFileComparator(comparator: Comparator<FileItem>) {
        this.comparator = comparator
    }

    fun setOnFileSelectedListener(listener: OnFileSelectedListener) {
        this.fileSelectedListener = listener
    }

    fun setOnFileLongClickedListener(listener: OnFileLongClickedListener) {
        this.fileLongClickListener = listener
    }

    fun setOnControlItemClickedListener(listener: OnControlItemClickListener) {
        this.controlItemListener = listener
    }

    fun addFilterSuffix(suffix: String) {
        filter.addSuffix(suffix)
    }

    fun addFilterSuffix(suffixes: Array<String>) {
        filter.addSuffixes(suffixes)
    }

    fun updateCurrentDir(newDir: File) {
        val sdcardDir = Environment.getExternalStorageDirectory()
        val sdcardPath = sdcardDir.path
        /*val prefix = "$sdcardPath/Android/data"
        val path = newDir.path*/
        val item = FileItem(newDir)
        updateCurrentDir(item)
    }

    private fun handleFileItemClick(position: Int, view: View) {
        if (controlEnabled) {
            when (position) {
                0 -> {
                    controlItemListener?.onControlItemClicked(view.x, view.y)
                    VibratorUtils.longClick(context)
                }
                1 -> {
                    toParentDir()
                }
                else -> {
                    clickFile(position)
                }
            }
        } else {
            if (position == 0) {
                toParentDir()
            } else {
                clickFile(position)
            }
        }
    }

    private fun toParentDir() {
        val parent = currentDir.parent
        if (parent != null) {
            VibratorUtils.click(context)
            currentDir = parent
            updateCurrentDir(currentDir)
        }
    }

    private fun clickFile(position : Int) {
        val file = adapter.getItem(position)
        if (file.isDirectory) {
            updateCurrentDir(file)
        } else if (file.isFile) {
            fileSelectedListener?.onSelected(file)
        }
    }

    private fun updateCurrentDir(newDir: FileItem?) {
        if (newDir == null) {
            return
        }
        if (!newDir.exists() || !newDir.isDirectory) {
            return
        }
        files.clear()
        this.currentDir = newDir
        val scannedFiles = scanner.scanFiles(newDir, filter)
        if (scannedFiles != null) {
            Collections.sort(scannedFiles, comparator)
            files.addAll(scannedFiles)
        }
        adapter.notifyDataSetChanged()
        fileSelectedListener?.onCurrentDirChanged(currentDir)
    }

    interface OnFileSelectedListener {
        fun onSelected(selectedFile: FileItem)
        fun onCurrentDirChanged(currentDir: FileItem)
    }

    interface OnFileLongClickedListener {
        fun onLongClicked(longClickedFile: FileItem)
    }

    interface OnControlItemClickListener {
        fun onControlItemClicked(offX: Float, offY: Float)
    }

}