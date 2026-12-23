package cn.tiecode.android.project.config;

import android.widget.Toast;

import com.rapid.android.ui.widget.dialog.BottomFormDialog;
import com.rapid.api.Platform;
import com.rapid.api.logging.Diagnostic;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.component.running.RunConfiguration;
import com.rapid.framework.data.form.FormInput;
import com.rapid.framework.data.form.Form;

import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.android.util.StackTraceRetracer;
import cn.tiecode.android.util.StackTraceParser;
import cn.tiecode.api.android.TiecodeAndroidApiKeys;
import cn.tiecode.api.android.provider.ExceptionTranslator;
import cn.tiecode.api.android.provider.ExceptionTranslatorService;
import cn.tiecode.compiler.component.TCSourceMapping;

public class RevertTraceRunConfiguration implements RunConfiguration {
    private final static String ID = "revert-trace";
    private final static String NAME = "还原异常信息";

    private TiecodeAppProject project;
    private String trace;

    public RevertTraceRunConfiguration(TiecodeAppProject project) {
        this.project = project;
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public void prepare(ReadyPresentation presentation) {
        BottomFormDialog dialog = BottomFormDialog.make(Platform.getActivity());
        dialog.setTitle("还原异常信息");
        Form messages = new Form();
        FormInput traceMessage = new FormInput("trace", "异常信息", "请输入原始异常信息");
        traceMessage.large = true;
        messages.addInput(traceMessage);
        dialog.setForm(messages);
        dialog.setPositiveButton("还原", __ -> {
            trace = traceMessage.getStringValue();
            if (trace.isEmpty()) {
                Toast.makeText(Platform.getActivity(), "异常信息不能为空", Toast.LENGTH_SHORT).show();
                return;
            }
            dialog.dismiss();
            presentation.ready(true);
        });
    }

    @Override
    public void run(ResultPresentation presentation) {
        Logger logger = Platform.getLogger();
        logger.clearAll();
        String[] lines = trace.split("\n");
        StackTraceParser.StackTraceStart traceStart = StackTraceParser.parseStackTraceStart(lines[0]);
        if (traceStart == null) {
            logger.error("异常信息还原失败");
            presentation.onFailure();
            return;
        }
        ExceptionTranslatorService exTransProvider = Platform.getService(
                TiecodeAndroidApiKeys.PROVIDER_EXCEPTION_TRANSLATOR);
        try {
            TCSourceMapping maps  = project.getSourceMapping();
            if (maps == null) {
                return;
            }
            ExceptionTranslator translator = exTransProvider.getTranslator(traceStart.exceptionClass);
            String exName;
            String exMessage;
            if (translator == null) {
                exName = traceStart.exceptionClass;
                exMessage = traceStart.message;
            } else {
                exName = translator.getTranslationName();
                exMessage = translator.getTranslationMessage(traceStart.message, maps);
            }
            logger.info("异常信息还原成功，具体信息如下: ");
            logger.error("错误类型: " + exName);
            logger.error("错误信息: " + exMessage);
            logger.error("错误堆栈: ");
            for (int i = 1; i < lines.length; i++) {
                StackTraceParser.StackTraceLine traceLine = StackTraceParser.parseStackTraceLine(lines[i]);
                if (traceLine == null) {
                    continue;
                }
                Diagnostic<?> diagnostic = parseTrace(traceLine, maps);
                if (diagnostic == null) {
                    continue;
                }
                logger.diagnostic(diagnostic);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        presentation.onSuccess();
    }

    private Diagnostic<?> parseTrace(StackTraceParser.StackTraceLine trace, TCSourceMapping maps) {
        return StackTraceRetracer.createUriDiagnostic(trace, maps);
    }
}
