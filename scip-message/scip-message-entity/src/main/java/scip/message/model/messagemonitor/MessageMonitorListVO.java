

package scip.message.model.messagemonitor;


import lombok.Data;

import java.sql.Time;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.alibaba.fastjson.annotation.JSONField;

import java.math.BigDecimal;
import java.util.List;

/**
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-08-22
 */
@Data
public class MessageMonitorListVO {
    private String id;

    /**
     * 消息类型
     **/
    @JSONField(name = "messageType")
    private String messageType;

    /**
     * 消息来源
     **/
    @JsonProperty("messageSource")
    private String messageSource;

    /**
     * 发送时间
     **/
    @JSONField(name = "sendTime")
    private Long sendTime;

    /**
     * 标题
     **/
    @JSONField(name = "title")
    private String title;


}