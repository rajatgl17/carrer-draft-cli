package in.rajatgl17.cdi.model;

import lombok.Getter;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

/**
 * Holds the {@link ChatClient} configured by the {@code setup} command.
 * Because this is a singleton bean, the client lives for the whole interactive
 * shell session, so once you run {@code setup} you can keep using {@code ask}.
 */
@Component
public class ChatSession {

    @Getter
    private ChatClient chatClient;
    private String baseUrl;
    private String model;

    public void configure(ChatClient chatClient, String baseUrl, String model) {
        this.chatClient = chatClient;
        this.baseUrl = baseUrl;
        this.model = model;
    }

    public boolean isConfigured() {
        return chatClient != null;
    }


}
