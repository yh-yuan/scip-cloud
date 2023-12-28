package scip.base.model;

import lombok.Data;

@Data
public class VisualDevInfoVO {
    private String id;
    private String fullName;
    private String enCode;
    private String category;
    private String type;
    private String description;
    private String formData;
    private String columnData;
    private String appColumnData;
    private String tables;
    private Integer state;
    private String dbLinkId;
    private String webType;
    private Long sortCode;
    private Integer enableFlow;
    private String flowTemplateJson;
}
