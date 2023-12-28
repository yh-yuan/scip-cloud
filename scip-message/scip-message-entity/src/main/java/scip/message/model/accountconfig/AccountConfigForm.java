

package scip.message.model.accountconfig;

import io.swagger.models.auth.In;
import lombok.Data;
import java.util.List;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.alibaba.fastjson.annotation.JSONField;

/**
 *
 *
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-08-18
 */
@Data
public class AccountConfigForm  {
	/** 主键 */
	private String id;
    /** 名称 **/
    @JsonProperty("fullName")
    private String fullName;

    /** 配置类型 **/
    @JsonProperty("type")
    private String type;

    /** 编码 **/
    @JsonProperty("enCode")
    private String enCode;

    /** 发件人昵称 **/
    @JsonProperty("addressorName")
    private String addressorName;

//    /** 发件人邮箱 **/
//    @JsonProperty("sendEmail")
//    private String sendEmail;

    /** SMTP服务器 **/
    @JsonProperty("smtpServer")
    private String smtpServer;

    /** SMTP端口 **/
    @JsonProperty("smtpPort")
    private Integer smtpPort;

    /** SSL安全链接 **/
    @JsonProperty("sslLink")
    private Integer sslLink;

    /** SMTP用户名 **/
    @JsonProperty("smtpUser")
    private String smtpUser;

    /** SMTP密码 **/
    @JsonProperty("smtpPassword")
    private String smtpPassword;

    /** 渠道 **/
    @JsonProperty("channel")
    private Integer channel;

    /** 短信签名 **/
    @JsonProperty("smsSignature")
    private String smsSignature;

    /** 应用ID **/
    @JsonProperty("appId")
    private String appId;

    /** 应用Secret **/
    @JsonProperty("appSecret")
    private String appSecret;

    /** EndPoint（阿里云） **/
    @JsonProperty("endPoint")
    private String endPoint;

    /** SDK AppID（腾讯云） **/
    @JsonProperty("sdkAppId")
    private String sdkAppId;

    /** AppKey（腾讯云） **/
    @JsonProperty("appKey")
    private String appKey;

    /** 地域域名（腾讯云） **/
    @JsonProperty("zoneName")
    private String zoneName;

    /** 地域参数（腾讯云） **/
    @JsonProperty("zoneParam")
    private String zoneParam;

    /** 企业id **/
    @JsonProperty("enterpriseId")
    private String enterpriseId;

    /** AgentID **/
    @JsonProperty("agentId")
    private String agentId;

    /** WebHook类型 **/
    @JsonProperty("webhookType")
    private String webhookType;

    /** WebHook地址 **/
    @JsonProperty("webhookAddress")
    private String webhookAddress;

    /** 认证类型 **/
    @JsonProperty("approveType")
    private String approveType;

    /** bearer令牌 **/
    @JsonProperty("bearer")
    private String bearer;

    /** 用户名（基本认证） **/
    @JsonProperty("userName")
    private String userName;

    /** 密码（基本认证） **/
    @JsonProperty("password")
    private String password;

    /** 排序 **/
    @JsonProperty("sortCode")
    private Integer sortCode;

    /** 状态 **/
    @JsonProperty("enabledMark")
    private Integer enabledMark;

    /** 说明 **/
    @JsonProperty("description")
    private String description;

//    /** 创建时间 **/
//    @JsonProperty("creatorTime")
//    private String creatorTime;
//
//    /** 创建用户 **/
//    @JsonProperty("creatorUserId")
//    private String creatorUserId;
//
//    /** 修改时间 **/
//    @JsonProperty("lastModifyTime")
//    private String lastModifyTime;
//
//    /** 修改用户 **/
//    @JsonProperty("lastModifyUserId")
//    private String lastModifyUserId;

    /**
     * 邮件内容
     */
    private String testEmailContent;

    /**
     * 收件人
     */
    private List<String> testSendEmail;

    /**
     * 邮箱标题
     */
    private String testEmailTitle;


}