package in.rajatgl17.cdi.orchestration.nodes;

import in.rajatgl17.cdi.agents.HelpCoachAgent;
import in.rajatgl17.cdi.orchestration.AgentNode;
import in.rajatgl17.cdi.orchestration.InterviewContext;
import in.rajatgl17.cdi.orchestration.NodeResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HelpCoachNode implements AgentNode {

    private final HelpCoachAgent helpCoachAgent;

    @Override
    public String nodeId() {
        return "help_coach";
    }

    @Override
    public NodeResult process(InterviewContext ctx) {
        String questionPart = ctx.getClassifierOutput() != null
                ? ctx.getClassifierOutput().questionPart()
                : ctx.getUserMessage();

        String response = helpCoachAgent.coach(
                ctx.getSession().getLastQuestion(),
                questionPart,
                ctx.getSession().getConversationHistory()
        );

        // If the user also gave an answer alongside their question, continue to validate it.
        // Otherwise, go to plan_question (re-ask from the same point).
        boolean hasAnswer = ctx.getClassifierOutput() != null && ctx.getClassifierOutput().containsAnswer();
        String next = hasAnswer ? "validate" : "plan_question";

        return NodeResult.nextWithFragment(next, response);
    }
}
