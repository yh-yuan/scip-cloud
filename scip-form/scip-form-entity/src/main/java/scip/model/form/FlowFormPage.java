package scip.model.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import scip.base.Pagination;
import lombok.Data;

/**
 * 流程设计
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@ApiModel("表单列表查询参数")
@Data
public class FlowFormPage  extends Pagination {
    private String keyword;
    @ApiModelProperty("流程类型:0-发起流程，1-功能流程")
    private Integer flowType;
    @ApiModelProperty("表单类型:1-系统表单，2-自定义表单")
    private Integer formType;
    @ApiModelProperty("该参数下拉列表无效")
    private Integer enabledMark;
}
