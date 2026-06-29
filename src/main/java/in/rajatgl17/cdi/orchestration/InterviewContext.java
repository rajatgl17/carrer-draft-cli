package in.rajatgl17.cdi.orchestration;

import in.rajatgl17.cdi.agents.ClassifierOutput;
import in.rajatgl17.cdi.agents.ExtractionOutput;
import in.rajatgl17.cdi.agents.ValidationOutput;
import in.rajatgl17.cdi.model.session.InterviewSession;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
public class InterviewContext {

    private final InterviewSession session;
    private final String userMessage;

    private ClassifierOutput classifierOutput;
    private ValidationOutput validationOutput;
    private ExtractionOutput extractionOutput;

    private final List<String> responseFragments = new ArrayList<>();

    public void addFragment(String text) {
        if (text != null && !text.isBlank()) {
            responseFragments.add(text.strip());
        }
    }

    public String buildResponse() {
        return String.join("\n\n", responseFragments);
    }
}
