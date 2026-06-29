package in.rajatgl17.cdi.agents;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.rajatgl17.cdi.model.session.ConversationMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class AgentUtils {

    private static final Logger log = LoggerFactory.getLogger(AgentUtils.class);
    private static final Pattern JSON_BLOCK = Pattern.compile("\\{[\\s\\S]*}", Pattern.DOTALL);

    private AgentUtils() {}

    public static <T> T parseJson(String raw, Class<T> type, T fallback, ObjectMapper objectMapper) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        String candidate = stripMarkdown(raw.strip());
        try {
            return objectMapper.readValue(candidate, type);
        } catch (Exception first) {
            Matcher m = JSON_BLOCK.matcher(candidate);
            if (m.find()) {
                try {
                    return objectMapper.readValue(m.group(), type);
                } catch (Exception ignored) {
                    // fall through to warning
                }
            }
            log.warn("Could not parse {} from agent response: {}",
                    type.getSimpleName(), raw.substring(0, Math.min(300, raw.length())));
            return fallback;
        }
    }

    public static String stripMarkdown(String text) {
        if (text != null && text.startsWith("```")) {
            return text.replaceAll("```[a-zA-Z]*\\n?", "").replace("```", "").strip();
        }
        return text;
    }

    public static String formatHistory(List<ConversationMessage> history) {
        if (history == null || history.isEmpty()) {
            return "(no conversation yet)";
        }
        StringBuilder sb = new StringBuilder();
        for (ConversationMessage msg : history) {
            sb.append(msg.getRole()).append(": ").append(msg.getContent()).append("\n");
        }
        return sb.toString();
    }
}
