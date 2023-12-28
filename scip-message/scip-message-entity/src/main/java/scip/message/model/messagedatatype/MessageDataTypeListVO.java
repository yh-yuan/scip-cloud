

package scip.message.model.messagedatatype;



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
public class MessageDataTypeListVO{

        private String id;

        /** 数据类型 **/
        @JsonProperty("type")
        private String type;

        /** 数据名称 **/
        @JsonProperty("fullName")
        private String fullName;

        /** 数据编码（为防止与系统后续更新的功能的数据编码冲突，客户自定义添加的功能编码请以ZDY开头。例如：ZDY1） **/
        @JsonProperty("enCode")
        private String enCode;

        /** 创建时间 **/
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
        @JsonProperty("creatortime")
        private Date  creatortime;

        /** 创建人员 **/
        @JsonProperty("creatorUserId")
        private String creatoruserid;

        /** 修改时间 **/
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
        @JsonProperty("lastModifyTime")
        private Date  lastmodifytime;

        /** 修改人员 **/
        @JsonProperty("lastModifyUserId")
        private String lastmodifyuserid;


}