package scip.engine.model.flowbefore;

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
public class FlowTaskOperatorRecordModel {
    @ApiModelProperty(value = "节点流转主键")
    private String id;
    @ApiModelProperty(value = "节点编码")
    private String nodeCode;
    @ApiModelProperty(value = "节点名称")
    private String nodeName;
    @ApiModelProperty(value = "经办状态 0-拒绝、1-同意、2-提交、3-撤回、4-终止")
    private Integer handleStatus;
    @ApiModelProperty(value = "经办人员")
    private String handleId;
    @ApiModelProperty(value = "经办时间")
    private Long handleTime;
    @ApiModelProperty(value = "经办理由")
    private String handleOpinion;
    @ApiModelProperty(value = "经办主键")
    private String taskOperatorId;
    @ApiModelProperty(value = "节点主键")
    private String taskNodeId;
    @ApiModelProperty(value = "任务主键")
    private String taskId;
    @ApiModelProperty(value = "用户名称")
    private String userName;
    @ApiModelProperty(value = "签名")
    private String signImg;
    @ApiModelProperty(value = "判断加签人")
    private Integer status;
    @ApiModelProperty(value = "流转操作人")
    private String operatorId;
    @ApiModelProperty(value = "经办文件")
    private String fileList;
    @ApiModelProperty(value = "加签类型")
    private Integer approverType;
    @ApiModelProperty(value = "审批数据")
    private String draftData;

    @ApiModelProperty(value = "任务接受时间")
    private Long creatorTime;
}
