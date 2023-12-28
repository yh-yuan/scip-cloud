package scip.base.model.dbtable.vo;

import io.swagger.annotations.ApiModelProperty;
import scip.database.model.dbfield.DbFieldModel;
import scip.database.model.dbtable.DbTableFieldModel;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@NoArgsConstructor
public class DbTableInfoVO {

    @ApiModelProperty(value = "表信息")
    private DbTableVO tableInfo;
    @ApiModelProperty(value = "字段信息集合")
    private List<DbFieldVO> tableFieldList;
    @ApiModelProperty(value = "表是否存在信息")
    private Boolean hasTableData;



    public DbTableInfoVO(DbTableFieldModel dbTableModel, List<DbFieldModel> dbFieldModelList){
        if(dbTableModel != null){
            List<DbFieldVO> list = new ArrayList<>();
            for (DbFieldModel dbFieldModel : dbFieldModelList) {
                list.add(new DbFieldVO(dbFieldModel));
            }
            this.tableFieldList = list;
            this.tableInfo = new DbTableVO(dbTableModel);
        }
    }

}
