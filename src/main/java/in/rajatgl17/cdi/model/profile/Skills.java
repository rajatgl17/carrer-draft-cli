package in.rajatgl17.cdi.model.profile;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class Skills {
    private List<String> languages = new ArrayList<>();
    private List<String> frameworks = new ArrayList<>();
    private List<String> databases = new ArrayList<>();
    private List<String> cloud = new ArrayList<>();
    private List<String> devOps = new ArrayList<>();
    private List<String> testing = new ArrayList<>();
    private List<String> tools = new ArrayList<>();
    private List<String> architecture = new ArrayList<>();
}
