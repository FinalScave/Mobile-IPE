package studio.java.android.project.task.resources;

import com.rapid.api.logging.URIDiagnostic;
import com.rapid.api.logging.Diagnostic;

import studio.java.android.project.task.AndroidTask;

import java.io.File;

public abstract class AAPT2Task extends AndroidTask {
    protected void printAAPT2Message(String text) {
        if (text.contains("error:")) {
            try {
                int index = 0;
                String textRef = text;
                String sourcePath = textRef.substring(index, textRef.indexOf(':'));
                index = sourcePath.length() + 1;
                textRef = textRef.substring(index);
                String line = textRef.substring(0, textRef.indexOf(':'));
                Integer lineNum = Integer.getInteger(line);
                index = line.length() + 1;
                textRef = textRef.substring(index);
                URIDiagnostic diagnostic = new URIDiagnostic();
                diagnostic.setSource(new File(sourcePath).toURI());
                diagnostic.setName(sourcePath);
                if (lineNum != null) {
                    diagnostic.setLineNumber(lineNum);
                }
                diagnostic.setMessage(textRef);
                diagnostic.setKind(Diagnostic.KIND_ERROR);
                logger.diagnostic(diagnostic);
            } catch (Exception ignore) {
                logger.error(text);
            }
        } else {
            logger.info(text);
        }
    }
}
