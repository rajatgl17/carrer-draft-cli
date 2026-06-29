package in.rajatgl17.cdi.agents;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ValidationOutput(
        String status,
        boolean canStorePartialFacts,
        List<String> issues,
        List<String> storeableFacts,
        boolean needsImprovement,
        String suggestedImprovementFocus
) {
    // status values: good | weak
}
