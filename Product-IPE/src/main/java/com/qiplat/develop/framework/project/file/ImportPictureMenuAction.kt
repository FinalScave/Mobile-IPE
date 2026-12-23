package com.qiplat.develop.framework.project.file

import android.app.Activity
import android.content.Intent
import android.database.Cursor
import android.graphics.drawable.Drawable
import android.provider.MediaStore
import com.qiplat.develop.R
import com.rapid.api.framework.common.intent.RequestCode
import com.rapid.api.framework.domain.DomainServiceKeys
import com.rapid.api.framework.project.ProjectEventKeys
import com.rapid.api.framework.project.file.BaseFileMenuAction
import com.rapid.api.kotlin.withService
import com.rapid.api.project.structure.PSFile
import com.rapid.api.project.structure.PSObject
import com.rapid.api.project.structure.TreeNode
import com.rapid.util.file.FileUtils
import java.io.File

class ImportPictureMenuAction : BaseFileMenuAction() {
    override fun getId(): String {
        return ID_IMPORT_PICTURE
    }

    override fun getTitle(): String {
        return applicationContext.getString(R.string.menu_picture_import)
    }

    override fun getIcon(): Drawable? {
        return null
    }

    override fun perform(arg: TreeNode<PSObject>) {
        this.node = arg
        val intent = Intent(
            Intent.ACTION_PICK,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        )
        startActivityForResult(intent, RequestCode.SELECT_PICTURE) { requestCode, resultCode, `data` ->
            handleActivityResult(requestCode, resultCode, `data`)
        }
    }

    override fun isEnabled(node: TreeNode<PSObject>): Boolean {
        return node.source is PSFile && node.source.isDirectory
    }

    private var node: TreeNode<PSObject>? = null

    private fun handleActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == RequestCode.SELECT_PICTURE && resultCode == Activity.RESULT_OK && data != null) {
            node?.let {
                //取图片文件路径
                val selectedImage = data.data
                val filePathColumn = arrayOf(MediaStore.Images.Media.DATA)
                val cursor: Cursor? = selectedImage?.let {
                    activity.contentResolver.query(
                        selectedImage,
                        filePathColumn, null, null, null
                    )
                }
                cursor?.moveToFirst()
                val columnIndex = cursor?.getColumnIndex(filePathColumn[0])
                val picturePath = columnIndex?.let { cursor.getString(columnIndex) }
                cursor?.close()

                if (picturePath != null) {
                    val psObject = it.source as PSFile

                    val fileName = FileUtils.getFileName(picturePath)
                    // 通知文件创建事件
                    framework.dispatchEvent(ProjectEventKeys.FILE) { event ->
                        event.beforeCreation(it.source.virtualFile, fileName)
                    }

                    //复制文件
                    val fileIn = activity.contentResolver.openInputStream(selectedImage)
                    val copiedFile = File(psObject.file, fileName)
                    val isNotifyAddChild = copiedFile.exists()
                    FileUtils.copyFile(fileIn, copiedFile, true)

                    if (!isNotifyAddChild) {
                        //设置展开操作
                        val newObject = PSFile(copiedFile)
                        val suffix = FileUtils.getFileExtension(copiedFile.name)
                        val fileManager = projectFramework.activeManager.fileManager
                        fileManager.getPSObjectExpansionCases(suffix)?.apply {
                            newObject.extraExpansionCase = this
                        }

                        //更新界面
                        withService(DomainServiceKeys.PAGE) {
                            structurePage?.notifyAddChild(node, newObject)
                        }

                        // 通知文件创建事件
                        framework.dispatchEvent(ProjectEventKeys.FILE) { event ->
                            event.afterCreation(it.source.virtualFile, newObject.virtualFile)
                        }
                    }
                }
                node = null
            }
        }
    }
}