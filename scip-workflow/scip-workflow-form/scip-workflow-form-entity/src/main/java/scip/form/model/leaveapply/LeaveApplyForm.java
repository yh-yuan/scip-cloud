package scip.form.model.leaveapply;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 请假申请
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class LeaveApplyForm {
    @ApiModelProperty(value = "相关附件")
    private String fileJson;
    @NotNull(message = "紧急程度不能为空")
    @ApiModelProperty(value = "紧急程度")
    private Integer flowUrgent;
    @ApiModelProperty(value = "请假天数")
    private String leaveDayCount;
    @ApiModelProperty(value = "请假小时")
    private String leaveHour;
    @NotNull(message = "请假时间不能为空")
    @ApiModelProperty(value = "请假时间")
    private Long leaveStartTime;
    @ApiModelProperty(value = "申请职位")
    private String applyPost;
    @ApiModelProperty(value = "申请人员")
    private String applyUser;
    @ApiModelProperty(value = "流程标题")
    private String flowTitle;
    @ApiModelProperty(value = "申请部门")
    private String applyDept;
    @ApiModelProperty(value = "请假类别")
    private String leaveType;
    @ApiModelProperty(value = "请假原因")
    private String leaveReason;
    @NotNull(message = "申请日期不能为空")
    @ApiModelProperty(value = "申请日期")
    private Long applyDate;
    @ApiModelProperty(value = "流程主键")
    private String flowId;
    @ApiModelProperty(value = "流程单据")
    private String billNo;
    @NotNull(message = "结束时间不能为空")
    @ApiModelProperty(value = "结束时间")
    private Long leaveEndTime;
    @ApiModelProperty(value = "提交/保存 0-1")
    private String status;

}
