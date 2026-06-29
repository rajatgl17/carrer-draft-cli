package in.rajatgl17.cdi.commands;

import in.rajatgl17.cdi.model.ChatSession;
import in.rajatgl17.cdi.service.InterviewOrchestrator;
import lombok.RequiredArgsConstructor;
import org.jline.reader.EndOfFileException;
import org.jline.reader.LineReader;
import org.jline.reader.UserInterruptException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CareerProfilingStartCommand {

    private final ChatSession chatSession;
    private final InterviewOrchestrator orchestrator;
    private final ObjectProvider<LineReader> lineReaderProvider;

    @Command(name = "start", description = "Start the career profiling interview")
    public String start() {
        if (!chatSession.isConfigured()) {
            return "LLM is not configured. Run `setup` first.";
        }

        LineReader lineReader = lineReaderProvider.getObject();

        System.out.println("\nCareer Draft starting...\n");

        String firstQuestion = orchestrator.startSession();
        System.out.println("Assistant: " + firstQuestion);
        System.out.println();

        while (true) {
            String input;
            try {
                input = lineReader.readLine("you:> ");
            } catch (UserInterruptException | EndOfFileException e) {
                break;
            }

            if (input == null) {
                break;
            }

            String trimmed = input.strip();
            if (trimmed.equalsIgnoreCase("exit") || trimmed.equalsIgnoreCase("quit")) {
                break;
            }

            if (trimmed.isEmpty()) {
                continue;
            }

            String response = orchestrator.handleUserMessage(trimmed);
            System.out.println("\nAssistant: " + response);
            System.out.println();
        }

        System.out.println("Session ended.");
        return null;
    }
}
