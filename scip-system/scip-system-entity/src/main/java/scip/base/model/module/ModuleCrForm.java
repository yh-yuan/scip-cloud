package scip.base.model.module;

import lombok.Data;

@Data
public class ModuleCrForm {
    private String parentId;
    private String fullName;
    private Integer isButtonAuthorize;
    private Integer isColumnAuthorize;
    private Integer isDataAuthorize;
    private Integer isFormAuthorize;
    private String enCode;
    private String icon;
    private Integer type;
    private String urlAddress;
    private String linkTarget;
    private String category;
    /**
     * 多项目区分
     */
    private Integer hasMultiProject;
    private String description;
    private Integer enabledMark;
    private long sortCode;
    private String propertyJson;
    private Integer visibleMark;
    private String systemId;
}
