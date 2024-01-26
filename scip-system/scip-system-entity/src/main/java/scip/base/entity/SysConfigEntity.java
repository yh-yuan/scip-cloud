package scip.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 系统配置
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
@TableName("base_sysconfig")
public class SysConfigEntity implements Serializable {
    /**
     * 主键
     */
    @TableId("F_ID")
    private String id;

    /**
     * 名称
     */
    @TableField("F_NAME")
    private String name;

    /**
     * 键
     */
    @TableField("F_KEY")
    private String fkey;

    /**
     * 值
     */
    @TableField("F_VALUE")
    private String value;

    /**
     * 分类
     */
    @TableField("F_CATEGORY")
    private String category;

    /**
     * 租户id
     */
    @TableField("F_TENANTID")
    private String tenantId;

    @TableField("F_TEMPLATEID")
    private String templateId;
}
