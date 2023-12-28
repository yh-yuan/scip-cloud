package scip.base.model.dbtable.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 表信息表单信息
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class DbTableForm  {

    @ApiModelProperty(value = "表名")
    private String table;

    @NotBlank(message = "必填")
    @ApiModelProperty(value = "表说明")
    private String tableName;

    @ApiModelProperty(value = "新表名")
    private String newTable;

}
