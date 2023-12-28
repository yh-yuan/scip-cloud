package scip.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 *
 * 工作日志分享
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
@TableName("ext_worklogshare")
public class WorkLogShareEntity  {
    /**
     * 工作日志明细主键
     */
    @TableId("F_ID")
    private String id;

    /**
     * 日志主键
     */
    @TableField("F_WORKLOGID")
    private String workLogId;

    /**
     * 共享人员
     */
    @TableField("F_SHAREUSERID")
    private String shareUserId;

    /**
     * 共享时间
     */
    @TableField("F_SHARETIME")
    private Date shareTime;

    /**
     * 租户id
     */
    @TableField("F_TENANTID")
    private String tenantId;

}
