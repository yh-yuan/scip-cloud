package scip.message.model.sendconfigtemplate;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Date;
@Data
public class SendConfigTemplateInfoVO {
    /** 主键id **/
    @JsonProperty("id")
    private String id;
    /** 发送配置id **/
    @JsonProperty("sendConfigId")
    private String sendConfigId;
    /** 消息类型 **/
    @JsonProperty("messageType")
    private String messageType;
    /** 消息模板id **/
    @JsonProperty("templateId")

    private String templateId;
    /** 账号配置id **/
    @JsonProperty("accountConfigId")

    private String accountConfigId;
    /** 序号 **/
    @JsonProperty("sortCode")

    private Integer sortCode;
    /** 状态 **/
    @JsonProperty("enabledMark")

    private Integer enabledMark;
    /** 说明 **/
    @JsonProperty("description")

    private String description;



    /** 消息模板编号 **/
    @JsonProperty("templateCode")
    private String templateCode;

    /** 消息模板名称 **/
    @JsonProperty("templateName")
    private String templateName;

    /** 账号编码 **/
    @JsonProperty("accountCode")
    private String accountCode;

    /** 账号名称 **/
    @JsonProperty("accountName")
    private String accountName;

    /**
     * 租户id
     */
    @JsonProperty("tenantId")
    private String tenantId;
}
