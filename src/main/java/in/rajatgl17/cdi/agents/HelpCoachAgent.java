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
public class HelpCoachAgent {

    private static final String FALLBACK = "I can help with that. Could you share more details about your experience?";

    private final ChatSession chatSession;

    @Value("classpath:prompts/help-coach.txt")
    private Resource systemPromptResource;

    public String coach(String lastQuestion, String userQuestion, List<ConversationMessage> history) {
        try {
            String systemPrompt = systemPromptResource.getContentAsString(StandardCharsets.UTF_8);
            String userMsg = "CURRENT INTERVIEW QUESTION:\n" + (lastQuestion != null ? lastQuestion : "(none)") +
                             "\n\nUSER'S HELP REQUEST:\n" + (userQuestion != null ? userQuestion : "(general help)") +
                             "\n\nCONVERSATION HISTORY:\n" + AgentUtils.formatHistory(history) +
                             "\n\nProvide a helpful, concise coaching response.";
            String raw = chatSession.getChatClient().prompt()
                    .system(systemPrompt)
                    .user(userMsg)
                    .call()
                    .content();
            return raw != null && !raw.isBlank() ? raw.strip() : FALLBACK;
        } catch (Exception e) {
            log.error("HelpCoachAgent failed", e);
            return FALLBACK;
        }
    }
}
