package scip.base.model.column;

import lombok.Data;

@Data
public class ModuleColumnInfoVO {
    private Integer enabledMark;

    private String fullName;

    private String description;

    private String enCode;

    private String id;

    private String bindTable;

    private String bindTableName;

    private String moduleId;

    private Long sortCode;

    private Integer fieldRule;

    private String childTableKey ="tableField";
}
