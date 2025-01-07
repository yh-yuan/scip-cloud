package scip.base.model.module;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 功能
 */
@Data
public class ModuleModel implements Serializable {
    private String id;
    private String parentId;
    private String fullName;
    private String icon;
    //1-类别、2-页面
    private int type;
    private String urlAddress;
    private String linkTarget;
    private String category;
    private Integer hasMultiProject;
    private String description;
    private Long sortCode=999999L;
    private String enCode;
    private String propertyJson;
    private String systemId;
    private Integer deleteMark;
    private Integer visibleMark;
    private String tenantId;
    private String templateId;
    private String newFullName;
//    private Integer isChecked;
    private String itemId;
    private String key;
}
