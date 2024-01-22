package scip.base.model.resource;

import lombok.Data;

import java.io.Serializable;

/**
 * 资源
 */
@Data
public class ResourceModel implements Serializable {
    private String id;
    private String fullName;
    private String enCode;
    private String conditionJson;
    private String conditionText;
    private Integer allData;
    private String moduleId;
    private Integer deleteMark;
    private String tenantId;
    private String templateId;
    private String newFullName;
//    private Boolean isChecked;
//    private String itemId;
}
