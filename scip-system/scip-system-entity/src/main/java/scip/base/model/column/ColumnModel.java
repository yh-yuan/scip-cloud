package scip.base.model.column;

import lombok.Data;

import java.io.Serializable;

/**
 * 列表
 */
@Data
public class ColumnModel implements Serializable {
    private String id;
    private String parentId;
    private String fullName;
    private String enCode;
    private String bindTable;
    private String bindTableName;
    private String moduleId;
    private Integer deleteMark;
    private String tenantId;
    private String templateId;
}
