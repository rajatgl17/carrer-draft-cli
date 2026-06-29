package in.rajatgl17.cdi.agents;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ClassifierOutput(
        String messageType,
        boolean containsAnswer,
        boolean containsQuestion,
        boolean containsCorrection,
        boolean containsGenerateResumeRequest,
        String answerPart,
        String questionPart,
        double confidence
) {
    // messageType values: answer_only | question_only | answer_plus_question | generate_resume | correction | unclear
}
