package scip.message.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonProperty;
/**
 *
 * 短信变量表
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-08-18
 */
@Data
@TableName("base_message_sms_field")
public class SmsFieldEntity  {
    /** 主键id **/
    @TableId("F_ID")
 
    private String id;
    /** 模板 **/
    @TableField("F_TEMPLATEID")
 
    private String templateId;

    /** 参数id **/
    @TableField("F_FIELDID")
 
    private String fieldId;

    /** 短信变量 **/
    @TableField("F_SMSFIELD")
 
    private String smsField;

    /** 参数 **/
    @TableField("F_FIELD")
 
    private String field;

    /** 是否标题 **/
    @TableField("F_ISTITLE")

    private Integer isTitle;

    /** 创建时间 **/
    @TableField("F_CREATORTIME")
 
    private Date creatorTime;

    /** 创建人员 **/
    @TableField("F_CREATORUSERID")
 
    private String creatorUserId;

    /** 修改时间 **/
    @TableField("F_LASTMODIFYTIME")
 
    private Date lastModifyTime;

    /** 修改人员 **/
    @TableField("F_LASTMODIFYUSERID")
 
    private String lastModifyUserId;

    @TableField("F_DELETEMARK")

    private Integer deleteMark;

    @TableField(value = "F_DELETETIME",fill = FieldFill.INSERT)

    private Date deleteTime;

    @TableField("F_DELETEUSERID")

    private String deleteUserId;

    /**
     * 租户id
     */
    @TableField("F_TENANTID")
    private String tenantId;

    /**
     * 状态
     */
    @TableField("F_ENABLEDMARK")
    private Integer enabledMark;

}
