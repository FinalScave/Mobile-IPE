package com.qiplat.develop.framework.project.file

import com.rapid.api.ext.framework.BaseService
import com.rapid.api.framework.domain.DomainServiceKeys
import com.rapid.api.framework.project.ProjectEventKeys
import com.rapid.api.framework.project.file.ProjectFileUiEvent
import com.rapid.api.framework.project.file.ProjectStructureService
import com.rapid.api.project.structure.PSObject
import com.rapid.api.project.structure.TreeNode

class ProjectStructureServiceImpl : BaseService(), ProjectStructureService {
    init {
        framework.addEvent(ProjectEventKeys.FILE_UI, ProjectFileUiEvent { holder, node ->
            val fileManager = projectFramework.activeManager.fileManager
            if (fileManager is ProjectFileUiEvent) {
                fileManager.onBindView(holder, node)
            }
        })
    }

    override fun determineOpenPSObject(psObject: PSObject?) {
        val provider = getService(DomainServiceKeys.PAGE)
        val page = provider.structurePage
        page.determineOpenPSObject(psObject)
    }

    override fun expandPath(path: String?) {
        val provider = getService(DomainServiceKeys.PAGE)
        val page = provider.structurePage
        page.expandPath(path)
    }

    override fun foldPath(path: String?) {
        val provider = getService(DomainServiceKeys.PAGE)
        val page = provider.structurePage
        page.foldPath(path)
    }

    override fun notifyDelete(node: TreeNode<PSObject>) {
        val provider = getService(DomainServiceKeys.PAGE)
        val page = provider.structurePage
        page.notifyDelete(node)
    }

    override fun notifyDeleteChild(node: TreeNode<PSObject>?, child: TreeNode<PSObject>?) {
        val provider = getService(DomainServiceKeys.PAGE)
        val page = provider.structurePage
        page.notifyDeleteChild(node, child)
    }

    override fun notifyDeleteChild(node: TreeNode<PSObject>, psObject: PSObject) {
        val provider = getService(DomainServiceKeys.PAGE)
        val page = provider.structurePage
        page.notifyDeleteChild(node, psObject)
    }

    override fun notifyAddChild(node: TreeNode<PSObject>, psObject: PSObject) {
        val provider = getService(DomainServiceKeys.PAGE)
        val page = provider.structurePage
        page.notifyAddChild(node, psObject)
    }

    override fun notifyRefreshNode(node: TreeNode<PSObject>) {
        val provider = getService(DomainServiceKeys.PAGE)
        val page = provider.structurePage
        page.forceRefresh(node)
    }

    override fun getNodeByPath(path: String): TreeNode<PSObject>? {
        val provider = getService(DomainServiceKeys.PAGE)
        val page = provider.structurePage
        return page.getNodeByPath(path)
    }

    override fun updateRootNodes(rootNodes: MutableList<TreeNode<PSObject>>) {
        val provider = getService(DomainServiceKeys.PAGE)
        val page = provider.structurePage
        page.updateRootNodes(rootNodes)
    }

    override fun addRootNode(rootNode: TreeNode<PSObject>) {
        val provider = getService(DomainServiceKeys.PAGE)
        val page = provider.structurePage
        page.addRootNode(rootNode)
    }
}