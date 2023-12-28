

package scip.message.model.sendmessageconfig;


import lombok.Data;

import java.sql.Time;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.alibaba.fastjson.annotation.JSONField;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-08-19
 */
@Data
public class SendMessageConfigListVO {
    private String id;


    /**
     * 子表数据
     **/
    @JsonProperty("tableField110")
    @JSONField(name = "tableField110")
    private List<SendConfigTemplateModel> sendConfigTemplateList;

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

    /**
     * 消息类型
     **/
    private List<Map<String ,String>> messageType;

    /**
     * 模板类型
     **/
    @JSONField(name = "templateType")
    private String templateType;

    /**
     * 消息来源
     **/
    @JSONField(name = "messageSource")
    private String messageSource;

    /**
     * 排序
     **/
    @JSONField(name = "sortCode")
    private Integer sortCode;
    /**
     * 状态
     **/
    @JSONField(name = "enabledMark")
    private String enabledMark;

    /**
     * 创建人员
     **/
    @JSONField(name = "creatorUserId")
    private String creatorUserId;

    /**
     * 创建时间
     **/
    @JSONField(name = "creatorTime")
    private Long creatorTime;

    /**
     * 修改人员
     **/
    @JSONField(name = "lastModifyUserId")
    private String lastModifyUserId;

    /**
     * 修改时间
     **/
    @JSONField(name = "lastModifyTime")
    private Long lastModifyTime;

    private String creatorUser;
}