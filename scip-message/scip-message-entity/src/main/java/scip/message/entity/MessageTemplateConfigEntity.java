package scip.message.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonProperty;
/**
 *
 * 消息模板表
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-08-18
 */
@Data
@TableName("base_message_template_config")
public class MessageTemplateConfigEntity  {
    @TableId("F_ID")
 
    private String id;

    @TableField("F_FULLNAME")
 
    private String fullName;

    @TableField("F_ENCODE")
 
    private String enCode;

    @TableField("F_TEMPLATETYPE")
 
    private String templateType;

    @TableField("F_MESSAGESOURCE")
 
    private String messageSource;

    @TableField("F_MESSAGETYPE")
 
    private String messageType;

    @TableField("F_ENABLEDMARK")

    private Integer enabledMark;

    @TableField("F_SORTCODE")

    private Integer sortCode;

    @TableField("F_DESCRIPTION")
 
    private String description;

    @TableField("F_TITLE")
 
    private String title;

    @TableField("F_CONTENT")
 
    private String content;

    @TableField("F_TEMPLATECODE")
 
    private String templateCode;

    @TableField("F_WXSKIP")

    private String wxSkip;

    @TableField("F_XCXAPPID")

    private String xcxAppId;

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

}
