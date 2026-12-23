package com.rapid.api.framework.common.interaction;

import com.rapid.api.component.input.InputRequest;
import com.rapid.api.component.input.MultipleOptionRequest;
import com.rapid.api.component.input.SingleOptionRequest;
import com.rapid.api.component.input.TextRequest;
import com.rapid.api.component.input.InputRequestChain;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.service.Service;
import com.rapid.internal.assembly.common.UserInputServiceAssembler;

import java.util.List;

/**
 * 用户交互功能服务
 */
@AssembleBy(UserInputServiceAssembler.class)
public interface UserInputService extends Service {
    /**
     * 显示一个输入框，并同步等待返回值（不会阻塞UI）
     *
     * @param request TextRequest
     * @return 用户输入值
     */
    String showInput(TextRequest request);

    /**
     * 显示文本输入的交互组件
     *
     * @param input    交互内容模型
     * @param receiver 用户输入后的回调
     */
    void showInput(TextRequest input, InputReceiver<String> receiver);

    /**
     * 显示单选输入的交互组件，并同步等待返回值（不会阻塞UI）
     *
     * @param request 交互内容模型
     * @return 用户选择的选项
     */
    <T> T showInput(SingleOptionRequest<T> request);

    /**
     * 显示单选输入的交互组件
     *
     * @param request  交互内容模型
     * @param receiver 用户输入后的回调
     */
    <T> void showInput(SingleOptionRequest<T> request, InputReceiver<T> receiver);

    /**
     * 显示多选输入的交互组件，并同步等待返回值（不会阻塞UI）
     *
     * @param request 交互内容模型
     * @return 用户选择的选项
     */
    <T> List<T> showInput(MultipleOptionRequest<T> request);

    /**
     * 显示多选输入的交互组件
     *
     * @param request  交互内容模型
     * @param receiver 用户输入后的回调
     */
    <T> void showInput(MultipleOptionRequest<T> request, InputReceiver<T[]> receiver);

    /**
     * 显示链式交互输入的交互组件
     *
     * @param requestChain 链式交互内容模型
     * @param receiver     用户输入后的回调
     */
    void showChainInputs(InputRequestChain requestChain, InputReceiver<?> receiver);

    /**
     * 用户交互输入的回调接口
     *
     * @param <T> 回调内容的类型
     */
    interface InputReceiver<T> {
        /**
         * 当用户输入完毕后会调用该方法，如果为链式交互输入，则会链式触发
         *
         * @param kind  输入类型参见 {@link InputRequest#TEXT},{@link InputRequest#OPTION_SINGLE},{@link InputRequest#OPTION_MULTIPLE}
         * @param value 用户输入的值
         */
        void onNext(@InputRequest.InputKind int kind, T value);
    }
}
