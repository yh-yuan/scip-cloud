package scip.message.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 发送配置模板表
 *
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-08-19
 */
@Data
@TableName("base_message_send_template")
public class SendConfigTemplateEntity {
    /** 主键id **/
    @TableId("F_ID")

    private String id;
    /** 发送配置id **/
    @TableField("F_SENDCONFIGID")

    private String sendConfigId;
    /** 消息类型 **/
    @TableField("F_MESSAGETYPE")

    private String messageType;
    /** 消息模板id **/
    @TableField("F_TEMPLATEID")

    private String templateId;
    /** 账号配置id **/
    @TableField("F_ACCOUNTCONFIGID")

    private String accountConfigId;
    /** 序号 **/
    @TableField("F_SORTCODE")

    private Integer sortCode;
    /** 状态 **/
    @TableField("F_ENABLEDMARK")

    private Integer enabledMark;
    /** 说明 **/
    @TableField("F_DESCRIPTION")

    private String description;

    @TableField("F_CREATORTIME")

    private Date creatorTime;

    @TableField("F_CREATORUSERID")

    private String creatorUserId;

    @TableField("F_LASTMODIFYTIME")

    private Date lastModifyTime;

    @TableField("F_LASTMODIFYUSERID")

    private String lastModifyUserId;

    @TableField("F_DELETEMARK")

    private Integer deleteMark;

    @TableField(value = "F_DELETETIME",fill = FieldFill.INSERT)

    private Date deleteTime;

    @TableField("F_DELETEUSERID")

    private String deleteUserId;

    /** 消息模板编号 **/
    @TableField(exist = false)
    private String templateCode;

    /** 消息模板名称 **/
    @TableField(exist = false)
    private String templateName;

    /** 账号编码 **/
    @TableField(exist = false)
    private String accountCode;

    /** 账号名称 **/
    @TableField(exist = false)
    private String accountName;

    /**
     * 租户id
     */
    @TableField("F_TENANTID")
    private String tenantId;

}
