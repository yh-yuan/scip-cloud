package scip.model;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 *
 * baseTenant
 * @版本： V1.0.0
 * @版权： scip
 * @作者： scip
 * @日期： 2020-12-17 16:09:07
 */
@Data
@TableName("base_tenantsocials")
public class TenantSocialsEntity {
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
     * 系统用户id
     */
    @TableField("F_ACCOUNT")
    private String account;

    /**
     * 系统用户账号名称
     */
    @TableField("F_ACCOUNTNAME")
    private String accountName;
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
     * 租户id
     */
    @TableField("F_TENANTID")
    private String tenantId;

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
}
