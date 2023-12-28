


package scip.message.model.messagemonitor;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-08-22
 */
@Data
public class MessageMonitorInfoVO {
    /**
     * 主键
     **/
    @JsonProperty("id")
    private String id;

    /**
     * 账号id
     **/
    @JsonProperty("accountId")
    private String accountId;

    /**
     * 账号名称
     **/
    @JsonProperty("accountName")
    private String accountName;

    /**
     * 账号编码
     **/
    @JsonProperty("accountCode")
    private String accountCode;

    /**
     * 消息类型
     **/
    @JsonProperty("messageType")
    private String messageType;

    /**
     * 消息来源
     **/
    @JsonProperty("messageSource")
    private String messageSource;

    /**
     * 发送时间
     **/
    @JsonProperty("sendTime")
    private Long sendTime;

    /**
     * 消息模板id
     **/
    @JsonProperty("messageTemplateId")
    private String messageTemplateId;

    /**
     * 接收人
     **/
    @JsonProperty("receiveUser")
    private String receiveUser;

    /**
     * 标题
     **/
    @JsonProperty("title")
    private String title;

    /**
     * 内容
     **/
    @JsonProperty("content")
    private String content;


}