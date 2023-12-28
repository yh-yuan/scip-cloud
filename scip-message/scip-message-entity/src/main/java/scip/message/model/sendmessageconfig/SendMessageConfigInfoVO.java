


package scip.message.model.sendmessageconfig;

import scip.message.entity.SendConfigTemplateEntity;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
/**
 *
 * 
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-08-19
 */
@Data
public class SendMessageConfigInfoVO{
        /** 主键 **/
        @JsonProperty("id")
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

        private String  messageSourceName;

        /** 排序 **/
        @JsonProperty("sortCode")
        private Integer sortCode;

        /** 状态 **/
        @JsonProperty("enabledMark")
        private String enabledMark;

        /** 说明 **/
        @JsonProperty("description")
        private String description;

//        /** 创建人员 **/
//        @JsonProperty("creatorUserId")
//        private String creatorUserId;
//
//        /** 创建时间 **/
//        @JsonProperty("creatorTime")
//        private Long  creatorTime;
//
//        /** 修改人员 **/
//        @JsonProperty("lastModifyUserId")
//        private String lastModifyUserId;
//
//        /** 修改时间 **/
//        @JsonProperty("lastModifyTime")
//        private Date  lastModifyTime;

        /** 子表数据 **/
        @JsonProperty("sendConfigTemplateList")
        private List<SendConfigTemplateEntity> sendConfigTemplateList;
}