package scip.base.model.column;

import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;


@Data
public class ColumnBatchForm {
    @NotBlank(message = "必填")
    private String moduleId;
    private String bindTable;
    private String bindTableName;
    private Object columnJson;
    private Long sortCode;
    private Integer fieldRule;
    private String childTableKey;
}
