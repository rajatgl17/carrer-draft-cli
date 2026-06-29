package in.rajatgl17.cdi.orchestration.nodes;

import in.rajatgl17.cdi.agents.ClassifierOutput;
import in.rajatgl17.cdi.agents.ResponseClassifierAgent;
import in.rajatgl17.cdi.orchestration.AgentNode;
import in.rajatgl17.cdi.orchestration.InterviewContext;
import in.rajatgl17.cdi.orchestration.NodeResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ClassifyNode implements AgentNode {

    private final ResponseClassifierAgent classifierAgent;

    @Override
    public String nodeId() {
        return "classify";
    }

    @Override
    public NodeResult process(InterviewContext ctx) {
        ClassifierOutput output = classifierAgent.classify(
                ctx.getSession().getLastQuestion(),
                ctx.getUserMessage(),
                ctx.getSession().getConversationHistory()
        );
        ctx.setClassifierOutput(output);

        String next = switch (output.messageType()) {
            case "answer_only"           -> "validate";
            case "question_only"         -> "help_coach";
            case "answer_plus_question"  -> "help_coach";  // HelpCoachNode routes to validate when containsAnswer
            case "generate_resume"       -> "resume_writer";
            default                      -> "plan_question"; // correction, unclear
        };

        return NodeResult.next(next);
    }
}
