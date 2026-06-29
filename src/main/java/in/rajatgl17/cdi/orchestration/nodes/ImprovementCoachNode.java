package in.rajatgl17.cdi.orchestration.nodes;

import in.rajatgl17.cdi.agents.ImprovementCoachAgent;
import in.rajatgl17.cdi.orchestration.AgentNode;
import in.rajatgl17.cdi.orchestration.InterviewContext;
import in.rajatgl17.cdi.orchestration.NodeResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ImprovementCoachNode implements AgentNode {

    private final ImprovementCoachAgent improvementCoachAgent;

    @Override
    public String nodeId() {
        return "improvement_coach";
    }

    @Override
    public NodeResult process(InterviewContext ctx) {
        String improvementFocus = ctx.getValidationOutput() != null
                ? ctx.getValidationOutput().suggestedImprovementFocus()
                : null;

        String answer = (ctx.getClassifierOutput() != null && ctx.getClassifierOutput().answerPart() != null)
                ? ctx.getClassifierOutput().answerPart()
                : ctx.getUserMessage();

        String response = improvementCoachAgent.coach(
                ctx.getSession().getLastQuestion(),
                answer,
                improvementFocus,
                ctx.getSession().getConversationHistory()
        );

        // Improvement coach IS the final response for this turn — do not ask a new question
        return NodeResult.terminal(response);
    }
}
