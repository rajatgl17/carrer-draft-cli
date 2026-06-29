package in.rajatgl17.cdi.model.profile;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class Education {
    private String institutionName;
    private String degree;
    private String fieldOfStudy;
    private String location;
    private String startDate;
    private String endDate;
    private String grade;
    private List<String> relevantCoursework = new ArrayList<>();
}
