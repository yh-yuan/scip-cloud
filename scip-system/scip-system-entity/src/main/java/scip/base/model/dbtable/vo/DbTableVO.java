package scip.base.model.dbtable.vo;

import io.swagger.annotations.ApiModelProperty;
import scip.database.model.dbtable.DbTableFieldModel;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@NoArgsConstructor
public class DbTableVO {

    @NotBlank(message = "必填")
    @ApiModelProperty(value = "表名")
    private String table;
    @NotBlank(message = "必填")
    @ApiModelProperty(value = "表注释")
    private String tableName;

    public DbTableVO(DbTableFieldModel dbTableFieldModel){
        this.table = dbTableFieldModel.getTable();
        this.tableName = dbTableFieldModel.getComment();
    }

}
