package scip.engine.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 流程发起用户信息
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Data
@TableName("flow_user")
public class FlowUserEntity {
    /**
     * 主键
     */
    @TableId("F_ID")
    private String id;

    /**
     * 组织主键
     */
    @TableField("F_ORGANIZEID")
    private String organizeId;

    /**
     * 岗位主键
     */
    @TableField("F_POSITIONID")
    private String positionId;

    /**
     * 主管主键
     */
    @TableField("F_MANAGERID")
    private String managerId;

    /**
     * 上级用户
     */
    @TableField("F_SUPERIOR")
    private String superior;

    /**
     * 下属用户
     */
    @TableField("F_SUBORDINATE")
    private String subordinate;

    /**
     * 公司下所有部门
     */
    @TableField("F_DEPARTMENT")
    private String department;

    /**
     * 任务主键
     */
    @TableField("F_TASKID")
    private String taskId;

    /**
     * 租户id
     */
    @TableField("F_TENANTID")
    private String tenantId;

}
