package scip.model.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 流程表单对象
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@ApiModel("流程下拉对象")
public class FlowSelectVo {
    @ApiModelProperty("主键")
    private String id;

    @ApiModelProperty("表单编码")
    private String enCode;

    @ApiModelProperty("表单名称")
    private String fullName;

    @ApiModelProperty("流程类型")
    private Integer flowType;

    @ApiModelProperty("表单类型")
    private Integer formType;

    @ApiModelProperty("表单分类")
    private String category;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty("排序码")
    private Long sortCode;

}
