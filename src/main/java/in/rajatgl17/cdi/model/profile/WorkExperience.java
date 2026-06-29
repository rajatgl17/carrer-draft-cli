package in.rajatgl17.cdi.model.profile;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class WorkExperience {
    private String companyName;
    private String location;
    private String startDate;
    private String endDate;
    private boolean currentRole;
    private List<Position> positions = new ArrayList<>();
}
