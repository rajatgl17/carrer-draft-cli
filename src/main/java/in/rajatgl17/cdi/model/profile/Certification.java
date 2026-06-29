package in.rajatgl17.cdi.model.profile;

import lombok.Data;

@Data
public class Certification {
    private String name;
    private String issuingOrganization;
    private String issueDate;
    private String expiryDate;
    private String credentialUrl;
}
