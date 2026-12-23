package com.rapid.android.ui.widget.dialog

import android.content.Context
import androidx.annotation.StringRes
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.rapid.android.ui.R
import com.rapid.android.ui.widget.selector.file.FileSelectorView
import com.qiplat.open.ui.module.button.QiButton
import com.qiplat.open.ui.module.text.QiTextView
import com.qiplat.open.ui.widget.selector.file.FileItem
import com.qiplat.open.ui.widget.selector.file.QiFileSelectorView.OnFileSelectedListener
import com.rapid.api.Platform
import java.io.File

class FileSelectorDialog @JvmOverloads constructor(
    context: Context,
    dir: File? = null
) : BottomSheetDialog(context) {
    private var listener: OnPathSelectListener? = null
    private val confirmButton: QiButton
    private val cancelButton: QiButton

    init {
        setContentView(R.layout.dialog_file_selector)
        val pathView = findViewById<QiTextView>(R.id.file_path_title)!!
        confirmButton = findViewById(R.id.file_path_ok)!!
        cancelButton = findViewById(R.id.file_path_cancel)!!
        val fileView = findViewById<FileSelectorView>(R.id.file_path_selector)!!

        confirmButton.setOnClickListener {
            listener?.onFileSelect(fileView.getCurrentDir())
            dismiss()
        }
        cancelButton.setOnClickListener { dismiss() }

        fileView.setControlItemEnabled(false)
        if (dir == null) {
            val publicRootPath: String = Platform.getSystemPath().getPublicRootPath()
            fileView.updateCurrentDir(File(publicRootPath))
        } else {
            fileView.updateCurrentDir(dir)
        }
        pathView.setText(fileView.getCurrentDir().getPath())
        fileView.setOnFileSelectedListener(object : OnFileSelectedListener {
            override fun onSelected(selectedFile: FileItem) {
                if (!selectedFile.isFile) {
                    return
                }
                listener?.onFileSelect(selectedFile)
                dismiss()
            }

            override fun onCurrentDirChanged(currentDir: FileItem) {
                pathView.text = currentDir.path
            }
        })
    }

    fun setConfirmButtonText(text: String) {
        confirmButton.text = text
    }

    fun setConfirmButtonText(@StringRes resId: Int) {
        confirmButton.setText(resId)
    }

    fun seCancelButtonText(text: String) {
        cancelButton.text = text
    }

    fun setCancelButtonText(@StringRes resId: Int) {
        cancelButton.setText(resId)
    }

    fun setOnPathSelectListener(listener: OnPathSelectListener?) {
        this.listener = listener
    }

    interface OnPathSelectListener {
        fun onFileSelect(file: FileItem)
    }
}