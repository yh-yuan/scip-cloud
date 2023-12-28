package scip.base.model.dbsync;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class DbSyncForm {
    @NotBlank(message = "必填")
    @ApiModelProperty(value = "被同步库连接")
    private String dbConnectionFrom;
    @NotBlank(message = "必填")
    @ApiModelProperty(value = "同步至库连接")
    private String dbConnectionTo;
    @NotBlank(message = "必填")
    @ApiModelProperty(value = "单个同步表名")
    private String dbTable;
    @ApiModelProperty(value = "批量同步表名集合")
    private List<String> dbTableList;
    @ApiModelProperty(value = "被转换库名")
    private String dbNameFrom;
    @ApiModelProperty(value = "转换库名")
    private String dbNameTo;
    @ApiModelProperty(value = "转换规则")
    private Map<String, String> convertRuleMap;

}
