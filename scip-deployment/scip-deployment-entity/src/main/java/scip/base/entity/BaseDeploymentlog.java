package scip.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 热部署日志
 * @TableName base_deploymentlog
 */
@TableName(value ="base_deploymentlog")
@Data
public class BaseDeploymentlog implements Serializable {
    /**
     * 自然主键
     */
    @TableId(value = "F_Id")
    private String id;

    /**
     * 调用消息返回状态1成功0失败
     */
    @TableField(value = "F_ReturnStatus")
    private String returnStatus;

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

    /**
     * 类型
     */
    @TableField(value = "F_Type")
    private String type;

    /**
     * 资源id
     */
    @TableField(value = "F_ResourceId")
    private String resourceId;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}