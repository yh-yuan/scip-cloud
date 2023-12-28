package scip.engine.model.flowbefore;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowSummary {
    @ApiModelProperty(value = "主键")
    private String id;
    @ApiModelProperty(value = "名称")
    private String fullName;
    @ApiModelProperty(value = "意见")
    private String handleOpinion;
    @ApiModelProperty(value = "用户")
    private String userName;
    @ApiModelProperty(value = "时间")
    private Long handleTime;
    @ApiModelProperty(value = "状态")
    private Integer handleStatus;
    @ApiModelProperty(value = "流转操作人")
    private String operatorId;
    @ApiModelProperty(value = "子流程")
    private List<FlowSummary> list;
    private String fileList;
    private String signImg;
    private String headIcon;
}
