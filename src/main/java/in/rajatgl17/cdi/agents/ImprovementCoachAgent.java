package in.rajatgl17.cdi.agents;

import in.rajatgl17.cdi.model.ChatSession;
import in.rajatgl17.cdi.model.session.ConversationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImprovementCoachAgent {

    private static final String FALLBACK =
            "That's a good start. Could you add more detail — for example, what specific technologies did you use and what was the outcome?";

    private final ChatSession chatSession;

    @Value("classpath:prompts/improvement-coach.txt")
    private Resource systemPromptResource;

    public String coach(String lastQuestion, String weakAnswer, String improvementFocus,
                        List<ConversationMessage> history) {
        try {
            String systemPrompt = systemPromptResource.getContentAsString(StandardCharsets.UTF_8);
            String userMsg = "ORIGINAL QUESTION:\n" + (lastQuestion != null ? lastQuestion : "(unknown)") +
                             "\n\nUSER'S WEAK ANSWER:\n" + weakAnswer +
                             "\n\nSUGGESTED IMPROVEMENT FOCUS:\n" +
                             (improvementFocus != null ? improvementFocus : "Make the answer more specific and impactful.") +
                             "\n\nCONVERSATION HISTORY:\n" + AgentUtils.formatHistory(history) +
                             "\n\nProvide a coaching follow-up now.";
            String raw = chatSession.getChatClient().prompt()
                    .system(systemPrompt)
                    .user(userMsg)
                    .call()
                    .content();
            return raw != null && !raw.isBlank() ? raw.strip() : FALLBACK;
        } catch (Exception e) {
            log.error("ImprovementCoachAgent failed", e);
            return FALLBACK;
        }
    }
}
