package in.rajatgl17.cdi.model.profile;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CareerProfile {
    private PersonalInfo personalInfo = new PersonalInfo();
    private TargetRole targetRole = new TargetRole();
    private String professionalSummary;
    private List<WorkExperience> workExperiences = new ArrayList<>();
    private Skills skills = new Skills();
    private List<Education> education = new ArrayList<>();
    private List<Certification> certifications = new ArrayList<>();
}
