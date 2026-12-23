load("bridge.js")
importPackage(com.rapid.api.framework.domain.menu)
importPackage(com.rapid.framework.action.menu)
importPackage(com.qiplat.open.ui.widget.dialog)

var domainMenus = getService(ServiceKeys.MENU)

var testMenu = new DomainMenuAction({
    getParentId: function() {
        return null
    },
    getId: function() {
        return "testMenu"
    },
    getTitle: function() {
        return "JS测试菜单"
    },
    getIcon: function() {
        return null
    },
    isEnabled: function(arg) {
        return true
    },
    getAnchor: function() {
        return MenuAnchor.END
    },
    perform: function(arg) {
        var project = arg.getData(DataKeys.PROJECT)
        QiBottomDialog.show(Platform.getActivity(), "提示", "当前工程: " + project.name)
    }
})

function activate() {
    domainMenus.registerMenuAction(testMenu)
}

function deactivate() {
    domainMenus.removeMenuAction("testMenu")
    // 关闭插件成功返回true，需要重启App则返回false
    return true
}

