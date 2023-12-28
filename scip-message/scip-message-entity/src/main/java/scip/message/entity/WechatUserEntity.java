package scip.message.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 *
 * 短信变量表
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-08-18
 */
@Data
@TableName("base_message_wechat_user")
public class WechatUserEntity {
    /** 主键id **/
    @TableId("F_ID")

    private String id;
    /** 公众号元素id **/
    @TableField("F_GZHID")

    private String gzhId;

    /** 用户id **/
    @TableField("F_USERID")

    private String userId;

    /** 公众号用户id **/
    @TableField("F_OPENID")

    private String openId;

    /** 是否关注公众号 **/
    @TableField("F_CLOSEMARK")

    private Integer closeMark;

    /** 创建时间 **/
    @TableField(value = "F_CREATORTIME",fill = FieldFill.INSERT)

    private Date creatorTime;
    /** 创建用户 **/
    @TableField("F_CREATORUSERID")

    private String creatorUserId;
    /** 修改时间 **/
    @TableField("F_LASTMODIFYTIME")

    private Date lastModifyTime;
    /** 修改用户 **/
    @TableField("F_LASTMODIFYUSERID")

    private String lastModifyUserId;
    /** 删除标志 **/
    @TableField("F_DELETEMARK")

    private Integer deleteMark;
    /** 删除时间 **/
    @TableField(value = "F_DELETETIME")

    private Date deleteTime;
    /** 删除用户 **/
    @TableField("F_DELETEUSERID")

    private String deleteUserId;

    /** 租户id **/
    @TableField("F_TENANTID")

    private String tenantId;

    /**
     * 状态
     */
    @TableField("F_ENABLEDMARK")
    private Integer enabledMark;
}
