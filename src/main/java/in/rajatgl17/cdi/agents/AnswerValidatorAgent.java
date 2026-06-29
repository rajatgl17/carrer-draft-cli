package in.rajatgl17.cdi.agents;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.rajatgl17.cdi.model.ChatSession;
import in.rajatgl17.cdi.model.profile.CareerProfile;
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
public class AnswerValidatorAgent {

    private static final ValidationOutput FALLBACK = new ValidationOutput(
            "good", true, List.of(), List.of(), false, null);

    private final ChatSession chatSession;
    private final ObjectMapper objectMapper;

    @Value("classpath:prompts/answer-validator.txt")
    private Resource systemPromptResource;

    public ValidationOutput validate(String lastQuestion, String answer, CareerProfile profile) {
        try {
            String systemPrompt = systemPromptResource.getContentAsString(StandardCharsets.UTF_8);
            String profileJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(profile);
            String userMsg = "QUESTION THAT WAS ASKED:\n" + lastQuestion +
                             "\n\nUSER'S ANSWER:\n" + answer +
                             "\n\nCURRENT CAREER PROFILE (for consistency checking):\n" + profileJson +
                             "\n\nValidate the answer now.";
            String raw = chatSession.getChatClient().prompt()
                    .system(systemPrompt)
                    .user(userMsg)
                    .call()
                    .content();
            return AgentUtils.parseJson(raw, ValidationOutput.class, FALLBACK, objectMapper);
        } catch (Exception e) {
            log.error("AnswerValidatorAgent failed", e);
            return FALLBACK;
        }
    }
}
