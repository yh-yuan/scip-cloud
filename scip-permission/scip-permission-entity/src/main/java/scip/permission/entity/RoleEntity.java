package scip.permission.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 系统角色
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@TableName("base_role")
public class RoleEntity extends PermissionEntityBase{

    /**
     * 角色类型
     */
    @TableField("F_TYPE")
    private String type;

    /**
     * 全局标识
     */
    @TableField("F_Global_Mark")
    private Integer globalMark;

    /**
     * 租户id
     */
    @TableField("F_TENANTID")
    private String tenantId;

    /**
     * 编码
     */
    @TableField("F_EnCode")
    private String enCode;


}
