

package scip.message.model.sendmessageconfig;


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
 * @日期： 2022-08-19
 */
@Data
public class SendConfigListVO {
    private String id;

    /**
     * 名称
     **/
    @JSONField(name = "fullName")
    private String fullName;

    /**
     * 编码
     **/
    @JSONField(name = "enCode")
    private String enCode;

    private Object templateJson;

}