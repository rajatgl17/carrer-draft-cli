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

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeWriterAgent {

    private static final String FALLBACK = "Could not generate resume at this time. Please try again.";

    private final ChatSession chatSession;
    private final ObjectMapper objectMapper;

    @Value("classpath:prompts/resume-writer.txt")
    private Resource systemPromptResource;

    public String write(CareerProfile profile) {
        try {
            String systemPrompt = systemPromptResource.getContentAsString(StandardCharsets.UTF_8);
            String profileJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(profile);
            String userMsg = "CAREER PROFILE (JSON):\n" + profileJson + "\n\nGenerate the ATS-friendly resume now.";
            String raw = chatSession.getChatClient().prompt()
                    .system(systemPrompt)
                    .user(userMsg)
                    .call()
                    .content();
            return raw != null && !raw.isBlank() ? raw.strip() : FALLBACK;
        } catch (Exception e) {
            log.error("ResumeWriterAgent failed", e);
            return FALLBACK;
        }
    }
}
