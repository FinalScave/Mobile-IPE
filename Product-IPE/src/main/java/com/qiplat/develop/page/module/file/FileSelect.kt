package com.qiplat.develop.page.module.file

import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.Toast
import com.qiplat.develop.R
import com.rapid.android.ui.app.RapidBackActivity
import com.qiplat.open.ui.module.button.QiButton
import com.qiplat.open.ui.module.text.QiTextView
import com.qiplat.open.ui.widget.dialog.QiBottomDialog
import com.qiplat.open.ui.widget.selector.file.FileItem
import com.qiplat.open.ui.widget.selector.file.QiFileSelectorView
import com.rapid.api.ext.app.PageNames
import com.rapid.api.framework.common.intent.IntentKeys
import com.rapid.api.framework.common.setting.AppSettingKeys
import com.rapid.framework.data.SharedPreferences
import org.json.JSONArray
import java.io.File

class FileSelect : RapidBackActivity() {

    private lateinit var fileView: QiFileSelectorView
    private lateinit var useDirButton: QiButton
    private lateinit var titleView: QiTextView
    private lateinit var files: JSONArray
    private lateinit var provider: SharedPreferences
    private var mode = IntentKeys.FILE_SELECTION_MODE_FILE_ONLY

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.provider = sharedPreferences
        this.initialize(R.layout.activity_file_select, R.string.title_select_file)
        this.showHeader(false)
        //initViewStyles()
        initFileMarks()
    }

    override fun initViews() {
        titleView = findViewById(R.id.file_title)
        fileView = findViewById(R.id.file_selector)
        useDirButton = findViewById(R.id.file_select_use_dir)
        processStartArguments()
        fileView.setOnFileSelectedListener(object : QiFileSelectorView.OnFileSelectedListener {
            override fun onSelected(selectedFile: FileItem) {
                if (selectedFile.isFile) {
                    if (mode == IntentKeys.FILE_SELECTION_MODE_DIR_ONLY) {
                        return
                    }
                    sendResult(selectedFile.path)
                }
            }

            override fun onCurrentDirChanged(currentDir: FileItem) {
                titleView.text = currentDir.path
            }
        })
        fileView.setOnControlItemClickedListener(object :
            QiFileSelectorView.OnControlItemClickListener {
            override fun onControlItemClicked(offX: Float, offY: Float) {
                val dialog = FileMarksSelectDialog(this@FileSelect, files)
                dialog.setTitle(R.string.text_mark_dir)
                dialog.setOnDirectorySelectListener {
                    fileView.updateCurrentDir(it)
                    dialog.dismiss()
                }
                dialog.show()
            }
        })
        fileView.setOnFileLongClickedListener(object : QiFileSelectorView.OnFileLongClickedListener {
            override fun onLongClicked(longClickedFile: FileItem) {
                showMarkDialog(longClickedFile)
            }
        })
        fileView.updateCurrentDir(File(systemPath.publicRootPath))
        useDirButton.setOnClickListener {
            sendResult(fileView.getCurrentDir().getPath())
        }
    }

    private fun processStartArguments() {
        val it = intent ?: return
        val suffixes = it.getStringArrayExtra(IntentKeys.FILE_SELECTION_FILTER_SUFFIX)
        if (suffixes != null) {
            var titleString = getString(R.string.text_select_pattern, "(")
            var set = HashSet(suffixes.asList())
            for ((i, suffix) in set.withIndex()) {
                fileView.addFilterSuffix(suffix.toString())
                titleString += "*$suffix"
                if (i + 1 < set.size) {
                    titleString += "|"
                }
            }
            titleString += ")"
            mSetTitle(titleString)
        }
        this.mode =
            it.getIntExtra(IntentKeys.FILE_SELECTION_MODE, IntentKeys.FILE_SELECTION_MODE_FILE_ONLY)
        if (mode == IntentKeys.FILE_SELECTION_MODE_FILE_ONLY) {
            useDirButton.setVisibility(View.GONE)
        } else {
            useDirButton.setVisibility(View.VISIBLE)
        }
    }

    private fun sendResult(path: String) {
        val it2 = Intent()
        it2.putExtra(IntentKeys.FILE_SELECTION_RESULT, path)
        setResult(RESULT_OK, it2)
        mFinish()
    }

    private fun showMarkDialog(file: FileItem) {
        val path = file.path
        val dialog = QiBottomDialog.make(this)
        dialog.setTitle(R.string.text_tip)
            .setContent(getString(R.string.dialog_content_mark, path))
            .setPositiveButton(R.string.text_ok) {
                var arr = provider.getJSONArray(AppSettingKeys.FILE_MARKED_DIRS)
                if (arr == null) {
                    arr = JSONArray()
                }
                arr.put(path)
                provider.putJSONArray(AppSettingKeys.FILE_MARKED_DIRS, arr)
                provider.commit()
                dialog.dismiss()
                Toast.makeText(this@FileSelect, R.string.tip_mark, Toast.LENGTH_SHORT).show()
            }.show()
    }

    private fun initFileMarks() {
        val files = provider.getJSONArray(AppSettingKeys.FILE_MARKED_DIRS)
        if (files == null) {
            val arr = JSONArray()
            arr.put(Environment.getExternalStorageDirectory().path)
            arr.put(systemPath.publicRootPath)
            //arr.put(Environment.getExternalStorageDirectory().path + "/Android/data/com.tencent.mobileqq/Tencent/QQfile_recv")
            arr.put(Environment.getExternalStorageDirectory().path + "/Android/data")
            provider.putJSONArray(AppSettingKeys.FILE_MARKED_DIRS, arr)
            provider.commit()
        }
        this.files = provider.getJSONArray(AppSettingKeys.FILE_MARKED_DIRS)
    }

    override fun onBackPressed() {
        setResult(RESULT_CANCELED, null)
        mFinish()
    }
}