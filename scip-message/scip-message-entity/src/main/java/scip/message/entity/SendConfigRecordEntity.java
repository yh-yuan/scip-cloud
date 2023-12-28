package scip.message.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonProperty;
/**
 *
 * 账号配置使用记录表
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-09-21
 */
@Data
@TableName("base_message_send_record")
public class SendConfigRecordEntity  {
    @TableId("F_ID")

    private String id;

    @TableField("F_SENDCONFIGID")

    private String sendConfigId;

    @TableField("F_MESSAGESOURCE")

    private String messageSource;

    @TableField("F_USEDID")

    private String usedId;

    @TableField("F_CREATORTIME")

    private Date creatorTime;

    @TableField("F_CREATORUSERID")

    private String creatorUserId;

    @TableField("F_LASTMODIFYTIME")

    private Date lastModifyTime;

    @TableField("F_LASTMODIFYUSERID")

    private String lastModifyUserId;

    @TableField("F_DELETEMARK")

    private Integer deleteMark;

    @TableField("F_DELETETIME")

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
