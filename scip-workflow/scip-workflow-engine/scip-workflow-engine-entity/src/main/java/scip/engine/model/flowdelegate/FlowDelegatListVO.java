package scip.engine.model.flowdelegate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowDelegatListVO {
    @ApiModelProperty(value = "主键id")
    private String id;
    @ApiModelProperty(value = "委托类型0-发起委托，1-审批委托")
    private String type;
    @ApiModelProperty(value = "委托人id")
    private String userId;
    @ApiModelProperty(value = "委托人")
    private String userName;
    @ApiModelProperty(value = "被委托人id")
    private String toUserId;
    @ApiModelProperty(value = "被委托人")
    private String toUserName;
    @ApiModelProperty(value = "描述")
    private String description;
    @ApiModelProperty(value = "开始日期")
    private Long startTime;
    @ApiModelProperty(value = "结束日期")
    private Long endTime;
    @ApiModelProperty(value = "委托流程id")
    private String flowId;
    @ApiModelProperty(value = "委托流程名称")
    private String flowName;
    @ApiModelProperty(value = "有效标志")
    private Integer enabledMark;

}
