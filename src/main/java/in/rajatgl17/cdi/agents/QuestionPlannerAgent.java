package in.rajatgl17.cdi.agents;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.rajatgl17.cdi.model.profile.CareerProfile;
import in.rajatgl17.cdi.model.session.ConversationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import in.rajatgl17.cdi.model.ChatSession;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionPlannerAgent {

    private static final Pattern JSON_BLOCK = Pattern.compile("\\{[\\s\\S]*}");
    private static final QuestionPlannerOutput FALLBACK =
            new QuestionPlannerOutput("What role are you currently targeting?", "targetRole.primaryRoleType", "targetRole");

    private final ChatSession chatSession;
    private final ObjectMapper objectMapper;

    @Value("classpath:prompts/question-planner.txt")
    private Resource systemPromptResource;

    public QuestionPlannerOutput plan(CareerProfile profile, List<ConversationMessage> history) {
        try {
            String systemPrompt = systemPromptResource.getContentAsString(StandardCharsets.UTF_8);
            String userMessage = buildUserMessage(profile, history);

            String raw = chatSession.getChatClient()
                    .prompt()
                    .system(systemPrompt)
                    .user(userMessage)
                    .call()
                    .content();

            return parseOutput(raw);
        } catch (IOException e) {
            log.error("Failed to load question-planner prompt", e);
            return FALLBACK;
        } catch (Exception e) {
            log.error("QuestionPlannerAgent failed", e);
            return FALLBACK;
        }
    }

    private String buildUserMessage(CareerProfile profile, List<ConversationMessage> history) throws Exception {
        String profileJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(profile);

        StringBuilder sb = new StringBuilder();
        sb.append("CURRENT CAREER PROFILE (JSON):\n");
        sb.append(profileJson);
        sb.append("\n\nCONVERSATION HISTORY:\n");

        if (history.isEmpty()) {
            sb.append("(no conversation yet — this is the first question)\n");
        } else {
            for (ConversationMessage msg : history) {
                sb.append(msg.getRole()).append(": ").append(msg.getContent()).append("\n");
            }
        }

        sb.append("\nBased on the above, decide the next question to ask.");
        return sb.toString();
    }

    private QuestionPlannerOutput parseOutput(String raw) {
        if (raw == null || raw.isBlank()) {
            return FALLBACK;
        }

        String candidate = raw.strip();

        // Strip markdown code fences if present
        if (candidate.startsWith("```")) {
            candidate = candidate.replaceAll("```[a-z]*\\n?", "").replace("```", "").strip();
        }

        try {
            return objectMapper.readValue(candidate, QuestionPlannerOutput.class);
        } catch (Exception e) {
            // Try extracting the first JSON object from the text
            Matcher matcher = JSON_BLOCK.matcher(candidate);
            if (matcher.find()) {
                try {
                    return objectMapper.readValue(matcher.group(), QuestionPlannerOutput.class);
                } catch (Exception ex) {
                    log.warn("Could not parse extracted JSON block: {}", matcher.group());
                }
            }
            log.warn("Could not parse QuestionPlannerAgent response: {}", raw);
            return FALLBACK;
        }
    }
}
