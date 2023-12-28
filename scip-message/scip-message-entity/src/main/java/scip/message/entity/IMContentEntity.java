package scip.message.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 聊天内容
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
@TableName("base_imcontent")
public class IMContentEntity {
    /**
     * 聊天主键
     */
    @TableId("F_ID")
    private String id;

    /**
     * 发送者
     */
    @TableField("F_SENDUSERID")
    private String sendUserId;

    /**
     * 删除者标记
     */
    @TableField("F_SENDDELETEMARK")
    private String sendDeleteMark;

    /**
     * 发送时间
     */
    @TableField("F_SENDTIME")
    private Date sendTime;

    /**
     * 接收者
     */
    @TableField("F_RECEIVEUSERID")
    private String receiveUserId;

    /**
     * 删除标记
     */
    @TableField("F_DELETEMARK")
    private int deleteMark;

    /**
     * 接收时间
     */
    @TableField("F_RECEIVETIME")
    private Date receiveTime;

    /**
     * 内容
     */
    @TableField("F_CONTENT")
    private String content;

    /**
     * 内容
     */
    @TableField("F_CONTENTTYPE")
    private String contentType;

    /**
     * 状态
     */
    @TableField("F_STATE")
    private Integer state;

    /**
     * 租户id
     */
    @TableField("F_TENANTID")
    private String tenantId;

}
