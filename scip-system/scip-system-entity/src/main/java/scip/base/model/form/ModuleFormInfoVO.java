package scip.base.model.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class ModuleFormInfoVO {

    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "编码")
    private String enCode;

    @ApiModelProperty(value = "状态")
    private Integer enabledMark;

    @ApiModelProperty(value = "名称")
    private String fullName;

    @ApiModelProperty(value = "备注")
    private String description;

    @ApiModelProperty(value = "菜单id")
    private String moduleId;

    private Long sortCode;

    private Integer fieldRule;
    private String bindTable;
    private String childTableKey = "tableField";
}
