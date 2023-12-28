package scip.message.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonProperty;
/**
 *
 * 消息监控表
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-08-22
 */
@Data
@TableName("base_message_monitor")
public class MessageMonitorEntity  {
    @TableId("F_ID")
 
    private String id;

    @TableField("F_ACCOUNTID")
 
    private String accountId;

    @TableField("F_ACCOUNTNAME")
 
    private String accountName;

    @TableField("F_ACCOUNTCODE")
 
    private String accountCode;

    @TableField("F_MESSAGETYPE")
 
    private String messageType;

    @TableField("F_MESSAGESOURCE")

    private String messageSource;

    @TableField("F_SENDTIME")
 
    private Date sendTime;

    @TableField("F_MESSAGETEMPLATEID")
 
    private String messageTemplateId;

    @TableField("F_TITLE")
 
    private String title;

    @TableField("F_RECEIVEUSER")
 
    private String receiveUser;

    @TableField("F_CONTENT")
 
    private String content;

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

    /**
     * 租户id
     */
    @TableField("F_TENANTID")
    private String tenantId;

    /**
     * 状态
     */
    @TableField("F_ENABLEDMARK")
    private Integer enabledMark;

}
