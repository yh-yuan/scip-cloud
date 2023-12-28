


package scip.message.model.sendconfigrecord;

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
 * @日期： 2022-09-21
 */
@Data
public class SendConfigRecordInfoVO{
        /** 主键 **/
        @JsonProperty("id")
        private String id;

        /** 发送配置id **/
        @JsonProperty("sendConfigId")
        private String sendConfigId;

        /** 消息来源 **/
        @JsonProperty("messageSource")
        private String messageSource;

        /** 被引用id **/
        @JsonProperty("usedId")
        private String usedId;

        /** 创建时间 **/
        @JsonProperty("creatorTime")
        private Long  creatorTime;

        /** 创建人员 **/
        @JsonProperty("creatorUserId")
        private String creatorUserId;

        /** 修改时间 **/
        @JsonProperty("lastModifyTime")
        private Long  lastModifyTime;

        /** 修改人员 **/
        @JsonProperty("lastModifyUserId")
        private String lastModifyUserId;

}