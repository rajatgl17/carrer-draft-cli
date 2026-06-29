package in.rajatgl17.cdi.commands;

import in.rajatgl17.cdi.model.ChatSession;
import lombok.AllArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.jline.tui.component.context.ComponentContext;
import org.springframework.shell.jline.tui.component.flow.ComponentFlow;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class LLMSetupCommand {

    private static final String DEFAULT_BASE_URL = "https://api.openai.com";
    private static final String DEFAULT_MODEL = "gpt-4o-mini";
    private static final String DEFAULT_KEY = "";

    private static final String QUESTION = "Reply with exactly: OK";
    public static final String BASE_URL = "baseUrl";
    public static final String API_KEY = "apiKey";
    public static final String MODEL = "model";

    private final ObjectProvider<ComponentFlow.Builder> flowBuilderProvider;
    private final ChatSession session;
    private final ChatMemory chatMemory;

    @Command(name = "setup",
            description = "Configure application against an OpenAI-compatible endpoint and validate it")
    public String setup() {
        ComponentContext<?> ctx = flowBuilderProvider.getObject()
                    .withStringInput(BASE_URL)
                    .name("OpenAI-compatible base URL")
                    .defaultValue(DEFAULT_BASE_URL)
                .and()
                    .withStringInput(API_KEY)
                    .name("API key (leave blank for no-auth endpoints)")
                    .defaultValue(DEFAULT_KEY)
                    .maskCharacter('*')
                .and()
                    .withStringInput(MODEL)
                    .name("Model")
                    .defaultValue(DEFAULT_MODEL)
                .and()
                .build()
                .run()
                .getContext();

        String baseUrl = ctx.get(BASE_URL);
        String apiKey = ctx.get(API_KEY);
        String model = ctx.get(MODEL);

        try {
            OpenAiChatOptions options = OpenAiChatOptions.builder()
                    .baseUrl(baseUrl)
                    .apiKey(apiKey)
                    .model(model)
                    .build();
            ChatClient chatClient = ChatClient
                    .builder(OpenAiChatModel
                            .builder()
                            .options(options)
                            .build())
                    .defaultAdvisors(a -> a
                            .advisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                            .param(ChatMemory.CONVERSATION_ID, "default")
                    )
                    .build();

            String reply = chatClient.prompt()
                    .user(QUESTION)
                    .call()
                    .content();

            session.configure(chatClient, baseUrl, model);
            return reply;
        } catch (Exception ex) {
            return """
                    Request failed: %s
                    Run `setup` again with corrected values.
                    """.formatted(ex.getMessage());
        }
    }

    @Command(name = "setup-validate",
            description = "Validate if LLM is configured and working")
    public String validate() {
        if (!session.isConfigured()) {
            return "Not configured yet. Run `setup` first.";
        }
        try {
            return session.getChatClient().prompt()
                    .user(QUESTION)
                    .call()
                    .content();
        } catch (Exception ex) {
            return """
                    Request failed: %s
                    Run `setup` again with corrected values.
                    """.formatted(ex.getMessage());
        }
    }

}
