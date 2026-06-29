package in.rajatgl17.cdi.model.profile;

import lombok.Data;

@Data
public class PersonalInfo {
    private String fullName;
    private String email;
    private String phone;
    private String location;
    private String linkedInUrl;
    private String githubUrl;
    private String portfolioUrl;
}
