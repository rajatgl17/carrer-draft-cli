package in.rajatgl17.cdi.orchestration.nodes;

import in.rajatgl17.cdi.agents.QuestionPlannerAgent;
import in.rajatgl17.cdi.agents.QuestionPlannerOutput;
import in.rajatgl17.cdi.model.session.ConversationMessage;
import in.rajatgl17.cdi.orchestration.AgentNode;
import in.rajatgl17.cdi.orchestration.InterviewContext;
import in.rajatgl17.cdi.orchestration.NodeResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PlanQuestionNode implements AgentNode {

    private final QuestionPlannerAgent questionPlannerAgent;

    @Override
    public String nodeId() {
        return "plan_question";
    }

    @Override
    public NodeResult process(InterviewContext ctx) {
        QuestionPlannerOutput output = questionPlannerAgent.plan(
                ctx.getSession().getProfile(),
                ctx.getSession().getConversationHistory()
        );

        ctx.getSession().setLastQuestion(output.nextQuestion());
        ctx.getSession().setCurrentSection(output.currentSection());
        ctx.getSession().getConversationHistory()
                .add(new ConversationMessage("assistant", output.nextQuestion()));

        return NodeResult.terminal(output.nextQuestion());
    }
}
