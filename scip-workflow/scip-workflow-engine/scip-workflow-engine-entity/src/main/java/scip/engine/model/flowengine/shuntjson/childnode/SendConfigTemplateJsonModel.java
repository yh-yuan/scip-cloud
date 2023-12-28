package scip.engine.model.flowengine.shuntjson.childnode;

import lombok.Data;
import java.util.List;
import java.util.Date;
import java.math.BigDecimal;
import java.math.BigInteger;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.alibaba.fastjson.annotation.JSONField;

/**
 *
 * 
 * 版本： V3.2.0
 * 版权: scip
 * 作者： scip
 * 日期： 2022-08-19
 */
@Data
public class SendConfigTemplateJsonModel  {

    private String id;

    /** 消息发送配置id **/
    private String sendConfigId;

    /** 消息类型 **/
    private String messageType;

    /** 消息模板id **/
    private String templateId;

    /** 账号配置id **/
    private String accountConfigId;

    /** 接收人 **/
    private List<String> toUser;

    /** 模板参数 **/
    private String paramJson;

    /** 消息模板名称 **/
    private String msgTemplateName;


}
