

package scip.message.model.sendmessageconfig;

import scip.message.entity.SendConfigTemplateEntity;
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
 * @日期： 2022-08-19
 */
@Data
public class SendMessageConfigForm  {
	/** 主键 */
	private String id;
    /** 名称 **/
    @JsonProperty("fullName")
    private String fullName;

    /** 编码 **/
    @JsonProperty("enCode")
    private String enCode;

    /** 模板类型 **/
    @JsonProperty("templateType")
    private String templateType;

    /** 消息来源 **/
    @JsonProperty("messageSource")
    private String messageSource;

    /** 排序 **/
    @JsonProperty("sortCode")
    private Integer sortCode;

    /** 状态 **/
    @JsonProperty("enabledMark")
    private String enabledMark;

    /** 说明 **/
    @JsonProperty("description")
    private String description;

	/** 子表数据 **/
	@JsonProperty("sendConfigTemplateList")
	private List<SendConfigTemplateEntity> sendConfigTemplateList;

}