package scip.util.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class RuleModelList implements Serializable {

    /**
     * 表名
     */
    private String tableName;

    /**
     * 字段名
     */
    private String columnName;

}
