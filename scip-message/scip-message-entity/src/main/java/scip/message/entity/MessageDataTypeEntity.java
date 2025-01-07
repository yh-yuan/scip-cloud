package scip.message.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 消息中心模块数据类型表
 *
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-08-18
 */
@Data
@TableName("base_message_data_type")
public class MessageDataTypeEntity {
    @TableId("F_ID")

    private String id;

    @TableField("F_TYPE")

    private String type;

    @TableField("F_FULLNAME")

    private String fullName;

    @TableField("F_ENCODE")

    private String enCode;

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
