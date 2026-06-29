package in.rajatgl17.cdi.orchestration.nodes;

import in.rajatgl17.cdi.agents.AnswerValidatorAgent;
import in.rajatgl17.cdi.agents.ValidationOutput;
import in.rajatgl17.cdi.orchestration.AgentNode;
import in.rajatgl17.cdi.orchestration.InterviewContext;
import in.rajatgl17.cdi.orchestration.NodeResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ValidateNode implements AgentNode {

    private final AnswerValidatorAgent validatorAgent;

    @Override
    public String nodeId() {
        return "validate";
    }

    @Override
    public NodeResult process(InterviewContext ctx) {
        // Use the classified answer part if available, otherwise the full user message
        String answer = (ctx.getClassifierOutput() != null && ctx.getClassifierOutput().answerPart() != null)
                ? ctx.getClassifierOutput().answerPart()
                : ctx.getUserMessage();

        ValidationOutput output = validatorAgent.validate(
                ctx.getSession().getLastQuestion(),
                answer,
                ctx.getSession().getProfile()
        );
        ctx.setValidationOutput(output);

        // Always proceed to extraction — even weak answers may yield partial facts
        return NodeResult.next("extract");
    }
}
