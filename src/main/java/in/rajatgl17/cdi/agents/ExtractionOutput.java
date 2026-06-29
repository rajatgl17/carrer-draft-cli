package in.rajatgl17.cdi.agents;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import in.rajatgl17.cdi.model.profile.CareerProfile;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ExtractionOutput(
        CareerProfile patch,
        double confidence
) {}
