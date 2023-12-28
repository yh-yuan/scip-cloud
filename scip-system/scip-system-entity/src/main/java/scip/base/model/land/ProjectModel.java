package scip.base.model.land;

import lombok.Data;

import java.io.Serializable;

@Data
public class ProjectModel implements Serializable {

    private String projectCode;

    private String projectName;
}
