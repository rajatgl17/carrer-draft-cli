package in.rajatgl17.cdi.model.session;

import in.rajatgl17.cdi.model.profile.CareerProfile;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class InterviewSession {
    private CareerProfile profile = new CareerProfile();
    private List<ConversationMessage> conversationHistory = new ArrayList<>();
    private String lastQuestion;
    private String currentSection;
}
