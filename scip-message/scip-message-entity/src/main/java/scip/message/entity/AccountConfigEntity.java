package scip.message.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 账号配置表
 *
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-08-18
 */
@Data
@TableName("base_message_account_config")
public class AccountConfigEntity {
    @TableId("F_ID")

    private String id;

    @TableField("F_TYPE")

    private String type;

    @TableField("F_FULLNAME")

    private String fullName;

    @TableField("F_ENCODE")

    private String enCode;

    @TableField("F_ADDRESSORNAME")

    private String addressorName;

//    @TableField("F_SEND_EMAIL")
//
//    private String sendEmail;

    @TableField("F_SMTPSERVER")

    private String smtpServer;

    @TableField("F_SMTPPORT")

    private Integer smtpPort;

    @TableField("F_SSLLINK")

    private String sslLink;

    @TableField("F_SMTPUSER")

    private String smtpUser;

    @TableField("F_SMTPPASSWORD")

    private String smtpPassword;

    @TableField("F_CHANNEL")

    private String channel;

    @TableField("F_SMSSIGNATURE")

    private String smsSignature;

    @TableField("F_APPID")

    private String appId;

    @TableField("F_APPSECRET")

    private String appSecret;

    @TableField("F_ENDPOINT")

    private String endPoint;

    @TableField("F_SDKAPPID")

    private String sdkAppId;

    @TableField("F_APPKEY")

    private String appKey;

    @TableField("F_ZONENAME")

    private String zoneName;

    @TableField("F_ZONEPARAM")

    private String zoneParam;

    @TableField("F_ENTERPRISEID")

    private String enterpriseId;

    @TableField("F_AGENTID")

    private String agentId;

    @TableField("F_WEBHOOKTYPE")

    private String webhookType;

    @TableField("F_WEBHOOKADDRESS")

    private String webhookAddress;

    @TableField("F_APPROVETYPE")

    private String approveType;

    @TableField("F_BEARER")

    private String bearer;

    @TableField("F_USERNAME")

    private String userName;

    @TableField("F_PASSWORD")

    private String password;

    @TableField("F_SORTCODE")

    private Integer sortCode;

    @TableField("F_ENABLEDMARK")

    private Integer enabledMark;

    @TableField("F_DESCRIPTION")

    private String description;

    @TableField(value = "F_CREATORTIME",fill = FieldFill.INSERT)

    private Date creatorTime;

    @TableField("F_CREATORUSERID")

    private String creatorUserId;

    @TableField(value = "F_LASTMODIFYTIME",fill = FieldFill.INSERT)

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
