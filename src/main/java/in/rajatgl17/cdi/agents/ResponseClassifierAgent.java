package in.rajatgl17.cdi.agents;

import com.fasterxml.jackson.databind.ObjectMapper;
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
public class ResponseClassifierAgent {

    private static final ClassifierOutput FALLBACK = new ClassifierOutput(
            "answer_only", true, false, false, false, null, null, 0.5);

    private final ChatSession chatSession;
    private final ObjectMapper objectMapper;

    @Value("classpath:prompts/response-classifier.txt")
    private Resource systemPromptResource;

    public ClassifierOutput classify(String lastQuestion, String userMessage,
                                     List<ConversationMessage> history) {
        try {
            String systemPrompt = systemPromptResource.getContentAsString(StandardCharsets.UTF_8);
            String userMsg = buildUserMessage(lastQuestion, userMessage, history);
            String raw = chatSession.getChatClient().prompt()
                    .system(systemPrompt)
                    .user(userMsg)
                    .call()
                    .content();
            return AgentUtils.parseJson(raw, ClassifierOutput.class, FALLBACK, objectMapper);
        } catch (Exception e) {
            log.error("ResponseClassifierAgent failed", e);
            return FALLBACK;
        }
    }

    private String buildUserMessage(String lastQuestion, String userMessage,
                                    List<ConversationMessage> history) {
        return "LAST QUESTION ASKED TO USER:\n" + (lastQuestion != null ? lastQuestion : "(none — first message)") +
               "\n\nUSER'S MESSAGE:\n" + userMessage +
               "\n\nRECENT CONVERSATION HISTORY:\n" + AgentUtils.formatHistory(history) +
               "\n\nClassify the user's message now.";
    }
}
