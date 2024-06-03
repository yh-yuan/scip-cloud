package scip.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 热部署日志详情
 * @TableName base_deploymentsublog
 */
@TableName(value ="base_deploymentsublog")
@Data
public class BaseDeploymentsublog implements Serializable {
    /**
     * 自然主键
     */
    @TableId(value = "F_Id")
    private String id;

    /**
     * 任务ID
     */
    @TableField(value = "F_TaskId")
    private String taskId;

    /**
     * 步骤内容
     */
    @TableField(value = "F_MessageBody")
    private String messageBody;

    /**
     * 调用消息返回状态1成功0失败
     */
    @TableField(value = "F_ReturnStatus")
    private Integer returnStatus;

    /**
     * 日志摘要
     */
    @TableField(value = "F_Remark")
    private String remark;

    /**
     * 创建用户
     */
    @TableField(value = "F_CreatorUserId")
    private String creatorUserId;

    /**
     * 创建时间
     */
    @TableField(value = "F_CreatorTime")
    private Date creatorTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}