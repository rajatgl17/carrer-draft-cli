package in.rajatgl17.cdi.agents;

public record QuestionPlannerOutput(
        String nextQuestion,
        String targetField,
        String currentSection
) {}
