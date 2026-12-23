package studio.ai.base;

import com.rapid.api.framework.ServiceKeys;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.setting.SettingsService;
import com.rapid.api.framework.domain.menu.DomainMenuService;
import com.rapid.framework.ContextFramework;
import com.rapid.framework.Rapid;
import com.rapid.framework.data.Key;
import com.rapid.framework.program.android.DvmPluginDescriptor;
import com.rapid.framework.program.android.app.PluginApplication;
import com.rapid.framework.service.Service;

import studio.ai.base.action.OpenAIPageAction;
import studio.ai.base.agent.AgentServiceImpl;
import studio.ai.base.api.AIBaseKeys;
import studio.ai.base.api.AIPageService;
import studio.ai.base.api.LLMService;
import studio.ai.base.api.agent.AgentService;
import studio.ai.base.service.AIPageServiceImpl;
import studio.ai.base.service.LLMServiceImpl;
import studio.ai.base.setting.AIBaseSettingsBuilder;

public class AIPluginApplication extends PluginApplication {

    @Override
    public void onInit(DvmPluginDescriptor descriptor) {
        super.onInit(descriptor);
        //打开AI页面
        DomainMenuService menuService = getFramework().getService(ServiceKeys.MENU);
        menuService.registerMenuAction(new OpenAIPageAction());
        //设置
        SettingsService settingsService = getService(CommonServiceKeys.SETTINGS);
        settingsService.add(new AIBaseSettingsBuilder());

        LLMService llmService = new LLMServiceImpl();
        llmService.reloadConfig();
        getFramework().registerService(AIBaseKeys.LLM_SERVICE, llmService);

        // 注册 AIPageService
        AIPageService aiPageService = new AIPageServiceImpl();
        getFramework().registerService(AIBaseKeys.AI_PAGE_SERVICE, aiPageService);

        // 注册 AgentService
        AgentService agentService = new AgentServiceImpl();
        getFramework().registerService(AIBaseKeys.AGENT_SERVICE, agentService);
    }

    public ContextFramework getFramework() {
        return Rapid.getInstance();
    }

    public <T extends Service> T getService(Key<T> key) {
        return getFramework().getService(key);
    }

    public <T> T getData(Key<T> key) {
        return getFramework().getData(key);
    }

}
