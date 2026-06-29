package in.rajatgl17.cdi.orchestration.nodes;

import in.rajatgl17.cdi.agents.ResumeWriterAgent;
import in.rajatgl17.cdi.orchestration.AgentNode;
import in.rajatgl17.cdi.orchestration.InterviewContext;
import in.rajatgl17.cdi.orchestration.NodeResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ResumeWriterNode implements AgentNode {

    private final ResumeWriterAgent resumeWriterAgent;

    @Override
    public String nodeId() {
        return "resume_writer";
    }

    @Override
    public NodeResult process(InterviewContext ctx) {
        String resume = resumeWriterAgent.write(ctx.getSession().getProfile());
        return NodeResult.terminal(resume);
    }
}
