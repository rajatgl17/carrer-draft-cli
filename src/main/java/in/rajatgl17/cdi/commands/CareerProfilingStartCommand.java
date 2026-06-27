package in.rajatgl17.cdi.commands;

import lombok.AllArgsConstructor;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class CareerProfilingStartCommand {

    @Command(name = "start",
            description = "") //TODO
    public String start() {
        return null;
    }
}
