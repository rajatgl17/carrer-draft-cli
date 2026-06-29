package in.rajatgl17.cdi.orchestration.nodes;

import in.rajatgl17.cdi.agents.ExtractionOutput;
import in.rajatgl17.cdi.agents.ProfileExtractorAgent;
import in.rajatgl17.cdi.orchestration.AgentNode;
import in.rajatgl17.cdi.orchestration.InterviewContext;
import in.rajatgl17.cdi.orchestration.NodeResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ExtractNode implements AgentNode {

    private final ProfileExtractorAgent extractorAgent;

    @Override
    public String nodeId() {
        return "extract";
    }

    @Override
    public NodeResult process(InterviewContext ctx) {
        String answer = (ctx.getClassifierOutput() != null && ctx.getClassifierOutput().answerPart() != null)
                ? ctx.getClassifierOutput().answerPart()
                : ctx.getUserMessage();

        ExtractionOutput output = extractorAgent.extract(answer, ctx.getSession().getProfile());
        ctx.setExtractionOutput(output);

        if (output.patch() != null) {
            extractorAgent.mergeInto(ctx.getSession().getProfile(), output.patch());
        }

        boolean needsImprovement = ctx.getValidationOutput() != null
                && ctx.getValidationOutput().needsImprovement();
        String next = needsImprovement ? "improvement_coach" : "plan_question";
        return NodeResult.next(next);
    }
}
