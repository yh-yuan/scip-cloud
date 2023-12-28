package scip.base.model;

import lombok.Data;

@Data
public class VisualDevCrForm {
    private String fullName;
    private String enCode;
    private String type;
    private String description;
    private String formData;
    private String columnData;
    private String appColumnData;
    private String tables;
    private String category;
    private Integer state=0;
    private String dbLinkId;
    private String webType;
    private Long sortCode;
    private Integer enableFlow;
    private String flowTemplateJson;
}
