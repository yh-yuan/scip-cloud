package scip.base.model.column;

import lombok.Data;

@Data

public class ModuleColumnCrForm {
    private String enCode;

    private Integer enabledMark;

    private String fullName;

    private String description;

    private String moduleId;

    private String bindTable;

    private String bindTableName;

    private Long sortCode;

    private Integer fieldRule;

    private String tableName;

    private String childTableKey;
}
