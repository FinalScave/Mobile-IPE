package studio.ai.base.service

import com.rapid.api.ext.framework.BaseService
import com.rapid.api.framework.domain.DomainServiceKeys
import studio.ai.base.api.AIPageService
import studio.ai.base.api.page.AIPage
import studio.ai.base.api.page.AIPageController
import studio.ai.base.api.page.AIPageType

class AIPageServiceImpl : BaseService(), AIPageService {

    override fun findAIPage(): AIPage? {
        return try {
            val pageService = getService(DomainServiceKeys.PAGE)
            pageService.findToolPage(AIPage.PAGE_ID) as? AIPage
        } catch (e: Exception) {
            null
        }
    }

    override fun getController(): AIPageController? {
        return findAIPage()?.controller
    }

    override fun getCurrentPageType(): AIPageType {
        return findAIPage()?.pageType ?: AIPageType.CHAT
    }

    override fun switchPageType(type: AIPageType) {
        // 预留：后续实现页面类型切换逻辑
    }
}
