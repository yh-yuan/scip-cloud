package scip.permission.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 流程设计
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@TableName("base_socialsusersentity")
public class SocialsUserEntity {
    /**
     * 主键
     */
    @TableId("F_ID")
    private String id;
    /**
     * 系统用户id
     */
    @TableField("F_USERID")
    private String userId;
    /**
     * 第三方类型
     */
    @TableField("F_SOCIALTYPE")
    private String socialType;
    /**
     * 第三方uuid
     */
    @TableField("F_SOCIALID")
    private String socialId;
    /**
     * 第三方账号
     */
    @TableField("F_SOCIALNAME")
    private String socialName;

    /**
     * 创建人
     */
    @TableField("F_CreatorUserId")
    private String creatorUserId;

    /**
     * 创建时间
     */
    @TableField(value = "F_CREATORTIME",fill = FieldFill.INSERT)
    private Date creatorTime;

    /**
     * 描述
     */
    @TableField("F_DESCRIPTION")
    private String description;

    /**
     * 删除标记
     */
    @TableField("F_DeleteMark")
    private Integer deleteMark;
    /**
     * 删除时间
     */
    @TableField("F_DELETETIME")
    private Date deleteTime;
    /**
     * 删除用户
     */
    @TableField("F_DELETEUSERID")
    private String deleteUserId;

    /**
     * 租户id
     */
    @TableField("F_TENANTID")
    private String tenantId;

}
