

package scip.message.model.accountconfig;



import lombok.Data;
import java.sql.Time;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.alibaba.fastjson.annotation.JSONField;
import java.math.BigDecimal;
import java.util.List;
/**
 *
 * 
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-08-18
 */
@Data
public class AccountConfigListVO{

        private String id;

        /** 名称 **/
        @JSONField(name = "fullName")
        private String fullName;

        /** 配置类型 **/
        @JSONField(name = "type")
        private String type;

        /** 编码 **/
        @JSONField(name = "enCode")
        private String enCode;

        /** 发件人昵称 **/
        @JSONField(name = "addressorName")
        private String addressorName;

//        /** 发件人邮箱 **/
//        @JSONField(name = "sendEmail")
//        private String sendEmail;


        /** SMTP用户名 **/
        @JSONField(name = "smtpUser")
        private String smtpUser;
//
//        /** SMTP密码 **/
//        @JSONField(name = "smtpPassword")
//        private String smtpPassword;

        /** 渠道 **/
        @JSONField(name = "channel")
        private String channel;

        /** 短信签名 **/
        @JSONField(name = "smsSignature")
        private String smsSignature;


        /** WebHook类型 **/
        @JSONField(name = "webhookType")
        private String webhookType;

        /** 排序 **/
        @JSONField(name = "sortCode")
        private Integer sortCode;
        /** 状态 **/
        @JSONField(name = "enabledMark")
        private String enabledMark;


        /** 创建时间 **/
        @JSONField(name = "creatorTime")
        private Date creatorTime;

        /** 创建用户 **/
        @JSONField(name = "creatorUserId")
        private String creatorUserId;

        /** 修改时间 **/
        @JSONField(name = "lastModifyTime")
        private Date lastModifyTime;

        private String creatorUser;


}