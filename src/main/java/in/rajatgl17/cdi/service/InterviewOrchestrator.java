package in.rajatgl17.cdi.service;

import in.rajatgl17.cdi.agents.QuestionPlannerAgent;
import in.rajatgl17.cdi.agents.QuestionPlannerOutput;
import in.rajatgl17.cdi.model.session.ConversationMessage;
import in.rajatgl17.cdi.model.session.InterviewSession;
import in.rajatgl17.cdi.orchestration.AgentGraph;
import in.rajatgl17.cdi.orchestration.InterviewContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InterviewOrchestrator {

    private final QuestionPlannerAgent questionPlanner;
    private final AgentGraph agentGraph;

    private InterviewSession session;

    public String startSession() {
        session = new InterviewSession();
        // No classifier needed for the very first question — go straight to the planner
        QuestionPlannerOutput output = questionPlanner.plan(session.getProfile(), session.getConversationHistory());
        session.setLastQuestion(output.nextQuestion());
        session.setCurrentSection(output.currentSection());
        session.getConversationHistory().add(new ConversationMessage("assistant", output.nextQuestion()));
        return output.nextQuestion();
    }

    public String handleUserMessage(String userMessage) {
        session.getConversationHistory().add(new ConversationMessage("user", userMessage));
        InterviewContext ctx = new InterviewContext(session, userMessage);
        return agentGraph.run("classify", ctx);
    }
}
