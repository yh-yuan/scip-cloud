package scip.engine.model.flowdelegate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotBlank;

import javax.validation.constraints.NotNull;

/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowDelegateCrForm {
    @ApiModelProperty(value = "委托人名称")
    @NotBlank(message = "必填")
    private String userName;
    @ApiModelProperty(value = "委托人id")
    @NotBlank(message = "必填")
    private String userId;
    @ApiModelProperty(value = "被委托人")
    @NotBlank(message = "必填")
    private String toUserName;
    @ApiModelProperty(value = "被委托人id")
    @NotBlank(message = "必填")
    private String toUserId;
    @ApiModelProperty(value = "委托类型（0-发起委托，1-审批委托）")
    @NotBlank(message = "必填")
    private String type;
    @ApiModelProperty(value = "描述")
    private String description;
    @ApiModelProperty(value = "开始日期")
    @NotNull(message = "必填")
    private Long startTime;
    @ApiModelProperty(value = "结束日期")
    @NotNull(message = "必填")
    private Long endTime;
    @ApiModelProperty(value = "委托流程id")
    private String flowId;
    @ApiModelProperty(value = "委托流程名称")
    @NotBlank(message = "必填")
    private String flowName;
}
