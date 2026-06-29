package in.rajatgl17.cdi.model.session;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ConversationMessage {
    private String role;    // "user" or "assistant"
    private String content;
}
