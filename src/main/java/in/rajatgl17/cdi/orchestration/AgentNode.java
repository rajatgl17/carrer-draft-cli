package in.rajatgl17.cdi.orchestration;

public interface AgentNode {
    String nodeId();
    NodeResult process(InterviewContext ctx);
}
