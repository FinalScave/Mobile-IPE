package com.qiplat.develop.framework.common.interaction;

import com.rapid.android.ui.widget.interaction.TextInputInteraction;
import com.rapid.api.component.input.InputRequest;
import com.rapid.api.component.input.MultipleOptionRequest;
import com.rapid.api.component.input.SingleOptionRequest;
import com.rapid.api.component.input.TextRequest;
import com.rapid.api.component.input.InputRequestChain;
import com.rapid.api.ext.framework.BaseService;
import com.rapid.api.framework.common.interaction.UserInputService;
import com.rapid.util.android.LooperSuccessor;

import java.util.List;

/**
 * 用户交互服务实现
 * @author Scave
 */
public class UserInputServiceImpl extends BaseService implements UserInputService {

    private static String inputResult;

    @Override
    public String showInput(TextRequest request) {
        TextInputInteraction interaction = new TextInputInteraction(getActivity());
        interaction.setTextInput(request);
        interaction.setInputPresentation(new TextInputInteraction.InputPresentation() {
            @Override
            public void onEnter(String text) {
                inputResult = text;
                LooperSuccessor.giveUp();
            }

            @Override
            public void onCancel() {
                inputResult = null;
                LooperSuccessor.giveUp();
            }
        });
        interaction.show();
        LooperSuccessor.takeOver();
        return inputResult;
    }

    @Override
    public void showInput(TextRequest input, InputReceiver<String> receiver) {
        TextInputInteraction interaction = new TextInputInteraction(getActivity());
        interaction.setTextInput(input);
        interaction.setInputPresentation(new TextInputInteraction.InputPresentation() {
            @Override
            public void onEnter(String text) {
                receiver.onNext(InputRequest.TEXT, text);
            }

            @Override
            public void onCancel() {

            }
        });
        interaction.show();
    }

    @Override
    public <T> T showInput(SingleOptionRequest<T> request) {
        return null;
    }

    @Override
    public <T> void showInput(SingleOptionRequest<T> request, InputReceiver<T> receiver) {

    }

    @Override
    public <T> List<T> showInput(MultipleOptionRequest<T> request) {
        return null;
    }

    @Override
    public <T> void showInput(MultipleOptionRequest<T> request, InputReceiver<T[]> receiver) {

    }

    @Override
    public void showChainInputs(InputRequestChain requestChain, InputReceiver<?> receiver) {

    }
}
