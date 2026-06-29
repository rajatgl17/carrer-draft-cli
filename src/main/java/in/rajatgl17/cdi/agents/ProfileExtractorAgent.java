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
public class ProfileExtractorAgent {

    private final ChatSession chatSession;
    private final ObjectMapper objectMapper;

    @Value("classpath:prompts/profile-extractor.txt")
    private Resource systemPromptResource;

    public ExtractionOutput extract(String answer, CareerProfile currentProfile) {
        try {
            String systemPrompt = systemPromptResource.getContentAsString(StandardCharsets.UTF_8);
            String profileJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(currentProfile);
            String userMsg = "CURRENT CAREER PROFILE (JSON):\n" + profileJson +
                             "\n\nUSER'S ANSWER TO EXTRACT FROM:\n" + answer +
                             "\n\nReturn the updated CareerProfile JSON now.";
            String raw = chatSession.getChatClient().prompt()
                    .system(systemPrompt)
                    .user(userMsg)
                    .call()
                    .content();

            String cleaned = AgentUtils.stripMarkdown(raw != null ? raw.strip() : "");
            CareerProfile patch = objectMapper.readValue(cleaned, CareerProfile.class);
            return new ExtractionOutput(patch, 0.9);
        } catch (Exception e) {
            log.error("ProfileExtractorAgent failed", e);
            return new ExtractionOutput(null, 0.0);
        }
    }

    public void mergeInto(CareerProfile existing, CareerProfile patch) {
        try {
            String patchJson = objectMapper.writeValueAsString(patch);
            objectMapper.readerForUpdating(existing).readValue(patchJson);
        } catch (Exception e) {
            log.warn("Could not merge profile patch into existing profile", e);
        }
    }
}
