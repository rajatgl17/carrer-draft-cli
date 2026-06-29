package in.rajatgl17.cdi.model.profile;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class Position {
    private String jobTitle;
    private String startDate;
    private String endDate;
    private List<String> bulletPoints = new ArrayList<>();
}
